package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ThemeItem
import com.example.model.WallpaperArtPreset
import kotlin.math.cos
import kotlin.math.sin

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap

@Composable
fun WallpaperArtwork(
  @DrawableRes drawableResId: Int?,
  artPreset: WallpaperArtPreset,
  primaryColor: Color,
  secondaryColor: Color,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  imageBase64: String? = null,
) {
  val decodedBitmap = remember(imageBase64) {
    if (imageBase64.isNullOrBlank()) null
    else runCatching {
      val bytes = Base64.decode(imageBase64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
  }

  if (decodedBitmap != null) {
    Image(
      bitmap = decodedBitmap,
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else if (drawableResId != null) {
    Image(
      painter = painterResource(id = drawableResId),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    Canvas(modifier = modifier) {
      val w = size.width
      val h = size.height
      when (artPreset) {
        WallpaperArtPreset.AURORA_GLASS, WallpaperArtPreset.VIOLET_NEBULA -> {
          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(secondaryColor, primaryColor.copy(alpha = 0.65f), Color(0xFF0A0B14)),
              start = Offset.Zero,
              end = Offset(w, h),
            )
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(primaryColor.copy(alpha = 0.75f), Color.Transparent),
              center = Offset(w * 0.25f, h * 0.3f),
              radius = w * 0.75f,
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.25f, h * 0.3f),
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0xFF22D3EE).copy(alpha = 0.5f), Color.Transparent),
              center = Offset(w * 0.8f, h * 0.68f),
              radius = w * 0.6f,
            ),
            radius = w * 0.6f,
            center = Offset(w * 0.8f, h * 0.68f),
          )
        }

        WallpaperArtPreset.CRIMSON_DUNES, WallpaperArtPreset.COBALT_TIDE -> {
          drawRect(
            brush = Brush.verticalGradient(listOf(secondaryColor, primaryColor.copy(alpha = 0.7f)))
          )
          for (layer in 0..3) {
            val yBase = h * (0.28f + layer * 0.16f)
            val path = Path().apply {
              moveTo(0f, h)
              lineTo(0f, yBase)
              cubicTo(
                w * 0.35f, yBase - h * 0.12f,
                w * 0.65f, yBase + h * 0.12f,
                w, yBase - h * 0.04f,
              )
              lineTo(w, h)
              close()
            }
            drawPath(
              path = path,
              color = if (layer % 2 == 0) primaryColor.copy(alpha = 0.45f + layer * 0.12f)
              else secondaryColor.copy(alpha = 0.55f + layer * 0.1f),
            )
          }
        }

        WallpaperArtPreset.BAUHAUS_ARCHES -> {
          drawRect(secondaryColor)
          drawRoundRect(
            color = primaryColor.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.14f, h * 0.18f),
            size = Size(w * 0.72f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.36f, w * 0.36f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = w * 0.17f,
            center = Offset(w * 0.5f, h * 0.4f),
          )
          drawRect(
            color = secondaryColor.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.25f, h * 0.62f),
            size = Size(w * 0.5f, h * 0.12f),
          )
        }

        WallpaperArtPreset.SYNTHWAVE_GRID -> {
          drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF0A0618), secondaryColor, primaryColor.copy(alpha = 0.4f)))
          )
          drawCircle(
            brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), primaryColor)),
            radius = w * 0.26f,
            center = Offset(w * 0.5f, h * 0.42f),
          )
          val horizon = h * 0.56f
          drawRect(color = Color(0xFF0A0618).copy(alpha = 0.72f), topLeft = Offset(0f, horizon), size = Size(w, h - horizon))
          for (i in 1..7) {
            val y = horizon + (h - horizon) * (i / 7f) * (i / 7f)
            drawLine(primaryColor.copy(alpha = 0.65f), Offset(0f, y), Offset(w, y), strokeWidth = 2f)
          }
          for (i in -4..4) {
            drawLine(
              primaryColor.copy(alpha = 0.45f),
              Offset(w * 0.5f + i * w * 0.06f, horizon),
              Offset(w * 0.5f + i * w * 0.25f, h),
              strokeWidth = 2f,
            )
          }
        }

        WallpaperArtPreset.EMERALD_CONTOURS -> {
          drawRect(secondaryColor)
          for (i in 1..6) {
            val r = w * (0.22f + i * 0.16f)
            drawCircle(
              color = primaryColor.copy(alpha = (0.48f - i * 0.05f).coerceAtLeast(0.12f)),
              radius = r,
              center = Offset(w * 0.75f, h * 0.32f),
              style = Stroke(width = 3.5f),
            )
            drawCircle(
              color = primaryColor.copy(alpha = (0.4f - i * 0.04f).coerceAtLeast(0.1f)),
              radius = r * 0.85f,
              center = Offset(w * 0.2f, h * 0.78f),
              style = Stroke(width = 3f),
            )
          }
        }

        WallpaperArtPreset.PEACH_ORBS, WallpaperArtPreset.CLOUD_DREAM -> {
          drawRect(
            brush = Brush.linearGradient(listOf(secondaryColor, Color.White.copy(alpha = 0.7f), primaryColor.copy(alpha = 0.25f)))
          )
          drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, primaryColor.copy(alpha = 0.72f)), center = Offset(w * 0.32f, h * 0.32f), radius = w * 0.36f),
            radius = w * 0.32f,
            center = Offset(w * 0.35f, h * 0.35f),
          )
          drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, primaryColor.copy(alpha = 0.55f)), center = Offset(w * 0.7f, h * 0.62f), radius = w * 0.28f),
            radius = w * 0.24f,
            center = Offset(w * 0.72f, h * 0.64f),
          )
        }

        WallpaperArtPreset.STARLIGHT_PEAKS -> {
          drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF070B1E), secondaryColor, primaryColor.copy(alpha = 0.45f)))
          )
          val stars = listOf(0.15f to 0.16f, 0.42f to 0.11f, 0.78f to 0.2f, 0.26f to 0.32f, 0.64f to 0.28f, 0.85f to 0.38f)
          stars.forEachIndexed { idx, (sx, sy) ->
            drawCircle(Color.White.copy(alpha = 0.75f), radius = if (idx % 2 == 0) 3.5f else 2f, center = Offset(w * sx, h * sy))
          }
          val peak1 = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.72f)
            lineTo(w * 0.35f, h * 0.48f)
            lineTo(w * 0.72f, h * 0.76f)
            lineTo(w, h * 0.58f)
            lineTo(w, h)
            close()
          }
          drawPath(peak1, color = Color(0xFF0B0E1D).copy(alpha = 0.85f))
        }

        WallpaperArtPreset.SAKURA_BLOOM -> {
          drawRect(
            brush = Brush.verticalGradient(listOf(secondaryColor, primaryColor.copy(alpha = 0.25f), Color.White))
          )
          for (i in 0..11) {
            val angle = i * 0.55f
            val cx = w * (0.18f + (i * 0.17f) % 0.7f)
            val cy = h * (0.14f + (i * 0.13f) % 0.72f)
            drawCircle(
              color = primaryColor.copy(alpha = 0.32f),
              radius = w * (0.045f + (i % 3) * 0.015f),
              center = Offset(cx + cos(angle) * 14f, cy + sin(angle) * 14f),
            )
          }
        }

        WallpaperArtPreset.OBSIDIAN_PRISM, WallpaperArtPreset.MECHA_HUD -> {
          drawRect(Color(0xFF07080D))
          val facet = Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.48f)
            lineTo(w * 0.5f, h * 0.82f)
            lineTo(w * 0.14f, h * 0.48f)
            close()
          }
          drawPath(
            facet,
            brush = Brush.linearGradient(listOf(primaryColor.copy(alpha = 0.5f), secondaryColor.copy(alpha = 0.3f))),
          )
          drawPath(facet, color = primaryColor.copy(alpha = 0.8f), style = Stroke(width = 3f))
          drawLine(primaryColor.copy(alpha = 0.35f), Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.82f), strokeWidth = 2f)
        }

        WallpaperArtPreset.SILK_RIBBONS, WallpaperArtPreset.BOTANICAL_MIST, WallpaperArtPreset.NEON_SKYLINE -> {
          drawRect(
            brush = Brush.linearGradient(listOf(secondaryColor, primaryColor.copy(alpha = 0.6f)))
          )
          drawCircle(
            color = primaryColor.copy(alpha = 0.35f),
            radius = w * 0.45f,
            center = Offset(w * 0.65f, h * 0.4f),
          )
        }
      }
    }
  }
}

@Composable
fun PhoneThemePreview(
  theme: ThemeItem,
  modifier: Modifier = Modifier,
  showLockScreenMode: Boolean = false,
  compact: Boolean = false,
) {
  val palette = theme.palette
  val outerRadius = if (compact) 22.dp else 30.dp
  val innerRadius = if (compact) 18.dp else 25.dp

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(outerRadius))
      .background(if (palette.isDark) Color(0xFF1A1D28) else Color(0xFFE2E0EC))
      .border(1.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(outerRadius))
      .padding(if (compact) 5.dp else 7.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(RoundedCornerShape(innerRadius))
        .background(palette.background),
    ) {
      WallpaperArtwork(
        drawableResId = theme.wallpaperDrawableRes,
        artPreset = theme.artPreset,
        primaryColor = palette.accent,
        secondaryColor = palette.background,
        contentDescription = "${theme.name} phone preview",
        modifier = Modifier.fillMaxSize(),
        imageBase64 = theme.imageBase64,
      )

      // Subtle readability veil matching light/dark theme polarity
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            if (palette.isDark) Color.Black.copy(alpha = 0.22f)
            else Color.White.copy(alpha = 0.12f)
          )
      )

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = if (compact) 8.dp else 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Status Bar + Camera Pill
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "9:41",
            fontSize = if (compact) 9.sp else 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.onSurface,
          )
          Box(
            modifier = Modifier
              .width(if (compact) 28.dp else 44.dp)
              .height(if (compact) 8.dp else 12.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.78f)),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = palette.onSurface, modifier = Modifier.size(if (compact) 9.dp else 12.dp))
            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = palette.onSurface, modifier = Modifier.size(if (compact) 9.dp else 12.dp))
            Icon(Icons.Rounded.BatteryFull, contentDescription = null, tint = palette.onSurface, modifier = Modifier.size(if (compact) 9.dp else 12.dp))
          }
        }

        if (showLockScreenMode) {
          // Lock Screen Clock & Date
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Friday, Dec 4",
              fontSize = if (compact) 10.sp else 13.sp,
              fontWeight = FontWeight.Medium,
              color = palette.onSurface.copy(alpha = 0.85f),
            )
            Text(
              text = "09:41",
              fontSize = if (compact) 34.sp else 54.sp,
              fontWeight = FontWeight.Bold,
              color = palette.onSurface,
              letterSpacing = (-1.5).sp,
            )
            Spacer(Modifier.height(10.dp))
            Surface(
              color = palette.surface.copy(alpha = 0.86f),
              shape = RoundedCornerShape(16.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(palette.accent),
                )
                Text(
                  text = "${theme.name} Pack Active",
                  fontSize = if (compact) 9.sp else 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = palette.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          Spacer(Modifier.weight(1f))
          // Lock screen bottom shortcuts
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            MiniThemeIcon(Icons.Rounded.WbSunny, palette.surface.copy(alpha = 0.8f), palette.accent, 28.dp, theme.iconRadiusDp.dp)
            MiniThemeIcon(Icons.Rounded.CameraAlt, palette.surface.copy(alpha = 0.8f), palette.accent, 28.dp, theme.iconRadiusDp.dp)
          }
        } else {
          // Home Screen Widget + App Icons + Dock
          Column(verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp)) {
            Surface(
              color = palette.surface.copy(alpha = 0.88f),
              shape = RoundedCornerShape(if (compact) 14.dp else 20.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(if (compact) 10.dp else 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "09:41",
                    fontSize = if (compact) 18.sp else 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.onSurface,
                  )
                  Text(
                    text = "22° Sunny • ${theme.styleCategory.label}",
                    fontSize = if (compact) 8.sp else 11.sp,
                    color = palette.onSurface.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Box(
                  modifier = Modifier
                    .size(if (compact) 26.dp else 36.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.18f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(if (compact) 15.dp else 20.dp),
                  )
                }
              }
            }

            val iconSize: Dp = if (compact) 28.dp else 40.dp
            val iconShapeRadius: Dp = if (compact) (theme.iconRadiusDp * 0.65f).dp else theme.iconRadiusDp.dp
            val icons = listOf(
              Icons.Rounded.PhotoLibrary to palette.accent,
              Icons.Rounded.MusicNote to palette.secondaryAccent,
              Icons.Rounded.CalendarToday to palette.accent,
              Icons.Rounded.Settings to palette.secondaryAccent,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              icons.forEach { (vec, tint) ->
                MiniThemeIcon(vec, palette.surface.copy(alpha = 0.9f), tint, iconSize, iconShapeRadius)
              }
            }

            if (!compact) {
              val row2 = listOf(
                Icons.Rounded.Explore to palette.secondaryAccent,
                Icons.Rounded.WbSunny to palette.accent,
                Icons.Rounded.ChatBubble to palette.accent,
                Icons.Rounded.CameraAlt to palette.secondaryAccent,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                row2.forEach { (vec, tint) ->
                  MiniThemeIcon(vec, palette.surface.copy(alpha = 0.9f), tint, iconSize, iconShapeRadius)
                }
              }
            }
          }

          // Floating Dock
          Surface(
            color = palette.surface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(if (compact) 14.dp else 20.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            val dockIconSize = if (compact) 24.dp else 34.dp
            val dockRadius = if (compact) (theme.iconRadiusDp * 0.6f).dp else (theme.iconRadiusDp * 0.85f).dp
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 6.dp else 9.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              listOf(Icons.Rounded.Call, Icons.Rounded.ChatBubble, Icons.Rounded.Explore, Icons.Rounded.CameraAlt).forEachIndexed { idx, icon ->
                MiniThemeIcon(
                  icon = icon,
                  bg = if (idx % 2 == 0) palette.accent else palette.secondaryAccent,
                  fg = Color.White,
                  size = dockIconSize,
                  radius = dockRadius,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MiniThemeIcon(
  icon: ImageVector,
  bg: Color,
  fg: Color,
  size: Dp,
  radius: Dp,
) {
  Box(
    modifier = Modifier
      .size(size)
      .clip(RoundedCornerShape(radius))
      .background(bg),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(size * 0.54f),
    )
  }
}
