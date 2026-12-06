package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.compose.ui.graphics.Color

enum class StoreItemType(val label: String) {
  THEME("Themes"),
  FONT("Fonts"),
  WALLPAPER("Wallpapers"),
  LOCK_SCREEN("Lock Screens"),
}

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}

enum class ColorCategory(val label: String, val swatch: Color) {
  RED("Red", Color(0xFFE63946)),
  BLUE("Blue", Color(0xFF2563EB)),
  GREEN("Green", Color(0xFF10B981)),
  PURPLE("Purple", Color(0xFF8B5CF6)),
  PINK("Pink", Color(0xFFEC4899)),
  BLACK_DARK("Black / Dark", Color(0xFF1F2430)),
  PASTEL("Pastel", Color(0xFFF6C6D4)),
}

enum class StyleCategory(val label: String) {
  MINIMAL("Minimal"),
  CUTE("Cute"),
  AESTHETIC("Aesthetic"),
  NEON("Neon"),
  NATURE("Nature"),
  ANIME("Anime"),
  GAMING("Gaming"),
}

enum class FontLanguage(val label: String, val nativeLabel: String, val isRtl: Boolean = false) {
  ENGLISH("English", "English"),
  BANGLA("Bangla", "বাংলা"),
  HINDI("Hindi", "हिन्दी"),
  ARABIC("Arabic", "العربية", isRtl = true),
  URDU("Urdu", "اردو", isRtl = true),
}

enum class WallpaperArtPreset(val displayName: String) {
  AURORA_GLASS("Aurora Glass"),
  SILK_RIBBONS("Silk Ribbons"),
  NEON_SKYLINE("Neon Skyline"),
  BOTANICAL_MIST("Botanical Mist"),
  CRIMSON_DUNES("Crimson Dunes"),
  COBALT_TIDE("Cobalt Tide"),
  EMERALD_CONTOURS("Emerald Contours"),
  VIOLET_NEBULA("Violet Nebula"),
  SAKURA_BLOOM("Sakura Bloom"),
  OBSIDIAN_PRISM("Obsidian Prism"),
  PEACH_ORBS("Peach Orbs"),
  SYNTHWAVE_GRID("Synthwave Grid"),
  BAUHAUS_ARCHES("Bauhaus Arches"),
  STARLIGHT_PEAKS("Starlight Peaks"),
  MECHA_HUD("Mecha HUD"),
  CLOUD_DREAM("Cloud Dream"),
}

data class ThemePalette(
  val background: Color,
  val surface: Color,
  val accent: Color,
  val secondaryAccent: Color,
  val onSurface: Color,
  val isDark: Boolean,
)

data class ThemeItem(
  val id: String,
  val name: String,
  val creator: String,
  val downloads: String,
  val colorCategory: ColorCategory,
  val styleCategory: StyleCategory,
  val palette: ThemePalette,
  @DrawableRes val wallpaperDrawableRes: Int? = null,
  val artPreset: WallpaperArtPreset,
  val iconRadiusDp: Int = 14,
  val isFeatured: Boolean = false,
  val isNew: Boolean = false,
  val isCommunity: Boolean = false,
  val remoteCreationId: String? = null,
  val creatorId: String? = null,
  val description: String = "",
  val imageBase64: String? = null,
)

data class FontItem(
  val id: String,
  val name: String,
  val creator: String,
  val downloads: String,
  val language: FontLanguage,
  @FontRes val fontResId: Int,
  val sampleText: String,
  val sampleSubtext: String,
  val styleTag: String,
  val isFeatured: Boolean = false,
  val isCommunity: Boolean = false,
  val remoteCreationId: String? = null,
  val creatorId: String? = null,
)

data class WallpaperItem(
  val id: String,
  val name: String,
  val creator: String,
  val downloads: String,
  val colorCategory: ColorCategory,
  val styleTag: String,
  @DrawableRes val drawableResId: Int? = null,
  val artPreset: WallpaperArtPreset,
  val primaryColor: Color,
  val secondaryColor: Color,
  val resolution: String = "1440 × 3200",
  val isFeatured: Boolean = false,
  val isTopDownloaded: Boolean = false,
  val isCommunity: Boolean = false,
  val remoteCreationId: String? = null,
  val creatorId: String? = null,
  val imageBase64: String? = null,
)

data class LockScreenItem(
  val id: String,
  val name: String,
  val creator: String,
  val clockStyle: String,
  val accentColor: Color,
  @DrawableRes val drawableResId: Int? = null,
  val artPreset: WallpaperArtPreset,
  val primaryColor: Color,
  val secondaryColor: Color,
  val imageBase64: String? = null,
)

data class UserProfile(
  val username: String = "Aria Chen",
  val userId: String = "TINT-84920",
  val avatarIndex: Int = 0,
)

data class AppSettings(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val appLanguage: String = "English",
  val notificationsEnabled: Boolean = true,
  val reducedMotion: Boolean = false,
)

enum class TintTab {
  FEATURED,
  CATEGORY,
  ME,
}
