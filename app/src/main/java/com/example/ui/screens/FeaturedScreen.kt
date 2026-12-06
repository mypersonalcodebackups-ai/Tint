package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TintCatalog
import com.example.model.FontItem
import com.example.model.StoreItemType
import com.example.model.ThemeItem
import com.example.model.WallpaperItem
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.PhoneThemePreview
import com.example.ui.components.ShowcaseSkeletonLoader
import com.example.ui.components.StoreActionButton
import com.example.ui.components.TypeSelectorBar
import com.example.ui.components.WallpaperArtwork
import com.example.ui.theme.fontFamilyFromRes
import com.example.ui.viewmodel.TintUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeaturedScreen(
  state: TintUiState,
  onSelectType: (StoreItemType) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSearchSubmit: (String) -> Unit,
  onClearRecentSearches: () -> Unit,
  onDownloadOrApplyTheme: (ThemeItem) -> Unit,
  onDownloadOrApplyFont: (FontItem) -> Unit,
  onDownloadOrApplyWallpaper: (WallpaperItem) -> Unit,
  onOpenDetail: (StoreItemType, String) -> Unit,
  onRetryLoad: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val featuredThemes = state.allThemes.filter { it.isFeatured }
  val featuredFonts = state.allFonts.filter { it.isFeatured }
  val featuredWallpapers = state.allWallpapers.filter { it.isFeatured }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Brand Header
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Tint",
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Curated looks for your phone",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          val activeTheme = state.library.appliedThemeId?.let { state.findTheme(it) }
          if (activeTheme != null) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.clickable { onOpenDetail(StoreItemType.THEME, activeTheme.id) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Rounded.Palette,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = activeTheme.name,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // 1. Type Selector: Themes | Fonts | Wallpapers
      item {
        TypeSelectorBar(
          selectedType = state.featuredType,
          onTypeSelected = onSelectType,
          modifier = Modifier.padding(horizontal = 20.dp),
          testTagPrefix = "featured_type",
        )
      }

      // 2. Showcase Hero Area
      item {
        when {
          state.loadError != null -> {
            EmptyOrErrorCard(
              icon = Icons.Rounded.AutoAwesome,
              title = "Couldn't load featured items",
              subtitle = state.loadError,
              actionLabel = "Try again",
              onAction = onRetryLoad,
              modifier = Modifier.padding(horizontal = 20.dp),
            )
          }
          state.isLoading -> {
            ShowcaseSkeletonLoader(modifier = Modifier.padding(horizontal = 20.dp))
          }
          else -> {
            AnimatedContent(
              targetState = state.featuredType,
              transitionSpec = { fadeIn() togetherWith fadeOut() },
              label = "featuredShowcase",
            ) { type ->
              when (type) {
                StoreItemType.THEME -> FeaturedThemesCarousel(
                  items = featuredThemes,
                  state = state,
                  onAction = onDownloadOrApplyTheme,
                  onOpenDetail = { onOpenDetail(StoreItemType.THEME, it.id) },
                )
                StoreItemType.FONT -> FeaturedFontsCarousel(
                  items = featuredFonts,
                  state = state,
                  onAction = onDownloadOrApplyFont,
                  onOpenDetail = { onOpenDetail(StoreItemType.FONT, it.id) },
                )
                StoreItemType.WALLPAPER, StoreItemType.LOCK_SCREEN -> FeaturedWallpapersCarousel(
                  items = featuredWallpapers,
                  state = state,
                  onAction = onDownloadOrApplyWallpaper,
                  onOpenDetail = { onOpenDetail(StoreItemType.WALLPAPER, it.id) },
                )
              }
            }
          }
        }
      }

      // 3. Search Bar (below the showcase)
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("featured_search_input"),
            placeholder = {
              Text(
                text = "Search name, color, style, or language…",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = {
              Icon(Icons.Rounded.Search, contentDescription = "Search")
            },
            trailingIcon = {
              if (state.searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchQueryChange("") },
                  modifier = Modifier.testTag("clear_search_button"),
                ) {
                  Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
              onSearchSubmit(state.searchQuery)
              focusManager.clearFocus()
            }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
          )

          // Live Suggestions while typing
          val suggestions = state.searchSuggestions
          if (state.searchQuery.isNotBlank() && suggestions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Suggestions",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(suggestions) { suggestion ->
                  AssistChip(
                    onClick = {
                      onSearchSubmit(suggestion)
                      focusManager.clearFocus()
                    },
                    label = { Text(suggestion) },
                    leadingIcon = {
                      Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                  )
                }
              }
            }
          }

          // Recent Searches when search field is empty
          if (state.searchQuery.isBlank() && state.library.recentSearches.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Recent Searches",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onClearRecentSearches) {
                  Text("Clear")
                }
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                state.library.recentSearches.forEach { term ->
                  AssistChip(
                    onClick = { onSearchSubmit(term) },
                    label = { Text(term) },
                    leadingIcon = {
                      Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                  )
                }
              }
            }
          }
        }
      }

      // Grouped Search Results (Themes / Fonts / Wallpapers)
      if (state.searchQuery.isNotBlank()) {
        val results = state.groupedSearchResults
        if (results.isEmpty) {
          item {
            EmptyOrErrorCard(
              icon = Icons.Rounded.SearchOff,
              title = "No matches for \"${state.searchQuery.trim()}\"",
              subtitle = "Try searching a color (Pastel, Blue), style (Minimal, Neon), or language (Bangla, Arabic).",
              modifier = Modifier.padding(horizontal = 20.dp),
            )
          }
        } else {
          if (results.themes.isNotEmpty()) {
            item {
              SearchGroupHeader("Themes", results.themes.size)
            }
            items(results.themes, key = { "sr_${it.id}" }) { theme ->
              SearchThemeRow(
                theme = theme,
                state = state,
                onClick = {
                  onSearchSubmit(state.searchQuery)
                  onOpenDetail(StoreItemType.THEME, theme.id)
                },
                onAction = { onDownloadOrApplyTheme(theme) },
              )
            }
          }
          if (results.fonts.isNotEmpty()) {
            item {
              SearchGroupHeader("Fonts", results.fonts.size)
            }
            items(results.fonts, key = { "sr_${it.id}" }) { font ->
              SearchFontRow(
                font = font,
                state = state,
                onClick = {
                  onSearchSubmit(state.searchQuery)
                  onOpenDetail(StoreItemType.FONT, font.id)
                },
                onAction = { onDownloadOrApplyFont(font) },
              )
            }
          }
          if (results.wallpapers.isNotEmpty()) {
            item {
              SearchGroupHeader("Wallpapers", results.wallpapers.size)
            }
            items(results.wallpapers, key = { "sr_${it.id}" }) { wp ->
              SearchWallpaperRow(
                wallpaper = wp,
                state = state,
                onClick = {
                  onSearchSubmit(state.searchQuery)
                  onOpenDetail(StoreItemType.WALLPAPER, wp.id)
                },
                onAction = { onDownloadOrApplyWallpaper(wp) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FeaturedThemesCarousel(
  items: List<ThemeItem>,
  state: TintUiState,
  onAction: (ThemeItem) -> Unit,
  onOpenDetail: (ThemeItem) -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { items.size })
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 24.dp),
      pageSpacing = 14.dp,
    ) { page ->
      val theme = items[page]
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenDetail(theme) }
          .testTag("featured_theme_card_${theme.id}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(280.dp)
              .clip(RoundedCornerShape(22.dp))
              .background(
                Brush.linearGradient(
                  listOf(
                    theme.palette.accent.copy(alpha = 0.22f),
                    theme.palette.secondaryAccent.copy(alpha = 0.16f),
                  )
                )
              ),
            contentAlignment = Alignment.Center,
          ) {
            PhoneThemePreview(
              theme = theme,
              modifier = Modifier
                .width(164.dp)
                .height(256.dp),
              compact = true,
            )
            Surface(
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            ) {
              Text(
                text = "${theme.styleCategory.label} • ${theme.colorCategory.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
              Text(
                text = theme.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "by ${theme.creator} • ${theme.downloads}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
            StoreActionButton(
              isDownloaded = state.library.downloadedThemeIds.contains(theme.id),
              isApplied = state.library.appliedThemeId == theme.id,
              downloadProgress = state.downloadingProgress[theme.id],
              onClick = { onAction(theme) },
              compact = true,
              testTag = "featured_action_${theme.id}",
            )
          }
        }
      }
    }
    PagerDots(count = items.size, current = pagerState.currentPage)
  }
}

@Composable
private fun FeaturedFontsCarousel(
  items: List<FontItem>,
  state: TintUiState,
  onAction: (FontItem) -> Unit,
  onOpenDetail: (FontItem) -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { items.size })
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 24.dp),
      pageSpacing = 14.dp,
    ) { page ->
      val font = items[page]
      val fontFamily = fontFamilyFromRes(font.fontResId)
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenDetail(font) }
          .testTag("featured_font_card_${font.id}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .height(226.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = "${font.language.label} • ${font.language.nativeLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
                Text(
                  text = font.styleTag,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              CompositionLocalProvider(
                LocalLayoutDirection provides if (font.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
              ) {
                Text(
                  text = font.sampleText,
                  fontFamily = fontFamily,
                  fontSize = 24.sp,
                  lineHeight = 34.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 3,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.fillMaxWidth(),
                )
              }

              Text(
                text = font.sampleSubtext,
                fontFamily = fontFamily,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
              Text(
                text = font.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "by ${font.creator} • ${font.downloads}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
            StoreActionButton(
              isDownloaded = state.library.downloadedFontIds.contains(font.id),
              isApplied = state.library.appliedFontId == font.id,
              downloadProgress = state.downloadingProgress[font.id],
              onClick = { onAction(font) },
              compact = true,
              testTag = "featured_action_${font.id}",
            )
          }
        }
      }
    }
    PagerDots(count = items.size, current = pagerState.currentPage)
  }
}

@Composable
private fun FeaturedWallpapersCarousel(
  items: List<WallpaperItem>,
  state: TintUiState,
  onAction: (WallpaperItem) -> Unit,
  onOpenDetail: (WallpaperItem) -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { items.size })
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 24.dp),
      pageSpacing = 14.dp,
    ) { page ->
      val wp = items[page]
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(356.dp)
          .clip(RoundedCornerShape(28.dp))
          .clickable { onOpenDetail(wp) }
          .testTag("featured_wallpaper_card_${wp.id}"),
      ) {
        WallpaperArtwork(
          drawableResId = wp.drawableResId,
          artPreset = wp.artPreset,
          primaryColor = wp.primaryColor,
          secondaryColor = wp.secondaryColor,
          contentDescription = wp.name,
          modifier = Modifier.fillMaxSize(),
          imageBase64 = wp.imageBase64,
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                startY = 260f,
              )
            ),
        )
        Surface(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(16.dp),
          shape = RoundedCornerShape(50),
          color = Color.Black.copy(alpha = 0.45f),
        ) {
          Text(
            text = "${wp.colorCategory.label} • ${wp.styleTag}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
        Row(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(18.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
              text = wp.name,
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "by ${wp.creator} • ${wp.downloads}",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.82f),
              maxLines = 1,
            )
          }
          StoreActionButton(
            isDownloaded = state.library.downloadedWallpaperIds.contains(wp.id),
            isApplied = state.library.appliedWallpaperId == wp.id,
            downloadProgress = state.downloadingProgress[wp.id],
            onClick = { onAction(wp) },
            compact = true,
            testTag = "featured_action_${wp.id}",
          )
        }
      }
    }
    PagerDots(count = items.size, current = pagerState.currentPage)
  }
}

@Composable
private fun PagerDots(count: Int, current: Int) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    repeat(count) { idx ->
      val active = idx == current
      Box(
        modifier = Modifier
          .padding(horizontal = 3.dp)
          .height(7.dp)
          .width(if (active) 20.dp else 7.dp)
          .clip(CircleShape)
          .background(
            if (active) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
          ),
      )
    }
  }
}

@Composable
private fun SearchGroupHeader(title: String, count: Int) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text("$count found", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun SearchThemeRow(
  theme: ThemeItem,
  state: TintUiState,
  onClick: () -> Unit,
  onAction: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp)
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      WallpaperArtwork(
        drawableResId = theme.wallpaperDrawableRes,
        artPreset = theme.artPreset,
        primaryColor = theme.palette.accent,
        secondaryColor = theme.palette.background,
        contentDescription = theme.name,
        modifier = Modifier
          .size(56.dp)
          .clip(RoundedCornerShape(14.dp)),
        imageBase64 = theme.imageBase64,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(theme.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          "${theme.colorCategory.label} • ${theme.styleCategory.label} • ${theme.creator}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      StoreActionButton(
        isDownloaded = state.library.downloadedThemeIds.contains(theme.id),
        isApplied = state.library.appliedThemeId == theme.id,
        downloadProgress = state.downloadingProgress[theme.id],
        onClick = onAction,
        compact = true,
      )
    }
  }
}

@Composable
private fun SearchFontRow(
  font: FontItem,
  state: TintUiState,
  onClick: () -> Unit,
  onAction: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp)
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        modifier = Modifier.size(56.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = if (font.language.isRtl) "أب" else "Aa",
            fontFamily = fontFamilyFromRes(font.fontResId),
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(font.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          "${font.language.label} (${font.language.nativeLabel}) • ${font.styleTag}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      StoreActionButton(
        isDownloaded = state.library.downloadedFontIds.contains(font.id),
        isApplied = state.library.appliedFontId == font.id,
        downloadProgress = state.downloadingProgress[font.id],
        onClick = onAction,
        compact = true,
      )
    }
  }
}

@Composable
private fun SearchWallpaperRow(
  wallpaper: WallpaperItem,
  state: TintUiState,
  onClick: () -> Unit,
  onAction: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp)
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      WallpaperArtwork(
        drawableResId = wallpaper.drawableResId,
        artPreset = wallpaper.artPreset,
        primaryColor = wallpaper.primaryColor,
        secondaryColor = wallpaper.secondaryColor,
        contentDescription = wallpaper.name,
        modifier = Modifier
          .width(44.dp)
          .height(60.dp)
          .clip(RoundedCornerShape(12.dp)),
        imageBase64 = wallpaper.imageBase64,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(wallpaper.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          "${wallpaper.colorCategory.label} • ${wallpaper.styleTag} • ${wallpaper.creator}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      StoreActionButton(
        isDownloaded = state.library.downloadedWallpaperIds.contains(wallpaper.id),
        isApplied = state.library.appliedWallpaperId == wallpaper.id,
        downloadProgress = state.downloadingProgress[wallpaper.id],
        onClick = onAction,
        compact = true,
      )
    }
  }
}
