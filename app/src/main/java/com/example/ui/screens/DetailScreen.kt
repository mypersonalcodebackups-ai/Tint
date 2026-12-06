package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.StoreActionButton
import com.example.ui.components.WallpaperArtwork
import com.example.ui.theme.fontFamilyFromRes
import com.example.ui.viewmodel.TintUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
  itemType: StoreItemType,
  itemId: String,
  state: TintUiState,
  onBack: () -> Unit,
  onDownloadOrApplyTheme: (ThemeItem) -> Unit,
  onSaveLockScreen: (ThemeItem) -> Unit,
  onDownloadOrApplyFont: (FontItem) -> Unit,
  onDownloadOrApplyWallpaper: (WallpaperItem) -> Unit,
) {
  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = when (itemType) {
              StoreItemType.THEME -> "Theme Preview"
              StoreItemType.FONT -> "Font Preview"
              StoreItemType.WALLPAPER -> "Wallpaper Preview"
              StoreItemType.LOCK_SCREEN -> "Lock Screen"
            },
            style = MaterialTheme.typography.titleMedium,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("detail_back_button"),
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
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        when (itemType) {
          StoreItemType.THEME -> {
            val theme = state.findTheme(itemId)
            if (theme == null) {
              ItemNotFound(onBack)
            } else {
              ThemeDetailBody(
                theme = theme,
                state = state,
                onAction = { onDownloadOrApplyTheme(theme) },
                onSaveLockScreen = { onSaveLockScreen(theme) },
              )
            }
          }
          StoreItemType.FONT -> {
            val font = state.findFont(itemId)
            if (font == null) {
              ItemNotFound(onBack)
            } else {
              FontDetailBody(
                font = font,
                state = state,
                onAction = { onDownloadOrApplyFont(font) },
              )
            }
          }
          StoreItemType.WALLPAPER, StoreItemType.LOCK_SCREEN -> {
            val wp = state.findWallpaper(itemId)
            if (wp == null) {
              ItemNotFound(onBack)
            } else {
              WallpaperDetailBody(
                wallpaper = wp,
                state = state,
                onAction = { onDownloadOrApplyWallpaper(wp) },
              )
            }
          }
        }
        Spacer(Modifier.height(20.dp))
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeDetailBody(
  theme: ThemeItem,
  state: TintUiState,
  onAction: () -> Unit,
  onSaveLockScreen: () -> Unit,
) {
  var showLockScreen by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.radialGradient(
            listOf(theme.palette.accent.copy(alpha = 0.2f), MaterialTheme.colorScheme.surfaceContainerLow)
          )
        )
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SingleChoiceSegmentedButtonRow {
        SegmentedButton(
          selected = !showLockScreen,
          onClick = { showLockScreen = false },
          shape = SegmentedButtonDefaults.itemShape(0, 2),
        ) {
          Text("Home Screen")
        }
        SegmentedButton(
          selected = showLockScreen,
          onClick = { showLockScreen = true },
          shape = SegmentedButtonDefaults.itemShape(1, 2),
        ) {
          Text("Lock Screen")
        }
      }

      PhoneThemePreview(
        theme = theme,
        showLockScreenMode = showLockScreen,
        compact = false,
        modifier = Modifier
          .width(214.dp)
          .height(392.dp),
      )
    }
  }

  ItemMetadataHeader(
    name = theme.name,
    creator = theme.creator,
    downloads = theme.downloads,
    tags = listOf(theme.colorCategory.label, theme.styleCategory.label, if (theme.palette.isDark) "Dark UI" else "Light UI"),
    description = theme.description.ifEmpty { "Full custom icon pack, widgets, and matched wallpaper." },
  )

  StoreActionButton(
    isDownloaded = state.library.downloadedThemeIds.contains(theme.id),
    isApplied = state.library.appliedThemeId == theme.id,
    downloadProgress = state.downloadingProgress[theme.id],
    onClick = onAction,
    modifier = Modifier.fillMaxWidth(),
    testTag = "detail_primary_action",
  )

  OutlinedButton(
    onClick = onSaveLockScreen,
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .height(48.dp)
      .testTag("detail_save_lockscreen"),
    shape = RoundedCornerShape(14.dp),
  ) {
    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(8.dp))
    Text("Save Lock Screen to My Library")
  }
}

@Composable
private fun FontDetailBody(
  font: FontItem,
  state: TintUiState,
  onAction: () -> Unit,
) {
  val fontFamily = fontFamilyFromRes(font.fontResId)
  var customText by remember(font.id) { mutableStateOf(font.sampleText) }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(26.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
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
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
        Text(
          text = font.styleTag,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      CompositionLocalProvider(
        LocalLayoutDirection provides if (font.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
      ) {
        Text(
          text = customText.ifBlank { font.sampleText },
          fontFamily = fontFamily,
          fontSize = 28.sp,
          lineHeight = 40.sp,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      Text(
        text = font.sampleSubtext,
        fontFamily = fontFamily,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.primary,
      )

      OutlinedTextField(
        value = customText,
        onValueChange = { customText = it },
        label = { Text("Try typing custom preview text") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
      )
    }
  }

  ItemMetadataHeader(
    name = font.name,
    creator = font.creator,
    downloads = font.downloads,
    tags = listOf(font.language.label, font.styleTag, "TTF Included"),
    description = "Full system & app font package rendered natively in ${font.language.label} script.",
  )

  StoreActionButton(
    isDownloaded = state.library.downloadedFontIds.contains(font.id),
    isApplied = state.library.appliedFontId == font.id,
    downloadProgress = state.downloadingProgress[font.id],
    onClick = onAction,
    modifier = Modifier.fillMaxWidth(),
    testTag = "detail_primary_action",
  )
}

@Composable
private fun WallpaperDetailBody(
  wallpaper: WallpaperItem,
  state: TintUiState,
  onAction: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(440.dp)
      .clip(RoundedCornerShape(28.dp)),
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
    Surface(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(14.dp),
      shape = RoundedCornerShape(50),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
    ) {
      Text(
        text = wallpaper.resolution,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      )
    }
  }

  ItemMetadataHeader(
    name = wallpaper.name,
    creator = wallpaper.creator,
    downloads = wallpaper.downloads,
    tags = listOf(wallpaper.colorCategory.label, wallpaper.styleTag, wallpaper.resolution),
    description = "Crisp edge-to-edge wallpaper optimized for both Home and Lock screens.",
  )

  StoreActionButton(
    isDownloaded = state.library.downloadedWallpaperIds.contains(wallpaper.id),
    isApplied = state.library.appliedWallpaperId == wallpaper.id,
    downloadProgress = state.downloadingProgress[wallpaper.id],
    onClick = onAction,
    modifier = Modifier.fillMaxWidth(),
    testTag = "detail_primary_action",
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemMetadataHeader(
  name: String,
  creator: String,
  downloads: String,
  tags: List<String>,
  description: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = name,
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.Bold,
    )
    Row(
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(creator, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("$downloads downloads", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      tags.forEach { tag ->
        AssistChip(onClick = {}, label = { Text(tag) })
      }
    }
    Text(
      text = description,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun ItemNotFound(onBack: () -> Unit) {
  EmptyOrErrorCard(
    icon = Icons.Rounded.PhoneAndroid,
    title = "Item unavailable",
    subtitle = "This item could not be found in the store catalog.",
    actionLabel = "Go back",
    onAction = onBack,
  )
}
