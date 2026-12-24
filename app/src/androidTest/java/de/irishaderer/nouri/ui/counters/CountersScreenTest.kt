package de.irishaderer.nouri.ui.counters

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import de.irishaderer.nouri.data.CounterCategory
import de.irishaderer.nouri.data.CounterType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CountersScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val increased = mutableListOf<CounterType>()
    private val decreased = mutableListOf<CounterType>()

    private fun showScreen(category: CounterCategory) = composeRule.setContent {
        CountersScreen(
            category = category,
            uiState = CountersUiState.Ready(
                CounterType.entries.associateWith { if (it == CounterType.FRUIT) 1 else 0 },
            ),
            onIncrease = increased::add,
            onDecrease = decreased::add,
        )
    }

    @Test
    fun buttonsReportTheirCounterAndMinusIsDisabledAtZero() {
        showScreen(CounterCategory.FOOD)

        composeRule.onNodeWithContentDescription("Gemüse verringern").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Obst verringern").assertIsEnabled().performClick()
        composeRule.onNodeWithContentDescription("Fleisch erhöhen").performClick()

        assertEquals(listOf(CounterType.FRUIT), decreased)
        assertEquals(listOf(CounterType.MEAT), increased)
    }

    @Test
    fun onlyCountersOfTheCategoryAreShown() {
        showScreen(CounterCategory.MOVEMENT)

        composeRule.onNodeWithText("Sport").assertIsDisplayed()
        composeRule.onNodeWithText("Gemüse").assertDoesNotExist()
    }
}
