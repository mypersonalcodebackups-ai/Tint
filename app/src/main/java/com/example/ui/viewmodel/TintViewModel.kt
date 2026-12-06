package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CreatorRepository
import com.example.data.StoredLibraryState
import com.example.data.TintCatalog
import com.example.data.TintPreferencesRepository
import com.example.model.AppSettings
import com.example.model.CreationDraft
import com.example.model.FontItem
import com.example.model.LockScreenItem
import com.example.model.PublicCreationDoc
import com.example.model.StoreItemType
import com.example.model.ThemeItem
import com.example.model.ThemeMode
import com.example.model.TintTab
import com.example.model.UserProfile
import com.example.model.WallpaperItem
import com.example.model.toFontItem
import com.example.model.toStoreType
import com.example.model.toThemeItem
import com.example.model.toWallpaperItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupedSearchResults(
  val themes: List<ThemeItem> = emptyList(),
  val fonts: List<FontItem> = emptyList(),
  val wallpapers: List<WallpaperItem> = emptyList(),
) {
  val isEmpty: Boolean get() = themes.isEmpty() && fonts.isEmpty() && wallpapers.isEmpty()
}

data class TintUiState(
  val currentUserId: String = "",
  val selectedTab: TintTab = TintTab.FEATURED,
  val featuredType: StoreItemType = StoreItemType.THEME,
  val categoryType: StoreItemType = StoreItemType.THEME,
  val isLoading: Boolean = true,
  val isPublishing: Boolean = false,
  val loadError: String? = null,
  val cloudFeedError: String? = null,
  val searchQuery: String = "",
  val downloadingProgress: Map<String, Float> = emptyMap(),
  val userProfile: UserProfile = UserProfile(),
  val settings: AppSettings = AppSettings(),
  val library: StoredLibraryState = StoredLibraryState(),
  val communityDocs: List<PublicCreationDoc> = emptyList(),
  val systemReducedMotion: Boolean = false,
  val snackbarMessage: String? = null,
) {
  val isSignedIn: Boolean
    get() = currentUserId.isNotBlank()

  val effectiveReducedMotion: Boolean
    get() = settings.reducedMotion || systemReducedMotion

  val communityThemes: List<ThemeItem>
    get() = communityDocs.filter { it.toStoreType() == StoreItemType.THEME }.map { it.toThemeItem() }

  val communityFonts: List<FontItem>
    get() = communityDocs.filter { it.toStoreType() == StoreItemType.FONT }.map { it.toFontItem() }

  val communityWallpapers: List<WallpaperItem>
    get() = communityDocs.filter { it.toStoreType() == StoreItemType.WALLPAPER }.map { it.toWallpaperItem() }

  val allThemes: List<ThemeItem>
    get() = communityThemes + TintCatalog.themes

  val allFonts: List<FontItem>
    get() = communityFonts + TintCatalog.fonts

  val allWallpapers: List<WallpaperItem>
    get() = communityWallpapers + TintCatalog.wallpapers

  val myPublishedCreations: List<PublicCreationDoc>
    get() = communityDocs.filter { it.creatorId == currentUserId }

  fun findTheme(id: String): ThemeItem? = allThemes.find { it.id == id }
  fun findFont(id: String): FontItem? = allFonts.find { it.id == id }
  fun findWallpaper(id: String): WallpaperItem? = allWallpapers.find { it.id == id }

  val searchSuggestions: List<String>
    get() {
      val q = searchQuery.trim()
      if (q.isEmpty()) return emptyList()
      val pool = buildList {
        allThemes.forEach {
          add(it.name)
          add(it.colorCategory.label)
          add(it.styleCategory.label)
        }
        allFonts.forEach {
          add(it.name)
          add(it.language.label)
          add(it.styleTag)
        }
        allWallpapers.forEach {
          add(it.name)
          add(it.colorCategory.label)
          add(it.styleTag)
        }
      }
      return pool.distinct()
        .filter { it.contains(q, ignoreCase = true) && !it.equals(q, ignoreCase = true) }
        .take(6)
    }

  val groupedSearchResults: GroupedSearchResults
    get() {
      val q = searchQuery.trim()
      if (q.isEmpty()) return GroupedSearchResults()
      val matchedThemes = allThemes.filter {
        it.name.contains(q, ignoreCase = true) ||
          it.creator.contains(q, ignoreCase = true) ||
          it.colorCategory.label.contains(q, ignoreCase = true) ||
          it.styleCategory.label.contains(q, ignoreCase = true)
      }
      val matchedFonts = allFonts.filter {
        it.name.contains(q, ignoreCase = true) ||
          it.creator.contains(q, ignoreCase = true) ||
          it.language.label.contains(q, ignoreCase = true) ||
          it.language.nativeLabel.contains(q, ignoreCase = true) ||
          it.styleTag.contains(q, ignoreCase = true)
      }
      val matchedWallpapers = allWallpapers.filter {
        it.name.contains(q, ignoreCase = true) ||
          it.creator.contains(q, ignoreCase = true) ||
          it.colorCategory.label.contains(q, ignoreCase = true) ||
          it.styleTag.contains(q, ignoreCase = true)
      }
      return GroupedSearchResults(
        themes = matchedThemes,
        fonts = matchedFonts,
        wallpapers = matchedWallpapers,
      )
    }
}

private data class TransientUiState(
  val selectedTab: TintTab = TintTab.FEATURED,
  val featuredType: StoreItemType = StoreItemType.THEME,
  val categoryType: StoreItemType = StoreItemType.THEME,
  val isLoading: Boolean = true,
  val isPublishing: Boolean = false,
  val loadError: String? = null,
  val cloudFeedError: String? = null,
  val searchQuery: String = "",
  val downloadingProgress: Map<String, Float> = emptyMap(),
  val snackbarMessage: String? = null,
)

class TintViewModel(
  private val prefsRepository: TintPreferencesRepository,
  private val creatorRepository: CreatorRepository?,
  private val currentUserId: String,
  private val googleDisplayName: String,
  private val systemReducedMotion: Boolean,
) : ViewModel() {

  private val transient = MutableStateFlow(TransientUiState())

  private val communityCreationsFlow = if (currentUserId.isNotBlank() && creatorRepository != null) {
    creatorRepository.observePublicCreations()
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing public creations", rootError)
        transient.update { it.copy(cloudFeedError = rootError.message ?: "Unable to sync public creations") }
        emit(emptyList())
      }
  } else {
    flowOf(emptyList())
  }

  val uiState: StateFlow<TintUiState> = combine(
    transient,
    prefsRepository.userProfileFlow,
    prefsRepository.settingsFlow,
    prefsRepository.libraryFlow,
    communityCreationsFlow,
  ) { t, profile, settings, library, communityDocs ->
    val resolvedProfile = if (currentUserId.isBlank()) {
      profile.copy(
        username = if (profile.username == "Aria Chen") "Guest" else profile.username,
        userId = "LOCAL-GUEST",
      )
    } else if (profile.username == "Aria Chen" && googleDisplayName.isNotBlank()) {
      profile.copy(username = googleDisplayName, userId = currentUserId.take(10).uppercase())
    } else {
      profile.copy(userId = currentUserId.take(10).uppercase())
    }
    TintUiState(
      currentUserId = currentUserId,
      selectedTab = t.selectedTab,
      featuredType = t.featuredType,
      categoryType = t.categoryType,
      isLoading = t.isLoading,
      isPublishing = t.isPublishing,
      loadError = t.loadError,
      cloudFeedError = t.cloudFeedError,
      searchQuery = t.searchQuery,
      downloadingProgress = t.downloadingProgress,
      userProfile = resolvedProfile,
      settings = settings,
      library = library,
      communityDocs = communityDocs,
      systemReducedMotion = systemReducedMotion,
      snackbarMessage = t.snackbarMessage,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = TintUiState(
      currentUserId = currentUserId,
      systemReducedMotion = systemReducedMotion,
    ),
  )

  init {
    triggerInitialSkeleton()
    if (currentUserId.isNotBlank() && creatorRepository != null) {
      viewModelScope.launch {
        creatorRepository.ensureUserProfile(
          displayName = googleDisplayName.ifBlank { "Tint Creator" },
          avatarIndex = 0,
        )
      }
    }
  }

  private fun triggerInitialSkeleton() {
    viewModelScope.launch {
      transient.update { it.copy(isLoading = true, loadError = null) }
      delay(if (systemReducedMotion) 60L else 360L)
      transient.update { it.copy(isLoading = false) }
    }
  }

  fun retryLoad() {
    triggerInitialSkeleton()
  }

  fun selectTab(tab: TintTab) {
    transient.update { it.copy(selectedTab = tab) }
  }

  fun selectFeaturedType(type: StoreItemType) {
    if (transient.value.featuredType == type) return
    transient.update { it.copy(featuredType = type, isLoading = !uiState.value.effectiveReducedMotion) }
    if (!uiState.value.effectiveReducedMotion) {
      viewModelScope.launch {
        delay(200L)
        transient.update { it.copy(isLoading = false) }
      }
    }
  }

  fun selectCategoryType(type: StoreItemType) {
    if (transient.value.categoryType == type) return
    transient.update { it.copy(categoryType = type, isLoading = !uiState.value.effectiveReducedMotion) }
    if (!uiState.value.effectiveReducedMotion) {
      viewModelScope.launch {
        delay(200L)
        transient.update { it.copy(isLoading = false) }
      }
    }
  }

  fun browseStoreFor(type: StoreItemType) {
    val targetCategoryType = if (type == StoreItemType.LOCK_SCREEN) StoreItemType.THEME else type
    transient.update {
      it.copy(
        selectedTab = TintTab.CATEGORY,
        categoryType = targetCategoryType,
        isLoading = false,
      )
    }
  }

  fun updateSearchQuery(query: String) {
    transient.update { it.copy(searchQuery = query) }
  }

  fun submitSearch(query: String = transient.value.searchQuery) {
    val clean = query.trim()
    transient.update { it.copy(searchQuery = clean) }
    if (clean.isNotEmpty()) {
      viewModelScope.launch { prefsRepository.recordSearch(clean) }
    }
  }

  fun clearRecentSearches() {
    viewModelScope.launch { prefsRepository.clearRecentSearches() }
  }

  fun clearSnackbar() {
    transient.update { it.copy(snackbarMessage = null) }
  }

  fun showMessage(msg: String) {
    transient.update { it.copy(snackbarMessage = msg) }
  }

  fun publishCreation(draft: CreationDraft, onSuccess: () -> Unit) {
    if (transient.value.isPublishing) return
    if (currentUserId.isBlank() || creatorRepository == null) {
      showMessage("Sign in with Google to publish publicly")
      return
    }
    viewModelScope.launch {
      transient.update { it.copy(isPublishing = true) }
      val creatorName = uiState.value.userProfile.username.ifBlank { googleDisplayName.ifBlank { "Tint Creator" } }
      val result = creatorRepository.publishCreation(draft, creatorName)
      transient.update { it.copy(isPublishing = false) }
      result
        .onSuccess {
          val targetType = draft.itemType
          transient.update {
            it.copy(
              featuredType = targetType,
              categoryType = targetType,
              snackbarMessage = "Published \"${draft.name.trim()}\" publicly!",
            )
          }
          onSuccess()
        }
        .onFailure { err ->
          transient.update {
            it.copy(snackbarMessage = err.message ?: "Failed to publish creation")
          }
        }
    }
  }

  fun deletePublicCreation(creationId: String, name: String) {
    if (currentUserId.isBlank() || creatorRepository == null) return
    viewModelScope.launch {
      creatorRepository.deleteCreation(creationId)
        .onSuccess { showMessage("Deleted \"$name\" from public store") }
        .onFailure { err -> showMessage(err.message ?: "Could not delete creation") }
    }
  }

  fun downloadOrApplyTheme(theme: ThemeItem) {
    val state = uiState.value
    if (state.library.appliedThemeId == theme.id) {
      showMessage("${theme.name} is already applied")
      return
    }
    if (state.library.downloadedThemeIds.contains(theme.id)) {
      viewModelScope.launch {
        prefsRepository.applyTheme(theme.id)
        showMessage("Applied ${theme.name} theme")
      }
      return
    }
    startDownload(theme.id) {
      prefsRepository.addDownloadedTheme(theme.id)
      if (currentUserId.isNotBlank()) {
        theme.remoteCreationId?.let { creatorRepository?.incrementDownloadCount(it) }
      }
      showMessage("Downloaded ${theme.name} — tap Apply to activate")
    }
  }

  fun downloadOrApplyFont(font: FontItem) {
    val state = uiState.value
    if (state.library.appliedFontId == font.id) {
      showMessage("${font.name} is already active")
      return
    }
    if (state.library.downloadedFontIds.contains(font.id)) {
      viewModelScope.launch {
        prefsRepository.applyFont(font.id)
        showMessage("Applied ${font.name} font")
      }
      return
    }
    startDownload(font.id) {
      prefsRepository.addDownloadedFont(font.id)
      if (currentUserId.isNotBlank()) {
        font.remoteCreationId?.let { creatorRepository?.incrementDownloadCount(it) }
      }
      showMessage("Downloaded ${font.name} — tap Apply to activate")
    }
  }

  fun downloadOrApplyWallpaper(wallpaper: WallpaperItem) {
    val state = uiState.value
    if (state.library.appliedWallpaperId == wallpaper.id) {
      showMessage("${wallpaper.name} is already set")
      return
    }
    if (state.library.downloadedWallpaperIds.contains(wallpaper.id)) {
      viewModelScope.launch {
        prefsRepository.applyWallpaper(wallpaper.id)
        showMessage("Applied ${wallpaper.name} wallpaper")
      }
      return
    }
    startDownload(wallpaper.id) {
      prefsRepository.addDownloadedWallpaper(wallpaper.id)
      if (currentUserId.isNotBlank()) {
        wallpaper.remoteCreationId?.let { creatorRepository?.incrementDownloadCount(it) }
      }
      showMessage("Saved ${wallpaper.name} — tap Apply to set")
    }
  }

  fun saveThemeAsLockScreen(theme: ThemeItem) {
    val syntheticId = "ls_from_${theme.id}"
    viewModelScope.launch {
      prefsRepository.addDownloadedLockScreen(syntheticId)
      showMessage("Saved ${theme.name} Lock Screen to My Library")
    }
  }

  fun applyLockScreen(item: LockScreenItem) {
    viewModelScope.launch {
      prefsRepository.applyLockScreen(item.id)
      showMessage("Applied ${item.name} lock screen")
    }
  }

  fun deleteTheme(id: String) {
    viewModelScope.launch {
      prefsRepository.deleteTheme(id)
      showMessage("Removed theme from My Library")
    }
  }

  fun deleteFont(id: String) {
    viewModelScope.launch {
      prefsRepository.deleteFont(id)
      showMessage("Removed font from My Library")
    }
  }

  fun deleteWallpaper(id: String) {
    viewModelScope.launch {
      prefsRepository.deleteWallpaper(id)
      showMessage("Removed wallpaper from My Library")
    }
  }

  fun deleteLockScreen(id: String) {
    viewModelScope.launch {
      prefsRepository.deleteLockScreen(id)
      showMessage("Removed lock screen from My Library")
    }
  }

  fun updateProfile(username: String, avatarIndex: Int) {
    viewModelScope.launch {
      prefsRepository.updateProfile(username, avatarIndex)
      if (currentUserId.isNotBlank()) {
        creatorRepository?.updateCloudProfile(username, avatarIndex)
      }
      showMessage("Profile updated")
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepository.updateThemeMode(mode) }
  }

  fun setAppLanguage(language: String) {
    viewModelScope.launch {
      prefsRepository.updateAppLanguage(language)
      showMessage("App language set to $language")
    }
  }

  fun setNotifications(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.updateNotifications(enabled) }
  }

  fun setReducedMotion(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.updateReducedMotion(enabled) }
  }

  fun clearCache() {
    viewModelScope.launch {
      prefsRepository.clearCache()
      showMessage("Cleared cached previews")
    }
  }

  fun resolveSavedLockScreens(ids: Set<String>, themes: List<ThemeItem>): List<LockScreenItem> {
    return ids.mapNotNull { id ->
      TintCatalog.findLockScreen(id) ?: if (id.startsWith("ls_from_")) {
        val themeId = id.removePrefix("ls_from_")
        themes.find { it.id == themeId }?.let { theme ->
          LockScreenItem(
            id = id,
            name = "${theme.name} Lock",
            creator = theme.creator,
            clockStyle = theme.styleCategory.label,
            accentColor = theme.palette.accent,
            drawableResId = theme.wallpaperDrawableRes,
            imageBase64 = theme.imageBase64,
            artPreset = theme.artPreset,
            primaryColor = theme.palette.accent,
            secondaryColor = theme.palette.background,
          )
        }
      } else null
    }
  }

  private fun startDownload(itemId: String, onDone: suspend () -> Unit) {
    if (transient.value.downloadingProgress.containsKey(itemId)) return
    viewModelScope.launch {
      val steps = if (uiState.value.effectiveReducedMotion) 2 else 6
      for (i in 1..steps) {
        transient.update {
          it.copy(downloadingProgress = it.downloadingProgress + (itemId to i / steps.toFloat()))
        }
        delay(if (uiState.value.effectiveReducedMotion) 40L else 75L)
      }
      onDone()
      transient.update {
        it.copy(downloadingProgress = it.downloadingProgress - itemId)
      }
    }
  }

  private companion object {
    const val TAG = "TintViewModel"
  }
}
