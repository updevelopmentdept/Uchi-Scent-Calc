package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.CalculatorMode
import com.example.ui.components.DensityTier
import com.example.ui.components.GlassSegmentedControl
import com.example.ui.components.HargaBahanBottomSheet
import com.example.ui.components.Mode1Panel
import com.example.ui.components.Mode2Panel
import com.example.ui.components.Mode3Panel
import com.example.ui.components.ResultTelemetryCard
import com.example.ui.components.TelemetryToast
import com.example.ui.components.resolveDensityTier
import com.example.ui.theme.AccentCobalt
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CanvasBottom
import com.example.ui.theme.CanvasGlowCyan
import com.example.ui.theme.CanvasTop
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun UchiScentScreen(
  viewModel: CalculatorViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val (mode1Hasil, mode1StatusTag) = remember(
    state.transactionType,
    state.hargaBotolInput,
    state.slots,
    state.ukuranInput,
    state.solventType,
    state.hargaAbsolutInput,
    state.hargaAlkoholInput,
    state.mode1Method,
    state.presetQuality,
    state.ratioBibitInput,
    state.ratioPelarutInput,
    state.persenInput,
  ) {
    state.computeMode1()
  }

  val mode2Output = remember(
    state.transactionType,
    state.hargaBotolInput,
    state.slots,
    state.ukuranInput,
    state.solventType,
    state.hargaAbsolutInput,
    state.hargaAlkoholInput,
    state.uangKonsumenInput,
  ) {
    state.computeMode2()
  }

  val matrix = remember(
    state.ukuranInput,
    state.solventType,
    state.hargaAbsolutInput,
    state.hargaAlkoholInput,
  ) {
    state.computeMatrix()
  }

  val selectedMatrixCell = remember(state.selectedMatrixCell, matrix) {
    val (r, c) = state.selectedMatrixCell ?: return@remember null
    matrix.getOrNull(r)?.getOrNull(c)
  }

  val copyRecipe: () -> Unit = {
    val payload = viewModel.buildCopyPayload()
    if (payload != null) {
      copyToClipboard(context, payload)
      viewModel.notifyCopied()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(colors = listOf(CanvasTop, CanvasBottom)))
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(CanvasGlowCyan, Color.Transparent),
            center = Offset(size.width * 0.12f, size.height * 0.08f),
            radius = size.width * 0.95f,
          ),
          center = Offset(size.width * 0.12f, size.height * 0.08f),
          radius = size.width * 0.95f,
        )
      }
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(
          horizontal = 12.dp,
          vertical = 4.dp,
        ),
      contentAlignment = Alignment.TopCenter,
    ) {
      val tier = resolveDensityTier(maxHeight)
      val outerGap = when (tier) {
        DensityTier.XS -> 3.dp
        DensityTier.S -> 4.dp
        DensityTier.M -> 7.dp
        DensityTier.L -> 9.dp
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 430.dp),
        verticalArrangement = Arrangement.spacedBy(outerGap),
      ) {
        // 1. Header
        AppHeader(
          tier = tier,
          onHargaBahanClick = viewModel::openHargaBahanSheet,
          onResetClick = viewModel::resetToDefault,
        )

        // 2. Result Card (always visible)
        ResultTelemetryCard(
          tier = tier,
          activeMode = state.activeMode,
          ukuranEffectiveMl = state.ukuranEffectiveMl,
          solventType = state.solventType,
          hAlkohol = state.hargaAlkoholParsed,
          activeBibitCount = state.activeSlots.size,
          mode1Hasil = mode1Hasil,
          mode1StatusTag = mode1StatusTag,
          mode2Output = mode2Output,
          selectedMatrixCell = selectedMatrixCell,
          onCopyClick = copyRecipe,
          onUseMatrixInMode2 = viewModel::applySelectedCellToMode2,
        )

        // 3. Panel Input (fills remaining vertical space, zero scroll)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        ) {
          AnimatedContent(
            targetState = state.activeMode,
            transitionSpec = {
              fadeIn(tween(150)) togetherWith fadeOut(tween(150))
            },
            label = "mode_panel_crossfade",
          ) { mode ->
            when (mode) {
              CalculatorMode.MODE_1_TAKARAN -> Mode1Panel(
                tier = tier,
                state = state,
                onTransactionTypeChange = viewModel::setTransactionType,
                onHargaBotolChange = viewModel::setHargaBotolInput,
                onSelectBibitSlot = viewModel::selectBibitSlot,
                onAddBibitSlot = viewModel::addBibitSlot,
                onRemoveBibitSlot = viewModel::removeBibitSlot,
                onBibitHargaChange = viewModel::setBibitHargaInput,
                onBibitBagianChange = viewModel::setBibitBagianInput,
                onStepBibitBagian = viewModel::stepBibitBagian,
                onPricePillClick = viewModel::selectPricePill,
                onBottlePillClick = viewModel::selectBottlePill,
                onManualBottleClick = viewModel::enableManualBottle,
                onManualBottleInputChange = viewModel::setManualBottleInput,
                onSolventTypeChange = viewModel::setSolventType,
                onOpenHargaBahanSheet = viewModel::openHargaBahanSheet,
                onMethodChange = viewModel::setMode1Method,
                onPresetSelect = viewModel::setPresetQuality,
                onRatioBibitChange = viewModel::setRatioBibitInput,
                onRatioPelarutChange = viewModel::setRatioPelarutInput,
                onRasioPillClick = viewModel::selectRasioPill,
                onPersenChange = viewModel::setPersenInput,
                onPersenPillClick = viewModel::selectPersenPill,
              )

              CalculatorMode.MODE_2_ANGGARAN -> Mode2Panel(
                tier = tier,
                state = state,
                onTransactionTypeChange = viewModel::setTransactionType,
                onHargaBotolChange = viewModel::setHargaBotolInput,
                onSelectBibitSlot = viewModel::selectBibitSlot,
                onAddBibitSlot = viewModel::addBibitSlot,
                onRemoveBibitSlot = viewModel::removeBibitSlot,
                onBibitHargaChange = viewModel::setBibitHargaInput,
                onBibitBagianChange = viewModel::setBibitBagianInput,
                onStepBibitBagian = viewModel::stepBibitBagian,
                onPricePillClick = viewModel::selectPricePill,
                onUangChange = viewModel::setUangKonsumenInput,
                onBudgetPillClick = viewModel::selectBudgetPill,
                onBottlePillClick = viewModel::selectBottlePill,
                onManualBottleClick = viewModel::enableManualBottle,
                onManualBottleInputChange = viewModel::setManualBottleInput,
                onSolventTypeChange = viewModel::setSolventType,
                onOpenHargaBahanSheet = viewModel::openHargaBahanSheet,
              )

              CalculatorMode.MODE_3_TABEL -> Mode3Panel(
                tier = tier,
                state = state,
                matrix = matrix,
                onChipClick = { viewModel.setActiveMode(CalculatorMode.MODE_2_ANGGARAN) },
                onCellTap = viewModel::toggleMatrixCell,
              )
            }
          }
        }

        // 4. Bottom Tab Bar (thumb-friendly)
        GlassSegmentedControl(
          options = CalculatorMode.entries,
          selectedOption = state.activeMode,
          labelProvider = { it.label },
          onSelect = viewModel::setActiveMode,
          tagPrefix = "mode_tab",
          height = when (tier) {
            DensityTier.XS -> 30.dp
            DensityTier.S -> 34.dp
            else -> 42.dp
          },
        )
      }
    }

    // Bottom Sheet Harga Bahan
    HargaBahanBottomSheet(
      visible = state.isHargaBahanSheetOpen,
      hargaAbsolutInput = state.hargaAbsolutInput,
      hargaAlkoholInput = state.hargaAlkoholInput,
      onHargaAbsolutChange = viewModel::setHargaAbsolutInput,
      onHargaAlkoholChange = viewModel::setHargaAlkoholInput,
      onResetDefault = viewModel::resetHargaBahanDefault,
      onDismiss = viewModel::closeHargaBahanSheet,
    )

    // Floating Toast
    TelemetryToast(
      message = state.toastMessage,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(horizontal = 20.dp, vertical = 62.dp),
    )
  }
}

@Composable
private fun AppHeader(
  tier: DensityTier,
  onHargaBahanClick: () -> Unit,
  onResetClick: () -> Unit,
) {
  val headerHeight = when (tier) {
    DensityTier.XS -> 28.dp
    DensityTier.S -> 32.dp
    DensityTier.M -> 42.dp
    DensityTier.L -> 46.dp
  }
  val showSubtitle = tier == DensityTier.M || tier == DensityTier.L
  val iconBtnSize = when (tier) {
    DensityTier.XS -> 28.dp
    DensityTier.S -> 32.dp
    else -> 38.dp
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(headerHeight),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      Box(
        modifier = Modifier
          .size(if (tier == DensityTier.XS || tier == DensityTier.S) 28.dp else 34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(AccentCyan.copy(alpha = 0.24f), AccentCobalt.copy(alpha = 0.28f)),
            ),
          )
          .border(1.dp, AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.WaterDrop,
          contentDescription = null,
          tint = AccentCyan,
          modifier = Modifier.size(17.dp),
        )
      }
      Column {
        Text(
          text = "Uchi Scent Calc",
          style = MaterialTheme.typography.titleMedium,
          fontSize = if (tier == DensityTier.XS || tier == DensityTier.S) 15.sp else 16.sp,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (showSubtitle) {
          Text(
            text = "Kalkulator Racik & Harga Parfum",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onHargaBahanClick,
        modifier = Modifier
          .size(iconBtnSize)
          .testTag("harga_bahan_button")
          .clip(CircleShape)
          .background(CardGlass)
          .border(1.dp, CardBorder, CircleShape),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = "Atur harga bahan pelarut",
          tint = AccentCyan,
          modifier = Modifier.size(17.dp),
        )
      }
      IconButton(
        onClick = onResetClick,
        modifier = Modifier
          .size(iconBtnSize)
          .testTag("reset_button")
          .clip(CircleShape)
          .background(CardGlass)
          .border(1.dp, CardBorder, CircleShape),
      ) {
        Icon(
          imageVector = Icons.Rounded.RestartAlt,
          contentDescription = "Reset ke default",
          tint = TextPrimary,
          modifier = Modifier.size(17.dp),
        )
      }
    }
  }
}

private fun copyToClipboard(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("Uchi Scent Calc", text))
}
