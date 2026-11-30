package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Uchi Scent Calc", appName)
  }

  @Test
  @Config(qualifiers = "w390dp-h844dp")
  fun `full PRD v2_2 flow works across Mix bibit Alkohol Absolut Harga Bahan and Mode 3`() {
    composeTestRule.waitForIdle()

    // Default v2.2: Isi ulang, 30 ml, Medium, Rp3.000, Alkohol Rp0/ml -> 15*3000 = Rp45.000
    composeTestRule.onNodeWithTag("result_total_price").assertIsDisplayed().assertTextEquals("Rp45.000")

    // Switch to Absolut (Rp700/ml) -> 15*3000 + 15*700 = 55.500 -> snapHarga = Rp55.000
    composeTestRule.onNodeWithTag("solvent_type_1").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp55.000")

    // Open Harga Bahan sheet, modify Absolut to 1000, close, then Reset -> Harga Bahan preserved!
    composeTestRule.onNodeWithTag("harga_bahan_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_harga_absolut").performTextReplacement("1000")
    composeTestRule.onNodeWithTag("close_harga_bahan_button").performClick()
    composeTestRule.waitForIdle()
    // 15*3000 + 15*1000 = Rp60.000
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp60.000")

    // Reset restores Alkohol Rp0 -> Rp45.000, while preserving Absolut Rp1.000
    composeTestRule.onNodeWithTag("reset_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp45.000")

    // Restore Harga Bahan default (Absolut Rp700, Alkohol Rp0)
    composeTestRule.onNodeWithTag("harga_bahan_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("reset_harga_bahan_link").performClick()
    composeTestRule.onNodeWithTag("close_harga_bahan_button").performClick()
    composeTestRule.waitForIdle()

    // Activate Mix B and set B price pill to Rp5.000 -> Case #15: A 3000 : B 5000 (1:1), 30ml Medium Alk = Rp60.000
    composeTestRule.onNodeWithTag("add_bibit_b").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("price_pill_5000").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp60.000")

    // Activate Mix C as well -> all 3 slots displayed cleanly without scroll
    composeTestRule.onNodeWithTag("add_bibit_c").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("remove_bibit_c").assertIsDisplayed()

    // Mode 3 shows Mix amber warning chip, and cell (row 2 = 3000, col 3 = 40000 -> 13,5 ml Alk)
    composeTestRule.onNodeWithTag("mode_tab_2").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mode3_mix_warning_chip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("matrix_cell_2_3").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp40.000")

    // Gunakan di Anggaran resets Mix back to single bibit (slot B ghost) and shows Rp40.000
    composeTestRule.onNodeWithTag("use_matrix_value_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp40.000")
    composeTestRule.onNodeWithTag("add_bibit_b").assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "w320dp-h568dp")
  fun `compact XS 320x568 fits all 3 modes with 3 active bibit slots without scrolling`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_bibit_b").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_bibit_c").performClick()
    composeTestRule.waitForIdle()

    // Mode 1 with 3 active slots
    composeTestRule.onNodeWithTag("result_total_price").assertIsDisplayed()
    composeTestRule.onNodeWithTag("input_harga_bibit_c").assertIsDisplayed()
    composeTestRule.onNodeWithTag("preset_card_low").assertIsDisplayed()
    composeTestRule.onNodeWithTag("preset_card_high").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mode_tab_0").assertIsDisplayed()

    // Mode 2 with 3 active slots
    composeTestRule.onNodeWithTag("mode_tab_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_uang_pelanggan").assertIsDisplayed()
    composeTestRule.onNodeWithTag("budget_pill_70000").assertIsDisplayed()
    composeTestRule.onNodeWithTag("solvent_type_1").assertIsDisplayed()

    // Mode 3 6x6 matrix
    composeTestRule.onNodeWithTag("mode_tab_2").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("matrix_cell_0_0").assertIsDisplayed()
    composeTestRule.onNodeWithTag("matrix_cell_5_5").assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "w360dp-h640dp")
  fun `tier S 360x640 fits all 3 modes with 3 active bibit slots without scrolling`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_bibit_b").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_bibit_c").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("result_total_price").assertIsDisplayed()
    composeTestRule.onNodeWithTag("preset_card_low").assertIsDisplayed()
    composeTestRule.onNodeWithTag("preset_card_high").assertIsDisplayed()

    composeTestRule.onNodeWithTag("mode_tab_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_uang_pelanggan").assertIsDisplayed()
    composeTestRule.onNodeWithTag("budget_pill_70000").assertIsDisplayed()
    composeTestRule.onNodeWithTag("solvent_type_1").assertIsDisplayed()

    composeTestRule.onNodeWithTag("mode_tab_2").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("matrix_cell_0_0").assertIsDisplayed()
    composeTestRule.onNodeWithTag("matrix_cell_5_5").assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "w412dp-h915dp")
  fun `tier L 412x915 fits all modes and quick pills cleanly without scrolling`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_bibit_b").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_bibit_c").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("mode1_method_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("rasio_pill_0").assertIsDisplayed()
    composeTestRule.onNodeWithTag("rasio_pill_5").assertIsDisplayed()

    composeTestRule.onNodeWithTag("mode1_method_2").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("persen_pill_20").assertIsDisplayed()
    composeTestRule.onNodeWithTag("persen_pill_70").assertIsDisplayed()

    composeTestRule.onNodeWithTag("mode_tab_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("budget_pill_70000").assertIsDisplayed()
    composeTestRule.onNodeWithTag("solvent_type_1").assertIsDisplayed()
  }
}
