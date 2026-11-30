package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.BOTTLE_PILLS
import com.example.domain.BUDGET_PILLS
import com.example.domain.GagalKode
import com.example.domain.Hasil
import com.example.domain.MATRIX_AMOUNTS
import com.example.domain.MATRIX_PRICES
import com.example.domain.MatrixCell
import com.example.domain.Mode1Method
import com.example.domain.PERSEN_PILLS
import com.example.domain.PRICE_PILLS
import com.example.domain.PresetQuality
import com.example.domain.RASIO_PILLS
import com.example.domain.SolventType
import com.example.domain.TransactionType
import com.example.domain.bibitLetter
import com.example.domain.calcMode1
import com.example.domain.formatCompactK
import com.example.domain.formatMl
import com.example.domain.formatPercent
import com.example.domain.formatRp
import com.example.domain.hargaRata
import com.example.domain.resolvePresetTargetMl
import com.example.ui.BibitSlotUi
import com.example.ui.CalculatorUiState
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CanvasBottom
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CardGlassSubtle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SemanticAmber
import com.example.ui.theme.SemanticAmberBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun Mode1Panel(
  tier: DensityTier,
  state: CalculatorUiState,
  onTransactionTypeChange: (TransactionType) -> Unit,
  onHargaBotolChange: (String) -> Unit,
  onSelectBibitSlot: (Int) -> Unit,
  onAddBibitSlot: (Int) -> Unit,
  onRemoveBibitSlot: (Int) -> Unit,
  onBibitHargaChange: (Int, String) -> Unit,
  onBibitBagianChange: (Int, String) -> Unit,
  onStepBibitBagian: (Int, Int) -> Unit,
  onPricePillClick: (Long) -> Unit,
  onBottlePillClick: (Double) -> Unit,
  onManualBottleClick: () -> Unit,
  onManualBottleInputChange: (String) -> Unit,
  onSolventTypeChange: (SolventType) -> Unit,
  onOpenHargaBahanSheet: () -> Unit,
  onMethodChange: (Mode1Method) -> Unit,
  onPresetSelect: (PresetQuality) -> Unit,
  onRatioBibitChange: (String) -> Unit,
  onRatioPelarutChange: (String) -> Unit,
  onRasioPillClick: (Double, Double) -> Unit,
  onPersenChange: (String) -> Unit,
  onPersenPillClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val distributeEvenly = tier == DensityTier.M || tier == DensityTier.L

  DarkGlassCard(
    modifier = modifier.fillMaxSize(),
    staggerIndex = 1,
    contentPadding = PaddingValues(tier.cardPadding),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = if (distributeEvenly) {
        Arrangement.SpaceBetween
      } else {
        Arrangement.spacedBy(tier.rowGap)
      },
    ) {
      // 1. [Jenis Transaksi] + [Harga Botol]
      TransactionAndBottlePriceRow(
        tier = tier,
        state = state,
        onTransactionTypeChange = onTransactionTypeChange,
        onHargaBotolChange = onHargaBotolChange,
      )

      ThinDivider(tier)

      // 2-4. Slot Bibit A, B, C
      BibitSlotsColumn(
        tier = tier,
        state = state,
        onSelectBibitSlot = onSelectBibitSlot,
        onAddBibitSlot = onAddBibitSlot,
        onRemoveBibitSlot = onRemoveBibitSlot,
        onBibitHargaChange = onBibitHargaChange,
        onBibitBagianChange = onBibitBagianChange,
        onStepBibitBagian = onStepBibitBagian,
      )

      // 5. Pills Harga Bibit (fills selected slot)
      BibitPricePillsRow(
        tier = tier,
        selectedPrice = state.selectedSlotHargaParsed,
        onPricePillClick = onPricePillClick,
      )

      ThinDivider(tier)

      // 6. UKURAN + pills
      UkuranControlRow(
        tier = tier,
        state = state,
        onBottlePillClick = onBottlePillClick,
        onManualBottleClick = onManualBottleClick,
        onManualBottleInputChange = onManualBottleInputChange,
      )

      // 7. PELARUT + segmented Alkohol/Absolut + edit icon
      PelarutControlRow(
        tier = tier,
        state = state,
        onSolventTypeChange = onSolventTypeChange,
        onOpenHargaBahanSheet = onOpenHargaBahanSheet,
      )

      ThinDivider(tier)

      // 8. Segmented Metode Preset | Rasio | %
      GlassSegmentedControl(
        options = Mode1Method.entries,
        selectedOption = state.mode1Method,
        labelProvider = { it.label },
        onSelect = onMethodChange,
        tagPrefix = "mode1_method",
        height = tier.controlHeight,
      )

      // 9. Area Metode
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .then(
            if (tier == DensityTier.XS || tier == DensityTier.S) {
              Modifier.weight(1f)
            } else {
              Modifier.height(if (tier == DensityTier.M) 86.dp else 98.dp)
            },
          ),
        contentAlignment = Alignment.Center,
      ) {
        when (state.mode1Method) {
          Mode1Method.PRESET -> {
            val ctx = state.buildCtx()
            val allPricesValid = ctx != null && ctx.bibit.all { it.harga > 0L }
            val is50ml = ctx != null && abs(ctx.ukuran - 50.0) < 1e-6

            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                PresetQuality.entries.forEach { quality ->
                  val isSelected = state.presetQuality == quality
                  val preview = if (ctx != null && allPricesValid) {
                    val hRata = hargaRata(ctx.bibit)
                    val target = resolvePresetTargetMl(ctx.ukuran, quality, hRata)
                    calcMode1(ctx, target) as? Hasil.Sukses
                  } else {
                    null
                  }

                  PresetMiniCard(
                    quality = quality,
                    selected = isSelected,
                    preview = preview,
                    compact = tier == DensityTier.XS || tier == DensityTier.S,
                    onClick = { onPresetSelect(quality) },
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight()
                      .testTag("preset_card_${quality.name.lowercase()}"),
                  )
                }
              }

              if (is50ml && allPricesValid) {
                val hRata = hargaRata(ctx.bibit)
                val isOver3000 = hRata > 3000.0
                val ruleText = if (isOver3000) {
                  "High 50ml: ≤Rp3rb=35ml | [Aktif: ≥Rp3,5rb=30ml]"
                } else {
                  "High 50ml: [Aktif: ≤Rp3rb=35ml] | ≥Rp3,5rb=30ml"
                }
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SemanticAmberBg)
                    .border(1.dp, SemanticAmber.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = SemanticAmber,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = ruleText,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.5.sp,
                    color = SemanticAmber,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          Mode1Method.RASIO -> {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.SpaceEvenly,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                FloatingLabelInput(
                  label = "Bibit",
                  value = state.ratioBibitInput,
                  onValueChange = onRatioBibitChange,
                  placeholder = "1",
                  height = tier.controlHeight,
                  testTag = "input_ratio_a",
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = ":",
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 16.sp,
                  color = AccentCyan,
                )
                FloatingLabelInput(
                  label = "Pelarut",
                  value = state.ratioPelarutInput,
                  onValueChange = onRatioPelarutChange,
                  placeholder = "1",
                  height = tier.controlHeight,
                  testTag = "input_ratio_b",
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                RASIO_PILLS.forEachIndexed { idx, (a, b) ->
                  val matched = state.ratioBibitParsed != null &&
                    state.ratioPelarutParsed != null &&
                    abs(state.ratioBibitParsed!! - a) < 1e-6 &&
                    abs(state.ratioPelarutParsed!! - b) < 1e-6
                  CompactPill(
                    text = "${formatMl(a)}:${formatMl(b)}",
                    selected = matched,
                    height = tier.pillHeight,
                    onClick = { onRasioPillClick(a, b) },
                    testTag = "rasio_pill_$idx",
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }

          Mode1Method.PERSEN -> {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.SpaceEvenly,
            ) {
              FloatingLabelInput(
                label = "Persentase Target Bibit (%)",
                value = state.persenInput,
                onValueChange = onPersenChange,
                placeholder = "50",
                suffix = "%",
                height = tier.controlHeight,
                testTag = "input_persen_bibit",
                modifier = Modifier.fillMaxWidth(),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                PERSEN_PILLS.forEach { pct ->
                  val matched = state.persenParsed != null && abs(state.persenParsed!! - pct.toDouble()) < 1e-6
                  CompactPill(
                    text = "$pct%",
                    selected = matched,
                    height = tier.pillHeight,
                    onClick = { onPersenPillClick(pct) },
                    testTag = "persen_pill_$pct",
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun Mode2Panel(
  tier: DensityTier,
  state: CalculatorUiState,
  onTransactionTypeChange: (TransactionType) -> Unit,
  onHargaBotolChange: (String) -> Unit,
  onSelectBibitSlot: (Int) -> Unit,
  onAddBibitSlot: (Int) -> Unit,
  onRemoveBibitSlot: (Int) -> Unit,
  onBibitHargaChange: (Int, String) -> Unit,
  onBibitBagianChange: (Int, String) -> Unit,
  onStepBibitBagian: (Int, Int) -> Unit,
  onPricePillClick: (Long) -> Unit,
  onUangChange: (String) -> Unit,
  onBudgetPillClick: (Long) -> Unit,
  onBottlePillClick: (Double) -> Unit,
  onManualBottleClick: () -> Unit,
  onManualBottleInputChange: (String) -> Unit,
  onSolventTypeChange: (SolventType) -> Unit,
  onOpenHargaBahanSheet: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val distributeEvenly = tier == DensityTier.M || tier == DensityTier.L

  DarkGlassCard(
    modifier = modifier.fillMaxSize(),
    staggerIndex = 1,
    contentPadding = PaddingValues(tier.cardPadding),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = if (distributeEvenly) {
        Arrangement.SpaceBetween
      } else {
        Arrangement.spacedBy(tier.rowGap)
      },
    ) {
      // 1. [Jenis Transaksi] + [Harga Botol]
      TransactionAndBottlePriceRow(
        tier = tier,
        state = state,
        onTransactionTypeChange = onTransactionTypeChange,
        onHargaBotolChange = onHargaBotolChange,
      )

      ThinDivider(tier)

      // 2-4. Slot Bibit A, B, C
      BibitSlotsColumn(
        tier = tier,
        state = state,
        onSelectBibitSlot = onSelectBibitSlot,
        onAddBibitSlot = onAddBibitSlot,
        onRemoveBibitSlot = onRemoveBibitSlot,
        onBibitHargaChange = onBibitHargaChange,
        onBibitBagianChange = onBibitBagianChange,
        onStepBibitBagian = onStepBibitBagian,
      )

      // 5. Pills Harga Bibit
      BibitPricePillsRow(
        tier = tier,
        selectedPrice = state.selectedSlotHargaParsed,
        onPricePillClick = onPricePillClick,
      )

      ThinDivider(tier)

      // 6. Input Uang Pelanggan (full width, large mono)
      FloatingLabelInput(
        label = "Uang Pelanggan",
        value = state.uangKonsumenInput,
        onValueChange = onUangChange,
        placeholder = "40.000",
        prefix = "Rp",
        isRupiah = true,
        height = when (tier) {
          DensityTier.XS -> 30.dp
          DensityTier.S -> 36.dp
          DensityTier.M -> 44.dp
          DensityTier.L -> 48.dp
        },
        testTag = "input_uang_pelanggan",
        modifier = Modifier.fillMaxWidth(),
      )

      // 7. Pills Uang Pelanggan
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        BUDGET_PILLS.forEach { amount ->
          CompactPill(
            text = formatCompactK(amount),
            selected = state.uangKonsumenParsed == amount,
            height = tier.pillHeight,
            onClick = { onBudgetPillClick(amount) },
            testTag = "budget_pill_$amount",
            modifier = Modifier.weight(1f),
          )
        }
      }

      ThinDivider(tier)

      // 8. UKURAN + pills
      UkuranControlRow(
        tier = tier,
        state = state,
        onBottlePillClick = onBottlePillClick,
        onManualBottleClick = onManualBottleClick,
        onManualBottleInputChange = onManualBottleInputChange,
      )

      // 9. PELARUT + segmented + ✎
      PelarutControlRow(
        tier = tier,
        state = state,
        onSolventTypeChange = onSolventTypeChange,
        onOpenHargaBahanSheet = onOpenHargaBahanSheet,
      )
    }
  }
}

@Composable
fun Mode3Panel(
  tier: DensityTier,
  state: CalculatorUiState,
  matrix: List<List<MatrixCell>>,
  onChipClick: () -> Unit,
  onCellTap: (Int, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ukuran = state.ukuranEffectiveMl ?: 30.0
  val summaryText = "Isi Ulang · ${formatMl(ukuran)} ml · ${state.solventType.label} · Bibit tunggal ✎"

  DarkGlassCard(
    modifier = modifier.fillMaxSize(),
    staggerIndex = 1,
    contentPadding = PaddingValues(tier.cardPadding),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(tier.rowGap),
    ) {
      // 1. Read-only summary chip (tapping opens Anggaran tab) + optional Mix amber chip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .height(if (tier == DensityTier.XS) 28.dp else 32.dp)
            .clip(RoundedCornerShape(50))
            .background(AccentCyan.copy(alpha = 0.10f))
            .border(1.dp, AccentCyan.copy(alpha = 0.35f), RoundedCornerShape(50))
            .clickable(onClick = onChipClick)
            .testTag("mode3_summary_chip")
            .padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Text(
            text = summaryText,
            style = MaterialTheme.typography.labelSmall,
            fontSize = if (tier == DensityTier.XS) 9.5.sp else 10.5.sp,
            color = AccentCyan,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (state.isMixActive) {
          Box(
            modifier = Modifier
              .height(if (tier == DensityTier.XS) 28.dp else 32.dp)
              .clip(RoundedCornerShape(50))
              .background(SemanticAmberBg)
              .border(1.dp, SemanticAmber.copy(alpha = 0.45f), RoundedCornerShape(50))
              .testTag("mode3_mix_warning_chip")
              .padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Mix tidak dipakai di tabel",
              style = MaterialTheme.typography.labelSmall,
              fontSize = if (tier == DensityTier.XS) 9.sp else 10.sp,
              color = SemanticAmber,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
            )
          }
        }
      }

      // 2. 7 x 7 grid (1 header row + 6 price rows; 1 header col + 6 amount cols), ZERO scroll
      val selectedCell = state.selectedMatrixCell
      val tableShape = RoundedCornerShape(14.dp)

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .clip(tableShape)
          .background(CanvasBottom.copy(alpha = 0.9f))
          .border(1.dp, CardBorder, tableShape),
      ) {
        // Header row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .weight(0.85f)
            .background(CardGlassElevated),
        ) {
          Box(
            modifier = Modifier
              .weight(1.05f)
              .fillMaxHeight()
              .border(0.5.dp, CardBorder),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Bbt\\Rp",
              style = MaterialTheme.typography.labelSmall,
              fontSize = 10.sp,
              color = TextSecondary,
              fontWeight = FontWeight.Bold,
            )
          }
          MATRIX_AMOUNTS.forEachIndexed { colIdx, amount ->
            val colHighlight = selectedCell?.second == colIdx
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(if (colHighlight) AccentCyan.copy(alpha = 0.16f) else Color.Transparent)
                .border(0.5.dp, CardBorder),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = formatCompactK(amount),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (tier == DensityTier.XS) 10.5.sp else 11.5.sp,
                color = if (colHighlight) AccentCyan else TextPrimary,
              )
            }
          }
        }

        // 6 Data rows
        MATRIX_PRICES.forEachIndexed { rowIdx, price ->
          val rowHighlight = selectedCell?.first == rowIdx
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
          ) {
            Box(
              modifier = Modifier
                .weight(1.05f)
                .fillMaxHeight()
                .background(
                  if (rowHighlight) AccentCyan.copy(alpha = 0.16f) else CardGlassElevated,
                )
                .border(0.5.dp, CardBorder),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = formatCompactK(price),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (tier == DensityTier.XS) 10.5.sp else 11.5.sp,
                color = if (rowHighlight) AccentCyan else TextPrimary,
              )
            }

            matrix[rowIdx].forEachIndexed { colIdx, cell ->
              val isExact = selectedCell == (rowIdx to colIdx)
              val isCrosshair = selectedCell != null &&
                (selectedCell.first == rowIdx || selectedCell.second == colIdx)

              val (cellLabel, labelColor, heatAlpha) = when (val h = cell.hasil) {
                is Hasil.Sukses -> {
                  val heat = ((h.bibit / ukuran.coerceAtLeast(1.0)).coerceIn(0.0, 1.0) * 0.20).toFloat()
                  Triple(formatMl(h.bibit), if (isExact) Color.White else TextPrimary, heat)
                }
                is Hasil.Gagal -> when (h.kode) {
                  GagalKode.PENUH -> Triple("Penuh", SemanticAmber, 0.04f)
                  else -> Triple("—", TextMuted, 0f)
                }
              }

              val bgColor = when {
                isExact -> AccentCyan.copy(alpha = 0.30f)
                isCrosshair -> AccentCyan.copy(alpha = 0.14f)
                else -> AccentCyan.copy(alpha = heatAlpha)
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .testTag("matrix_cell_${rowIdx}_$colIdx")
                  .background(bgColor)
                  .border(
                    width = if (isExact) 1.5.dp else 0.5.dp,
                    color = if (isExact) AccentCyan else CardBorder,
                  )
                  .clickable { onCellTap(rowIdx, colIdx) },
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = cellLabel,
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = if (isExact) FontWeight.Bold else FontWeight.Medium,
                  fontSize = if (cellLabel == "Penuh") 9.5.sp else if (tier == DensityTier.XS) 11.sp else 12.sp,
                  color = labelColor,
                  maxLines = 1,
                  textAlign = TextAlign.Center,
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
private fun TransactionAndBottlePriceRow(
  tier: DensityTier,
  state: CalculatorUiState,
  onTransactionTypeChange: (TransactionType) -> Unit,
  onHargaBotolChange: (String) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    GlassSegmentedControl(
      options = TransactionType.entries,
      selectedOption = state.transactionType,
      labelProvider = { it.label },
      onSelect = onTransactionTypeChange,
      tagPrefix = "tx_type",
      height = tier.controlHeight,
      modifier = Modifier.weight(0.55f),
    )
    FloatingLabelInput(
      label = "Harga Botol",
      value = state.hargaBotolInput,
      onValueChange = onHargaBotolChange,
      placeholder = "10.000",
      prefix = "Rp",
      isRupiah = true,
      enabled = state.transactionType == TransactionType.BOTOL_BARU,
      height = tier.controlHeight,
      testTag = "input_harga_botol",
      modifier = Modifier.weight(0.45f),
    )
  }
}

@Composable
private fun BibitSlotsColumn(
  tier: DensityTier,
  state: CalculatorUiState,
  onSelectBibitSlot: (Int) -> Unit,
  onAddBibitSlot: (Int) -> Unit,
  onRemoveBibitSlot: (Int) -> Unit,
  onBibitHargaChange: (Int, String) -> Unit,
  onBibitBagianChange: (Int, String) -> Unit,
  onStepBibitBagian: (Int, Int) -> Unit,
) {
  val totalBagian = state.totalBagian
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(tier.rowGap),
  ) {
    for (idx in 0 until 3) {
      val slot = state.slots[idx]
      val letter = bibitLetter(idx)
      val slotColor = bibitSlotColor(idx)
      val sharePct = if (!state.isMixActive) {
        "100%"
      } else {
        "${formatPercent((slot.bagianEffective.toDouble() / totalBagian) * 100.0)}%"
      }

      if (idx == 0) {
        ActiveBibitSlotRow(
          index = 0,
          letter = letter,
          slotColor = slotColor,
          slot = slot,
          isSelected = state.selectedBibitIndex == 0,
          isMixActive = state.isMixActive,
          sharePctText = sharePct,
          removable = false,
          height = tier.slotHeight,
          onSelect = { onSelectBibitSlot(0) },
          onHargaChange = { onBibitHargaChange(0, it) },
          onBagianChange = { onBibitBagianChange(0, it) },
          onStepBagian = { onStepBibitBagian(0, it) },
          onRemove = {},
        )
      } else {
        AnimatedContent(
          targetState = slot.active,
          transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
          label = "bibit_slot_$letter",
        ) { isActive ->
          if (isActive) {
            ActiveBibitSlotRow(
              index = idx,
              letter = letter,
              slotColor = slotColor,
              slot = slot,
              isSelected = state.selectedBibitIndex == idx,
              isMixActive = state.isMixActive,
              sharePctText = sharePct,
              removable = true,
              height = tier.slotHeight,
              onSelect = { onSelectBibitSlot(idx) },
              onHargaChange = { onBibitHargaChange(idx, it) },
              onBagianChange = { onBibitBagianChange(idx, it) },
              onStepBagian = { onStepBibitBagian(idx, it) },
              onRemove = { onRemoveBibitSlot(idx) },
            )
          } else {
            val canAdd = idx == 1 || state.slots[1].active
            GhostBibitSlotRow(
              letter = letter,
              enabled = canAdd,
              height = tier.slotHeight,
              onClick = { onAddBibitSlot(idx) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveBibitSlotRow(
  index: Int,
  letter: Char,
  slotColor: Color,
  slot: BibitSlotUi,
  isSelected: Boolean,
  isMixActive: Boolean,
  sharePctText: String,
  removable: Boolean,
  height: Dp,
  onSelect: () -> Unit,
  onHargaChange: (String) -> Unit,
  onBagianChange: (String) -> Unit,
  onStepBagian: (Int) -> Unit,
  onRemove: () -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val visualTransform = remember { ThousandSeparatorVisualTransformation() }
  val isCompact = height <= 32.dp
  val shape = RoundedCornerShape(12.dp)
  val borderColor by animateColorAsState(
    targetValue = if (isSelected) slotColor else CardBorder,
    animationSpec = tween(150),
    label = "slot_border_$letter",
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(height)
      .semantics { contentDescription = "Bibit $letter" }
      .clip(shape)
      .background(if (isSelected) slotColor.copy(alpha = 0.08f) else CardGlassSubtle)
      .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = shape)
      .padding(horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    // Letter badge (tap to select slot)
    val badgeSize = if (isCompact) 20.dp else 24.dp
    Box(
      modifier = Modifier
        .size(badgeSize)
        .clip(CircleShape)
        .background(if (isSelected) slotColor else slotColor.copy(alpha = 0.16f))
        .border(1.dp, slotColor, CircleShape)
        .clickable(onClick = onSelect)
        .testTag("bibit_badge_${letter.lowercaseChar()}"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = letter.toString(),
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (isCompact) 10.sp else 11.sp,
        color = if (isSelected) Color(0xFF040A17) else slotColor,
      )
    }

    // Price per ml input
    Row(
      modifier = Modifier
        .weight(1f)
        .clickable(onClick = onSelect),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Rp",
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (isCompact) 10.5.sp else 12.sp,
        color = slotColor,
      )
      Spacer(modifier = Modifier.width(3.dp))
      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (slot.hargaInput.isEmpty()) {
          Text(
            text = "3.000",
            fontFamily = JetBrainsMonoFamily,
            fontSize = if (isCompact) 12.5.sp else 14.5.sp,
            color = TextMuted,
          )
        }
        BasicTextField(
          value = slot.hargaInput,
          onValueChange = onHargaChange,
          singleLine = true,
          textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isCompact) 12.5.sp else 14.5.sp,
            color = TextPrimary,
            fontFeatureSettings = "tnum",
          ),
          cursorBrush = SolidColor(slotColor),
          visualTransformation = visualTransform,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onSelect() }
            .testTag("input_harga_bibit_${letter.lowercaseChar()}"),
        )
      }
      Text(
        text = "/ml",
        style = MaterialTheme.typography.labelSmall,
        fontSize = if (isCompact) 9.sp else 10.sp,
        color = TextMuted,
      )
    }

    // Bagian stepper: [−] [num] [+]
    val stepperAlpha = if (isMixActive) 1f else 0.36f
    Row(
      modifier = Modifier
        .alpha(stepperAlpha)
        .height(if (isCompact) 22.dp else 26.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(CanvasBottom.copy(alpha = 0.7f))
        .border(1.dp, CardBorder, RoundedCornerShape(8.dp)),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(if (isCompact) 22.dp else 26.dp)
          .clickable(enabled = isMixActive) { onStepBagian(-1) }
          .testTag("bagian_minus_${letter.lowercaseChar()}"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Remove,
          contentDescription = "Kurangi bagian Bibit $letter",
          tint = TextSecondary,
          modifier = Modifier.size(12.dp),
        )
      }
      Box(
        modifier = Modifier.width(if (isCompact) 22.dp else 26.dp),
        contentAlignment = Alignment.Center,
      ) {
        BasicTextField(
          value = if (isMixActive) slot.bagianInput else "1",
          onValueChange = onBagianChange,
          enabled = isMixActive,
          singleLine = true,
          textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isCompact) 11.5.sp else 13.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            fontFeatureSettings = "tnum",
          ),
          cursorBrush = SolidColor(slotColor),
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onSelect() }
            .testTag("input_bagian_${letter.lowercaseChar()}"),
        )
      }
      Box(
        modifier = Modifier
          .size(if (isCompact) 22.dp else 26.dp)
          .clickable(enabled = isMixActive) { onStepBagian(1) }
          .testTag("bagian_plus_${letter.lowercaseChar()}"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = "Tambah bagian Bibit $letter",
          tint = TextSecondary,
          modifier = Modifier.size(12.dp),
        )
      }
    }

    // % share of bibit
    Text(
      text = sharePctText,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = if (isCompact) 10.sp else 11.sp,
      color = if (isMixActive) slotColor else TextMuted,
      textAlign = TextAlign.End,
      maxLines = 1,
      modifier = Modifier
        .width(if (isCompact) 32.dp else 38.dp)
        .testTag("bibit_share_${letter.lowercaseChar()}"),
    )

    // Remove button (B & C only, fixed placeholder width on A for crisp alignment)
    val closeSize = if (isCompact) 20.dp else 22.dp
    if (removable) {
      Box(
        modifier = Modifier
          .size(closeSize)
          .clip(CircleShape)
          .background(CardGlassElevated)
          .clickable(onClick = onRemove)
          .testTag("remove_bibit_${letter.lowercaseChar()}"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Hapus Bibit $letter",
          tint = TextSecondary,
          modifier = Modifier.size(12.dp),
        )
      }
    } else {
      Spacer(modifier = Modifier.width(closeSize))
    }
  }
}

@Composable
private fun GhostBibitSlotRow(
  letter: Char,
  enabled: Boolean,
  height: Dp,
  onClick: () -> Unit,
) {
  val shape = RoundedCornerShape(12.dp)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(height)
      .alpha(if (enabled) 0.78f else 0.35f)
      .clip(shape)
      .background(CardGlassSubtle.copy(alpha = 0.45f))
      .border(1.dp, CardBorder.copy(alpha = 0.7f), shape)
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
      .testTag("add_bibit_${letter.lowercaseChar()}")
      .padding(horizontal = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.Add,
      contentDescription = "Tambah Bibit $letter",
      tint = AccentCyan,
      modifier = Modifier.size(14.dp),
    )
    Text(
      text = "Tambah Bibit $letter (mix)",
      style = MaterialTheme.typography.labelMedium,
      fontSize = if (height <= 32.dp) 11.sp else 12.sp,
      color = TextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun BibitPricePillsRow(
  tier: DensityTier,
  selectedPrice: Long?,
  onPricePillClick: (Long) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    PRICE_PILLS.forEach { price ->
      CompactPill(
        text = formatCompactK(price),
        selected = selectedPrice == price,
        height = tier.pillHeight,
        onClick = { onPricePillClick(price) },
        testTag = "price_pill_$price",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun UkuranControlRow(
  tier: DensityTier,
  state: CalculatorUiState,
  onBottlePillClick: (Double) -> Unit,
  onManualBottleClick: () -> Unit,
  onManualBottleInputChange: (String) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = "UKURAN",
      style = MaterialTheme.typography.labelSmall,
      fontSize = 9.5.sp,
      letterSpacing = 0.6.sp,
      color = TextMuted,
      maxLines = 1,
      modifier = Modifier.width(44.dp),
    )
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      BOTTLE_PILLS.forEach { sizeMl ->
        val sizeInt = sizeMl.toInt()
        val isMatch = !state.isManualBottle &&
          state.ukuranRawParsed != null &&
          abs(state.ukuranRawParsed!! - sizeMl) < 1e-6
        CompactPill(
          text = "$sizeInt",
          selected = isMatch,
          height = tier.pillHeight,
          onClick = { onBottlePillClick(sizeMl) },
          testTag = "bottle_pill_$sizeInt",
          modifier = Modifier.weight(1f),
        )
      }
      InlineManualPill(
        isEditing = state.isManualBottle,
        value = state.ukuranInput,
        onValueChange = onManualBottleInputChange,
        onActivate = onManualBottleClick,
        isDecimal = true,
        placeholder = "ml",
        height = tier.pillHeight,
        pillTestTag = "bottle_pill_manual",
        inputTestTag = "input_manual_bottle",
        modifier = Modifier.weight(1.35f),
      )
    }
  }
}

@Composable
private fun PelarutControlRow(
  tier: DensityTier,
  state: CalculatorUiState,
  onSolventTypeChange: (SolventType) -> Unit,
  onOpenHargaBahanSheet: () -> Unit,
) {
  val hAlk = state.hargaAlkoholParsed
  val hAbs = state.hargaAbsolutParsed
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = "PELARUT",
      style = MaterialTheme.typography.labelSmall,
      fontSize = 9.5.sp,
      letterSpacing = 0.6.sp,
      color = TextMuted,
      maxLines = 1,
      modifier = Modifier.width(44.dp),
    )
    GlassSegmentedControl(
      options = SolventType.entries,
      selectedOption = state.solventType,
      labelProvider = { type ->
        val price = if (type == SolventType.ABSOLUT) hAbs else hAlk
        if (tier == DensityTier.XS) {
          "${type.label} · ${formatRp(price)}"
        } else {
          "${type.label} · ${formatRp(price)}/ml"
        }
      },
      onSelect = onSolventTypeChange,
      tagPrefix = "solvent_type",
      height = tier.controlHeight,
      modifier = Modifier.weight(1f),
    )
    Box(
      modifier = Modifier
        .size(tier.controlHeight)
        .clip(RoundedCornerShape(10.dp))
        .background(CardGlassSubtle)
        .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
        .clickable(onClick = onOpenHargaBahanSheet)
        .testTag("solvent_caption_button"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Edit,
        contentDescription = "Ubah harga bahan pelarut",
        tint = AccentCyan,
        modifier = Modifier.size(14.dp),
      )
    }
  }
}

@Composable
private fun PresetMiniCard(
  quality: PresetQuality,
  selected: Boolean,
  preview: Hasil.Sukses?,
  compact: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor by animateColorAsState(
    targetValue = if (selected) AccentCyan.copy(alpha = 0.16f) else CardGlassSubtle,
    animationSpec = tween(150),
    label = "preset_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) AccentCyan else CardBorder,
    animationSpec = tween(150),
    label = "preset_border",
  )

  val shape = RoundedCornerShape(12.dp)
  Column(
    modifier = modifier
      .clip(shape)
      .background(bgColor)
      .border(1.dp, borderColor, shape)
      .semantics { this.selected = selected }
      .clickable(role = Role.RadioButton, onClick = onClick)
      .padding(horizontal = 8.dp, vertical = if (compact) 4.dp else 6.dp),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.Start,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = quality.title,
        style = MaterialTheme.typography.labelLarge,
        fontSize = if (compact) 11.sp else 12.5.sp,
        color = if (selected) AccentCyan else TextPrimary,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = quality.ratioLabel,
        fontFamily = JetBrainsMonoFamily,
        fontSize = 9.5.sp,
        color = TextSecondary,
      )
    }

    Column {
      Text(
        text = preview?.let { "${formatMl(it.bibit)} ml" } ?: "—",
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (compact) 11.5.sp else 13.5.sp,
        color = TextPrimary,
        maxLines = 1,
      )
      Text(
        text = preview?.let { formatRp(it.total) } ?: "—",
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (compact) 10.sp else 11.sp,
        color = if (selected) AccentCyan else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
