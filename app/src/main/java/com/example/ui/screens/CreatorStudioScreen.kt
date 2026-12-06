package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ColorCategory
import com.example.model.CreationDraft
import com.example.model.FontLanguage
import com.example.model.FontResourceRegistry
import com.example.model.PublicCreationDoc
import com.example.model.StoreItemType
import com.example.model.StyleCategory
import com.example.model.ThemeItem
import com.example.model.ThemePalette
import com.example.model.WallpaperArtPreset
import com.example.ui.components.PhoneThemePreview
import com.example.ui.components.TypeSelectorBar
import com.example.ui.components.WallpaperArtwork
import com.example.ui.theme.fontFamilyFromRes
import com.example.ui.viewmodel.TintUiState
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AccentSwatches = listOf(
  Color(0xFFE94057),
  Color(0xFF3B82F6),
  Color(0xFF10B981),
  Color(0xFF8B5CF6),
  Color(0xFFEC4899),
  Color(0xFFF59E0B),
  Color(0xFF00B4D8),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatorStudioScreen(
  state: TintUiState,
  onBack: () -> Unit,
  onRequestSignIn: () -> Unit = {},
  onPublish: (CreationDraft) -> Unit,
  onDeleteCreation: (String, String) -> Unit,
  onOpenDetail: (StoreItemType, String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var itemType by remember { mutableStateOf(StoreItemType.THEME) }
  var name by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var colorCategory by remember { mutableStateOf(ColorCategory.PURPLE) }
  var styleCategory by remember { mutableStateOf(StyleCategory.AESTHETIC) }
  var artPreset by remember { mutableStateOf(WallpaperArtPreset.AURORA_GLASS) }
  var selectedAccent by remember { mutableStateOf(AccentSwatches[0]) }
  var darkPalette by remember { mutableStateOf(true) }
  var iconRadiusDp by remember { mutableIntStateOf(16) }
  var fontLanguage by remember { mutableStateOf(FontLanguage.ENGLISH) }
  var fontResKey by remember { mutableStateOf("playfair_display") }
  var fontSampleText by remember { mutableStateOf("The quick brown fox jumps over the lazy dog.") }
  var pickedImageBase64 by remember { mutableStateOf<String?>(null) }
  var isProcessingImage by remember { mutableStateOf(false) }
  var validationError by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      isProcessingImage = true
      scope.launch {
        val encoded = encodeUriToCompactBase64(context, uri)
        isProcessingImage = false
        if (encoded != null) {
          pickedImageBase64 = encoded
          validationError = null
        } else {
          validationError = "Could not load selected image. Try another photo."
        }
      }
    }
  }

  val bgColor = if (darkPalette) Color(0xFF111320) else Color(0xFFF6F4FB)

  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = { Text("Creator Studio", style = MaterialTheme.typography.titleMedium) },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("creator_studio_back"),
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
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Intro or Guest Sign-In banner
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (state.isSignedIn) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            } else {
              MaterialTheme.colorScheme.secondaryContainer
            },
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = if (state.isSignedIn) Icons.Rounded.Public else Icons.AutoMirrored.Rounded.Login,
                  contentDescription = null,
                  tint = if (state.isSignedIn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = if (state.isSignedIn) {
                    "Anything you publish here goes live immediately for all Tint users without updating the app."
                  } else {
                    "You're browsing as Guest. Preview your design below, then sign in with Google to publish it publicly."
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = if (state.isSignedIn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
              if (!state.isSignedIn) {
                Button(
                  onClick = onRequestSignIn,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text("Sign in with Google")
                }
              }
            }
          }
        }

        // Type Selector: Themes | Fonts | Wallpapers
        item {
          TypeSelectorBar(
            selectedType = itemType,
            onTypeSelected = { itemType = it },
            testTagPrefix = "studio_type",
          )
        }

        // Live Interactive Preview
        item {
          Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(
                  Brush.radialGradient(
                    listOf(selectedAccent.copy(alpha = 0.18f), MaterialTheme.colorScheme.surfaceContainerLow)
                  )
                )
                .padding(18.dp),
              contentAlignment = Alignment.Center,
            ) {
              when (itemType) {
                StoreItemType.THEME -> {
                  val previewTheme = ThemeItem(
                    id = "preview",
                    name = name.ifBlank { "My New Theme" },
                    creator = state.userProfile.username,
                    downloads = "New",
                    colorCategory = colorCategory,
                    styleCategory = styleCategory,
                    palette = ThemePalette(
                      background = bgColor,
                      surface = if (darkPalette) Color(0xFF1E2130) else Color.White,
                      accent = selectedAccent,
                      secondaryAccent = colorCategory.swatch,
                      onSurface = if (darkPalette) Color(0xFFF6F7FB) else Color(0xFF151621),
                      isDark = darkPalette,
                    ),
                    imageBase64 = pickedImageBase64,
                    artPreset = artPreset,
                    iconRadiusDp = iconRadiusDp,
                  )
                  PhoneThemePreview(
                    theme = previewTheme,
                    compact = true,
                    modifier = Modifier
                      .width(168.dp)
                      .height(280.dp),
                  )
                }

                StoreItemType.WALLPAPER, StoreItemType.LOCK_SCREEN -> {
                  Box(
                    modifier = Modifier
                      .width(172.dp)
                      .height(268.dp)
                      .clip(RoundedCornerShape(24.dp)),
                  ) {
                    WallpaperArtwork(
                      drawableResId = null,
                      artPreset = artPreset,
                      primaryColor = selectedAccent,
                      secondaryColor = bgColor,
                      contentDescription = "Wallpaper preview",
                      modifier = Modifier.fillMaxSize(),
                      imageBase64 = pickedImageBase64,
                    )
                  }
                }

                StoreItemType.FONT -> {
                  val fontFamily = fontFamilyFromRes(FontResourceRegistry.resIdForKey(fontResKey))
                  Surface(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(168.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                  ) {
                    Column(
                      modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                      verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = "${fontLanguage.label} • ${FontResourceRegistry.displayLabelForKey(fontResKey)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      CompositionLocalProvider(
                        LocalLayoutDirection provides if (fontLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                      ) {
                        Text(
                          text = fontSampleText.ifBlank { "Type your sample text below" },
                          fontFamily = fontFamily,
                          fontSize = 23.sp,
                          lineHeight = 32.sp,
                          maxLines = 3,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.fillMaxWidth(),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Title & Description
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
              value = name,
              onValueChange = {
                if (it.length <= 50) name = it
                validationError = null
              },
              label = { Text("Creation Name (2–50 chars)") },
              placeholder = { Text("e.g. Midnight Velvet, Dhaka Sunset…") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_name_input"),
            )
            OutlinedTextField(
              value = description,
              onValueChange = { if (it.length <= 240) description = it },
              label = { Text("Short Description (optional)") },
              placeholder = { Text("Describe the vibe, colors, or inspiration…") },
              maxLines = 3,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        // Color & Style Categories
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Color Category", style = MaterialTheme.typography.titleMedium)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ColorCategory.entries.forEach { cat ->
                FilterChip(
                  selected = colorCategory == cat,
                  onClick = { colorCategory = cat },
                  label = { Text(cat.label) },
                  leadingIcon = {
                    Box(
                      modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(cat.swatch),
                    )
                  },
                )
              }
            }

            Spacer(Modifier.height(4.dp))
            Text("Style Tag", style = MaterialTheme.typography.titleMedium)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StyleCategory.entries.forEach { style ->
                FilterChip(
                  selected = styleCategory == style,
                  onClick = { styleCategory = style },
                  label = { Text(style.label) },
                )
              }
            }
          }
        }

        // Type-specific Controls
        if (itemType == StoreItemType.THEME || itemType == StoreItemType.WALLPAPER) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text("Backdrop Artwork", style = MaterialTheme.typography.titleMedium)
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                  onClick = {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                  enabled = !isProcessingImage,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("studio_pick_photo_button"),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(if (isProcessingImage) "Optimizing…" else "Pick Photo from Gallery")
                }
                if (pickedImageBase64 != null) {
                  IconButton(onClick = { pickedImageBase64 = null }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove picked photo")
                  }
                }
              }

              Text("Or Choose Procedural Art Style", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WallpaperArtPreset.entries) { preset ->
                  FilterChip(
                    selected = pickedImageBase64 == null && artPreset == preset,
                    onClick = {
                      pickedImageBase64 = null
                      artPreset = preset
                    },
                    label = { Text(preset.displayName) },
                  )
                }
              }

              Text("Accent Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                AccentSwatches.forEach { swatch ->
                  val selected = selectedAccent == swatch
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(swatch)
                      .then(
                        if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                        else Modifier
                      )
                      .clickable { selectedAccent = swatch },
                    contentAlignment = Alignment.Center,
                  ) {
                    if (selected) {
                      Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Dark Palette Mode", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = darkPalette, onCheckedChange = { darkPalette = it })
              }

              if (itemType == StoreItemType.THEME) {
                Column {
                  Text(
                    text = "Icon Corner Radius: ${iconRadiusDp}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Slider(
                    value = iconRadiusDp.toFloat(),
                    onValueChange = { iconRadiusDp = it.roundToInt().coerceIn(4, 24) },
                    valueRange = 4f..24f,
                  )
                }
              }
            }
          }
        } else if (itemType == StoreItemType.FONT) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text("Script & Language", style = MaterialTheme.typography.titleMedium)
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FontLanguage.entries.forEach { lang ->
                  FilterChip(
                    selected = fontLanguage == lang,
                    onClick = {
                      fontLanguage = lang
                      fontSampleText = when (lang) {
                        FontLanguage.ENGLISH -> "The quick brown fox jumps over the lazy dog."
                        FontLanguage.BANGLA -> "আমার সোনার বাংলা, আমি তোমায় ভালোবাসি।"
                        FontLanguage.HINDI -> "सूरज की पहली किरण नई उम्मीद लाती है।"
                        FontLanguage.ARABIC -> "الخط العربي فنٌ يجمع بين الجمال والروح."
                        FontLanguage.URDU -> "خوشبو کی طرح پھیلتی ہے اردو زبان۔"
                      }
                    },
                    label = { Text("${lang.label} (${lang.nativeLabel})") },
                  )
                }
              }

              Text("Typeface Base", style = MaterialTheme.typography.titleMedium)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FontResourceRegistry.bundledFonts) { (key, _) ->
                  FilterChip(
                    selected = fontResKey == key,
                    onClick = { fontResKey = key },
                    label = { Text(FontResourceRegistry.displayLabelForKey(key)) },
                  )
                }
              }

              OutlinedTextField(
                value = fontSampleText,
                onValueChange = { if (it.length <= 140) fontSampleText = it },
                label = { Text("Sample Text Preview") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }

        if (validationError != null) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = validationError ?: "",
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }

        // Publish / Sign-in Button
        item {
          if (!state.isSignedIn) {
            Button(
              onClick = onRequestSignIn,
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(54.dp)
                .testTag("studio_sign_in_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Text("Sign in with Google to Publish", style = MaterialTheme.typography.labelLarge)
            }
          } else {
            Button(
              onClick = {
                val clean = name.trim()
                if (clean.length < 2) {
                  validationError = "Please enter a name (at least 2 characters)."
                  return@Button
                }
                validationError = null
                onPublish(
                  CreationDraft(
                    itemType = itemType,
                    name = clean,
                    description = description.trim(),
                    colorCategory = colorCategory,
                    styleCategory = styleCategory,
                    artPreset = artPreset,
                    accentColorHex = selectedAccent.toArgb().toLong() and 0xFFFFFFFFL,
                    bgColorHex = bgColor.toArgb().toLong() and 0xFFFFFFFFL,
                    darkPalette = darkPalette,
                    iconRadiusDp = iconRadiusDp,
                    fontLanguage = fontLanguage,
                    fontResKey = fontResKey,
                    fontSampleText = fontSampleText.trim(),
                    imageBase64 = pickedImageBase64,
                  )
                )
              },
              enabled = !state.isPublishing && !isProcessingImage,
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(54.dp)
                .testTag("studio_publish_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              if (state.isPublishing) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = MaterialTheme.colorScheme.onPrimary,
                  strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
                Text("Publishing to Public Store…")
              } else {
                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Publish Publicly", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }

        // My Published Creations
        if (state.myPublishedCreations.isNotEmpty()) {
          item {
            Spacer(Modifier.height(6.dp))
            Text(
              text = "My Public Creations (${state.myPublishedCreations.size})",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
          }
          items(state.myPublishedCreations, key = { "my_pub_${it.id}" }) { doc ->
            PublishedCreationRow(
              doc = doc,
              onOpen = {
                val type = enumValues<StoreItemType>().firstOrNull { it.name == doc.itemType } ?: StoreItemType.THEME
                onOpenDetail(type, "pub_${doc.id}")
              },
              onDelete = { onDeleteCreation(doc.id, doc.name) },
            )
          }
        }

        item { Spacer(Modifier.height(24.dp)) }
      }
    }
  }
}

@Composable
private fun PublishedCreationRow(
  doc: PublicCreationDoc,
  onOpen: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onOpen),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(doc.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          text = "${doc.itemType.lowercase().replaceFirstChar { it.uppercase() }} • ${doc.downloadsCount} downloads • Public",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(onClick = onDelete) {
        Icon(
          Icons.Rounded.DeleteOutline,
          contentDescription = "Delete ${doc.name}",
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

private suspend fun encodeUriToCompactBase64(context: Context, uri: Uri): String? =
  withContext(Dispatchers.IO) {
    runCatching {
      context.contentResolver.openInputStream(uri)?.use { stream ->
        val original = BitmapFactory.decodeStream(stream) ?: return@use null
        val maxDim = 420
        val scale = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
        val targetW = (original.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (original.height * scale).roundToInt().coerceAtLeast(1)
        val resized = if (scale < 1f) Bitmap.createScaledBitmap(original, targetW, targetH, true) else original

        val out = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 70, out)
        val bytes = out.toByteArray()
        if (resized != original) resized.recycle()
        original.recycle()
        if (bytes.size > 150_000) return@use null
        Base64.encodeToString(bytes, Base64.NO_WRAP)
      }
    }.getOrNull()
  }
