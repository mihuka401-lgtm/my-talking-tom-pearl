package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PearlAmber

/**
 * Custom Canvas glass bottle for "Молочко Тома Перла".
 */
@Composable
fun MilkBottleArtwork(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Soft shadow
    drawOval(
      color = Color.Black.copy(alpha = 0.14f),
      topLeft = Offset(w * 0.20f, h * 0.88f),
      size = Size(w * 0.60f, h * 0.10f),
    )

    // Bottle silhouette
    val bottlePath = Path().apply {
      moveTo(w * 0.38f, h * 0.18f)
      lineTo(w * 0.62f, h * 0.18f)
      lineTo(w * 0.64f, h * 0.30f)
      cubicTo(w * 0.74f, h * 0.38f, w * 0.76f, h * 0.44f, w * 0.76f, h * 0.50f)
      lineTo(w * 0.76f, h * 0.84f)
      cubicTo(w * 0.76f, h * 0.90f, w * 0.70f, h * 0.92f, w * 0.64f, h * 0.92f)
      lineTo(w * 0.36f, h * 0.92f)
      cubicTo(w * 0.30f, h * 0.92f, w * 0.24f, h * 0.90f, w * 0.24f, h * 0.84f)
      lineTo(w * 0.24f, h * 0.50f)
      cubicTo(w * 0.24f, h * 0.44f, w * 0.26f, h * 0.38f, w * 0.36f, h * 0.30f)
      close()
    }

    // Glass container tint
    drawPath(
      path = bottlePath,
      color = Color(0xFFE3F2FD),
    )

    // Creamy white milk inside bottle
    val milkPath = Path().apply {
      moveTo(w * 0.26f, h * 0.42f)
      lineTo(w * 0.74f, h * 0.42f)
      lineTo(w * 0.74f, h * 0.84f)
      cubicTo(w * 0.74f, h * 0.88f, w * 0.68f, h * 0.90f, w * 0.62f, h * 0.90f)
      lineTo(w * 0.38f, h * 0.90f)
      cubicTo(w * 0.32f, h * 0.90f, w * 0.26f, h * 0.88f, w * 0.26f, h * 0.84f)
      close()
    }
    drawPath(
      path = milkPath,
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFF8EC)),
        startY = h * 0.42f,
        endY = h * 0.90f,
      ),
    )

    // Bottle outline
    drawPath(
      path = bottlePath,
      color = Color(0xFF90CAF9),
      style = Stroke(width = 2.5.dp.toPx()),
    )

    // Blue & Pearl Cap
    drawRoundRect(
      color = Color(0xFF1E88E5),
      topLeft = Offset(w * 0.35f, h * 0.08f),
      size = Size(w * 0.30f, h * 0.12f),
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
    )

    // Label band with golden pearl emblem
    drawRoundRect(
      color = Color(0xFF42A5F5),
      topLeft = Offset(w * 0.25f, h * 0.55f),
      size = Size(w * 0.50f, h * 0.22f),
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
    )
    drawCircle(
      color = PearlAmber,
      radius = w * 0.085f,
      center = Offset(w * 0.50f, h * 0.66f),
    )
    drawCircle(
      color = Color.White,
      radius = w * 0.035f,
      center = Offset(w * 0.48f, h * 0.64f),
    )

    // Glass glare highlight
    drawLine(
      color = Color.White.copy(alpha = 0.75f),
      start = Offset(w * 0.33f, h * 0.46f),
      end = Offset(w * 0.33f, h * 0.80f),
      strokeWidth = 3.dp.toPx(),
    )
  }
}
