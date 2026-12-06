package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PublicCreationDoc(
  @DocumentId val id: String = "",
  val creatorId: String = "",
  val creatorName: String = "",
  val visibility: String = "public",
  val itemType: String = StoreItemType.THEME.name,
  val name: String = "",
  val description: String = "",
  val colorCategory: String = ColorCategory.PURPLE.name,
  val styleCategory: String = StyleCategory.AESTHETIC.name,
  val artPreset: String = WallpaperArtPreset.AURORA_GLASS.name,
  val accentColorHex: Long = 0xFFE94057L,
  val bgColorHex: Long = 0xFF151722L,
  val darkPalette: Boolean = true,
  val iconRadiusDp: Long = 16L,
  val fontLanguage: String = FontLanguage.ENGLISH.name,
  val fontResKey: String = "playfair_display",
  val fontSampleText: String = "",
  val imageBase64: String? = null,
  val downloadsCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class CreationDraft(
  val itemType: StoreItemType,
  val name: String,
  val description: String,
  val colorCategory: ColorCategory,
  val styleCategory: StyleCategory,
  val artPreset: WallpaperArtPreset,
  val accentColorHex: Long,
  val bgColorHex: Long,
  val darkPalette: Boolean,
  val iconRadiusDp: Int,
  val fontLanguage: FontLanguage,
  val fontResKey: String,
  val fontSampleText: String,
  val imageBase64: String? = null,
)

object FontResourceRegistry {
  val bundledFonts: List<Pair<String, Int>> = listOf(
    "playfair_display" to R.font.playfair_display,
    "space_grotesk" to R.font.space_grotesk,
    "pacifico" to R.font.pacifico,
    "jetbrains_mono" to R.font.jetbrains_mono,
    "syne" to R.font.syne,
    "outfit" to R.font.outfit,
    "hind_siliguri" to R.font.hind_siliguri,
    "noto_sans_bengali" to R.font.noto_sans_bengali,
    "noto_serif_bengali" to R.font.noto_serif_bengali,
    "baloo_da_2" to R.font.baloo_da_2,
    "atma" to R.font.atma,
    "galada" to R.font.galada,
    "poppins" to R.font.poppins,
    "noto_sans_devanagari" to R.font.noto_sans_devanagari,
    "noto_serif_devanagari" to R.font.noto_serif_devanagari,
    "rozha_one" to R.font.rozha_one,
    "kalam" to R.font.kalam,
    "yatra_one" to R.font.yatra_one,
    "cairo" to R.font.cairo,
    "tajawal" to R.font.tajawal,
    "amiri" to R.font.amiri,
    "noto_sans_arabic" to R.font.noto_sans_arabic,
    "reem_kufi" to R.font.reem_kufi,
    "readex_pro" to R.font.readex_pro,
    "noto_nastaliq_urdu" to R.font.noto_nastaliq_urdu,
    "gulzar" to R.font.gulzar,
    "lateef" to R.font.lateef,
    "scheherazade_new" to R.font.scheherazade_new,
    "mirza" to R.font.mirza,
    "aref_ruqaa" to R.font.aref_ruqaa,
  )

  fun resIdForKey(key: String): Int =
    bundledFonts.firstOrNull { it.first == key }?.second ?: R.font.playfair_display

  fun displayLabelForKey(key: String): String =
    key.split("_").joinToString(" ") { part ->
      part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

private fun formatDownloads(count: Long): String {
  return when {
    count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
    count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
    else -> count.toString()
  }
}

fun PublicCreationDoc.toStoreType(): StoreItemType =
  enumValues<StoreItemType>().firstOrNull { it.name == itemType } ?: StoreItemType.THEME

fun PublicCreationDoc.toThemeItem(): ThemeItem {
  val colorCat = enumValues<ColorCategory>().firstOrNull { it.name == colorCategory } ?: ColorCategory.PURPLE
  val styleCat = enumValues<StyleCategory>().firstOrNull { it.name == styleCategory } ?: StyleCategory.AESTHETIC
  val preset = enumValues<WallpaperArtPreset>().firstOrNull { it.name == artPreset } ?: WallpaperArtPreset.AURORA_GLASS
  val bg = Color(bgColorHex.toInt())
  val accent = Color(accentColorHex.toInt())
  val onSurface = if (darkPalette) Color(0xFFF6F7FB) else Color(0xFF151621)
  val surface = if (darkPalette) Color(0xFF1E2130) else Color(0xFFFFFFFF)

  return ThemeItem(
    id = "pub_$id",
    name = name,
    creator = creatorName,
    downloads = formatDownloads(downloadsCount),
    colorCategory = colorCat,
    styleCategory = styleCat,
    palette = ThemePalette(
      background = bg,
      surface = surface,
      accent = accent,
      secondaryAccent = colorCat.swatch,
      onSurface = onSurface,
      isDark = darkPalette,
    ),
    wallpaperDrawableRes = null,
    imageBase64 = imageBase64,
    artPreset = preset,
    iconRadiusDp = iconRadiusDp.toInt().coerceIn(4, 28),
    isFeatured = true,
    isNew = true,
    isCommunity = true,
    remoteCreationId = id,
    creatorId = creatorId,
    description = description.ifBlank { "Community creation published in Creator Studio by $creatorName." },
  )
}

fun PublicCreationDoc.toWallpaperItem(): WallpaperItem {
  val colorCat = enumValues<ColorCategory>().firstOrNull { it.name == colorCategory } ?: ColorCategory.PURPLE
  val styleCat = enumValues<StyleCategory>().firstOrNull { it.name == styleCategory } ?: StyleCategory.AESTHETIC
  val preset = enumValues<WallpaperArtPreset>().firstOrNull { it.name == artPreset } ?: WallpaperArtPreset.AURORA_GLASS

  return WallpaperItem(
    id = "pub_$id",
    name = name,
    creator = creatorName,
    downloads = formatDownloads(downloadsCount),
    colorCategory = colorCat,
    styleTag = styleCat.label,
    drawableResId = null,
    imageBase64 = imageBase64,
    artPreset = preset,
    primaryColor = Color(accentColorHex.toInt()),
    secondaryColor = Color(bgColorHex.toInt()),
    isFeatured = true,
    isTopDownloaded = downloadsCount >= 5,
    isCommunity = true,
    remoteCreationId = id,
    creatorId = creatorId,
  )
}

fun PublicCreationDoc.toFontItem(): FontItem {
  val lang = enumValues<FontLanguage>().firstOrNull { it.name == fontLanguage } ?: FontLanguage.ENGLISH
  val styleCat = enumValues<StyleCategory>().firstOrNull { it.name == styleCategory } ?: StyleCategory.AESTHETIC
  val fallbackSample = when (lang) {
    FontLanguage.ENGLISH -> "The quick brown fox jumps over the lazy dog."
    FontLanguage.BANGLA -> "আমার সোনার বাংলা, আমি তোমায় ভালোবাসি।"
    FontLanguage.HINDI -> "सूरज की पहली किरण नई उम्मीद लाती है।"
    FontLanguage.ARABIC -> "الخط العربي فنٌ يجمع بين الجمال والروح."
    FontLanguage.URDU -> "خوشبو کی طرح پھیلتی ہے اردو زبان۔"
  }
  return FontItem(
    id = "pub_$id",
    name = name,
    creator = creatorName,
    downloads = formatDownloads(downloadsCount),
    language = lang,
    fontResId = FontResourceRegistry.resIdForKey(fontResKey),
    sampleText = fontSampleText.ifBlank { fallbackSample },
    sampleSubtext = "Community Style • ${styleCat.label}",
    styleTag = styleCat.label,
    isFeatured = true,
    isCommunity = true,
    remoteCreationId = id,
    creatorId = creatorId,
  )
}
