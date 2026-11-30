package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CalculatorMode
import com.example.domain.HARGA_ABSOLUT_DEFAULT
import com.example.domain.HARGA_ALKOHOL_DEFAULT
import com.example.domain.Mode1Method
import com.example.domain.PresetQuality
import com.example.domain.SolventType
import com.example.domain.TransactionType
import kotlinx.coroutines.flow.first

private val Context.calculatorDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "uchi_scent_calc_prefs",
)

data class SavedBibitSlot(
  val active: Boolean,
  val hargaInput: String,
  val bagianInput: String,
)

data class SavedCalculatorPrefs(
  val transactionType: TransactionType = TransactionType.ISI_ULANG,
  val hargaBotolInput: String = "10000",
  val slots: List<SavedBibitSlot> = listOf(
    SavedBibitSlot(active = true, hargaInput = "3000", bagianInput = "1"),
    SavedBibitSlot(active = false, hargaInput = "3000", bagianInput = "1"),
    SavedBibitSlot(active = false, hargaInput = "3000", bagianInput = "1"),
  ),
  val selectedBibitIndex: Int = 0,
  val ukuranInput: String = "30",
  val isManualBottle: Boolean = false,
  val solventType: SolventType = SolventType.ALKOHOL,
  val hargaAbsolutInput: String = HARGA_ABSOLUT_DEFAULT.toString(),
  val hargaAlkoholInput: String = HARGA_ALKOHOL_DEFAULT.toString(),
  val activeMode: CalculatorMode = CalculatorMode.MODE_1_TAKARAN,
  val mode1Method: Mode1Method = Mode1Method.PRESET,
  val presetQuality: PresetQuality = PresetQuality.MEDIUM,
  val ratioBibitInput: String = "1",
  val ratioPelarutInput: String = "1",
  val persenInput: String = "50",
  val uangKonsumenInput: String = "40000",
)

class CalculatorPreferencesRepository(private val context: Context) {

  private object Keys {
    val TRANSACTION_TYPE = stringPreferencesKey("transaction_type")
    val HARGA_BOTOL = stringPreferencesKey("harga_botol")
    val HARGA_BIBIT_A = stringPreferencesKey("harga_bibit")
    val BAGIAN_A = stringPreferencesKey("bagian_a")
    val ACTIVE_B = booleanPreferencesKey("active_b")
    val HARGA_BIBIT_B = stringPreferencesKey("harga_bibit_b")
    val BAGIAN_B = stringPreferencesKey("bagian_b")
    val ACTIVE_C = booleanPreferencesKey("active_c")
    val HARGA_BIBIT_C = stringPreferencesKey("harga_bibit_c")
    val BAGIAN_C = stringPreferencesKey("bagian_c")
    val SELECTED_BIBIT = intPreferencesKey("selected_bibit")
    val UKURAN_BOTOL = stringPreferencesKey("ukuran_botol")
    val IS_MANUAL_BOTTLE = booleanPreferencesKey("is_manual_bottle")
    val SOLVENT_TYPE = stringPreferencesKey("solvent_type")
    val HARGA_ABSOLUT = stringPreferencesKey("harga_absolut")
    val HARGA_ALKOHOL = stringPreferencesKey("harga_alkohol")
    val ACTIVE_MODE = stringPreferencesKey("active_mode")
    val MODE1_METHOD = stringPreferencesKey("mode1_method")
    val PRESET_QUALITY = stringPreferencesKey("preset_quality")
    val RATIO_BIBIT = stringPreferencesKey("ratio_bibit")
    val RATIO_PELARUT = stringPreferencesKey("ratio_pelarut")
    val PERSEN = stringPreferencesKey("persen")
    val UANG_KONSUMEN = stringPreferencesKey("uang_konsumen")
  }

  suspend fun load(): SavedCalculatorPrefs? {
    return try {
      val prefs = context.calculatorDataStore.data.first()
      if (prefs.asMap().isEmpty()) return null
      val activeB = prefs[Keys.ACTIVE_B] ?: false
      val activeC = activeB && (prefs[Keys.ACTIVE_C] ?: false)
      val hargaA = prefs[Keys.HARGA_BIBIT_A] ?: "3000"
      val slots = listOf(
        SavedBibitSlot(
          active = true,
          hargaInput = hargaA,
          bagianInput = prefs[Keys.BAGIAN_A] ?: "1",
        ),
        SavedBibitSlot(
          active = activeB,
          hargaInput = prefs[Keys.HARGA_BIBIT_B] ?: hargaA,
          bagianInput = prefs[Keys.BAGIAN_B] ?: "1",
        ),
        SavedBibitSlot(
          active = activeC,
          hargaInput = prefs[Keys.HARGA_BIBIT_C] ?: hargaA,
          bagianInput = prefs[Keys.BAGIAN_C] ?: "1",
        ),
      )
      val selIdx = (prefs[Keys.SELECTED_BIBIT] ?: 0).coerceIn(0, 2)
      val safeSelIdx = if (slots[selIdx].active) selIdx else 0
      SavedCalculatorPrefs(
        transactionType = prefs[Keys.TRANSACTION_TYPE]
          ?.let { runCatching { TransactionType.valueOf(it) }.getOrNull() }
          ?: TransactionType.ISI_ULANG,
        hargaBotolInput = prefs[Keys.HARGA_BOTOL] ?: "10000",
        slots = slots,
        selectedBibitIndex = safeSelIdx,
        ukuranInput = prefs[Keys.UKURAN_BOTOL] ?: "30",
        isManualBottle = prefs[Keys.IS_MANUAL_BOTTLE] ?: false,
        solventType = prefs[Keys.SOLVENT_TYPE]
          ?.let { runCatching { SolventType.valueOf(it) }.getOrNull() }
          ?: SolventType.ALKOHOL,
        hargaAbsolutInput = prefs[Keys.HARGA_ABSOLUT] ?: HARGA_ABSOLUT_DEFAULT.toString(),
        hargaAlkoholInput = prefs[Keys.HARGA_ALKOHOL] ?: HARGA_ALKOHOL_DEFAULT.toString(),
        activeMode = prefs[Keys.ACTIVE_MODE]
          ?.let { runCatching { CalculatorMode.valueOf(it) }.getOrNull() }
          ?: CalculatorMode.MODE_1_TAKARAN,
        mode1Method = prefs[Keys.MODE1_METHOD]
          ?.let { runCatching { Mode1Method.valueOf(it) }.getOrNull() }
          ?: Mode1Method.PRESET,
        presetQuality = prefs[Keys.PRESET_QUALITY]
          ?.let { runCatching { PresetQuality.valueOf(it) }.getOrNull() }
          ?: PresetQuality.MEDIUM,
        ratioBibitInput = prefs[Keys.RATIO_BIBIT] ?: "1",
        ratioPelarutInput = prefs[Keys.RATIO_PELARUT] ?: "1",
        persenInput = prefs[Keys.PERSEN] ?: "50",
        uangKonsumenInput = prefs[Keys.UANG_KONSUMEN] ?: "40000",
      )
    } catch (_: Throwable) {
      null
    }
  }

  suspend fun save(state: SavedCalculatorPrefs) {
    try {
      val slotA = state.slots.getOrNull(0) ?: SavedBibitSlot(true, "3000", "1")
      val slotB = state.slots.getOrNull(1) ?: SavedBibitSlot(false, "3000", "1")
      val slotC = state.slots.getOrNull(2) ?: SavedBibitSlot(false, "3000", "1")
      context.calculatorDataStore.edit { prefs ->
        prefs[Keys.TRANSACTION_TYPE] = state.transactionType.name
        prefs[Keys.HARGA_BOTOL] = state.hargaBotolInput
        prefs[Keys.HARGA_BIBIT_A] = slotA.hargaInput
        prefs[Keys.BAGIAN_A] = slotA.bagianInput
        prefs[Keys.ACTIVE_B] = slotB.active
        prefs[Keys.HARGA_BIBIT_B] = slotB.hargaInput
        prefs[Keys.BAGIAN_B] = slotB.bagianInput
        prefs[Keys.ACTIVE_C] = slotC.active
        prefs[Keys.HARGA_BIBIT_C] = slotC.hargaInput
        prefs[Keys.BAGIAN_C] = slotC.bagianInput
        prefs[Keys.SELECTED_BIBIT] = state.selectedBibitIndex
        prefs[Keys.UKURAN_BOTOL] = state.ukuranInput
        prefs[Keys.IS_MANUAL_BOTTLE] = state.isManualBottle
        prefs[Keys.SOLVENT_TYPE] = state.solventType.name
        prefs[Keys.HARGA_ABSOLUT] = state.hargaAbsolutInput
        prefs[Keys.HARGA_ALKOHOL] = state.hargaAlkoholInput
        prefs[Keys.ACTIVE_MODE] = state.activeMode.name
        prefs[Keys.MODE1_METHOD] = state.mode1Method.name
        prefs[Keys.PRESET_QUALITY] = state.presetQuality.name
        prefs[Keys.RATIO_BIBIT] = state.ratioBibitInput
        prefs[Keys.RATIO_PELARUT] = state.ratioPelarutInput
        prefs[Keys.PERSEN] = state.persenInput
        prefs[Keys.UANG_KONSUMEN] = state.uangKonsumenInput
      }
    } catch (_: Throwable) {
      // Optional storage
    }
  }
}
