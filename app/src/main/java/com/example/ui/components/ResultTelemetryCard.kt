package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CalculatorMode
import com.example.domain.EPS
import com.example.domain.GagalKode
import com.example.domain.Hasil
import com.example.domain.MatrixCell
import com.example.domain.Mode2Output
import com.example.domain.SolventType
import com.example.domain.TelemetrySeverity
import com.example.domain.bibitLetter
import com.example.domain.buildZeroBibitWarning
import com.example.domain.estimasiKualitas
import com.example.domain.formatMl
import com.example.domain.formatPercent
import com.example.domain.formatRp
import com.example.domain.formatSignedRp
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlassSubtle
import com.example.ui.theme.GaugeAbsolut
import com.example.ui.theme.GaugeAlkohol
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SemanticAmber
import com.example.ui.theme.SemanticAmberBg
import com.example.ui.theme.SemanticEmerald
import com.example.ui.theme.SemanticEmeraldBg
import com.example.ui.theme.SemanticRose
import com.example.ui.theme.SemanticRoseBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ResultTelemetryCard(
  tier: DensityTier,
  activeMode: CalculatorMode,
  ukuranEffectiveMl: Double?,
  solventType: SolventType,
  hAlkohol: Long,
  activeBibitCount: Int,
  mode1Hasil: Hasil,
  mode1StatusTag: String?,
  mode2Output: Mode2Output,
  selectedMatrixCell: MatrixCell?,
  onCopyClick: () -> Unit,
  onUseMatrixInMode2: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeHasil: Hasil?
  val activeKembalian: Long?
  val statusInfo: Pair<String, TelemetrySeverity>
  val emptyGaugeHint: String?

  when (activeMode) {
    CalculatorMode.MODE_1_TAKARAN -> {
      activeHasil = mode1Hasil
      activeKembalian = null
      emptyGaugeHint = null
      statusInfo = resolveMode1Status(mode1Hasil, mode1StatusTag, ukuranEffectiveMl)
    }

    CalculatorMode.MODE_2_ANGGARAN -> {
      activeHasil = mode2Output.hasil
      activeKembalian = mode2Output.kembalian.takeIf { it > 0L }
      emptyGaugeHint = null
      statusInfo = resolveMode2Status(mode2Output, ukuranEffectiveMl)
    }

    CalculatorMode.MODE_3_TABEL -> {
      activeHasil = selectedMatrixCell?.hasil
      activeKembalian = null
      emptyGaugeHint = if (selectedMatrixCell == null) "Ketuk sel" else null
      statusInfo = if (selectedMatrixCell == null) {
        "Ketuk sel pada tabel untuk melihat rincian" to TelemetrySeverity.Warning
      } else {
        resolveMode3Status(selectedMatrixCell.hasil, ukuranEffectiveMl)
      }
    }
  }

  val sukses = activeHasil as? Hasil.Sukses
  val invariantsOk = if (sukses != null && ukuranEffectiveMl != null) {
    sukses.checkInvariants(ukuranEffectiveMl)
  } else {
    true
  }

  val finalStatus = if (sukses != null && !invariantsOk) {
    "Perhitungan tidak cocok" to TelemetrySeverity.Error
  } else {
    statusInfo
  }

  val canCopy = sukses != null && invariantsOk
  val isError = activeHasil is Hasil.Gagal || !invariantsOk

  val displayBibitCount = if (activeMode == CalculatorMode.MODE_3_TABEL) 1 else activeBibitCount.coerceIn(1, 3)

  val bibitFractions: List<Float> = if (sukses != null && ukuranEffectiveMl != null && ukuranEffectiveMl > 0.0) {
    sukses.perBibit.map { (it.ml / ukuranEffectiveMl).toFloat() }
  } else {
    List(displayBibitCount) { 0f }
  }
  val pelarutFraction: Float? = if (sukses != null && ukuranEffectiveMl != null && ukuranEffectiveMl > 0.0) {
    (sukses.pelarut / ukuranEffectiveMl).toFloat()
  } else {
    null
  }

  val pad = when (tier) {
    DensityTier.XS -> 7.dp
    DensityTier.S -> 8.dp
    DensityTier.M -> 11.dp
    DensityTier.L -> 13.dp
  }

  val pelarutColor = if (solventType == SolventType.ABSOLUT) GaugeAbsolut else GaugeAlkohol
  val pelarutFullLabel = solventType.label
  val pelarutShortLabel = if (solventType == SolventType.ABSOLUT) "Abs" else "Alk"

  DarkGlassCard(
    modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    staggerIndex = 0,
    highlighted = true,
    contentPadding = PaddingValues(pad),
  ) {
    if (tier == DensityTier.XS) {
      TelemetryBarGauge(
        bibitFractions = bibitFractions,
        pelarutFraction = pelarutFraction,
        solventType = solventType,
        isError = isError,
      )
      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Column(modifier = Modifier.weight(0.38f)) {
          Text(
            text = "TOTAL BAYAR",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 8.sp,
            color = TextSecondary,
            letterSpacing = 0.6.sp,
            maxLines = 1,
          )
          Text(
            text = sukses?.let { formatRp(it.total) } ?: "—",
            style = TextStyle(
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              brush = if (canCopy) {
                Brush.linearGradient(listOf(AccentCyan, Color(0xFF70B5FF)))
              } else {
                Brush.linearGradient(listOf(TextSecondary, TextSecondary))
              },
              fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            modifier = Modifier.testTag("result_total_price"),
          )
        }
        StatBoxRow(
          displayBibitCount = displayBibitCount,
          sukses = sukses,
          pelarutLabel = pelarutShortLabel,
          pelarutColor = pelarutColor,
          compact = true,
          modifier = Modifier.weight(0.62f),
        )
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (tier == DensityTier.S) 8.dp else 12.dp),
      ) {
        val gaugeSize = when (tier) {
          DensityTier.XS -> 0.dp
          DensityTier.S -> 56.dp
          DensityTier.M -> 82.dp
          DensityTier.L -> 98.dp
        }
        TelemetryRadialGauge(
          bibitFractions = bibitFractions,
          pelarutFraction = pelarutFraction,
          solventType = solventType,
          bibitPercent = sukses?.persen,
          emptyHint = emptyGaugeHint,
          isError = isError,
          size = gaugeSize,
        )

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(if (tier == DensityTier.S) 4.dp else 6.dp),
        ) {
          if (tier == DensityTier.S) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "TOTAL BAYAR",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = TextSecondary,
                letterSpacing = 0.7.sp,
                maxLines = 1,
              )
              Text(
                text = sukses?.let { formatRp(it.total) } ?: "—",
                style = TextStyle(
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 21.sp,
                  brush = if (canCopy) {
                    Brush.linearGradient(listOf(AccentCyan, Color(0xFF70B5FF)))
                  } else {
                    Brush.linearGradient(listOf(TextSecondary, TextSecondary))
                  },
                  fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
                modifier = Modifier.testTag("result_total_price"),
              )
            }
          } else {
            Column {
              Text(
                text = "TOTAL BAYAR",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = TextSecondary,
                letterSpacing = 0.9.sp,
              )
              Text(
                text = sukses?.let { formatRp(it.total) } ?: "—",
                style = TextStyle(
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = if (tier == DensityTier.M) 26.sp else 30.sp,
                  brush = if (canCopy) {
                    Brush.linearGradient(listOf(AccentCyan, Color(0xFF70B5FF)))
                  } else {
                    Brush.linearGradient(listOf(TextSecondary, TextSecondary))
                  },
                  fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
                modifier = Modifier.testTag("result_total_price"),
              )
            }
          }

          StatBoxRow(
            displayBibitCount = displayBibitCount,
            sukses = sukses,
            pelarutLabel = if (tier == DensityTier.S || displayBibitCount >= 3) pelarutShortLabel else pelarutFullLabel,
            pelarutColor = pelarutColor,
            compact = tier == DensityTier.S || displayBibitCount >= 3,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(if (tier == DensityTier.XS || tier == DensityTier.S) 3.dp else 6.dp))

    // Fixed-height breakdown line (4.5 & 10)
    val breakdownText = if (sukses != null) {
      buildList {
        add("Bibit ${formatRp(sukses.rpBibit)}")
        if (solventType == SolventType.ABSOLUT) {
          add("Absolut ${formatRp(sukses.rpPelarut)}")
        } else if (hAlkohol > 0L) {
          add("Alkohol ${formatRp(sukses.rpPelarut)}")
        }
        add("Botol ${formatRp(sukses.rpBotol)}")
        add("Pembulatan ${formatSignedRp(sukses.pembulatan)}")
        if (activeKembalian != null && activeKembalian > 0L) {
          add("Kembalian ${formatRp(activeKembalian)}")
        }
      }.joinToString(" · ")
    } else {
      "Bibit — · $pelarutFullLabel — · Botol — · Pembulatan —"
    }

    val isSmallTier = tier == DensityTier.XS || tier == DensityTier.S
    Text(
      text = breakdownText,
      fontFamily = JetBrainsMonoFamily,
      fontSize = if (isSmallTier) 10.sp else 11.sp,
      lineHeight = 14.sp,
      color = TextSecondary,
      minLines = if (isSmallTier) 1 else 2,
      maxLines = if (isSmallTier) 1 else 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.testTag("result_breakdown"),
    )

    Spacer(modifier = Modifier.height(if (isSmallTier) 4.dp else 6.dp))

    // Status line + tier-based Copy / Mode 3 actions
    val isCompactCopy = isSmallTier && activeMode != CalculatorMode.MODE_3_TABEL
    if (isCompactCopy) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        StatusPillLine(
          text = finalStatus.first,
          severity = finalStatus.second,
          compact = true,
          modifier = Modifier.weight(1f),
        )
        GradientShiftButton(
          text = if (tier == DensityTier.XS) "" else "Salin",
          onClick = onCopyClick,
          enabled = canCopy,
          height = 32.dp,
          testTag = "copy_recipe_button",
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = "Salin Rincian Racikan",
              tint = if (canCopy) Color(0xFF040A17) else TextMuted,
              modifier = Modifier.size(14.dp),
            )
          },
          modifier = if (tier == DensityTier.XS) Modifier.width(44.dp) else Modifier.width(84.dp),
        )
      }
    } else {
      StatusPillLine(
        text = finalStatus.first,
        severity = finalStatus.second,
        compact = isSmallTier,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(if (isSmallTier) 4.dp else 6.dp))
      if (activeMode == CalculatorMode.MODE_3_TABEL) {
        val btnH = if (isSmallTier) 32.dp else 40.dp
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GlassOutlineButton(
            text = "Salin",
            onClick = onCopyClick,
            enabled = canCopy,
            height = btnH,
            testTag = "copy_recipe_button",
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                tint = if (canCopy) TextPrimary else TextMuted,
                modifier = Modifier.size(15.dp),
              )
            },
            modifier = Modifier.weight(0.40f),
          )
          GradientShiftButton(
            text = "Gunakan di Anggaran",
            onClick = onUseMatrixInMode2,
            enabled = selectedMatrixCell != null,
            height = btnH,
            testTag = "use_matrix_value_button",
            leadingIcon = {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = if (selectedMatrixCell != null) Color(0xFF040A17) else TextMuted,
                modifier = Modifier.size(15.dp),
              )
            },
            modifier = Modifier.weight(0.60f),
          )
        }
      } else {
        GradientShiftButton(
          text = "Salin Rincian Racikan",
          onClick = onCopyClick,
          enabled = canCopy,
          height = if (tier == DensityTier.M) 40.dp else 44.dp,
          testTag = "copy_recipe_button",
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = null,
              tint = if (canCopy) Color(0xFF040A17) else TextMuted,
              modifier = Modifier.size(16.dp),
            )
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun StatBoxRow(
  displayBibitCount: Int,
  sukses: Hasil.Sukses?,
  pelarutLabel: String,
  pelarutColor: Color,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
  ) {
    if (displayBibitCount == 1) {
      val ml = sukses?.bibit
      CompactStatBox(
        label = if (compact) "Bbt" else "Bibit",
        value = ml?.let { if (compact) formatMl(it) else "${formatMl(it)} ml" } ?: "—",
        dotColor = AccentCyan,
        dimmed = ml == null || ml <= EPS,
        compact = compact,
        modifier = Modifier.weight(1f).testTag("result_bibit_ml"),
      )
    } else {
      for (i in 0 until displayBibitCount) {
        val letter = bibitLetter(i).toString()
        val ml = sukses?.perBibit?.getOrNull(i)?.ml
        val label = if (compact || displayBibitCount >= 3) letter else "Bibit $letter"
        val valueStr = ml?.let { if (compact) formatMl(it) else "${formatMl(it)} ml" } ?: "—"
        val tag = if (i == 0) "result_bibit_ml" else "result_bibit_${letter.lowercase()}_ml"
        CompactStatBox(
          label = label,
          value = valueStr,
          dotColor = bibitSlotColor(i),
          dimmed = ml == null || ml <= EPS,
          compact = compact,
          modifier = Modifier.weight(1f).testTag(tag),
        )
      }
    }

    val pelarutMl = sukses?.pelarut
    CompactStatBox(
      label = pelarutLabel,
      value = pelarutMl?.let { if (compact) formatMl(it) else "${formatMl(it)} ml" } ?: "—",
      dotColor = pelarutColor,
      dimmed = pelarutMl == null || pelarutMl <= EPS,
      compact = compact,
      modifier = Modifier.weight(1f).testTag("result_pelarut_ml"),
    )
  }
}

@Composable
private fun CompactStatBox(
  label: String,
  value: String,
  dotColor: Color,
  dimmed: Boolean,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .alpha(if (dimmed) 0.45f else 1f)
      .clip(RoundedCornerShape(10.dp))
      .background(CardGlassSubtle)
      .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
      .padding(horizontal = if (compact) 5.dp else 7.dp, vertical = if (compact) 3.dp else 5.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(dotColor),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontSize = if (compact) 9.sp else 9.5.sp,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.Bold,
      fontSize = if (compact) 11.sp else 12.sp,
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun StatusPillLine(
  text: String,
  severity: TelemetrySeverity,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val (bg, fg, icon) = when (severity) {
    TelemetrySeverity.Valid -> Triple(SemanticEmeraldBg, SemanticEmerald, Icons.Rounded.CheckCircle)
    TelemetrySeverity.Warning -> Triple(SemanticAmberBg, SemanticAmber, Icons.Rounded.WarningAmber)
    TelemetrySeverity.Error -> Triple(SemanticRoseBg, SemanticRose, Icons.Rounded.ErrorOutline)
  }
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(bg)
      .border(1.dp, fg.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
      .padding(horizontal = 9.dp, vertical = if (compact) 4.dp else 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(14.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontSize = if (compact) 10.5.sp else 11.5.sp,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private fun resolveMode1Status(
  hasil: Hasil,
  statusTag: String?,
  ukuran: Double?,
): Pair<String, TelemetrySeverity> = when (hasil) {
  is Hasil.Gagal -> when (hasil.kode) {
    GagalKode.INPUT -> {
      val slotIdx = hasil.slot
      if (slotIdx != null) {
        "Isi harga Bibit ${bibitLetter(slotIdx)}" to TelemetrySeverity.Error
      } else {
        "Isi ukuran botol" to TelemetrySeverity.Error
      }
    }
    GagalKode.HARGA_PELARUT -> "Harga rata-rata bibit harus lebih tinggi dari harga pelarut" to TelemetrySeverity.Error
    else -> "Input tidak valid" to TelemetrySeverity.Error
  }

  is Hasil.Sukses -> {
    val ok = ukuran != null && hasil.checkInvariants(ukuran)
    if (!ok) {
      "Perhitungan tidak cocok" to TelemetrySeverity.Error
    } else {
      val zeroWarning = buildZeroBibitWarning(hasil.perBibit)
      if (zeroWarning != null) {
        zeroWarning to TelemetrySeverity.Warning
      } else {
        val tag = statusTag ?: "Terverifikasi"
        "✓ $tag · Aktual ${formatPercent(hasil.persen)}%" to TelemetrySeverity.Valid
      }
    }
  }
}

private fun resolveMode2Status(
  out: Mode2Output,
  ukuran: Double?,
): Pair<String, TelemetrySeverity> = when (val h = out.hasil) {
  is Hasil.Gagal -> when (h.kode) {
    GagalKode.INPUT -> {
      val slotIdx = h.slot
      if (slotIdx != null) {
        "Isi harga Bibit ${bibitLetter(slotIdx)}" to TelemetrySeverity.Error
      } else if (ukuran == null) {
        "Isi ukuran botol" to TelemetrySeverity.Error
      } else {
        "Isi uang pelanggan yang valid" to TelemetrySeverity.Error
      }
    }
    GagalKode.HARGA_PELARUT -> "Harga rata-rata bibit harus lebih tinggi dari harga pelarut" to TelemetrySeverity.Error
    GagalKode.KURANG -> "Uang belum cukup untuk botol + pelarut. Minimal ${formatRp(h.minimal ?: 0L)}" to TelemetrySeverity.Error
    GagalKode.NOL -> "Dana belum cukup untuk 0,5 ml bibit (minimal ${formatRp(h.minimal ?: 0L)})" to TelemetrySeverity.Warning
    GagalKode.PENUH -> "Melebihi kapasitas botol! Pilih botol lebih besar atau kurangi uang" to TelemetrySeverity.Error
  }

  is Hasil.Sukses -> {
    val ok = ukuran != null && h.checkInvariants(ukuran)
    if (!ok) {
      "Perhitungan tidak cocok" to TelemetrySeverity.Error
    } else {
      val zeroWarning = buildZeroBibitWarning(h.perBibit)
      if (zeroWarning != null) {
        zeroWarning to TelemetrySeverity.Warning
      } else {
        val est = "✓ Muat di botol · Estimasi ${estimasiKualitas(h.persen)} (${formatPercent(h.persen)}%)"
        if (out.kembalian > 0L) "$est · Dibulatkan ${formatRp(out.dibayar)}" to TelemetrySeverity.Valid
        else est to TelemetrySeverity.Valid
      }
    }
  }
}

private fun resolveMode3Status(
  hasil: Hasil,
  ukuran: Double?,
): Pair<String, TelemetrySeverity> = when (hasil) {
  is Hasil.Gagal -> when (hasil.kode) {
    GagalKode.INPUT -> "Isi ukuran botol" to TelemetrySeverity.Error
    GagalKode.HARGA_PELARUT -> "Harga rata-rata bibit harus lebih tinggi dari harga pelarut" to TelemetrySeverity.Error
    GagalKode.KURANG -> "Dana belum cukup untuk pelarut (min ${formatRp(hasil.minimal ?: 0L)})" to TelemetrySeverity.Error
    GagalKode.NOL -> "Dana belum cukup untuk 0,5 ml bibit (min ${formatRp(hasil.minimal ?: 0L)})" to TelemetrySeverity.Warning
    GagalKode.PENUH -> "Melebihi kapasitas botol! Pilih botol lebih besar" to TelemetrySeverity.Error
  }

  is Hasil.Sukses -> {
    val ok = ukuran != null && hasil.checkInvariants(ukuran)
    if (ok) {
      "✓ Muat di botol · Estimasi ${estimasiKualitas(hasil.persen)} (${formatPercent(hasil.persen)}%)" to TelemetrySeverity.Valid
    } else {
      "Perhitungan tidak cocok" to TelemetrySeverity.Error
    }
  }
}
