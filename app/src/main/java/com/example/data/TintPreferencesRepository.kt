package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettings
import com.example.model.ThemeMode
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tintDataStore: DataStore<Preferences> by preferencesDataStore(name = "tint_prefs")

data class StoredLibraryState(
  val downloadedThemeIds: Set<String> = setOf("th_aurora_prism"),
  val downloadedWallpaperIds: Set<String> = setOf("wp_aurora_glass"),
  val downloadedFontIds: Set<String> = emptySet(),
  val downloadedLockScreenIds: Set<String> = emptySet(),
  val appliedThemeId: String? = "th_aurora_prism",
  val appliedWallpaperId: String? = "wp_aurora_glass",
  val appliedFontId: String? = null,
  val appliedLockScreenId: String? = null,
  val recentSearches: List<String> = listOf("Aurora", "Pastel", "Bangla", "Neon"),
  val cacheSizeMb: Int = 42,
)

class TintPreferencesRepository(private val context: Context) {

  private object Keys {
    val USERNAME = stringPreferencesKey("username")
    val USER_ID = stringPreferencesKey("user_id")
    val AVATAR_INDEX = intPreferencesKey("avatar_index")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
    val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
    val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")

    val DOWNLOADED_THEMES = stringSetPreferencesKey("downloaded_themes")
    val DOWNLOADED_WALLPAPERS = stringSetPreferencesKey("downloaded_wallpapers")
    val DOWNLOADED_FONTS = stringSetPreferencesKey("downloaded_fonts")
    val DOWNLOADED_LOCKSCREENS = stringSetPreferencesKey("downloaded_lockscreens")

    val APPLIED_THEME = stringPreferencesKey("applied_theme")
    val APPLIED_WALLPAPER = stringPreferencesKey("applied_wallpaper")
    val APPLIED_FONT = stringPreferencesKey("applied_font")
    val APPLIED_LOCKSCREEN = stringPreferencesKey("applied_lockscreen")

    val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    val CACHE_SIZE_MB = intPreferencesKey("cache_size_mb")
    val INITIALIZED = booleanPreferencesKey("initialized_seed")
  }

  val userProfileFlow: Flow<UserProfile> = context.tintDataStore.data.map { prefs ->
    UserProfile(
      username = prefs[Keys.USERNAME] ?: "Aria Chen",
      userId = prefs[Keys.USER_ID] ?: "TINT-84920",
      avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
    )
  }

  val settingsFlow: Flow<AppSettings> = context.tintDataStore.data.map { prefs ->
    val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
    AppSettings(
      themeMode = runCatching { ThemeMode.valueOf(modeName) }.getOrDefault(ThemeMode.SYSTEM),
      appLanguage = prefs[Keys.APP_LANGUAGE] ?: "English",
      notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
      reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
    )
  }

  val libraryFlow: Flow<StoredLibraryState> = context.tintDataStore.data.map { prefs ->
    val isInitialized = prefs[Keys.INITIALIZED] ?: false
    if (!isInitialized) {
      StoredLibraryState()
    } else {
      val searchesRaw = prefs[Keys.RECENT_SEARCHES]
      val searches = if (searchesRaw == null) {
        emptyList()
      } else {
        searchesRaw.split("||").filter { it.isNotBlank() }
      }
      StoredLibraryState(
        downloadedThemeIds = prefs[Keys.DOWNLOADED_THEMES] ?: emptySet(),
        downloadedWallpaperIds = prefs[Keys.DOWNLOADED_WALLPAPERS] ?: emptySet(),
        downloadedFontIds = prefs[Keys.DOWNLOADED_FONTS] ?: emptySet(),
        downloadedLockScreenIds = prefs[Keys.DOWNLOADED_LOCKSCREENS] ?: emptySet(),
        appliedThemeId = prefs[Keys.APPLIED_THEME]?.takeIf { it.isNotEmpty() },
        appliedWallpaperId = prefs[Keys.APPLIED_WALLPAPER]?.takeIf { it.isNotEmpty() },
        appliedFontId = prefs[Keys.APPLIED_FONT]?.takeIf { it.isNotEmpty() },
        appliedLockScreenId = prefs[Keys.APPLIED_LOCKSCREEN]?.takeIf { it.isNotEmpty() },
        recentSearches = searches,
        cacheSizeMb = prefs[Keys.CACHE_SIZE_MB] ?: 0,
      )
    }
  }

  private suspend fun ensureInitialized(prefs: androidx.datastore.preferences.core.MutablePreferences) {
    if (prefs[Keys.INITIALIZED] != true) {
      prefs[Keys.INITIALIZED] = true
      prefs[Keys.DOWNLOADED_THEMES] = setOf("th_aurora_prism")
      prefs[Keys.DOWNLOADED_WALLPAPERS] = setOf("wp_aurora_glass")
      prefs[Keys.DOWNLOADED_FONTS] = emptySet()
      prefs[Keys.DOWNLOADED_LOCKSCREENS] = emptySet()
      prefs[Keys.APPLIED_THEME] = "th_aurora_prism"
      prefs[Keys.APPLIED_WALLPAPER] = "wp_aurora_glass"
      prefs[Keys.RECENT_SEARCHES] = "Aurora||Pastel||Bangla||Neon"
      prefs[Keys.CACHE_SIZE_MB] = 42
    }
  }

  suspend fun updateProfile(username: String, avatarIndex: Int) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.USERNAME] = username.trim().ifEmpty { "Tint Explorer" }
      prefs[Keys.AVATAR_INDEX] = avatarIndex
    }
  }

  suspend fun updateThemeMode(mode: ThemeMode) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun updateAppLanguage(language: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.APP_LANGUAGE] = language
    }
  }

  suspend fun updateNotifications(enabled: Boolean) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.NOTIFICATIONS] = enabled
    }
  }

  suspend fun updateReducedMotion(enabled: Boolean) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.REDUCED_MOTION] = enabled
    }
  }

  suspend fun addDownloadedTheme(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_THEMES] = (prefs[Keys.DOWNLOADED_THEMES] ?: emptySet()) + id
      prefs[Keys.CACHE_SIZE_MB] = (prefs[Keys.CACHE_SIZE_MB] ?: 0) + 8
    }
  }

  suspend fun addDownloadedFont(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_FONTS] = (prefs[Keys.DOWNLOADED_FONTS] ?: emptySet()) + id
      prefs[Keys.CACHE_SIZE_MB] = (prefs[Keys.CACHE_SIZE_MB] ?: 0) + 3
    }
  }

  suspend fun addDownloadedWallpaper(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_WALLPAPERS] = (prefs[Keys.DOWNLOADED_WALLPAPERS] ?: emptySet()) + id
      prefs[Keys.CACHE_SIZE_MB] = (prefs[Keys.CACHE_SIZE_MB] ?: 0) + 6
    }
  }

  suspend fun addDownloadedLockScreen(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_LOCKSCREENS] = (prefs[Keys.DOWNLOADED_LOCKSCREENS] ?: emptySet()) + id
      prefs[Keys.CACHE_SIZE_MB] = (prefs[Keys.CACHE_SIZE_MB] ?: 0) + 5
    }
  }

  suspend fun applyTheme(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_THEMES] = (prefs[Keys.DOWNLOADED_THEMES] ?: emptySet()) + id
      prefs[Keys.APPLIED_THEME] = id
    }
  }

  suspend fun applyFont(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_FONTS] = (prefs[Keys.DOWNLOADED_FONTS] ?: emptySet()) + id
      prefs[Keys.APPLIED_FONT] = id
    }
  }

  suspend fun applyWallpaper(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_WALLPAPERS] = (prefs[Keys.DOWNLOADED_WALLPAPERS] ?: emptySet()) + id
      prefs[Keys.APPLIED_WALLPAPER] = id
    }
  }

  suspend fun applyLockScreen(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_LOCKSCREENS] = (prefs[Keys.DOWNLOADED_LOCKSCREENS] ?: emptySet()) + id
      prefs[Keys.APPLIED_LOCKSCREEN] = id
    }
  }

  suspend fun deleteTheme(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_THEMES] = (prefs[Keys.DOWNLOADED_THEMES] ?: emptySet()) - id
      if (prefs[Keys.APPLIED_THEME] == id) prefs[Keys.APPLIED_THEME] = ""
    }
  }

  suspend fun deleteFont(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_FONTS] = (prefs[Keys.DOWNLOADED_FONTS] ?: emptySet()) - id
      if (prefs[Keys.APPLIED_FONT] == id) prefs[Keys.APPLIED_FONT] = ""
    }
  }

  suspend fun deleteWallpaper(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_WALLPAPERS] = (prefs[Keys.DOWNLOADED_WALLPAPERS] ?: emptySet()) - id
      if (prefs[Keys.APPLIED_WALLPAPER] == id) prefs[Keys.APPLIED_WALLPAPER] = ""
    }
  }

  suspend fun deleteLockScreen(id: String) {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.DOWNLOADED_LOCKSCREENS] = (prefs[Keys.DOWNLOADED_LOCKSCREENS] ?: emptySet()) - id
      if (prefs[Keys.APPLIED_LOCKSCREEN] == id) prefs[Keys.APPLIED_LOCKSCREEN] = ""
    }
  }

  suspend fun recordSearch(query: String) {
    val clean = query.trim()
    if (clean.isEmpty()) return
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      val existing = (prefs[Keys.RECENT_SEARCHES] ?: "")
        .split("||")
        .filter { it.isNotBlank() && !it.equals(clean, ignoreCase = true) }
      val updated = (listOf(clean) + existing).take(8)
      prefs[Keys.RECENT_SEARCHES] = updated.joinToString("||")
    }
  }

  suspend fun clearRecentSearches() {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.RECENT_SEARCHES] = ""
    }
  }

  suspend fun clearCache() {
    context.tintDataStore.edit { prefs ->
      ensureInitialized(prefs)
      prefs[Keys.CACHE_SIZE_MB] = 0
    }
  }
}
