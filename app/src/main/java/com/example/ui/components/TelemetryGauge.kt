package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SolventType
import com.example.domain.formatPercent
import com.example.ui.theme.AccentCobalt
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.BibitBTeal
import com.example.ui.theme.BibitCChampagne
import com.example.ui.theme.GaugeAbsolut
import com.example.ui.theme.GaugeAlkohol
import com.example.ui.theme.GaugeTrack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SemanticRose
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun bibitSlotColor(index: Int) = when (index) {
  0 -> AccentCyan
  1 -> BibitBTeal
  else -> BibitCChampagne
}

@Composable
fun TelemetryRadialGauge(
  bibitFractions: List<Float>,
  pelarutFraction: Float?,
  solventType: SolventType,
  bibitPercent: Double?,
  emptyHint: String? = null,
  isError: Boolean = false,
  size: Dp = 96.dp,
  modifier: Modifier = Modifier,
) {
  val fA by animateFloatAsState(
    targetValue = (bibitFractions.getOrNull(0) ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
    label = "gauge_bibit_a",
  )
  val fB by animateFloatAsState(
    targetValue = (bibitFractions.getOrNull(1) ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
    label = "gauge_bibit_b",
  )
  val fC by animateFloatAsState(
    targetValue = (bibitFractions.getOrNull(2) ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
    label = "gauge_bibit_c",
  )
  val fPelarut by animateFloatAsState(
    targetValue = (pelarutFraction ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
    label = "gauge_pelarut",
  )

  val isSingleBibit = bibitFractions.size <= 1
  val pelarutColor = if (solventType == SolventType.ABSOLUT) GaugeAbsolut else GaugeAlkohol

  val strokeWidthDp = when {
    size <= 68.dp -> 7.dp
    size <= 90.dp -> 9.dp
    else -> 11.dp
  }

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = strokeWidthDp.toPx()
      val glowStrokePx = strokePx * 1.55f
      val inset = glowStrokePx / 2f
      val arcSize = Size(
        width = (this.size.width - inset * 2f).coerceAtLeast(1f),
        height = (this.size.height - inset * 2f).coerceAtLeast(1f),
      )
      val topLeft = Offset(inset, inset)
      val startAngle = 135f
      val totalSweep = 270f

      // Track
      drawArc(
        color = GaugeTrack,
        startAngle = startAngle,
        sweepAngle = totalSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )

      if (!isError) {
        val sweepA = totalSweep * fA
        val sweepB = totalSweep * fB
        val sweepC = totalSweep * fC
        val sweepPelarut = totalSweep * fPelarut

        // Pelarut segment at the end of the arc
        if (sweepPelarut > 0.5f) {
          drawArc(
            color = pelarutColor,
            startAngle = startAngle + sweepA + sweepB + sweepC,
            sweepAngle = sweepPelarut,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
          )
        }

        // Bibit C
        if (sweepC > 0.5f) {
          drawArc(
            color = BibitCChampagne,
            startAngle = startAngle + sweepA + sweepB,
            sweepAngle = sweepC,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
          )
        }

        // Bibit B
        if (sweepB > 0.5f) {
          drawArc(
            color = BibitBTeal,
            startAngle = startAngle + sweepA,
            sweepAngle = sweepB,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
          )
        }

        // Bibit A (gradient cyan -> cobalt if single bibit, solid AccentCyan if mix)
        if (sweepA > 0.5f) {
          drawArc(
            color = AccentCyan.copy(alpha = 0.16f),
            startAngle = startAngle,
            sweepAngle = sweepA,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = glowStrokePx, cap = StrokeCap.Round),
          )
          if (isSingleBibit) {
            val singleBrush = Brush.linearGradient(
              colors = listOf(AccentCyan, AccentCobalt),
              start = Offset(0f, this.size.height),
              end = Offset(this.size.width, 0f),
            )
            drawArc(
              brush = singleBrush,
              startAngle = startAngle,
              sweepAngle = sweepA,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          } else {
            drawArc(
              color = AccentCyan,
              startAngle = startAngle,
              sweepAngle = sweepA,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }
        }
      }
    }

    Column(
      modifier = Modifier.padding(horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      when {
        emptyHint != null -> {
          Text(
            text = emptyHint,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 12.sp,
          )
        }

        bibitPercent == null || isError -> {
          Text(
            text = "—",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (size <= 68.dp) 15.sp else 20.sp,
            color = if (isError) SemanticRose else TextSecondary,
          )
        }

        else -> {
          Text(
            text = "${formatPercent(bibitPercent)}%",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = when {
              size <= 68.dp -> 13.5.sp
              size <= 90.dp -> 18.sp
              else -> 21.sp
            },
            color = TextPrimary,
          )
          if (size > 68.dp) {
            Text(
              text = "BIBIT",
              style = MaterialTheme.typography.labelSmall,
              fontSize = 9.sp,
              color = AccentCyan,
              letterSpacing = 1.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
fun TelemetryBarGauge(
  bibitFractions: List<Float>,
  pelarutFraction: Float?,
  solventType: SolventType,
  isError: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val fA by animateFloatAsState(
    targetValue = (bibitFractions.getOrNull(0) ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220),
    label = "bar_bibit_a",
  )
  val fB by animateFloatAsState(
    targetValue = (bibitFractions.getOrNull(1) ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220),
    label = "bar_bibit_b",
  )
  val fC by animateFloatAsState(
    targetValue = (bibitFractions.getOrNull(2) ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220),
    label = "bar_bibit_c",
  )
  val fPelarut by animateFloatAsState(
    targetValue = (pelarutFraction ?: 0f).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 220),
    label = "bar_pelarut",
  )

  val isSingleBibit = bibitFractions.size <= 1
  val pelarutColor = if (solventType == SolventType.ABSOLUT) GaugeAbsolut else GaugeAlkohol

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(8.dp)
      .clip(RoundedCornerShape(50))
      .background(GaugeTrack),
  ) {
    if (!isError) {
      val w = size.width
      val h = size.height
      val wA = w * fA
      val wB = w * fB
      val wC = w * fC
      val wP = w * fPelarut
      if (wA > 0f) {
        if (isSingleBibit) {
          drawRoundRect(
            brush = Brush.horizontalGradient(listOf(AccentCyan, AccentCobalt)),
            topLeft = Offset.Zero,
            size = Size(wA, h),
            cornerRadius = CornerRadius(h / 2f, h / 2f),
          )
        } else {
          drawRoundRect(
            color = AccentCyan,
            topLeft = Offset.Zero,
            size = Size(wA, h),
            cornerRadius = CornerRadius(h / 2f, h / 2f),
          )
        }
      }
      if (wB > 0f) {
        drawRect(
          color = BibitBTeal,
          topLeft = Offset(wA, 0f),
          size = Size(wB, h),
        )
      }
      if (wC > 0f) {
        drawRect(
          color = BibitCChampagne,
          topLeft = Offset(wA + wB, 0f),
          size = Size(wC, h),
        )
      }
      if (wP > 0f) {
        drawRect(
          color = pelarutColor,
          topLeft = Offset(wA + wB + wC, 0f),
          size = Size(wP, h),
        )
      }
    }
  }
}
