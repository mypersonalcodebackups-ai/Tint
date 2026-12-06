package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TintCatalog
import com.example.model.FontItem
import com.example.model.LockScreenItem
import com.example.model.StoreItemType
import com.example.model.ThemeItem
import com.example.model.ThemeMode
import com.example.model.WallpaperItem
import com.example.ui.components.WallpaperArtwork
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.fontFamilyFromRes
import com.example.ui.viewmodel.TintUiState

private val AvatarGradients = listOf(
  listOf(Color(0xFFE94057), Color(0xFF8A2387)),
  listOf(Color(0xFF00B4D8), Color(0xFF6C5CE7)),
  listOf(Color(0xFF10B981), Color(0xFF059669)),
  listOf(Color(0xFFF59E0B), Color(0xFFEF4444)),
  listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)),
  listOf(Color(0xFF334155), Color(0xFF0F172A)),
)

@Composable
fun MeScreen(
  state: TintUiState,
  savedLockScreens: List<LockScreenItem>,
  onOpenCreatorStudio: () -> Unit,
  onRequestSignIn: () -> Unit,
  onSignOut: () -> Unit,
  onEditProfile: (String, Int) -> Unit,
  onBrowseStore: (StoreItemType) -> Unit,
  onOpenDetail: (StoreItemType, String) -> Unit,
  onApplyTheme: (ThemeItem) -> Unit,
  onDeleteTheme: (String) -> Unit,
  onApplyWallpaper: (WallpaperItem) -> Unit,
  onDeleteWallpaper: (String) -> Unit,
  onApplyFont: (FontItem) -> Unit,
  onDeleteFont: (String) -> Unit,
  onApplyLockScreen: (LockScreenItem) -> Unit,
  onDeleteLockScreen: (String) -> Unit,
  onSetThemeMode: (ThemeMode) -> Unit,
  onSetAppLanguage: (String) -> Unit,
  onSetNotifications: (Boolean) -> Unit,
  onSetReducedMotion: (Boolean) -> Unit,
  onClearCache: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEditProfileDialog by remember { mutableStateOf(false) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  var showAboutDialog by remember { mutableStateOf(false) }

  val localThemes = remember(state.library.downloadedThemeIds, state.allThemes) {
    state.library.downloadedThemeIds.mapNotNull { state.findTheme(it) }
  }
  val localWallpapers = remember(state.library.downloadedWallpaperIds, state.allWallpapers) {
    state.library.downloadedWallpaperIds.mapNotNull { state.findWallpaper(it) }
  }
  val localFonts = remember(state.library.downloadedFontIds, state.allFonts) {
    state.library.downloadedFontIds.mapNotNull { state.findFont(it) }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Profile Card
      item {
        Column(
          modifier = Modifier.padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Me",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              val gradient = AvatarGradients[state.userProfile.avatarIndex.mod(AvatarGradients.size)]
              Box(
                modifier = Modifier
                  .size(62.dp)
                  .clip(CircleShape)
                  .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = state.userProfile.username.take(2).uppercase(),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = state.userProfile.username,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = if (state.isSignedIn) "ID: ${state.userProfile.userId}" else "Guest Mode • Local storage",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              OutlinedButton(
                onClick = { showEditProfileDialog = true },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("edit_profile_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Edit")
              }
            }
          }

          // Creator Studio Banner Card
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onOpenCreatorStudio)
              .testTag("open_creator_studio_card"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Creator Studio",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = when {
                    !state.isSignedIn -> "Create themes, wallpapers & fonts (Sign in to publish)"
                    state.myPublishedCreations.isEmpty() -> "Publish themes, wallpapers & fonts publicly"
                    else -> "${state.myPublishedCreations.size} public creations live in store"
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
              }
              Button(
                onClick = onOpenCreatorStudio,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("me_create_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Create")
              }
            }
          }
        }
      }

      // My Library Title
      item {
        Text(
          text = "My Library",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }

      // 1. Local Themes
      item {
        LibrarySection(
          title = "Local Themes",
          icon = Icons.Rounded.Palette,
          count = localThemes.size,
          emptyMessage = "No saved themes yet. Explore curated icon packs and full phone themes.",
          emptyButtonLabel = "Explore Themes",
          onBrowseStore = { onBrowseStore(StoreItemType.THEME) },
        ) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(localThemes, key = { "lt_${it.id}" }) { theme ->
              val isApplied = state.library.appliedThemeId == theme.id
              LocalItemCard(
                title = theme.name,
                subtitle = theme.creator,
                isApplied = isApplied,
                onClick = { onOpenDetail(StoreItemType.THEME, theme.id) },
                onApply = { onApplyTheme(theme) },
                onDelete = { onDeleteTheme(theme.id) },
                preview = {
                  WallpaperArtwork(
                    drawableResId = theme.wallpaperDrawableRes,
                    artPreset = theme.artPreset,
                    primaryColor = theme.palette.accent,
                    secondaryColor = theme.palette.background,
                    contentDescription = theme.name,
                    modifier = Modifier.fillMaxSize(),
                    imageBase64 = theme.imageBase64,
                  )
                },
              )
            }
          }
        }
      }

      // 2. Local Wallpapers
      item {
        LibrarySection(
          title = "Local Wallpapers",
          icon = Icons.Rounded.Wallpaper,
          count = localWallpapers.size,
          emptyMessage = "No wallpapers saved yet. Discover crisp 4K backdrops by color.",
          emptyButtonLabel = "Explore Wallpapers",
          onBrowseStore = { onBrowseStore(StoreItemType.WALLPAPER) },
        ) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(localWallpapers, key = { "lw_${it.id}" }) { wp ->
              val isApplied = state.library.appliedWallpaperId == wp.id
              LocalItemCard(
                title = wp.name,
                subtitle = wp.creator,
                isApplied = isApplied,
                onClick = { onOpenDetail(StoreItemType.WALLPAPER, wp.id) },
                onApply = { onApplyWallpaper(wp) },
                onDelete = { onDeleteWallpaper(wp.id) },
                preview = {
                  WallpaperArtwork(
                    drawableResId = wp.drawableResId,
                    artPreset = wp.artPreset,
                    primaryColor = wp.primaryColor,
                    secondaryColor = wp.secondaryColor,
                    contentDescription = wp.name,
                    modifier = Modifier.fillMaxSize(),
                    imageBase64 = wp.imageBase64,
                  )
                },
              )
            }
          }
        }
      }

      // 3. Local Fonts
      item {
        LibrarySection(
          title = "Local Fonts",
          icon = Icons.Rounded.FontDownload,
          count = localFonts.size,
          emptyMessage = "No fonts downloaded yet. Browse English, Bangla, Hindi, Arabic & Urdu fonts.",
          emptyButtonLabel = "Explore Fonts",
          onBrowseStore = { onBrowseStore(StoreItemType.FONT) },
        ) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(localFonts, key = { "lf_${it.id}" }) { font ->
              val isApplied = state.library.appliedFontId == font.id
              LocalItemCard(
                title = font.name,
                subtitle = font.language.nativeLabel,
                isApplied = isApplied,
                onClick = { onOpenDetail(StoreItemType.FONT, font.id) },
                onApply = { onApplyFont(font) },
                onDelete = { onDeleteFont(font.id) },
                preview = {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = if (font.language.isRtl) "أب" else "Aa",
                      fontFamily = fontFamilyFromRes(font.fontResId),
                      fontSize = 34.sp,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                  }
                },
              )
            }
          }
        }
      }

      // 4. Local Lock Screens
      item {
        LibrarySection(
          title = "Local Lock Screens",
          icon = Icons.Rounded.LockClock,
          count = savedLockScreens.size,
          emptyMessage = "No saved lock screens yet. Open any theme and tap \"Save Lock Screen\".",
          emptyButtonLabel = "Browse Themes",
          onBrowseStore = { onBrowseStore(StoreItemType.THEME) },
        ) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(savedLockScreens, key = { "lls_${it.id}" }) { ls ->
              val isApplied = state.library.appliedLockScreenId == ls.id
              LocalItemCard(
                title = ls.name,
                subtitle = ls.clockStyle,
                isApplied = isApplied,
                onClick = { onApplyLockScreen(ls) },
                onApply = { onApplyLockScreen(ls) },
                onDelete = { onDeleteLockScreen(ls.id) },
                preview = {
                  Box(modifier = Modifier.fillMaxSize()) {
                    WallpaperArtwork(
                      drawableResId = ls.drawableResId,
                      artPreset = ls.artPreset,
                      primaryColor = ls.primaryColor,
                      secondaryColor = ls.secondaryColor,
                      contentDescription = ls.name,
                      modifier = Modifier.fillMaxSize(),
                      imageBase64 = ls.imageBase64,
                    )
                    Text(
                      text = "09:41",
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                      fontSize = 22.sp,
                      modifier = Modifier.align(Alignment.Center),
                    )
                  }
                },
              )
            }
          }
        }
      }

      // Settings Section
      item {
        Column(
          modifier = Modifier.padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Settings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
          ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
              // Dark / Light Mode
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Text("Appearance", style = MaterialTheme.typography.titleMedium)
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                  ThemeMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                      selected = state.settings.themeMode == mode,
                      onClick = { onSetThemeMode(mode) },
                      shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                      modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                    ) {
                      Text(mode.label, maxLines = 1)
                    }
                  }
                }
              }

              HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

              SettingsClickRow(
                icon = Icons.Rounded.Language,
                title = "Language",
                value = state.settings.appLanguage,
                onClick = { showLanguageDialog = true },
                testTag = "setting_language_row",
              )

              HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

              SettingsSwitchRow(
                icon = Icons.Rounded.Notifications,
                title = "Notifications",
                subtitle = "New drops and weekly curated picks",
                checked = state.settings.notificationsEnabled,
                onCheckedChange = onSetNotifications,
                testTag = "setting_notifications_switch",
              )

              HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

              SettingsSwitchRow(
                icon = Icons.Rounded.SlowMotionVideo,
                title = "Reduce Motion",
                subtitle = "Minimize carousel & shimmer animations",
                checked = state.settings.reducedMotion,
                onCheckedChange = onSetReducedMotion,
                testTag = "setting_reduced_motion_switch",
              )

              HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

              SettingsClickRow(
                icon = Icons.Rounded.CleaningServices,
                title = "Clear Cache",
                value = "${state.library.cacheSizeMb} MB",
                onClick = onClearCache,
                testTag = "setting_clear_cache_row",
              )

              HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

              SettingsClickRow(
                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                title = "About & Help",
                value = "v1.0",
                onClick = { showAboutDialog = true },
                testTag = "setting_about_row",
              )

              HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

              if (state.isSignedIn) {
                SettingsClickRow(
                  icon = Icons.AutoMirrored.Rounded.Logout,
                  title = "Sign Out",
                  value = "Google",
                  onClick = onSignOut,
                  testTag = "setting_sign_out_row",
                )
              } else {
                SettingsClickRow(
                  icon = Icons.AutoMirrored.Rounded.Login,
                  title = "Sign in with Google",
                  value = "Creator Studio",
                  onClick = onRequestSignIn,
                  testTag = "setting_sign_in_row",
                )
              }
            }
          }
        }
      }
    }
  }

  if (showEditProfileDialog) {
    EditProfileDialog(
      currentName = state.userProfile.username,
      currentAvatar = state.userProfile.avatarIndex,
      onDismiss = { showEditProfileDialog = false },
      onSave = { name, avatar ->
        onEditProfile(name, avatar)
        showEditProfileDialog = false
      },
    )
  }

  if (showLanguageDialog) {
    val languages = listOf("English", "বাংলা (Bangla)", "हिन्दी (Hindi)", "العربية (Arabic)", "اردو (Urdu)")
    AlertDialog(
      onDismissRequest = { showLanguageDialog = false },
      title = { Text("App Language") },
      text = {
        Column {
          languages.forEach { lang ->
            val shortName = lang.substringBefore(" ")
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable {
                  onSetAppLanguage(shortName)
                  showLanguageDialog = false
                }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = state.settings.appLanguage == shortName,
                onClick = {
                  onSetAppLanguage(shortName)
                  showLanguageDialog = false
                },
              )
              Spacer(Modifier.width(8.dp))
              Text(lang, style = MaterialTheme.typography.bodyLarge)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
      },
    )
  }

  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { showAboutDialog = false },
      icon = { Icon(Icons.Rounded.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
      title = { Text("About Tint") },
      text = {
        Text(
          "Tint is your personal studio for phone themes, multi-script typography, lock screens, and curated wallpapers.\n\n" +
            "• Tap any item to preview before downloading.\n" +
            "• Save Lock Screens directly from any Theme preview.\n" +
            "• Manage all saved items anytime in My Library.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(onClick = { showAboutDialog = false }) { Text("Got it") }
      },
    )
  }
}

@Composable
private fun LibrarySection(
  title: String,
  icon: ImageVector,
  count: Int,
  emptyMessage: String,
  emptyButtonLabel: String,
  onBrowseStore: () -> Unit,
  content: @Composable () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
      }
      Text(
        text = "$count saved",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (count == 0) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = emptyMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onBrowseStore,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("empty_browse_${title.lowercase().replace(" ", "_")}"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(emptyButtonLabel)
          }
        }
      }
    } else {
      content()
    }
  }
}

@Composable
private fun LocalItemCard(
  title: String,
  subtitle: String,
  isApplied: Boolean,
  onClick: () -> Unit,
  onApply: () -> Unit,
  onDelete: () -> Unit,
  preview: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier
      .width(172.dp)
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(106.dp)
          .clip(RoundedCornerShape(14.dp)),
      ) {
        preview()
      }
      Column {
        Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onApply,
          modifier = Modifier
            .weight(1f)
            .height(38.dp),
          contentPadding = PaddingValues(horizontal = 8.dp),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isApplied) SuccessGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary,
            contentColor = if (isApplied) SuccessGreen else MaterialTheme.colorScheme.onPrimary,
          ),
        ) {
          if (isApplied) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
          }
          Text(if (isApplied) "Applied" else "Apply", style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.size(38.dp),
        ) {
          Icon(
            Icons.Rounded.DeleteOutline,
            contentDescription = "Delete $title",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsClickRow(
  icon: ImageVector,
  title: String,
  value: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Text(title, style = MaterialTheme.typography.bodyLarge)
    }
    Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f).padding(end = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Column {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun EditProfileDialog(
  currentName: String,
  currentAvatar: Int,
  onDismiss: () -> Unit,
  onSave: (String, Int) -> Unit,
) {
  var name by remember { mutableStateOf(currentName) }
  var selectedAvatar by remember { mutableIntStateOf(currentAvatar) }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Rounded.Face, contentDescription = null) },
    title = { Text("Edit Profile") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Username") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Choose Avatar Color", style = MaterialTheme.typography.labelMedium)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          AvatarGradients.forEachIndexed { idx, colors ->
            val selected = idx == selectedAvatar
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors))
                .then(
                  if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                  else Modifier
                )
                .clickable { selectedAvatar = idx },
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = { onSave(name, selectedAvatar) }) { Text("Save") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
