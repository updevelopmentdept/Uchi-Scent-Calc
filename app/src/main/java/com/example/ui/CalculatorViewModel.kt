package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorPreferencesRepository
import com.example.data.SavedCalculatorPrefs
import com.example.domain.CalculatorMode
import com.example.domain.MAX_ML
import com.example.domain.MAX_RUPIAH
import com.example.domain.MatrixCell
import com.example.domain.Mode1Input
import com.example.domain.Mode1Method
import com.example.domain.Mode1Result
import com.example.domain.Mode2Input
import com.example.domain.Mode2Result
import com.example.domain.PresetQuality
import com.example.domain.TransactionType
import com.example.domain.buildMatrix
import com.example.domain.buildMode1CopyText
import com.example.domain.buildMode2CopyText
import com.example.domain.buildMode3CopyText
import com.example.domain.calcMode1
import com.example.domain.calcMode2
import com.example.domain.parseDecimalInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
  val transactionType: TransactionType = TransactionType.ISI_ULANG,
  val hargaBotolInput: String = "10000",
  val hargaBibitInput: String = "3000",
  val ukuranInput: String = "30",
  val isManualBottle: Boolean = false,
  val activeMode: CalculatorMode = CalculatorMode.MODE_1_TAKARAN,
  val mode1Method: Mode1Method = Mode1Method.PRESET,
  val presetQuality: PresetQuality = PresetQuality.MEDIUM,
  val ratioBibitInput: String = "1",
  val ratioPelarutInput: String = "1",
  val persenInput: String = "50",
  val uangKonsumenInput: String = "40000",
  val checkBottle: Boolean = true,
  val selectedMatrixCell: Pair<Int, Int>? = null,
  val toastMessage: String? = null,
) {
  val hargaBotolParsed: Long?
    get() = if (transactionType == TransactionType.ISI_ULANG) 0L else hargaBotolInput.toLongOrNull()

  val hargaBibitParsed: Long?
    get() = hargaBibitInput.toLongOrNull()

  val ukuranParsed: Double?
    get() = parseDecimalInput(ukuranInput)

  val uangKonsumenParsed: Long?
    get() = uangKonsumenInput.toLongOrNull()

  val ratioBibitParsed: Double?
    get() = parseDecimalInput(ratioBibitInput)

  val ratioPelarutParsed: Double?
    get() = parseDecimalInput(ratioPelarutInput)

  val persenParsed: Double?
    get() = parseDecimalInput(persenInput)

  fun computeMode1(): Mode1Result = calcMode1(
    Mode1Input(
      transactionType = transactionType,
      hargaBotol = hargaBotolParsed,
      hargaBibitPerMl = hargaBibitParsed,
      ukuranMl = ukuranParsed,
      method = mode1Method,
      presetQuality = presetQuality,
      ratioBibit = ratioBibitParsed,
      ratioPelarut = ratioPelarutParsed,
      persenBibit = persenParsed,
    ),
  )

  fun computeMode2(): Mode2Result = calcMode2(
    Mode2Input(
      transactionType = transactionType,
      hargaBotol = hargaBotolParsed,
      hargaBibitPerMl = hargaBibitParsed,
      uangKonsumen = uangKonsumenParsed,
      checkBottle = checkBottle,
      ukuranMl = ukuranParsed,
    ),
  )
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = CalculatorPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private val _scrollToTopEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val scrollToTopEvent: SharedFlow<Unit> = _scrollToTopEvent.asSharedFlow()

  val matrix: List<List<MatrixCell>> = buildMatrix()

  private var toastJob: Job? = null
  private var saveJob: Job? = null

  init {
    viewModelScope.launch {
      val saved = prefsRepo.load()
      if (saved != null) {
        _uiState.update { current ->
          current.copy(
            transactionType = saved.transactionType,
            hargaBotolInput = saved.hargaBotolInput,
            hargaBibitInput = saved.hargaBibitInput,
            ukuranInput = saved.ukuranInput,
            isManualBottle = saved.isManualBottle,
            activeMode = saved.activeMode,
            mode1Method = saved.mode1Method,
            presetQuality = saved.presetQuality,
            ratioBibitInput = saved.ratioBibitInput,
            ratioPelarutInput = saved.ratioPelarutInput,
            persenInput = saved.persenInput,
            uangKonsumenInput = saved.uangKonsumenInput,
            checkBottle = saved.checkBottle,
          )
        }
      }
    }
  }

  private fun scheduleSave() {
    saveJob?.cancel()
    saveJob = viewModelScope.launch {
      delay(250L)
      val s = _uiState.value
      prefsRepo.save(
        SavedCalculatorPrefs(
          transactionType = s.transactionType,
          hargaBotolInput = s.hargaBotolInput,
          hargaBibitInput = s.hargaBibitInput,
          ukuranInput = s.ukuranInput,
          isManualBottle = s.isManualBottle,
          activeMode = s.activeMode,
          mode1Method = s.mode1Method,
          presetQuality = s.presetQuality,
          ratioBibitInput = s.ratioBibitInput,
          ratioPelarutInput = s.ratioPelarutInput,
          persenInput = s.persenInput,
          uangKonsumenInput = s.uangKonsumenInput,
          checkBottle = s.checkBottle,
        ),
      )
    }
  }

  private fun showToast(message: String) {
    toastJob?.cancel()
    _uiState.update { it.copy(toastMessage = message) }
    toastJob = viewModelScope.launch {
      delay(2200L)
      _uiState.update { it.copy(toastMessage = null) }
    }
  }

  fun dismissToast() {
    toastJob?.cancel()
    _uiState.update { it.copy(toastMessage = null) }
  }

  fun setTransactionType(type: TransactionType) {
    _uiState.update {
      it.copy(
        transactionType = type,
        hargaBotolInput = if (type == TransactionType.BOTOL_BARU && it.hargaBotolInput.isBlank()) {
          "10000"
        } else {
          it.hargaBotolInput
        },
      )
    }
    scheduleSave()
  }

  fun setHargaBotolInput(raw: String) {
    val clean = sanitizeRupiahInput(raw)
    _uiState.update { it.copy(hargaBotolInput = clean) }
    scheduleSave()
  }

  fun setHargaBibitInput(raw: String) {
    val clean = sanitizeRupiahInput(raw)
    _uiState.update { it.copy(hargaBibitInput = clean) }
    scheduleSave()
  }

  fun selectPricePill(price: Long) {
    _uiState.update { it.copy(hargaBibitInput = price.toString()) }
    scheduleSave()
  }

  fun selectBottlePill(sizeMl: Double) {
    val formatted = if (sizeMl % 1.0 == 0.0) sizeMl.toLong().toString() else sizeMl.toString()
    _uiState.update { it.copy(ukuranInput = formatted, isManualBottle = false) }
    scheduleSave()
  }

  fun enableManualBottle() {
    _uiState.update { it.copy(isManualBottle = true) }
    scheduleSave()
  }

  fun setManualBottleInput(raw: String) {
    val clean = sanitizeDecimalInput(raw, maxValue = MAX_ML)
    _uiState.update { it.copy(ukuranInput = clean, isManualBottle = true) }
    scheduleSave()
  }

  fun setActiveMode(mode: CalculatorMode) {
    _uiState.update { it.copy(activeMode = mode) }
    scheduleSave()
  }

  fun setMode1Method(method: Mode1Method) {
    _uiState.update { it.copy(mode1Method = method) }
    scheduleSave()
  }

  fun setPresetQuality(quality: PresetQuality) {
    _uiState.update { it.copy(presetQuality = quality) }
    scheduleSave()
  }

  fun setRatioBibitInput(raw: String) {
    val clean = sanitizeDecimalInput(raw, maxValue = 1000.0)
    _uiState.update { it.copy(ratioBibitInput = clean) }
    scheduleSave()
  }

  fun setRatioPelarutInput(raw: String) {
    val clean = sanitizeDecimalInput(raw, maxValue = 1000.0)
    _uiState.update { it.copy(ratioPelarutInput = clean) }
    scheduleSave()
  }

  fun setPersenInput(raw: String) {
    val clean = sanitizeDecimalInput(raw, maxValue = 100.0)
    _uiState.update { it.copy(persenInput = clean) }
    scheduleSave()
  }

  fun setUangKonsumenInput(raw: String) {
    val clean = sanitizeRupiahInput(raw)
    _uiState.update { it.copy(uangKonsumenInput = clean) }
    scheduleSave()
  }

  fun selectBudgetPill(amount: Long) {
    _uiState.update { it.copy(uangKonsumenInput = amount.toString()) }
    scheduleSave()
  }

  fun setCheckBottle(enabled: Boolean) {
    _uiState.update { it.copy(checkBottle = enabled) }
    scheduleSave()
  }

  fun toggleMatrixCell(row: Int, col: Int) {
    _uiState.update { state ->
      val current = state.selectedMatrixCell
      val next = if (current == row to col) null else (row to col)
      state.copy(selectedMatrixCell = next)
    }
  }

  fun selectedCell(): MatrixCell? {
    val (r, c) = _uiState.value.selectedMatrixCell ?: return null
    return matrix.getOrNull(r)?.getOrNull(c)
  }

  fun applySelectedCellToMode2() {
    val cell = selectedCell() ?: return
    _uiState.update {
      it.copy(
        transactionType = TransactionType.ISI_ULANG,
        hargaBibitInput = cell.hargaBibitPerMl.toString(),
        uangKonsumenInput = cell.uangPelanggan.toString(),
        activeMode = CalculatorMode.MODE_2_ANGGARAN,
      )
    }
    scheduleSave()
    _scrollToTopEvent.tryEmit(Unit)
  }

  fun resetToDefault() {
    _uiState.value = CalculatorUiState()
    scheduleSave()
    showToast("Dikembalikan ke default")
  }

  fun buildCopyPayload(): String? {
    val s = _uiState.value
    return when (s.activeMode) {
      CalculatorMode.MODE_1_TAKARAN -> {
        val res = s.computeMode1()
        val u = s.ukuranParsed
        val h = s.hargaBibitParsed
        if (!res.isValid || u == null || h == null) null
        else buildMode1CopyText(s.transactionType, u, h, res)
      }

      CalculatorMode.MODE_2_ANGGARAN -> {
        val res = s.computeMode2()
        val h = s.hargaBibitParsed
        if (!res.canCopy || h == null) null
        else buildMode2CopyText(s.transactionType, s.checkBottle, s.ukuranParsed, h, res)
      }

      CalculatorMode.MODE_3_TABEL -> {
        val cell = selectedCell() ?: return null
        buildMode3CopyText(cell)
      }
    }
  }

  fun notifyCopied() {
    showToast("Rincian disalin")
  }

  private fun sanitizeRupiahInput(raw: String): String {
    val digits = raw.filter(Char::isDigit)
    if (digits.isEmpty()) return ""
    val stripped = digits.trimStart('0').ifEmpty { "0" }
    val num = stripped.toLongOrNull() ?: return MAX_RUPIAH.toString()
    return if (num > MAX_RUPIAH) MAX_RUPIAH.toString() else num.toString()
  }

  private fun sanitizeDecimalInput(raw: String, maxValue: Double): String {
    val filtered = buildString {
      var seenSep = false
      for (ch in raw) {
        when {
          ch.isDigit() -> append(ch)
          (ch == ',' || ch == '.') && !seenSep -> {
            seenSep = true
            append(ch)
          }
        }
      }
    }
    if (filtered.isEmpty()) return ""
    val normalized = filtered.replace(',', '.')
    val parsed = normalized.toDoubleOrNull()
    if (parsed != null && parsed > maxValue) {
      return if (maxValue % 1.0 == 0.0) maxValue.toLong().toString() else maxValue.toString()
    }
    return filtered
  }
}
