package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.StoreItemType
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.SuccessGreen

@Composable
fun TypeSelectorBar(
  selectedType: StoreItemType,
  onTypeSelected: (StoreItemType) -> Unit,
  modifier: Modifier = Modifier,
  testTagPrefix: String = "type",
) {
  val types = listOf(StoreItemType.THEME, StoreItemType.FONT, StoreItemType.WALLPAPER)
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      types.forEach { type ->
        val isSelected = type == selectedType
        val bgColor by animateColorAsState(
          targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
          animationSpec = spring(),
          label = "typeChipBg",
        )
        val textColor by animateColorAsState(
          targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          animationSpec = spring(),
          label = "typeChipText",
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable { onTypeSelected(type) }
            .testTag("${testTagPrefix}_${type.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = type.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun StoreActionButton(
  isDownloaded: Boolean,
  isApplied: Boolean,
  downloadProgress: Float?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  testTag: String = "action_button",
) {
  val height = if (compact) 40.dp else 48.dp
  if (downloadProgress != null) {
    Surface(
      modifier = modifier
        .height(height)
        .clip(RoundedCornerShape(14.dp)),
      color = MaterialTheme.colorScheme.primaryContainer,
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "${(downloadProgress * 100).toInt()}%",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
          progress = { downloadProgress },
          modifier = Modifier
            .width(64.dp)
            .height(4.dp)
            .clip(CircleShape),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
        )
      }
    }
  } else {
    val containerColor = when {
      isApplied -> SuccessGreen.copy(alpha = 0.16f)
      isDownloaded -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.primary
    }
    val contentColor = when {
      isApplied -> SuccessGreen
      isDownloaded -> MaterialTheme.colorScheme.onSecondary
      else -> MaterialTheme.colorScheme.onPrimary
    }
    Button(
      onClick = onClick,
      modifier = modifier
        .minimumInteractiveComponentSize()
        .height(height)
        .testTag(testTag),
      shape = RoundedCornerShape(14.dp),
      contentPadding = PaddingValues(horizontal = if (compact) 14.dp else 20.dp, vertical = 0.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = containerColor,
        contentColor = contentColor,
      ),
    ) {
      Icon(
        imageVector = if (isApplied || isDownloaded) Icons.Rounded.Check else Icons.Rounded.Download,
        contentDescription = null,
        modifier = Modifier.size(if (compact) 16.dp else 18.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = when {
          isApplied -> "Applied"
          isDownloaded -> "Apply"
          else -> "Download"
        },
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
  val reducedMotion = LocalReducedMotion.current
  val baseColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
  val highlightColor = MaterialTheme.colorScheme.surfaceContainerHigh

  val brush = if (reducedMotion) {
    Brush.linearGradient(listOf(baseColor, baseColor))
  } else {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
      initialValue = 0f,
      targetValue = 900f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 1100, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
      label = "shimmerTranslate",
    )
    Brush.linearGradient(
      colors = listOf(baseColor, highlightColor, baseColor),
      start = Offset(translate - 300f, 0f),
      end = Offset(translate, 300f),
    )
  }

  Box(modifier = modifier.background(brush))
}

@Composable
fun ShowcaseSkeletonLoader(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    ShimmerBox(
      modifier = Modifier
        .fillMaxWidth()
        .height(340.dp)
        .clip(RoundedCornerShape(28.dp)),
    )
    ShimmerBox(
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .clip(RoundedCornerShape(18.dp)),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      repeat(2) {
        ShimmerBox(
          modifier = Modifier
            .weight(1f)
            .height(170.dp)
            .clip(RoundedCornerShape(20.dp)),
        )
      }
    }
  }
}

@Composable
fun EmptyOrErrorCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(52.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(26.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
          onClick = onAction,
          modifier = Modifier.minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(actionLabel)
        }
      }
    }
  }
}
