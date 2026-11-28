package com.example

import android.content.Context
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
  fun `default screen displays 30ml medium isi ulang calculation and switches modes smoothly`() {
    composeTestRule.waitForIdle()

    // Default: Isi ulang, 30 ml, Medium, Rp3.000 -> 15 ml bibit, 15 ml absolut, Rp45.000
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp45.000")
    composeTestRule.onNodeWithTag("result_bibit_ml").assertExists()

    // Switch to Mode 1 High 50ml -> special rule 35ml * Rp3.000 = Rp105.000
    composeTestRule.onNodeWithTag("bottle_pill_50").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("preset_card_high").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp105.000")

    // Scroll back up so mode tabs are clear of any sticky top bar, then switch to Mode 3 (Tabel Cepat)
    composeTestRule.onNodeWithTag("result_total_price").performScrollTo()
    composeTestRule.onNodeWithTag("mode_tab_2").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Tap cell (row 2 = 3000, col 6 = 40000 -> 13 ml), then use value in Mode 2
    composeTestRule.onNodeWithTag("matrix_cell_2_6").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("use_matrix_value_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Mode 2 should now show Rp39.000 (13 ml * Rp3.000)
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp39.000")

    // Reset returns to default Rp45.000
    composeTestRule.onNodeWithTag("reset_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("result_total_price").assertTextEquals("Rp45.000")
  }
}
