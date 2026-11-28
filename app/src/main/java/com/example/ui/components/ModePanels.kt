package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.BOTTLE_PILLS
import com.example.domain.BUDGET_PILLS
import com.example.domain.MATRIX_AMOUNTS
import com.example.domain.MATRIX_PRICES
import com.example.domain.MatrixCell
import com.example.domain.Mode1Method
import com.example.domain.PRICE_PILLS
import com.example.domain.PresetQuality
import com.example.domain.TransactionType
import com.example.domain.formatMl
import com.example.domain.formatRp
import com.example.domain.formatThousands
import com.example.domain.resolvePresetBibitMl
import com.example.domain.roundRupiah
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalInputsCard(
  state: CalculatorUiState,
  onTransactionTypeChange: (TransactionType) -> Unit,
  onHargaBotolChange: (String) -> Unit,
  onHargaBibitChange: (String) -> Unit,
  onPricePillClick: (Long) -> Unit,
  onBottlePillClick: (Double) -> Unit,
  onManualBottleClick: () -> Unit,
  onManualBottleInputChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  DarkGlassCard(
    modifier = modifier,
    staggerIndex = 1,
  ) {
    SectionHeader(
      icon = Icons.Rounded.Tune,
      title = "Pengaturan Dasar",
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Jenis Transaksi",
      style = MaterialTheme.typography.labelMedium,
      color = TextSecondary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    GlassSegmentedControl(
      options = TransactionType.entries,
      selectedOption = state.transactionType,
      labelProvider = {
        if (it == TransactionType.ISI_ULANG) "Isi Ulang" else "Botol Baru"
      },
      onSelect = onTransactionTypeChange,
      tagPrefix = "tx_type",
    )

    AnimatedVisibility(
      visible = state.transactionType == TransactionType.BOTOL_BARU,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      Column {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Harga Botol (Rp)",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        TelemetryNumberInput(
          value = state.hargaBotolInput,
          onValueChange = onHargaBotolChange,
          placeholder = "10.000",
          prefix = "Rp",
          isRupiah = true,
          testTag = "input_harga_botol",
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "Harga Bibit per ml (Rp)",
      style = MaterialTheme.typography.labelMedium,
      color = TextSecondary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    TelemetryNumberInput(
      value = state.hargaBibitInput,
      onValueChange = onHargaBibitChange,
      placeholder = "3.000",
      prefix = "Rp",
      suffix = "/ ml",
      isRupiah = true,
      testTag = "input_harga_bibit",
    )
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PRICE_PILLS.forEach { price ->
        SelectionPill(
          text = formatThousands(price),
          selected = state.hargaBibitParsed == price,
          onClick = { onPricePillClick(price) },
          testTag = "price_pill_$price",
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "Ukuran Botol (ml)",
      style = MaterialTheme.typography.labelMedium,
      color = TextSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      BOTTLE_PILLS.forEach { sizeMl ->
        val sizeInt = sizeMl.toInt()
        val isMatch = !state.isManualBottle &&
          state.ukuranParsed != null &&
          abs(state.ukuranParsed!! - sizeMl) < 1e-6
        SelectionPill(
          text = "$sizeInt ml",
          selected = isMatch,
          onClick = { onBottlePillClick(sizeMl) },
          testTag = "bottle_pill_$sizeInt",
        )
      }
      SelectionPill(
        text = "Manual",
        selected = state.isManualBottle,
        onClick = onManualBottleClick,
        testTag = "bottle_pill_manual",
      )
    }

    AnimatedVisibility(
      visible = state.isManualBottle,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      Column {
        Spacer(modifier = Modifier.height(10.dp))
        TelemetryNumberInput(
          value = state.ukuranInput,
          onValueChange = onManualBottleInputChange,
          placeholder = "Contoh: 60",
          suffix = "ml",
          isRupiah = false,
          testTag = "input_manual_bottle",
        )
      }
    }
  }
}

@Composable
fun Mode1Panel(
  state: CalculatorUiState,
  onMethodChange: (Mode1Method) -> Unit,
  onPresetSelect: (PresetQuality) -> Unit,
  onRatioBibitChange: (String) -> Unit,
  onRatioPelarutChange: (String) -> Unit,
  onPersenChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  DarkGlassCard(
    modifier = modifier,
    staggerIndex = 2,
  ) {
    SectionHeader(
      icon = Icons.Rounded.Science,
      title = "Mode 1 · Takaran & Harga",
    )

    Spacer(modifier = Modifier.height(12.dp))

    GlassSegmentedControl(
      options = Mode1Method.entries,
      selectedOption = state.mode1Method,
      labelProvider = {
        when (it) {
          Mode1Method.PRESET -> "Preset"
          Mode1Method.RASIO -> "Rasio a : b"
          Mode1Method.PERSEN -> "Persen %"
        }
      },
      onSelect = onMethodChange,
      tagPrefix = "mode1_method",
    )

    Spacer(modifier = Modifier.height(14.dp))

    when (state.mode1Method) {
      Mode1Method.PRESET -> {
        val ukuran = state.ukuranParsed
        val hargaBibit = state.hargaBibitParsed
        val hargaBotol = state.hargaBotolParsed
        val is50ml = ukuran != null && abs(ukuran - 50.0) < 1e-6

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          PresetQuality.entries.forEach { quality ->
            val isSelected = state.presetQuality == quality
            val previewBibit = if (ukuran != null && ukuran > 0.0 && hargaBibit != null && hargaBibit > 0L) {
              resolvePresetBibitMl(ukuran, quality, hargaBibit)
            } else {
              null
            }
            val previewTotal = if (previewBibit != null && hargaBibit != null && hargaBotol != null && hargaBotol >= 0L) {
              roundRupiah(previewBibit * hargaBibit.toDouble()) + hargaBotol
            } else {
              null
            }

            PresetQualityCard(
              quality = quality,
              selected = isSelected,
              previewBibitMl = previewBibit,
              previewTotalRp = previewTotal,
              onClick = { onPresetSelect(quality) },
              modifier = Modifier.testTag("preset_card_${quality.name.lowercase()}"),
            )
          }
        }

        AnimatedVisibility(visible = is50ml) {
          val isHighTier = (hargaBibit ?: 0L) > 3000L
          val activeRuleText = if (isHighTier) "Aktif: ≥ Rp3.500 = 30 ml" else "Aktif: ≤ Rp3.000 = 35 ml"
          Column {
            Spacer(modifier = Modifier.height(12.dp))
            val shape = RoundedCornerShape(14.dp)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(SemanticAmberBg)
                .border(1.dp, SemanticAmber.copy(alpha = 0.5f), shape)
                .padding(12.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = SemanticAmber,
                modifier = Modifier.size(18.dp),
              )
              Column {
                Text(
                  text = "Aturan High 50ml: Bibit ≤ Rp3.000 = 35ml | ≥ Rp3.500 = 30ml",
                  style = MaterialTheme.typography.labelMedium,
                  color = SemanticAmber,
                  fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = activeRuleText,
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                )
              }
            }
          }
        }
      }

      Mode1Method.RASIO -> {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Bibit (a)",
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            TelemetryNumberInput(
              value = state.ratioBibitInput,
              onValueChange = onRatioBibitChange,
              placeholder = "1",
              testTag = "input_ratio_a",
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Pelarut (b)",
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            TelemetryNumberInput(
              value = state.ratioPelarutInput,
              onValueChange = onRatioPelarutChange,
              placeholder = "1",
              testTag = "input_ratio_b",
            )
          }
        }
      }

      Mode1Method.PERSEN -> {
        Text(
          text = "Persentase Bibit (%)",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        TelemetryNumberInput(
          value = state.persenInput,
          onValueChange = onPersenChange,
          placeholder = "50",
          suffix = "%",
          testTag = "input_persen_bibit",
        )
      }
    }
  }
}

@Composable
private fun PresetQualityCard(
  quality: PresetQuality,
  selected: Boolean,
  previewBibitMl: Double?,
  previewTotalRp: Long?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor by animateColorAsState(
    targetValue = if (selected) AccentCyan.copy(alpha = 0.14f) else CardGlassSubtle,
    animationSpec = tween(160),
    label = "preset_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) AccentCyan else CardBorder,
    animationSpec = tween(160),
    label = "preset_border",
  )

  val shape = RoundedCornerShape(16.dp)
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .clip(shape)
      .background(bgColor)
      .border(1.dp, borderColor, shape)
      .semantics { this.selected = selected }
      .clickable(role = Role.RadioButton, onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = quality.title,
          style = MaterialTheme.typography.titleMedium,
          color = if (selected) AccentCyan else TextPrimary,
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(CardGlassElevated)
            .border(1.dp, CardBorder, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text(
            text = quality.ratioLabel,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.sp,
            color = TextSecondary,
          )
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = quality.subtitle,
        style = MaterialTheme.typography.bodyMedium,
        fontSize = 12.sp,
        color = TextSecondary,
      )
    }

    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = previewBibitMl?.let { "${formatMl(it)} ml" } ?: "—",
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = TextPrimary,
      )
      Text(
        text = previewTotalRp?.let { formatRp(it) } ?: "—",
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = if (selected) AccentCyan else TextSecondary,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Mode2Panel(
  state: CalculatorUiState,
  onUangChange: (String) -> Unit,
  onBudgetPillClick: (Long) -> Unit,
  onCheckBottleChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  DarkGlassCard(
    modifier = modifier,
    staggerIndex = 2,
  ) {
    SectionHeader(
      icon = Icons.Rounded.Wallet,
      title = "Mode 2 · Dari Uang Pelanggan",
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Uang Pelanggan (Rp)",
      style = MaterialTheme.typography.labelMedium,
      color = TextSecondary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    TelemetryNumberInput(
      value = state.uangKonsumenInput,
      onValueChange = onUangChange,
      placeholder = "40.000",
      prefix = "Rp",
      isRupiah = true,
      testTag = "input_uang_pelanggan",
    )
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      BUDGET_PILLS.forEach { amount ->
        SelectionPill(
          text = formatThousands(amount),
          selected = state.uangKonsumenParsed == amount,
          onClick = { onBudgetPillClick(amount) },
          testTag = "budget_pill_$amount",
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    val shape = RoundedCornerShape(14.dp)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(CardGlassSubtle)
        .border(1.dp, CardBorder, shape)
        .clickable { onCheckBottleChange(!state.checkBottle) }
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Cek ke ukuran botol",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        Text(
          text = if (state.checkBottle) {
            "Memakai botol ${state.ukuranParsed?.let { "${formatMl(it)} ml" } ?: "—"}"
          } else {
            "Hitung ml bibit saja tanpa botol"
          },
          style = MaterialTheme.typography.bodyMedium,
          fontSize = 12.sp,
          color = TextSecondary,
        )
      }
      Switch(
        checked = state.checkBottle,
        onCheckedChange = onCheckBottleChange,
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color(0xFF040A17),
          checkedTrackColor = AccentCyan,
          uncheckedThumbColor = TextSecondary,
          uncheckedTrackColor = CanvasBottom,
          uncheckedBorderColor = CardBorder,
        ),
        modifier = Modifier.testTag("switch_cek_botol"),
      )
    }
  }
}

@Composable
fun Mode3Panel(
  matrix: List<List<MatrixCell>>,
  selectedCell: Pair<Int, Int>?,
  onCellTap: (Int, Int) -> Unit,
  onUseSelectedClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val horizontalScroll = rememberScrollState()
  val stickyColWidth = 78.dp
  val cellWidth = 68.dp
  val cellHeight = 48.dp

  DarkGlassCard(
    modifier = modifier,
    staggerIndex = 2,
  ) {
    SectionHeader(
      icon = Icons.Rounded.LocalDrink,
      title = "Mode 3 · Tabel Cepat (ml Bibit)",
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Khusus Isi Ulang (Tanpa Botol) · Tidak dipengaruhi toggle transaksi",
      style = MaterialTheme.typography.labelMedium,
      color = AccentCyan,
    )

    Spacer(modifier = Modifier.height(12.dp))

    val tableShape = RoundedCornerShape(16.dp)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(tableShape)
        .background(CanvasBottom.copy(alpha = 0.85f))
        .border(1.dp, CardBorder, tableShape),
    ) {
      // Sticky Top Header Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(CardGlassElevated),
      ) {
        Box(
          modifier = Modifier
            .width(stickyColWidth)
            .height(cellHeight)
            .border(0.5.dp, CardBorder)
            .padding(horizontal = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Bibit \\ Rp",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontWeight = FontWeight.Bold,
          )
        }

        Row(
          modifier = Modifier
            .weight(1f)
            .horizontalScroll(horizontalScroll),
        ) {
          MATRIX_AMOUNTS.forEachIndexed { colIdx, amount ->
            val colHighlighted = selectedCell?.second == colIdx
            Box(
              modifier = Modifier
                .width(cellWidth)
                .height(cellHeight)
                .background(if (colHighlighted) AccentCyan.copy(alpha = 0.16f) else Color.Transparent)
                .border(0.5.dp, CardBorder),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${amount / 1000}rb",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (colHighlighted) AccentCyan else TextPrimary,
              )
            }
          }
        }
      }

      // Data Rows
      MATRIX_PRICES.forEachIndexed { rowIdx, price ->
        val rowHighlighted = selectedCell?.first == rowIdx
        Row(modifier = Modifier.fillMaxWidth()) {
          // Sticky First Column
          Box(
            modifier = Modifier
              .width(stickyColWidth)
              .height(cellHeight)
              .background(
                if (rowHighlighted) AccentCyan.copy(alpha = 0.16f) else CardGlassElevated,
              )
              .border(0.5.dp, CardBorder)
              .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = formatThousands(price),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = if (rowHighlighted) AccentCyan else TextPrimary,
            )
          }

          // Synchronized Horizontally Scrollable Cells
          Row(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(horizontalScroll),
          ) {
            matrix[rowIdx].forEachIndexed { colIdx, cell ->
              val isExact = selectedCell == (rowIdx to colIdx)
              val isCrosshair = selectedCell != null &&
                (selectedCell.first == rowIdx || selectedCell.second == colIdx)
              val heatAlpha = ((cell.mlBibit / 30.0).coerceIn(0.0, 1.0) * 0.18).toFloat()
              val bgColor = when {
                isExact -> AccentCyan.copy(alpha = 0.30f)
                isCrosshair -> AccentCyan.copy(alpha = 0.13f)
                else -> AccentCyan.copy(alpha = heatAlpha)
              }

              Box(
                modifier = Modifier
                  .width(cellWidth)
                  .height(cellHeight)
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
                  text = formatMl(cell.mlBibit),
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = if (isExact) FontWeight.Bold else FontWeight.Medium,
                  fontSize = 13.sp,
                  color = when {
                    isExact -> Color.White
                    cell.mlBibit <= 0.0 -> TextMuted
                    else -> TextPrimary
                  },
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }
    }

    val chosen = selectedCell?.let { (r, c) -> matrix.getOrNull(r)?.getOrNull(c) }
    AnimatedVisibility(
      visible = chosen != null,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      if (chosen != null) {
        Column {
          Spacer(modifier = Modifier.height(14.dp))
          val confirmShape = RoundedCornerShape(16.dp)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(confirmShape)
              .background(AccentCyan.copy(alpha = 0.10f))
              .border(1.dp, AccentCyan.copy(alpha = 0.45f), confirmShape)
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Uang ${formatRp(chosen.uangPelanggan)} · Bibit ${formatRp(chosen.hargaBibitPerMl)}/ml → ${formatMl(chosen.mlBibit)} ml · Sisa ${formatRp(chosen.sisaUang)}",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              fontFamily = JetBrainsMonoFamily,
              fontSize = 13.sp,
            )
            GradientShiftButton(
              text = "Gunakan Nilai Ini",
              onClick = onUseSelectedClick,
              testTag = "use_matrix_value_button",
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.ArrowUpward,
                  contentDescription = null,
                  tint = Color(0xFF040A17),
                  modifier = Modifier.size(18.dp),
                )
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = AccentCyan,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = TextPrimary,
    )
  }
}
