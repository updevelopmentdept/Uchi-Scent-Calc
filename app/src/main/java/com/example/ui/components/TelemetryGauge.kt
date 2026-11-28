package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.formatPercent
import com.example.ui.theme.AccentCobalt
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.GaugeAbsolut
import com.example.ui.theme.GaugeTrack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SemanticRose
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TelemetryRadialGauge(
  bibitPercent: Double?,
  hasAbsolut: Boolean,
  emptyHint: String? = null,
  isError: Boolean = false,
  size: Dp = 128.dp,
  modifier: Modifier = Modifier,
) {
  val targetFraction = if (bibitPercent != null) {
    (bibitPercent / 100.0).toFloat().coerceIn(0f, 1f)
  } else {
    0f
  }

  val animatedFraction by animateFloatAsState(
    targetValue = targetFraction,
    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
    label = "gauge_bibit_fraction",
  )

  val absolutTarget = if (bibitPercent != null && hasAbsolut && !isError) 1f else 0f
  val animatedAbsolutAlpha by animateFloatAsState(
    targetValue = absolutTarget,
    animationSpec = tween(durationMillis = 240),
    label = "gauge_absolut_alpha",
  )

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = 11.dp.toPx()
      val glowStrokePx = 18.dp.toPx()
      val inset = glowStrokePx / 2f
      val arcSize = Size(
        width = this.size.width - inset * 2f,
        height = this.size.height - inset * 2f,
      )
      val topLeft = Offset(inset, inset)
      val startAngle = 135f
      val totalSweep = 270f

      // Base track
      drawArc(
        color = GaugeTrack,
        startAngle = startAngle,
        sweepAngle = totalSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )

      // Absolut segment (full remaining arc behind bibit)
      if (animatedAbsolutAlpha > 0.01f) {
        drawArc(
          color = GaugeAbsolut.copy(alpha = 0.85f * animatedAbsolutAlpha),
          startAngle = startAngle,
          sweepAngle = totalSweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
      }

      // Bibit segment
      val bibitSweep = totalSweep * animatedFraction
      if (bibitSweep > 0.5f) {
        val activeBrush = if (isError) {
          Brush.linearGradient(
            colors = listOf(SemanticRose, SemanticRose.copy(alpha = 0.75f)),
            start = Offset(0f, this.size.height),
            end = Offset(this.size.width, 0f),
          )
        } else {
          Brush.linearGradient(
            colors = listOf(AccentCyan, AccentCobalt),
            start = Offset(0f, this.size.height),
            end = Offset(this.size.width, 0f),
          )
        }

        // Soft ambient glow behind bibit arc
        drawArc(
          color = (if (isError) SemanticRose else AccentCyan).copy(alpha = 0.16f),
          startAngle = startAngle,
          sweepAngle = bibitSweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = glowStrokePx, cap = StrokeCap.Round),
        )

        // Foreground crisp arc
        drawArc(
          brush = activeBrush,
          startAngle = startAngle,
          sweepAngle = bibitSweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
      }
    }

    Column(
      modifier = Modifier.padding(horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      when {
        emptyHint != null -> {
          Text(
            text = emptyHint,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
          )
        }

        bibitPercent == null -> {
          Text(
            text = "—",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = TextSecondary,
          )
        }

        else -> {
          Text(
            text = "${formatPercent(bibitPercent)}%",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = if (isError) SemanticRose else TextPrimary,
            style = MaterialTheme.typography.displayMedium.copy(
              fontSize = 22.sp,
              fontFeatureSettings = "tnum",
            ),
          )
          Text(
            text = "BIBIT",
            style = MaterialTheme.typography.labelSmall,
            color = if (isError) SemanticRose else AccentCyan,
            letterSpacing = 1.2.sp,
          )
        }
      }
    }
  }
}
