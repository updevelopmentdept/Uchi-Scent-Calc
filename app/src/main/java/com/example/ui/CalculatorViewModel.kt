package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorPreferencesRepository
import com.example.data.SavedBibitSlot
import com.example.data.SavedCalculatorPrefs
import com.example.domain.Bibit
import com.example.domain.CalculatorMode
import com.example.domain.Ctx
import com.example.domain.GagalKode
import com.example.domain.HARGA_ABSOLUT_DEFAULT
import com.example.domain.HARGA_ALKOHOL_DEFAULT
import com.example.domain.Hasil
import com.example.domain.MAKS_BAGIAN
import com.example.domain.MAX_ML
import com.example.domain.MAX_RUPIAH
import com.example.domain.MatrixCell
import com.example.domain.Mode1Method
import com.example.domain.Mode2Output
import com.example.domain.PresetQuality
import com.example.domain.SolventType
import com.example.domain.TransactionType
import com.example.domain.buildCopyText
import com.example.domain.buildMatrix
import com.example.domain.calcMode1
import com.example.domain.calcMode2
import com.example.domain.estimasiKualitas
import com.example.domain.formatMl
import com.example.domain.formatPercent
import com.example.domain.hargaRata
import com.example.domain.parseDecimalInput
import com.example.domain.resolvePresetTargetMl
import com.example.domain.roundHalf
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BibitSlotUi(
  val active: Boolean,
  val hargaInput: String,
  val bagianInput: String,
) {
  val hargaParsed: Long?
    get() = hargaInput.toLongOrNull()

  val bagianEffective: Int
    get() = bagianInput.toIntOrNull()?.coerceIn(1, MAKS_BAGIAN) ?: 1
}

private fun defaultSlots(): List<BibitSlotUi> = listOf(
  BibitSlotUi(active = true, hargaInput = "3000", bagianInput = "1"),
  BibitSlotUi(active = false, hargaInput = "3000", bagianInput = "1"),
  BibitSlotUi(active = false, hargaInput = "3000", bagianInput = "1"),
)

data class CalculatorUiState(
  val transactionType: TransactionType = TransactionType.ISI_ULANG,
  val hargaBotolInput: String = "10000",
  val slots: List<BibitSlotUi> = defaultSlots(),
  val selectedBibitIndex: Int = 0,
  val ukuranInput: String = "30",
  val isManualBottle: Boolean = false,
  val solventType: SolventType = SolventType.ALKOHOL,
  val hargaAbsolutInput: String = HARGA_ABSOLUT_DEFAULT.toString(),
  val hargaAlkoholInput: String = HARGA_ALKOHOL_DEFAULT.toString(),
  val isHargaBahanSheetOpen: Boolean = false,
  val activeMode: CalculatorMode = CalculatorMode.MODE_1_TAKARAN,
  val mode1Method: Mode1Method = Mode1Method.PRESET,
  val presetQuality: PresetQuality = PresetQuality.MEDIUM,
  val ratioBibitInput: String = "1",
  val ratioPelarutInput: String = "1",
  val persenInput: String = "50",
  val uangKonsumenInput: String = "40000",
  val selectedMatrixCell: Pair<Int, Int>? = null,
  val toastMessage: String? = null,
) {
  val activeSlots: List<BibitSlotUi>
    get() = slots.filter { it.active }.ifEmpty { listOf(slots.first()) }

  val isMixActive: Boolean
    get() = activeSlots.size > 1

  val totalBagian: Int
    get() = activeSlots.sumOf { it.bagianEffective }.coerceAtLeast(1)

  val selectedSlotHargaParsed: Long?
    get() = slots.getOrNull(selectedBibitIndex)?.takeIf { it.active }?.hargaParsed

  val hargaBotolParsed: Long?
    get() = if (transactionType == TransactionType.ISI_ULANG) 0L else hargaBotolInput.toLongOrNull()

  val ukuranRawParsed: Double?
    get() = parseDecimalInput(ukuranInput)

  val ukuranEffectiveMl: Double?
    get() {
      val raw = ukuranRawParsed ?: return null
      if (raw <= 0.0 || raw > MAX_ML) return null
      val snapped = roundHalf(raw)
      return if (snapped >= 0.5) snapped else null
    }

  val hargaAbsolutParsed: Long
    get() = hargaAbsolutInput.toLongOrNull() ?: 0L

  val hargaAlkoholParsed: Long
    get() = hargaAlkoholInput.toLongOrNull() ?: 0L

  val activePelarutPrice: Long
    get() = if (solventType == SolventType.ABSOLUT) hargaAbsolutParsed else hargaAlkoholParsed

  val uangKonsumenParsed: Long?
    get() = uangKonsumenInput.toLongOrNull()

  val ratioBibitParsed: Double?
    get() = parseDecimalInput(ratioBibitInput)

  val ratioPelarutParsed: Double?
    get() = parseDecimalInput(ratioPelarutInput)

  val persenParsed: Double?
    get() = parseDecimalInput(persenInput)

  fun buildBibitDomainList(): List<Bibit> =
    activeSlots.map { slot ->
      Bibit(
        harga = slot.hargaParsed ?: 0L,
        bagian = slot.bagianEffective,
      )
    }

  fun buildCtx(): Ctx? {
    val botol = hargaBotolParsed ?: return null
    val ukuran = ukuranEffectiveMl ?: return null
    return Ctx(
      botol = botol,
      bibit = buildBibitDomainList(),
      hPelarut = activePelarutPrice,
      ukuran = ukuran,
    )
  }

  fun computeMode1(): Pair<Hasil, String?> {
    val ctx = buildCtx() ?: return Hasil.Gagal(GagalKode.INPUT) to null
    val kosong = ctx.bibit.indexOfFirst { it.harga <= 0L }
    if (kosong >= 0) {
      return Hasil.Gagal(GagalKode.INPUT, slot = kosong) to null
    }
    return when (mode1Method) {
      Mode1Method.PRESET -> {
        val hRata = hargaRata(ctx.bibit)
        val target = resolvePresetTargetMl(ctx.ukuran, presetQuality, hRata)
        val targetPct = formatPercent((target / ctx.ukuran) * 100.0)
        val label = "Preset ${presetQuality.title} (target $targetPct%)"
        calcMode1(ctx, target) to label
      }

      Mode1Method.RASIO -> {
        val a = ratioBibitParsed
        val b = ratioPelarutParsed
        if (a == null || b == null || a < 0.0 || b < 0.0 || (a + b) <= 0.0) {
          Hasil.Gagal(GagalKode.INPUT) to null
        } else {
          val target = (ctx.ukuran * a) / (a + b)
          val label = "Manual ${formatMl(a)} : ${formatMl(b)}"
          calcMode1(ctx, target) to label
        }
      }

      Mode1Method.PERSEN -> {
        val p = persenParsed
        if (p == null || p < 0.0 || p > 100.0) {
          Hasil.Gagal(GagalKode.INPUT) to null
        } else {
          val target = (p * ctx.ukuran) / 100.0
          val label = "Manual ${formatPercent(p)}%"
          calcMode1(ctx, target) to label
        }
      }
    }
  }

  fun computeMode2(): Mode2Output {
    val ctx = buildCtx()
    val uang = uangKonsumenParsed
    if (ctx == null) {
      return Mode2Output(
        hasil = Hasil.Gagal(GagalKode.INPUT),
        uang = uang ?: 0L,
        dibayar = 0L,
        kembalian = 0L,
      )
    }
    val kosong = ctx.bibit.indexOfFirst { it.harga <= 0L }
    if (kosong >= 0) {
      return Mode2Output(
        hasil = Hasil.Gagal(GagalKode.INPUT, slot = kosong),
        uang = uang ?: 0L,
        dibayar = 0L,
        kembalian = 0L,
      )
    }
    if (uang == null || uang <= 0L) {
      return Mode2Output(
        hasil = Hasil.Gagal(GagalKode.INPUT),
        uang = uang ?: 0L,
        dibayar = 0L,
        kembalian = 0L,
      )
    }
    return calcMode2(uang, ctx)
  }

  fun computeMatrix(): List<List<MatrixCell>> {
    val ukuran = ukuranEffectiveMl ?: 0.0
    return buildMatrix(ukuran = ukuran, hPelarut = activePelarutPrice)
  }
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = CalculatorPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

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
            slots = saved.slots.map { BibitSlotUi(it.active, it.hargaInput, it.bagianInput) },
            selectedBibitIndex = saved.selectedBibitIndex,
            ukuranInput = saved.ukuranInput,
            isManualBottle = saved.isManualBottle,
            solventType = saved.solventType,
            hargaAbsolutInput = saved.hargaAbsolutInput,
            hargaAlkoholInput = saved.hargaAlkoholInput,
            activeMode = saved.activeMode,
            mode1Method = saved.mode1Method,
            presetQuality = saved.presetQuality,
            ratioBibitInput = saved.ratioBibitInput,
            ratioPelarutInput = saved.ratioPelarutInput,
            persenInput = saved.persenInput,
            uangKonsumenInput = saved.uangKonsumenInput,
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
          slots = s.slots.map { SavedBibitSlot(it.active, it.hargaInput, it.bagianInput) },
          selectedBibitIndex = s.selectedBibitIndex,
          ukuranInput = s.ukuranInput,
          isManualBottle = s.isManualBottle,
          solventType = s.solventType,
          hargaAbsolutInput = s.hargaAbsolutInput,
          hargaAlkoholInput = s.hargaAlkoholInput,
          activeMode = s.activeMode,
          mode1Method = s.mode1Method,
          presetQuality = s.presetQuality,
          ratioBibitInput = s.ratioBibitInput,
          ratioPelarutInput = s.ratioPelarutInput,
          persenInput = s.persenInput,
          uangKonsumenInput = s.uangKonsumenInput,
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
    _uiState.update { it.copy(hargaBotolInput = sanitizeRupiahInput(raw)) }
    scheduleSave()
  }

  fun selectBibitSlot(index: Int) {
    _uiState.update { state ->
      if (index in state.slots.indices && state.slots[index].active) {
        state.copy(selectedBibitIndex = index)
      } else {
        state
      }
    }
    scheduleSave()
  }

  fun addBibitSlot(index: Int) {
    _uiState.update { state ->
      if (index !in 1..2) return@update state
      if (index == 2 && !state.slots[1].active) return@update state
      if (state.slots[index].active) return@update state
      val basePrice = state.slots[0].hargaInput
      val updated = state.slots.toMutableList()
      updated[index] = BibitSlotUi(active = true, hargaInput = basePrice, bagianInput = "1")
      state.copy(slots = updated, selectedBibitIndex = index)
    }
    scheduleSave()
  }

  fun removeBibitSlot(index: Int) {
    _uiState.update { state ->
      if (index !in 1..2 || !state.slots[index].active) return@update state
      val updated = state.slots.toMutableList()
      val newSelected: Int
      if (index == 1 && state.slots[2].active) {
        // C shifts up to B preserving price & bagian
        updated[1] = state.slots[2].copy(active = true)
        updated[2] = BibitSlotUi(active = false, hargaInput = state.slots[0].hargaInput, bagianInput = "1")
        newSelected = if (state.selectedBibitIndex == 2) 1 else state.selectedBibitIndex.coerceAtMost(1)
      } else {
        updated[index] = BibitSlotUi(active = false, hargaInput = state.slots[0].hargaInput, bagianInput = "1")
        newSelected = if (state.selectedBibitIndex >= index) index - 1 else state.selectedBibitIndex
      }
      state.copy(slots = updated, selectedBibitIndex = newSelected.coerceIn(0, 2))
    }
    scheduleSave()
  }

  fun setBibitHargaInput(index: Int, raw: String) {
    _uiState.update { state ->
      if (index !in state.slots.indices || !state.slots[index].active) return@update state
      val updated = state.slots.toMutableList()
      updated[index] = updated[index].copy(hargaInput = sanitizeRupiahInput(raw))
      state.copy(slots = updated, selectedBibitIndex = index)
    }
    scheduleSave()
  }

  fun setBibitBagianInput(index: Int, raw: String) {
    _uiState.update { state ->
      if (index !in state.slots.indices || !state.slots[index].active) return@update state
      val digits = raw.filter(Char::isDigit)
      val sanitized = if (digits.isEmpty()) {
        ""
      } else {
        val n = digits.toIntOrNull() ?: MAKS_BAGIAN
        when {
          n <= 0 -> "1"
          n > MAKS_BAGIAN -> MAKS_BAGIAN.toString()
          else -> n.toString()
        }
      }
      val updated = state.slots.toMutableList()
      updated[index] = updated[index].copy(bagianInput = sanitized)
      state.copy(slots = updated, selectedBibitIndex = index)
    }
    scheduleSave()
  }

  fun stepBibitBagian(index: Int, delta: Int) {
    _uiState.update { state ->
      if (!state.isMixActive || index !in state.slots.indices || !state.slots[index].active) return@update state
      val current = state.slots[index].bagianEffective
      val next = (current + delta).coerceIn(1, MAKS_BAGIAN)
      val updated = state.slots.toMutableList()
      updated[index] = updated[index].copy(bagianInput = next.toString())
      state.copy(slots = updated, selectedBibitIndex = index)
    }
    scheduleSave()
  }

  fun selectPricePill(price: Long) {
    _uiState.update { state ->
      val idx = if (state.slots.getOrNull(state.selectedBibitIndex)?.active == true) {
        state.selectedBibitIndex
      } else {
        0
      }
      val updated = state.slots.toMutableList()
      updated[idx] = updated[idx].copy(hargaInput = price.toString())
      state.copy(slots = updated, selectedBibitIndex = idx)
    }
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
    _uiState.update { it.copy(ukuranInput = sanitizeDecimalInput(raw, MAX_ML), isManualBottle = true) }
    scheduleSave()
  }

  fun setSolventType(type: SolventType) {
    _uiState.update { it.copy(solventType = type) }
    scheduleSave()
  }

  fun openHargaBahanSheet() {
    _uiState.update { it.copy(isHargaBahanSheetOpen = true) }
  }

  fun closeHargaBahanSheet() {
    _uiState.update { state ->
      state.copy(
        isHargaBahanSheetOpen = false,
        hargaAbsolutInput = state.hargaAbsolutInput.ifBlank { "0" },
        hargaAlkoholInput = state.hargaAlkoholInput.ifBlank { "0" },
      )
    }
    scheduleSave()
  }

  fun setHargaAbsolutInput(raw: String) {
    _uiState.update { it.copy(hargaAbsolutInput = sanitizeRupiahInput(raw)) }
    scheduleSave()
  }

  fun setHargaAlkoholInput(raw: String) {
    _uiState.update { it.copy(hargaAlkoholInput = sanitizeRupiahInput(raw)) }
    scheduleSave()
  }

  fun resetHargaBahanDefault() {
    _uiState.update {
      it.copy(
        hargaAbsolutInput = HARGA_ABSOLUT_DEFAULT.toString(),
        hargaAlkoholInput = HARGA_ALKOHOL_DEFAULT.toString(),
      )
    }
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
    _uiState.update { it.copy(ratioBibitInput = sanitizeDecimalInput(raw, 1000.0)) }
    scheduleSave()
  }

  fun setRatioPelarutInput(raw: String) {
    _uiState.update { it.copy(ratioPelarutInput = sanitizeDecimalInput(raw, 1000.0)) }
    scheduleSave()
  }

  fun selectRasioPill(a: Double, b: Double) {
    val fa = if (a % 1.0 == 0.0) a.toLong().toString() else a.toString()
    val fb = if (b % 1.0 == 0.0) b.toLong().toString() else b.toString()
    _uiState.update { it.copy(ratioBibitInput = fa, ratioPelarutInput = fb) }
    scheduleSave()
  }

  fun setPersenInput(raw: String) {
    _uiState.update { it.copy(persenInput = sanitizeDecimalInput(raw, 100.0)) }
    scheduleSave()
  }

  fun selectPersenPill(percent: Int) {
    _uiState.update { it.copy(persenInput = percent.toString()) }
    scheduleSave()
  }

  fun setUangKonsumenInput(raw: String) {
    _uiState.update { it.copy(uangKonsumenInput = sanitizeRupiahInput(raw)) }
    scheduleSave()
  }

  fun selectBudgetPill(amount: Long) {
    _uiState.update { it.copy(uangKonsumenInput = amount.toString()) }
    scheduleSave()
  }

  fun toggleMatrixCell(row: Int, col: Int) {
    _uiState.update { state ->
      val current = state.selectedMatrixCell
      state.copy(selectedMatrixCell = if (current == row to col) null else (row to col))
    }
  }

  fun applySelectedCellToMode2() {
    val s = _uiState.value
    val (r, c) = s.selectedMatrixCell ?: return
    val cell = s.computeMatrix().getOrNull(r)?.getOrNull(c) ?: return
    val priceStr = cell.hargaBibitPerMl.toString()
    _uiState.update {
      it.copy(
        transactionType = TransactionType.ISI_ULANG,
        slots = listOf(
          BibitSlotUi(active = true, hargaInput = priceStr, bagianInput = "1"),
          BibitSlotUi(active = false, hargaInput = priceStr, bagianInput = "1"),
          BibitSlotUi(active = false, hargaInput = priceStr, bagianInput = "1"),
        ),
        selectedBibitIndex = 0,
        uangKonsumenInput = cell.uangPelanggan.toString(),
        activeMode = CalculatorMode.MODE_2_ANGGARAN,
      )
    }
    scheduleSave()
  }

  fun resetToDefault() {
    val current = _uiState.value
    _uiState.value = CalculatorUiState(
      // Harga Bahan (Absolut/Alkohol) does NOT get reset
      hargaAbsolutInput = current.hargaAbsolutInput,
      hargaAlkoholInput = current.hargaAlkoholInput,
    )
    scheduleSave()
    showToast("Dikembalikan ke default")
  }

  fun buildCopyPayload(): String? {
    val s = _uiState.value
    val ukuran = s.ukuranEffectiveMl ?: return null
    val hPelarut = s.activePelarutPrice

    return when (s.activeMode) {
      CalculatorMode.MODE_1_TAKARAN -> {
        val (hasil, _) = s.computeMode1()
        if (hasil !is Hasil.Sukses) return null
        val kualitasStr = when (s.mode1Method) {
          Mode1Method.PRESET -> "${s.presetQuality.title} (${s.presetQuality.ratioLabel})"
          Mode1Method.RASIO -> {
            val a = s.ratioBibitParsed ?: return null
            val b = s.ratioPelarutParsed ?: return null
            "Manual ${formatMl(a)} : ${formatMl(b)}"
          }
          Mode1Method.PERSEN -> {
            val p = s.persenParsed ?: return null
            "Manual ${formatPercent(p)}%"
          }
        }
        buildCopyText(
          transactionType = s.transactionType,
          ukuranMl = ukuran,
          solventType = s.solventType,
          kualitasLabel = kualitasStr,
          bibitList = s.buildBibitDomainList(),
          hPelarut = hPelarut,
          hasil = hasil,
        )
      }

      CalculatorMode.MODE_2_ANGGARAN -> {
        val out = s.computeMode2()
        val hasil = out.hasil
        if (hasil !is Hasil.Sukses) return null
        val est = "Estimasi ${estimasiKualitas(hasil.persen)} (${formatPercent(hasil.persen)}%)"
        buildCopyText(
          transactionType = s.transactionType,
          ukuranMl = ukuran,
          solventType = s.solventType,
          kualitasLabel = est,
          bibitList = s.buildBibitDomainList(),
          hPelarut = hPelarut,
          hasil = hasil,
          uangMode2 = out.uang,
          kembalianMode2 = out.kembalian,
        )
      }

      CalculatorMode.MODE_3_TABEL -> {
        val (r, c) = s.selectedMatrixCell ?: return null
        val cell = s.computeMatrix().getOrNull(r)?.getOrNull(c) ?: return null
        val hasil = cell.hasil
        if (hasil !is Hasil.Sukses) return null
        val est = "Estimasi ${estimasiKualitas(hasil.persen)} (${formatPercent(hasil.persen)}%)"
        buildCopyText(
          transactionType = TransactionType.ISI_ULANG,
          ukuranMl = ukuran,
          solventType = s.solventType,
          kualitasLabel = est,
          bibitList = listOf(Bibit(harga = cell.hargaBibitPerMl, bagian = 1)),
          hPelarut = hPelarut,
          hasil = hasil,
        )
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
