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
import com.example.model.ChocolateTreat

/**
 * Custom Canvas-drawn glossy swirled chocolate treat shaped like 💩.
 */
@Composable
fun ChocolatePoopArtwork(
  treat: ChocolateTreat,
  modifier: Modifier = Modifier,
) {
  val baseColor = Color(treat.baseColor)
  val highlightColor = Color(treat.highlightColor)
  val darkShadow = Color(0xFF281207)
  val toppingColor = treat.toppingColor?.let { Color(it) }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Soft plate/ground shadow
    drawOval(
      color = Color.Black.copy(alpha = 0.16f),
      topLeft = Offset(w * 0.12f, h * 0.85f),
      size = Size(w * 0.76f, h * 0.12f),
    )

    val swirlBrush = Brush.verticalGradient(
      colors = listOf(highlightColor, baseColor, darkShadow),
      startY = h * 0.08f,
      endY = h * 0.92f,
    )

    // Bottom tier
    drawRoundRect(
      brush = swirlBrush,
      topLeft = Offset(w * 0.10f, h * 0.62f),
      size = Size(w * 0.80f, h * 0.27f),
      cornerRadius = CornerRadius(h * 0.14f, h * 0.14f),
    )
    drawRoundRect(
      color = darkShadow.copy(alpha = 0.45f),
      topLeft = Offset(w * 0.10f, h * 0.62f),
      size = Size(w * 0.80f, h * 0.27f),
      cornerRadius = CornerRadius(h * 0.14f, h * 0.14f),
      style = Stroke(width = w * 0.022f),
    )

    // Middle tier
    drawRoundRect(
      brush = swirlBrush,
      topLeft = Offset(w * 0.18f, h * 0.41f),
      size = Size(w * 0.64f, h * 0.25f),
      cornerRadius = CornerRadius(h * 0.13f, h * 0.13f),
    )
    drawRoundRect(
      color = darkShadow.copy(alpha = 0.45f),
      topLeft = Offset(w * 0.18f, h * 0.41f),
      size = Size(w * 0.64f, h * 0.25f),
      cornerRadius = CornerRadius(h * 0.13f, h * 0.13f),
      style = Stroke(width = w * 0.022f),
    )

    // Upper tier
    drawRoundRect(
      brush = swirlBrush,
      topLeft = Offset(w * 0.27f, h * 0.23f),
      size = Size(w * 0.46f, h * 0.22f),
      cornerRadius = CornerRadius(h * 0.11f, h * 0.11f),
    )
    drawRoundRect(
      color = darkShadow.copy(alpha = 0.4f),
      topLeft = Offset(w * 0.27f, h * 0.23f),
      size = Size(w * 0.46f, h * 0.22f),
      cornerRadius = CornerRadius(h * 0.11f, h * 0.11f),
      style = Stroke(width = w * 0.02f),
    )

    // Cute curled chocolate peak at top
    val tipPath = Path().apply {
      moveTo(w * 0.37f, h * 0.25f)
      cubicTo(
        w * 0.39f, h * 0.07f,
        w * 0.56f, h * 0.04f,
        w * 0.58f, h * 0.12f,
      )
      cubicTo(
        w * 0.61f, h * 0.18f,
        w * 0.63f, h * 0.22f,
        w * 0.63f, h * 0.25f,
      )
      close()
    }
    drawPath(path = tipPath, brush = swirlBrush)

    // Glossy chocolate highlights on each coil
    drawOval(
      color = Color.White.copy(alpha = 0.34f),
      topLeft = Offset(w * 0.20f, h * 0.66f),
      size = Size(w * 0.24f, h * 0.06f),
    )
    drawOval(
      color = Color.White.copy(alpha = 0.36f),
      topLeft = Offset(w * 0.26f, h * 0.45f),
      size = Size(w * 0.20f, h * 0.055f),
    )
    drawOval(
      color = Color.White.copy(alpha = 0.38f),
      topLeft = Offset(w * 0.34f, h * 0.27f),
      size = Size(w * 0.14f, h * 0.045f),
    )

    // Optional toppings: white chocolate drizzle / nuts / gold dust
    if (toppingColor != null) {
      drawCircle(color = toppingColor, radius = w * 0.036f, center = Offset(w * 0.32f, h * 0.74f))
      drawCircle(color = toppingColor, radius = w * 0.032f, center = Offset(w * 0.58f, h * 0.72f))
      drawCircle(color = toppingColor, radius = w * 0.035f, center = Offset(w * 0.47f, h * 0.52f))
      drawCircle(color = toppingColor, radius = w * 0.028f, center = Offset(w * 0.65f, h * 0.53f))
      drawCircle(color = toppingColor, radius = w * 0.026f, center = Offset(w * 0.46f, h * 0.33f))
    }

    if (treat.hasGoldenSparkle) {
      val sparkleColor = Color(0xFFFFF3B0)
      drawCircle(color = sparkleColor, radius = w * 0.035f, center = Offset(w * 0.20f, h * 0.30f))
      drawCircle(color = sparkleColor, radius = w * 0.028f, center = Offset(w * 0.79f, h * 0.36f))
      drawCircle(color = sparkleColor, radius = w * 0.025f, center = Offset(w * 0.72f, h * 0.17f))
    }
  }
}
