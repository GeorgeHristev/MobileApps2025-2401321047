package com.example.mobileapps2025_2401321047

import androidx.annotation.StringRes
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToLog
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Main scenario, end to end on a device: open "Разходи" → "+" → fill the form → save
 * → the new expense is visible in the list → system Back (Espresso) returns to "Табло".
 *
 * Runs the real app (MainActivity + Hilt + Room with the demo data), the way a user would.
 * Texts are read from strings.xml, so the test does not break when a label is reworded.
 */
@RunWith(AndroidJUnit4::class)
class AddExpenseScenarioTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun text(@StringRes id: Int): String = composeRule.activity.getString(id)

    private fun waitForText(value: String, substring: Boolean = false) {
        try {
            composeRule.waitUntil(TIMEOUT_MS) {
                composeRule.onAllNodesWithText(value, substring = substring).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (error: ComposeTimeoutException) {
            // Print what IS on the screen to Logcat (tag "AddExpenseScenarioTest"), so a failure is easy to understand.
            composeRule.onRoot().printToLog(LOG_TAG)
            throw error
        }
    }

    @Test
    fun addedExpenseAppearsInTheList() {
        // Unique note, so we find exactly this expense among the demo data.
        val note = "UI тест ${System.currentTimeMillis()}"

        // 1. Go to the expenses tab and open the form for a new expense.
        composeRule.onNodeWithText(text(R.string.nav_expenses)).performClick()
        composeRule.onNodeWithContentDescription(text(R.string.add_expense)).performClick()

        // 2. Fill in amount, category (from the demo data) and note.
        waitForText(text(R.string.field_amount_eur))
        composeRule.onNodeWithText(text(R.string.field_amount_eur)).performTextInput("12,34")
        composeRule.onNodeWithText(text(R.string.field_category)).performClick()
        waitForText(CATEGORY)
        composeRule.onNodeWithText(CATEGORY).performClick()
        composeRule.onNodeWithText(text(R.string.field_note)).performTextInput(note)

        // 3. Save → the form closes and the list is shown again.
        composeRule.onNodeWithText(text(R.string.save)).performScrollTo().performClick()

        // 4. The new expense is in the list (its row shows "date · note").
        waitForText(note, substring = true)
        composeRule.onNodeWithText(note, substring = true).assertIsDisplayed()

        // 5. Espresso: the system Back button leaves "Разходи" and returns to the start tab (Табло).
        Espresso.pressBack()
        waitForText(text(R.string.plan_title))
        composeRule.onNodeWithText(text(R.string.plan_title)).assertIsDisplayed()
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
        const val LOG_TAG = "AddExpenseScenarioTest"
        const val CATEGORY = "Транспорт" // created by the demo (seed) data
    }
}
