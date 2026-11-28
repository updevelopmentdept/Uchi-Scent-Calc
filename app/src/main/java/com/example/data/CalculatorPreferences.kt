package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CalculatorMode
import com.example.domain.Mode1Method
import com.example.domain.PresetQuality
import com.example.domain.TransactionType
import kotlinx.coroutines.flow.first

private val Context.calculatorDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "uchi_scent_calc_prefs",
)

data class SavedCalculatorPrefs(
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
)

class CalculatorPreferencesRepository(private val context: Context) {

  private object Keys {
    val TRANSACTION_TYPE = stringPreferencesKey("transaction_type")
    val HARGA_BOTOL = stringPreferencesKey("harga_botol")
    val HARGA_BIBIT = stringPreferencesKey("harga_bibit")
    val UKURAN_BOTOL = stringPreferencesKey("ukuran_botol")
    val IS_MANUAL_BOTTLE = booleanPreferencesKey("is_manual_bottle")
    val ACTIVE_MODE = stringPreferencesKey("active_mode")
    val MODE1_METHOD = stringPreferencesKey("mode1_method")
    val PRESET_QUALITY = stringPreferencesKey("preset_quality")
    val RATIO_BIBIT = stringPreferencesKey("ratio_bibit")
    val RATIO_PELARUT = stringPreferencesKey("ratio_pelarut")
    val PERSEN = stringPreferencesKey("persen")
    val UANG_KONSUMEN = stringPreferencesKey("uang_konsumen")
    val CHECK_BOTTLE = booleanPreferencesKey("check_bottle")
  }

  suspend fun load(): SavedCalculatorPrefs? {
    return try {
      val prefs = context.calculatorDataStore.data.first()
      if (prefs.asMap().isEmpty()) return null
      SavedCalculatorPrefs(
        transactionType = prefs[Keys.TRANSACTION_TYPE]
          ?.let { runCatching { TransactionType.valueOf(it) }.getOrNull() }
          ?: TransactionType.ISI_ULANG,
        hargaBotolInput = prefs[Keys.HARGA_BOTOL] ?: "10000",
        hargaBibitInput = prefs[Keys.HARGA_BIBIT] ?: "3000",
        ukuranInput = prefs[Keys.UKURAN_BOTOL] ?: "30",
        isManualBottle = prefs[Keys.IS_MANUAL_BOTTLE] ?: false,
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
        checkBottle = prefs[Keys.CHECK_BOTTLE] ?: true,
      )
    } catch (_: Throwable) {
      null
    }
  }

  suspend fun save(state: SavedCalculatorPrefs) {
    try {
      context.calculatorDataStore.edit { prefs ->
        prefs[Keys.TRANSACTION_TYPE] = state.transactionType.name
        prefs[Keys.HARGA_BOTOL] = state.hargaBotolInput
        prefs[Keys.HARGA_BIBIT] = state.hargaBibitInput
        prefs[Keys.UKURAN_BOTOL] = state.ukuranInput
        prefs[Keys.IS_MANUAL_BOTTLE] = state.isManualBottle
        prefs[Keys.ACTIVE_MODE] = state.activeMode.name
        prefs[Keys.MODE1_METHOD] = state.mode1Method.name
        prefs[Keys.PRESET_QUALITY] = state.presetQuality.name
        prefs[Keys.RATIO_BIBIT] = state.ratioBibitInput
        prefs[Keys.RATIO_PELARUT] = state.ratioPelarutInput
        prefs[Keys.PERSEN] = state.persenInput
        prefs[Keys.UANG_KONSUMEN] = state.uangKonsumenInput
        prefs[Keys.CHECK_BOTTLE] = state.checkBottle
      }
    } catch (_: Throwable) {
      // Optional storage: silently ignore if storage fails
    }
  }
}
