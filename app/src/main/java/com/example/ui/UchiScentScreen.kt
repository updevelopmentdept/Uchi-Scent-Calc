package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.CalculatorMode
import com.example.domain.formatMl
import com.example.domain.formatRp
import com.example.ui.components.CompactStickyBar
import com.example.ui.components.GlassSegmentedControl
import com.example.ui.components.GlobalInputsCard
import com.example.ui.components.Mode1Panel
import com.example.ui.components.Mode2Panel
import com.example.ui.components.Mode3Panel
import com.example.ui.components.ResultTelemetryCard
import com.example.ui.components.TelemetryToast
import com.example.ui.theme.AccentCobalt
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CanvasBottom
import com.example.ui.theme.CanvasGlowCyan
import com.example.ui.theme.CanvasTop
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun UchiScentScreen(
  viewModel: CalculatorViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scrollState = rememberScrollState()

  var resultCardBottomPx by remember { mutableFloatStateOf(0f) }
  val showStickyBar by remember {
    derivedStateOf {
      resultCardBottomPx > 0f && scrollState.value > (resultCardBottomPx - 48f)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.scrollToTopEvent.collect {
      scrollState.animateScrollTo(0)
    }
  }

  val mode1Result = remember(
    state.transactionType,
    state.hargaBotolInput,
    state.hargaBibitInput,
    state.ukuranInput,
    state.mode1Method,
    state.presetQuality,
    state.ratioBibitInput,
    state.ratioPelarutInput,
    state.persenInput,
  ) {
    state.computeMode1()
  }

  val mode2Result = remember(
    state.transactionType,
    state.hargaBotolInput,
    state.hargaBibitInput,
    state.ukuranInput,
    state.uangKonsumenInput,
    state.checkBottle,
  ) {
    state.computeMode2()
  }

  val selectedMatrixCell = remember(state.selectedMatrixCell) {
    viewModel.selectedCell()
  }

  val canCopy = when (state.activeMode) {
    CalculatorMode.MODE_1_TAKARAN -> mode1Result.isValid
    CalculatorMode.MODE_2_ANGGARAN -> mode2Result.canCopy
    CalculatorMode.MODE_3_TABEL -> selectedMatrixCell != null
  }

  val stickyTotalText = when (state.activeMode) {
    CalculatorMode.MODE_1_TAKARAN -> mode1Result.totalBayar?.let { formatRp(it) } ?: "—"
    CalculatorMode.MODE_2_ANGGARAN -> mode2Result.totalBayar?.let { formatRp(it) } ?: "—"
    CalculatorMode.MODE_3_TABEL -> selectedMatrixCell?.let { formatRp(it.hargaBibit) } ?: "—"
  }

  val stickyBibitText = when (state.activeMode) {
    CalculatorMode.MODE_1_TAKARAN -> mode1Result.mlBibit?.let { "${formatMl(it)} ml" } ?: "—"
    CalculatorMode.MODE_2_ANGGARAN -> mode2Result.mlBibitFinal?.let { "${formatMl(it)} ml" } ?: "—"
    CalculatorMode.MODE_3_TABEL -> selectedMatrixCell?.let { "${formatMl(it.mlBibit)} ml" } ?: "—"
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
      .background(
        Brush.verticalGradient(
          colors = listOf(CanvasTop, CanvasBottom),
        ),
      )
      .drawBehind {
        // Soft top-left cyan ambient telemetry glow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(CanvasGlowCyan, Color.Transparent),
            center = Offset(size.width * 0.12f, size.height * 0.08f),
            radius = size.width * 0.95f,
          ),
          center = Offset(size.width * 0.12f, size.height * 0.08f),
          radius = size.width * 0.95f,
        )
      },
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 540.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // 1. Header
        AppHeader(
          onResetClick = viewModel::resetToDefault,
        )

        // 2. Live Telemetry Result Card
        ResultTelemetryCard(
          activeMode = state.activeMode,
          mode1Result = mode1Result,
          mode2Result = mode2Result,
          selectedMatrixCell = selectedMatrixCell,
          checkBottle = state.checkBottle,
          canCopy = canCopy,
          onCopyClick = copyRecipe,
          modifier = Modifier.onGloballyPositioned { coords ->
            resultCardBottomPx = coords.positionInParent().y + coords.size.height.toFloat()
          },
        )

        // 3. Global Inputs
        GlobalInputsCard(
          state = state,
          onTransactionTypeChange = viewModel::setTransactionType,
          onHargaBotolChange = viewModel::setHargaBotolInput,
          onHargaBibitChange = viewModel::setHargaBibitInput,
          onPricePillClick = viewModel::selectPricePill,
          onBottlePillClick = viewModel::selectBottlePill,
          onManualBottleClick = viewModel::enableManualBottle,
          onManualBottleInputChange = viewModel::setManualBottleInput,
        )

        // 4. Mode Tabs
        GlassSegmentedControl(
          options = CalculatorMode.entries,
          selectedOption = state.activeMode,
          labelProvider = { it.label },
          onSelect = viewModel::setActiveMode,
          tagPrefix = "mode_tab",
        )

        // 5. Active Mode Panel
        AnimatedContent(
          targetState = state.activeMode,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "mode_panel_switch",
        ) { mode ->
          when (mode) {
            CalculatorMode.MODE_1_TAKARAN -> Mode1Panel(
              state = state,
              onMethodChange = viewModel::setMode1Method,
              onPresetSelect = viewModel::setPresetQuality,
              onRatioBibitChange = viewModel::setRatioBibitInput,
              onRatioPelarutChange = viewModel::setRatioPelarutInput,
              onPersenChange = viewModel::setPersenInput,
            )

            CalculatorMode.MODE_2_ANGGARAN -> Mode2Panel(
              state = state,
              onUangChange = viewModel::setUangKonsumenInput,
              onBudgetPillClick = viewModel::selectBudgetPill,
              onCheckBottleChange = viewModel::setCheckBottle,
            )

            CalculatorMode.MODE_3_TABEL -> Mode3Panel(
              matrix = viewModel.matrix,
              selectedCell = state.selectedMatrixCell,
              onCellTap = viewModel::toggleMatrixCell,
              onUseSelectedClick = viewModel::applySelectedCellToMode2,
            )
          }
        }

        // 6. Footer Note
        Text(
          text = "Uchi Scent Calc · Kalkulator racik parfum real-time",
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 24.dp),
        )
      }
    }

    // Compact Sticky Bar when main Result Card scrolls out of view
    CompactStickyBar(
      visible = showStickyBar,
      totalText = stickyTotalText,
      bibitText = stickyBibitText,
      canCopy = canCopy,
      onCopyClick = copyRecipe,
      modifier = Modifier.align(Alignment.TopCenter),
    )

    // Floating Telemetry Toast
    TelemetryToast(
      message = state.toastMessage,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 18.dp),
    )
  }
}

@Composable
private fun AppHeader(
  onResetClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(AccentCyan.copy(alpha = 0.24f), AccentCobalt.copy(alpha = 0.28f)),
            ),
          )
          .border(1.dp, AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.WaterDrop,
          contentDescription = null,
          tint = AccentCyan,
          modifier = Modifier.size(22.dp),
        )
      }
      Column {
        Text(
          text = "Uchi Scent Calc",
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Kalkulator Racik & Harga Parfum",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }

    IconButton(
      onClick = onResetClick,
      modifier = Modifier
        .size(48.dp)
        .testTag("reset_button")
        .clip(CircleShape)
        .background(CardGlass)
        .border(1.dp, CardBorder, CircleShape),
    ) {
      Icon(
        imageVector = Icons.Rounded.RestartAlt,
        contentDescription = "Reset ke default",
        tint = TextPrimary,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

private fun copyToClipboard(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("Uchi Scent Calc", text))
}
