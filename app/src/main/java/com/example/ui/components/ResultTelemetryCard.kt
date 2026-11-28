package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CalculatorMode
import com.example.domain.MatrixCell
import com.example.domain.Mode1Result
import com.example.domain.Mode2Result
import com.example.domain.TelemetrySeverity
import com.example.domain.formatMl
import com.example.domain.formatPercent
import com.example.domain.formatRp
import com.example.ui.theme.AccentCobalt
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlassSubtle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SemanticAmber
import com.example.ui.theme.SemanticAmberBg
import com.example.ui.theme.SemanticEmerald
import com.example.ui.theme.SemanticEmeraldBg
import com.example.ui.theme.SemanticRose
import com.example.ui.theme.SemanticRoseBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ResultTelemetryCard(
  activeMode: CalculatorMode,
  mode1Result: Mode1Result,
  mode2Result: Mode2Result,
  selectedMatrixCell: MatrixCell?,
  checkBottle: Boolean,
  canCopy: Boolean,
  onCopyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  DarkGlassCard(
    modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    staggerIndex = 0,
    highlighted = true,
  ) {
    when (activeMode) {
      CalculatorMode.MODE_1_TAKARAN -> Mode1TelemetryBody(mode1Result)
      CalculatorMode.MODE_2_ANGGARAN -> Mode2TelemetryBody(mode2Result, checkBottle)
      CalculatorMode.MODE_3_TABEL -> Mode3TelemetryBody(selectedMatrixCell)
    }

    Spacer(modifier = Modifier.height(14.dp))

    GradientShiftButton(
      text = "Salin Rincian Racikan",
      onClick = onCopyClick,
      enabled = canCopy,
      testTag = "copy_recipe_button",
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.ContentCopy,
          contentDescription = null,
          tint = if (canCopy) Color(0xFF040A17) else TextSecondary,
          modifier = Modifier.size(18.dp),
        )
      },
    )
  }
}

@Composable
private fun Mode1TelemetryBody(result: Mode1Result) {
  val totalStr = result.totalBayar?.let { formatRp(it) } ?: "—"
  val bibitStr = result.mlBibit?.let { "${formatMl(it)} ml" } ?: "—"
  val absolutStr = result.mlAbsolut?.let { "${formatMl(it)} ml" } ?: "—"
  val compStr = if (result.isValid && result.persentaseAktual != null) {
    val pctText = "${formatPercent(result.persentaseAktual)}%"
    if (result.ratioDisplay != null) "${result.ratioDisplay} · $pctText" else pctText
  } else {
    "—"
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TelemetryRadialGauge(
      bibitPercent = if (result.isValid) result.persentaseAktual else null,
      hasAbsolut = result.isValid,
      isError = !result.isValid,
      size = 120.dp,
    )

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = "TOTAL BAYAR",
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        letterSpacing = 1.sp,
      )
      Text(
        text = totalStr,
        style = TextStyle(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 28.sp,
          brush = if (result.isValid) {
            Brush.linearGradient(listOf(AccentCyan, Color(0xFF70B5FF)))
          } else {
            Brush.linearGradient(listOf(TextSecondary, TextSecondary))
          },
          fontFeatureSettings = "tnum",
        ),
        modifier = Modifier.testTag("result_total_price"),
      )

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MetricPill(
          label = "Bibit",
          value = bibitStr,
          accent = AccentCyan,
          modifier = Modifier.weight(1f).testTag("result_bibit_ml"),
        )
        MetricPill(
          label = "Absolut",
          value = absolutStr,
          accent = TextSecondary,
          modifier = Modifier.weight(1f).testTag("result_absolut_ml"),
        )
      }
    }
  }

  Spacer(modifier = Modifier.height(14.dp))
  HorizontalDivider(color = CardBorder)
  Spacer(modifier = Modifier.height(12.dp))

  BreakdownRow("Rasio / Komposisi", compStr)
  BreakdownRow("Harga Bibit", result.hargaBibit?.let { formatRp(it) } ?: "—")
  BreakdownRow("Harga Botol", formatRp(result.hargaBotol))
  BreakdownRow("Total", totalStr, highlight = true)

  Spacer(modifier = Modifier.height(10.dp))

  if (result.errorMessage != null) {
    StatusBanner(
      text = result.errorMessage,
      severity = TelemetrySeverity.Error,
    )
  } else if (result.verifiedMix) {
    StatusBanner(
      text = "✓ Terverifikasi: Bibit + Absolut = Ukuran Botol",
      severity = TelemetrySeverity.Valid,
    )
  } else {
    StatusBanner(
      text = "Komposisi belum sesuai ukuran botol",
      severity = TelemetrySeverity.Error,
    )
  }
}

@Composable
private fun Mode2TelemetryBody(
  result: Mode2Result,
  checkBottle: Boolean,
) {
  val totalStr = result.totalBayar?.let { formatRp(it) } ?: "—"
  val bibitStr = result.mlBibitFinal?.let { "${formatMl(it)} ml" } ?: "—"
  val absolutStr = if (checkBottle && result.mlAbsolut != null && !result.exceedsCapacity) {
    "${formatMl(result.mlAbsolut)} ml"
  } else {
    "—"
  }
  val emptyHint = when {
    !checkBottle -> "Pilih ukuran botol"
    result.exceedsCapacity -> "Melebihi botol"
    else -> null
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    TelemetryRadialGauge(
      bibitPercent = if (checkBottle && !result.exceedsCapacity && result.hasResult) result.persentase else null,
      hasAbsolut = checkBottle && result.fitsInBottle,
      emptyHint = if (result.hasResult && result.mlBibitFinal != 0.0) emptyHint else null,
      isError = result.exceedsCapacity || result.statusSeverity == TelemetrySeverity.Error,
      size = 120.dp,
    )

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = "TOTAL BAYAR",
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        letterSpacing = 1.sp,
      )
      Text(
        text = totalStr,
        style = TextStyle(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 28.sp,
          brush = if (result.hasResult && result.statusSeverity != TelemetrySeverity.Error) {
            Brush.linearGradient(listOf(AccentCyan, Color(0xFF70B5FF)))
          } else {
            Brush.linearGradient(listOf(TextSecondary, TextSecondary))
          },
          fontFeatureSettings = "tnum",
        ),
        modifier = Modifier.testTag("result_total_price"),
      )

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MetricPill(
          label = "Bibit",
          value = bibitStr,
          accent = AccentCyan,
          modifier = Modifier.weight(1f).testTag("result_bibit_ml"),
        )
        MetricPill(
          label = "Absolut",
          value = absolutStr,
          accent = TextSecondary,
          modifier = Modifier.weight(1f).testTag("result_absolut_ml"),
        )
      }
    }
  }

  Spacer(modifier = Modifier.height(14.dp))
  HorizontalDivider(color = CardBorder)
  Spacer(modifier = Modifier.height(12.dp))

  if (checkBottle && result.estimasiKualitas != null && result.persentase != null) {
    BreakdownRow(
      "Estimasi Kualitas",
      "Estimasi ${result.estimasiKualitas} (${formatPercent(result.persentase)}%)",
    )
  }
  BreakdownRow("Harga Bibit", result.hargaBibit?.let { formatRp(it) } ?: "—")
  BreakdownRow("Harga Botol", formatRp(result.hargaBotol))
  BreakdownRow("Total", totalStr, highlight = true)
  BreakdownRow("Sisa Uang", result.sisaUang?.let { formatRp(it) } ?: "—")

  if (result.statusMessage != null) {
    Spacer(modifier = Modifier.height(10.dp))
    StatusBanner(
      text = result.statusMessage,
      severity = result.statusSeverity,
    )
  }

  if (checkBottle && result.fitsInBottle && result.verifiedMix) {
    Spacer(modifier = Modifier.height(8.dp))
    StatusBanner(
      text = "✓ Terverifikasi: Bibit + Absolut = Ukuran Botol",
      severity = TelemetrySeverity.Valid,
    )
  }
}

@Composable
private fun Mode3TelemetryBody(cell: MatrixCell?) {
  AnimatedContent(
    targetState = cell,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "mode3_telemetry",
  ) { selected ->
    if (selected == null) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(CardGlassSubtle)
          .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
          .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.TouchApp,
          contentDescription = null,
          tint = AccentCyan,
          modifier = Modifier.size(32.dp),
        )
        Column {
          Text(
            text = "Ketuk sel pada tabel",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Pilih kombinasi harga bibit dan uang pelanggan di bawah untuk melihat rincian cepat.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    } else {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "SEL TERPILIH (ISI ULANG)",
              style = MaterialTheme.typography.labelSmall,
              color = AccentCyan,
              letterSpacing = 1.sp,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = formatRp(selected.hargaBibit),
              style = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                brush = Brush.linearGradient(listOf(AccentCyan, Color(0xFF70B5FF))),
                fontFeatureSettings = "tnum",
              ),
            )
          }
          MetricPill(
            label = "Takaran Bibit",
            value = "${formatMl(selected.mlBibit)} ml",
            accent = AccentCyan,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = CardBorder)
        Spacer(modifier = Modifier.height(10.dp))

        BreakdownRow("Uang Pelanggan", formatRp(selected.uangPelanggan))
        BreakdownRow("Harga Bibit / ml", formatRp(selected.hargaBibitPerMl))
        BreakdownRow("Harga Bibit", formatRp(selected.hargaBibit))
        BreakdownRow("Sisa Uang", formatRp(selected.sisaUang))
      }
    }
  }
}

@Composable
private fun MetricPill(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(CardGlassSubtle)
      .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
      .padding(horizontal = 10.dp, vertical = 8.dp),
  ) {
    Text(
      text = label.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = TextSecondary,
      letterSpacing = 0.6.sp,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      color = accent,
    )
  }
}

@Composable
private fun BreakdownRow(
  label: String,
  value: String,
  highlight: Boolean = false,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = if (highlight) TextPrimary else TextSecondary,
      fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
      fontSize = if (highlight) 15.sp else 14.sp,
      color = if (highlight) AccentCyan else TextPrimary,
    )
  }
}

@Composable
fun StatusBanner(
  text: String,
  severity: TelemetrySeverity,
  modifier: Modifier = Modifier,
) {
  val (bg, fg, icon) = when (severity) {
    TelemetrySeverity.Valid -> Triple(SemanticEmeraldBg, SemanticEmerald, Icons.Rounded.CheckCircle)
    TelemetrySeverity.Warning -> Triple(SemanticAmberBg, SemanticAmber, Icons.Rounded.WarningAmber)
    TelemetrySeverity.Error -> Triple(SemanticRoseBg, SemanticRose, Icons.Rounded.ErrorOutline)
  }

  val shape = RoundedCornerShape(12.dp)
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(shape)
      .background(bg)
      .border(1.dp, fg.copy(alpha = 0.45f), shape)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = fg,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
