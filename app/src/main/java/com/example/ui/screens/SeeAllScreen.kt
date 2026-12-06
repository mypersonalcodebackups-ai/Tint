package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ColorCategory
import com.example.model.FontLanguage
import com.example.model.StoreItemType
import com.example.model.StyleCategory
import com.example.ui.viewmodel.TintUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeeAllScreen(
  itemType: StoreItemType,
  filterKey: String,
  title: String,
  state: TintUiState,
  onBack: () -> Unit,
  onOpenDetail: (StoreItemType, String) -> Unit,
) {
  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("see_all_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      when (itemType) {
        StoreItemType.THEME -> {
          val filtered = when {
            filterKey == "new" -> state.allThemes.filter { it.isNew }
            filterKey.startsWith("color:") -> {
              val cat = runCatching { ColorCategory.valueOf(filterKey.removePrefix("color:")) }.getOrNull()
              state.allThemes.filter { it.colorCategory == cat }
            }
            filterKey.startsWith("style:") -> {
              val style = runCatching { StyleCategory.valueOf(filterKey.removePrefix("style:")) }.getOrNull()
              state.allThemes.filter { it.styleCategory == style }
            }
            else -> state.allThemes
          }
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(filtered, key = { it.id }) { theme ->
              ThemeStripCard(
                theme = theme,
                onClick = { onOpenDetail(StoreItemType.THEME, theme.id) },
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }

        StoreItemType.FONT -> {
          val filtered = when {
            filterKey == "featured" -> state.allFonts.filter { it.isFeatured }
            filterKey.startsWith("lang:") -> {
              val lang = runCatching { FontLanguage.valueOf(filterKey.removePrefix("lang:")) }.getOrNull()
              state.allFonts.filter { it.language == lang }
            }
            else -> state.allFonts
          }
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 260.dp),
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(filtered, key = { it.id }) { font ->
              FontStripCard(
                font = font,
                onClick = { onOpenDetail(StoreItemType.FONT, font.id) },
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }

        StoreItemType.WALLPAPER, StoreItemType.LOCK_SCREEN -> {
          val filtered = when {
            filterKey == "top" -> state.allWallpapers.filter { it.isTopDownloaded || it.isCommunity }
            filterKey.startsWith("color:") -> {
              val cat = runCatching { ColorCategory.valueOf(filterKey.removePrefix("color:")) }.getOrNull()
              state.allWallpapers.filter { it.colorCategory == cat }
            }
            else -> state.allWallpapers
          }
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(filtered, key = { it.id }) { wp ->
              WallpaperStripCard(
                wallpaper = wp,
                onClick = { onOpenDetail(StoreItemType.WALLPAPER, wp.id) },
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }
    }
  }
}
