package com.example

import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.authStateFlow
import com.example.auth.signOutFromTint
import com.example.data.CreatorRepository
import com.example.data.TintPreferencesRepository
import com.example.model.StoreItemType
import com.example.model.ThemeMode
import com.example.model.TintTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.CreatorStudioScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.FeaturedScreen
import com.example.ui.screens.MeScreen
import com.example.ui.screens.SeeAllScreen
import com.example.ui.theme.TintTheme
import com.example.ui.viewmodel.TintViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_HOME = "home"
private const val ROUTE_DETAIL = "detail/{type}/{id}"
private const val ROUTE_SEE_ALL = "see_all/{type}/{filter}/{title}"
private const val ROUTE_CREATOR_STUDIO = "creator_studio"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val prefsRepo = TintPreferencesRepository(applicationContext)
    val systemReducedMotion = runCatching {
      Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.getOrDefault(false)

    setContent {
      val settings by prefsRepo.settingsFlow.collectAsStateWithLifecycle(initialValue = com.example.model.AppSettings())
      val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
      }

      TintTheme(
        darkTheme = darkTheme,
        reducedMotion = settings.reducedMotion || systemReducedMotion,
      ) {
        AppNavigation(
          systemReducedMotion = systemReducedMotion,
        )
      }
    }
  }
}

@Composable
private fun AppNavigation(
  systemReducedMotion: Boolean,
  auth: FirebaseAuth = Firebase.auth,
) {
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  var showAuthScreen by rememberSaveable { mutableStateOf(false) }
  val user = currentUser

  if (user == null && showAuthScreen) {
    AuthScreen(
      onAuthSuccess = { showAuthScreen = false },
      onContinueAsGuest = { showAuthScreen = false },
    )
  } else {
    val uid = user?.uid ?: ""
    val scopeKey = uid.ifBlank { "guest" }
    val displayName = user?.displayName ?: "Guest"
    key(scopeKey) {
      val tintViewModel: TintViewModel = viewModel(
        key = scopeKey,
        factory = viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY]) {
              "APPLICATION_KEY missing from CreationExtras"
            }
            val creatorRepository = if (uid.isNotBlank()) {
              val databaseId = app.getString(R.string.firestore_database_id)
              val db = FirebaseFirestore.getInstance(databaseId)
              CreatorRepository(db, auth)
            } else {
              null
            }
            TintViewModel(
              prefsRepository = TintPreferencesRepository(app.applicationContext),
              creatorRepository = creatorRepository,
              currentUserId = uid,
              googleDisplayName = displayName,
              systemReducedMotion = systemReducedMotion,
            )
          }
        },
      )
      TintAppRoot(
        viewModel = tintViewModel,
        onRequestSignIn = { showAuthScreen = true },
      )
    }
  }
}

@Composable
private fun TintAppRoot(
  viewModel: TintViewModel,
  onRequestSignIn: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(state.snackbarMessage) {
    val msg = state.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  LaunchedEffect(state.cloudFeedError) {
    val err = state.cloudFeedError
    if (err != null) {
      snackbarHostState.showSnackbar(err)
    }
  }

  val openDetail: (StoreItemType, String) -> Unit = { type, id ->
    navController.navigate("detail/${type.name}/${Uri.encode(id)}")
  }

  val openSeeAll: (StoreItemType, String, String) -> Unit = { type, filter, title ->
    navController.navigate("see_all/${type.name}/${Uri.encode(filter)}/${Uri.encode(title)}")
  }

  val openCreatorStudio: () -> Unit = {
    navController.navigate(ROUTE_CREATOR_STUDIO)
  }

  NavHost(
    navController = navController,
    startDestination = ROUTE_HOME,
  ) {
    composable(ROUTE_HOME) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 760.dp

        val navItems = listOf(
          Triple(TintTab.FEATURED, "Featured", Icons.Rounded.Explore to Icons.Outlined.Explore),
          Triple(TintTab.CATEGORY, "Category", Icons.Rounded.Category to Icons.Outlined.Category),
          Triple(TintTab.ME, "Me", Icons.Rounded.Person to Icons.Outlined.Person),
        )

        Scaffold(
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          bottomBar = {
            if (!useRail) {
              NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
              ) {
                navItems.forEach { (tab, label, icons) ->
                  val selected = state.selectedTab == tab
                  NavigationBarItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label,
                      )
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
          ) {
            if (useRail) {
              NavigationRail(
                modifier = Modifier.fillMaxHeight(),
                containerColor = MaterialTheme.colorScheme.surface,
              ) {
                navItems.forEach { (tab, label, icons) ->
                  val selected = state.selectedTab == tab
                  NavigationRailItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label,
                      )
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                  )
                }
              }
            }

            when (state.selectedTab) {
              TintTab.FEATURED -> FeaturedScreen(
                state = state,
                onSelectType = viewModel::selectFeaturedType,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSearchSubmit = viewModel::submitSearch,
                onClearRecentSearches = viewModel::clearRecentSearches,
                onDownloadOrApplyTheme = viewModel::downloadOrApplyTheme,
                onDownloadOrApplyFont = viewModel::downloadOrApplyFont,
                onDownloadOrApplyWallpaper = viewModel::downloadOrApplyWallpaper,
                onOpenDetail = openDetail,
                onRetryLoad = viewModel::retryLoad,
                modifier = Modifier.weight(1f),
              )

              TintTab.CATEGORY -> CategoryScreen(
                state = state,
                onSelectType = viewModel::selectCategoryType,
                onOpenDetail = openDetail,
                onOpenSeeAll = openSeeAll,
                modifier = Modifier.weight(1f),
              )

              TintTab.ME -> MeScreen(
                state = state,
                savedLockScreens = viewModel.resolveSavedLockScreens(
                  state.library.downloadedLockScreenIds,
                  state.allThemes,
                ),
                onOpenCreatorStudio = openCreatorStudio,
                onRequestSignIn = onRequestSignIn,
                onSignOut = {
                  signOutFromTint(credentialManager = credentialManager, scope = scope)
                },
                onEditProfile = viewModel::updateProfile,
                onBrowseStore = viewModel::browseStoreFor,
                onOpenDetail = openDetail,
                onApplyTheme = viewModel::downloadOrApplyTheme,
                onDeleteTheme = viewModel::deleteTheme,
                onApplyWallpaper = viewModel::downloadOrApplyWallpaper,
                onDeleteWallpaper = viewModel::deleteWallpaper,
                onApplyFont = viewModel::downloadOrApplyFont,
                onDeleteFont = viewModel::deleteFont,
                onApplyLockScreen = viewModel::applyLockScreen,
                onDeleteLockScreen = viewModel::deleteLockScreen,
                onSetThemeMode = viewModel::setThemeMode,
                onSetAppLanguage = viewModel::setAppLanguage,
                onSetNotifications = viewModel::setNotifications,
                onSetReducedMotion = viewModel::setReducedMotion,
                onClearCache = viewModel::clearCache,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    composable(
      route = ROUTE_DETAIL,
      arguments = listOf(
        navArgument("type") { type = NavType.StringType },
        navArgument("id") { type = NavType.StringType },
      ),
    ) { entry ->
      val typeStr = entry.arguments?.getString("type") ?: StoreItemType.THEME.name
      val itemType = runCatching { StoreItemType.valueOf(typeStr) }.getOrDefault(StoreItemType.THEME)
      val itemId = entry.arguments?.getString("id") ?: ""

      DetailScreen(
        itemType = itemType,
        itemId = itemId,
        state = state,
        onBack = { navController.popBackStack() },
        onDownloadOrApplyTheme = viewModel::downloadOrApplyTheme,
        onSaveLockScreen = viewModel::saveThemeAsLockScreen,
        onDownloadOrApplyFont = viewModel::downloadOrApplyFont,
        onDownloadOrApplyWallpaper = viewModel::downloadOrApplyWallpaper,
      )
    }

    composable(
      route = ROUTE_SEE_ALL,
      arguments = listOf(
        navArgument("type") { type = NavType.StringType },
        navArgument("filter") { type = NavType.StringType },
        navArgument("title") { type = NavType.StringType },
      ),
    ) { entry ->
      val typeStr = entry.arguments?.getString("type") ?: StoreItemType.THEME.name
      val itemType = runCatching { StoreItemType.valueOf(typeStr) }.getOrDefault(StoreItemType.THEME)
      val filter = entry.arguments?.getString("filter") ?: ""
      val title = entry.arguments?.getString("title") ?: "Browse"

      SeeAllScreen(
        itemType = itemType,
        filterKey = filter,
        title = title,
        state = state,
        onBack = { navController.popBackStack() },
        onOpenDetail = openDetail,
      )
    }

    composable(ROUTE_CREATOR_STUDIO) {
      CreatorStudioScreen(
        state = state,
        onBack = { navController.popBackStack() },
        onRequestSignIn = onRequestSignIn,
        onPublish = { draft ->
          viewModel.publishCreation(draft) {
            viewModel.selectTab(TintTab.FEATURED)
            navController.popBackStack()
          }
        },
        onDeleteCreation = viewModel::deletePublicCreation,
        onOpenDetail = openDetail,
      )
    }
  }
}
