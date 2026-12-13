package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.TileSize

@Composable
fun MetroTiltTile(
  tileId: String,
  title: String,
  size: TileSize,
  baseColor: Color,
  tileOpacity: Float,
  maxTiltDegrees: Float,
  isParallaxMode: Boolean,
  showGlassSheen: Boolean,
  isEditingThis: Boolean,
  isAnyEditing: Boolean,
  onTap: () -> Unit,
  onLongPress: () -> Unit,
  onResize: () -> Unit,
  onUnpin: () -> Unit,
  onMovePrev: () -> Unit,
  onMoveNext: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val density = LocalDensity.current.density

  var tileSizePx by remember { mutableStateOf(IntSize(1, 1)) }
  var isPressed by remember { mutableStateOf(false) }
  var targetRotX by remember { mutableFloatStateOf(0f) }
  var targetRotY by remember { mutableFloatStateOf(0f) }

  val animRotX by
    animateFloatAsState(
      targetValue = if (isPressed) targetRotX else 0f,
      animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
      label = "tileRotX",
    )
  val animRotY by
    animateFloatAsState(
      targetValue = if (isPressed) targetRotY else 0f,
      animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
      label = "tileRotY",
    )

  val targetScale =
    when {
      isEditingThis -> 1.03f
      isAnyEditing -> 0.93f
      isPressed -> 0.955f
      else -> 1f
    }
  val animScale by
    animateFloatAsState(
      targetValue = targetScale,
      animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
      label = "tileScale",
    )
  val animAlpha by
    animateFloatAsState(
      targetValue = if (isAnyEditing && !isEditingThis) 0.56f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMedium),
      label = "tileAlpha",
    )

  val effectiveBackground =
    if (isParallaxMode) baseColor.copy(alpha = tileOpacity) else baseColor

  val glassBrush =
    remember(isParallaxMode, showGlassSheen) {
      if (showGlassSheen || isParallaxMode) {
        Brush.linearGradient(
          colors =
            listOf(
              Color.White.copy(alpha = if (isParallaxMode) 0.20f else 0.13f),
              Color.Transparent,
              Color.Black.copy(alpha = if (isParallaxMode) 0.16f else 0.10f),
            )
        )
      } else {
        null
      }
    }

  Box(
    modifier =
      modifier
        .zIndex(if (isEditingThis) 10f else if (isPressed) 5f else 0f)
        .onSizeChanged { tileSizePx = it }
        .graphicsLayer {
          rotationX = animRotX
          rotationY = animRotY
          scaleX = animScale
          scaleY = animScale
          alpha = animAlpha
          cameraDistance = 14f * density
        }
        .testTag("tile_$tileId")
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .clip(RectangleShape)
          .background(effectiveBackground)
          .then(if (glassBrush != null) Modifier.background(glassBrush) else Modifier)
          .then(
            if (isPressed) Modifier.background(Color.White.copy(alpha = 0.09f))
            else Modifier
          )
          .then(
            when {
              isEditingThis -> Modifier.border(BorderStroke(2.dp, Color.White))
              isParallaxMode -> Modifier.border(BorderStroke(0.6.dp, Color.White.copy(alpha = 0.30f)))
              showGlassSheen -> Modifier.border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.16f)))
              else -> Modifier
            }
          )
          .pointerInput(tileId, maxTiltDegrees) {
            detectTapGestures(
              onPress = { offset ->
                isPressed = true
                val w = tileSizePx.width.coerceAtLeast(1).toFloat()
                val h = tileSizePx.height.coerceAtLeast(1).toFloat()
                val normX = ((offset.x / w) - 0.5f) * 2f // -1 (left) to +1 (right)
                val normY = ((offset.y / h) - 0.5f) * 2f // -1 (top) to +1 (bottom)
                // Pressing top pushes top inward (positive rotX); pressing right pushes right inward (positive rotY)
                targetRotX = -normY * maxTiltDegrees
                targetRotY = normX * maxTiltDegrees
                tryAwaitRelease()
                isPressed = false
              },
              onLongPress = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongPress()
              },
              onTap = { onTap() },
            )
          },
      content = content,
    )

    if (isEditingThis) {
      // Unpin button (top-right)
      IconButton(
        onClick = onUnpin,
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = Color.Black.copy(alpha = 0.88f),
            contentColor = Color.White,
          ),
        modifier =
          Modifier.align(Alignment.TopEnd)
            .offset(x = 6.dp, y = (-6).dp)
            .size(36.dp)
            .border(1.5.dp, Color.White, CircleShape)
            .testTag("unpin_$tileId"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Unpin $title",
          modifier = Modifier.size(18.dp),
        )
      }

      // Resize button (bottom-right)
      IconButton(
        onClick = onResize,
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = Color.Black.copy(alpha = 0.88f),
            contentColor = Color.White,
          ),
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .offset(x = 6.dp, y = 6.dp)
            .size(36.dp)
            .border(1.5.dp, Color.White, CircleShape)
            .testTag("resize_$tileId"),
      ) {
        Icon(
          imageVector = Icons.Filled.AspectRatio,
          contentDescription = "Resize $title (${size.label})",
          modifier = Modifier.size(18.dp),
        )
      }

      // Move earlier / later controls on Medium and Wide tiles (or compact top-left for Small)
      if (size != TileSize.SMALL) {
        IconButton(
          onClick = onMovePrev,
          colors =
            IconButtonDefaults.iconButtonColors(
              containerColor = Color.Black.copy(alpha = 0.85f),
              contentColor = Color.White,
            ),
          modifier =
            Modifier.align(Alignment.TopStart)
              .offset(x = (-6).dp, y = (-6).dp)
              .size(32.dp)
              .border(1.dp, Color.White, CircleShape),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = "Move $title earlier",
            modifier = Modifier.size(18.dp),
          )
        }

        IconButton(
          onClick = onMoveNext,
          colors =
            IconButtonDefaults.iconButtonColors(
              containerColor = Color.Black.copy(alpha = 0.85f),
              contentColor = Color.White,
            ),
          modifier =
            Modifier.align(Alignment.BottomStart)
              .offset(x = (-6).dp, y = 6.dp)
              .size(32.dp)
              .border(1.dp, Color.White, CircleShape),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Move $title later",
            modifier = Modifier.size(18.dp),
          )
        }
      } else {
        IconButton(
          onClick = onMovePrev,
          colors =
            IconButtonDefaults.iconButtonColors(
              containerColor = Color.Black.copy(alpha = 0.85f),
              contentColor = Color.White,
            ),
          modifier =
            Modifier.align(Alignment.TopStart)
              .offset(x = (-6).dp, y = (-6).dp)
              .size(28.dp)
              .border(1.dp, Color.White, CircleShape)
              .padding(0.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = "Move $title earlier",
            modifier = Modifier.size(15.dp),
          )
        }
      }
    }
  }
}
