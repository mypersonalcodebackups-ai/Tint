package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TintCatalog
import com.example.model.ColorCategory
import com.example.model.FontItem
import com.example.model.FontLanguage
import com.example.model.StoreItemType
import com.example.model.StyleCategory
import com.example.model.ThemeItem
import com.example.model.WallpaperItem
import com.example.ui.components.PhoneThemePreview
import com.example.ui.components.ShowcaseSkeletonLoader
import com.example.ui.components.TypeSelectorBar
import com.example.ui.components.WallpaperArtwork
import com.example.ui.theme.fontFamilyFromRes
import com.example.ui.viewmodel.TintUiState

@Composable
fun CategoryScreen(
  state: TintUiState,
  onSelectType: (StoreItemType) -> Unit,
  onOpenDetail: (StoreItemType, String) -> Unit,
  onOpenSeeAll: (StoreItemType, String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        Column(
          modifier = Modifier.padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Browse",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          TypeSelectorBar(
            selectedType = state.categoryType,
            onTypeSelected = onSelectType,
            testTagPrefix = "category_type",
          )
        }
      }

      if (state.isLoading) {
        item {
          ShowcaseSkeletonLoader(modifier = Modifier.padding(horizontal = 20.dp))
        }
      } else {
        when (state.categoryType) {
          StoreItemType.THEME -> {
            // 1. New Themes strip
            item {
              val newThemes = state.allThemes.filter { it.isNew }
              CategoryRowHeader(
                title = "New Themes",
                onSeeAll = { onOpenSeeAll(StoreItemType.THEME, "new", "New Themes") },
              )
              Spacer(Modifier.height(10.dp))
              LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                items(newThemes, key = { "new_${it.id}" }) { theme ->
                  ThemeStripCard(
                    theme = theme,
                    onClick = { onOpenDetail(StoreItemType.THEME, theme.id) },
                    large = true,
                  )
                }
              }
            }

            // 2. By Color
            item {
              Text(
                text = "By Color",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
              )
            }
            items(ColorCategory.entries, key = { "theme_color_${it.name}" }) { colorCat ->
              val itemsForColor = state.allThemes.filter { it.colorCategory == colorCat }
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryRowHeader(
                  title = colorCat.label,
                  swatchColor = colorCat.swatch,
                  onSeeAll = { onOpenSeeAll(StoreItemType.THEME, "color:${colorCat.name}", "${colorCat.label} Themes") },
                )
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 20.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  items(itemsForColor, key = { "tc_${colorCat.name}_${it.id}" }) { theme ->
                    ThemeStripCard(
                      theme = theme,
                      onClick = { onOpenDetail(StoreItemType.THEME, theme.id) },
                    )
                  }
                }
              }
            }

            // 3. By Style
            item {
              Text(
                text = "By Style",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
              )
            }
            items(StyleCategory.entries, key = { "theme_style_${it.name}" }) { styleCat ->
              val itemsForStyle = state.allThemes.filter { it.styleCategory == styleCat }
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryRowHeader(
                  title = styleCat.label,
                  onSeeAll = { onOpenSeeAll(StoreItemType.THEME, "style:${styleCat.name}", "${styleCat.label} Themes") },
                )
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 20.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  items(itemsForStyle, key = { "ts_${styleCat.name}_${it.id}" }) { theme ->
                    ThemeStripCard(
                      theme = theme,
                      onClick = { onOpenDetail(StoreItemType.THEME, theme.id) },
                    )
                  }
                }
              }
            }
          }

          StoreItemType.FONT -> {
            // 1. Featured Font Showcase
            item {
              val featuredFonts = state.allFonts.filter { it.isFeatured }
              CategoryRowHeader(
                title = "Featured Fonts",
                onSeeAll = { onOpenSeeAll(StoreItemType.FONT, "featured", "Featured Fonts") },
              )
              Spacer(Modifier.height(10.dp))
              LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                items(featuredFonts, key = { "ff_${it.id}" }) { font ->
                  FontStripCard(
                    font = font,
                    onClick = { onOpenDetail(StoreItemType.FONT, font.id) },
                    large = true,
                  )
                }
              }
            }

            // 2. Categories by Language
            item {
              Text(
                text = "By Language",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
              )
            }
            items(FontLanguage.entries, key = { "font_lang_${it.name}" }) { lang ->
              val langFonts = state.allFonts.filter { it.language == lang }
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryRowHeader(
                  title = "${lang.label} • ${lang.nativeLabel}",
                  onSeeAll = { onOpenSeeAll(StoreItemType.FONT, "lang:${lang.name}", "${lang.label} Fonts") },
                )
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 20.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  items(langFonts, key = { "fl_${lang.name}_${it.id}" }) { font ->
                    FontStripCard(
                      font = font,
                      onClick = { onOpenDetail(StoreItemType.FONT, font.id) },
                    )
                  }
                }
              }
            }
          }

          StoreItemType.WALLPAPER, StoreItemType.LOCK_SCREEN -> {
            // 1. Top Downloaded Showcase
            item {
              val topWallpapers = state.allWallpapers.filter { it.isTopDownloaded || it.isCommunity }
              CategoryRowHeader(
                title = "Top Downloaded",
                onSeeAll = { onOpenSeeAll(StoreItemType.WALLPAPER, "top", "Top Downloaded") },
              )
              Spacer(Modifier.height(10.dp))
              LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                items(topWallpapers, key = { "tw_${it.id}" }) { wp ->
                  WallpaperStripCard(
                    wallpaper = wp,
                    onClick = { onOpenDetail(StoreItemType.WALLPAPER, wp.id) },
                    large = true,
                  )
                }
              }
            }

            // 2. Categories by Color
            item {
              Text(
                text = "By Color",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
              )
            }
            items(ColorCategory.entries, key = { "wp_color_${it.name}" }) { colorCat ->
              val wpForColor = state.allWallpapers.filter { it.colorCategory == colorCat }
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryRowHeader(
                  title = colorCat.label,
                  swatchColor = colorCat.swatch,
                  onSeeAll = { onOpenSeeAll(StoreItemType.WALLPAPER, "color:${colorCat.name}", "${colorCat.label} Wallpapers") },
                )
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 20.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  items(wpForColor, key = { "wc_${colorCat.name}_${it.id}" }) { wp ->
                    WallpaperStripCard(
                      wallpaper = wp,
                      onClick = { onOpenDetail(StoreItemType.WALLPAPER, wp.id) },
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryRowHeader(
  title: String,
  swatchColor: Color? = null,
  onSeeAll: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      if (swatchColor != null) {
        Box(
          modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(swatchColor),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
    }
    TextButton(
      onClick = onSeeAll,
      modifier = Modifier.testTag("see_all_${title.lowercase().replace(" ", "_")}"),
    ) {
      Text("See all")
      Spacer(Modifier.width(4.dp))
      Icon(
        Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = "See all $title",
        modifier = Modifier.size(16.dp),
      )
    }
  }
}

@Composable
fun ThemeStripCard(
  theme: ThemeItem,
  onClick: () -> Unit,
  large: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val cardWidth = if (large) 168.dp else 142.dp
  val previewHeight = if (large) 206.dp else 172.dp
  Card(
    modifier = modifier
      .width(cardWidth)
      .clickable(onClick = onClick)
      .testTag("theme_card_${theme.id}"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(previewHeight)
          .clip(RoundedCornerShape(16.dp))
          .background(theme.palette.accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        PhoneThemePreview(
          theme = theme,
          compact = true,
          modifier = Modifier
            .width(if (large) 108.dp else 92.dp)
            .height(if (large) 184.dp else 154.dp),
        )
      }
      Column {
        Text(
          text = theme.name,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${theme.creator} • ${theme.downloads}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun FontStripCard(
  font: FontItem,
  onClick: () -> Unit,
  large: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val cardWidth = if (large) 256.dp else 218.dp
  val fontFamily = fontFamilyFromRes(font.fontResId)
  Card(
    modifier = modifier
      .width(cardWidth)
      .clickable(onClick = onClick)
      .testTag("font_card_${font.id}"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .height(if (large) 132.dp else 112.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          CompositionLocalProvider(
            LocalLayoutDirection provides if (font.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
          ) {
            Text(
              text = font.sampleText,
              fontFamily = fontFamily,
              fontSize = if (large) 20.sp else 18.sp,
              lineHeight = 27.sp,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 3,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
          Text(
            text = font.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${font.language.nativeLabel} • ${font.downloads}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = font.styleTag,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun WallpaperStripCard(
  wallpaper: WallpaperItem,
  onClick: () -> Unit,
  large: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val width = if (large) 182.dp else 140.dp
  val height = if (large) 272.dp else 212.dp
  Box(
    modifier = modifier
      .width(width)
      .height(height)
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onClick)
      .testTag("wallpaper_card_${wallpaper.id}"),
  ) {
    WallpaperArtwork(
      drawableResId = wallpaper.drawableResId,
      artPreset = wallpaper.artPreset,
      primaryColor = wallpaper.primaryColor,
      secondaryColor = wallpaper.secondaryColor,
      contentDescription = wallpaper.name,
      modifier = Modifier.fillMaxSize(),
      imageBase64 = wallpaper.imageBase64,
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f)),
            startY = 180f,
          )
        ),
    )
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(12.dp),
    ) {
      Text(
        text = wallpaper.name,
        style = MaterialTheme.typography.titleMedium,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${wallpaper.creator} • ${wallpaper.downloads}",
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.8f),
        maxLines = 1,
      )
    }
  }
}
