package de.irishaderer.nouri.ui.counters

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import de.irishaderer.nouri.data.CounterType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CountersScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buttonsReportTheirCounterAndMinusIsDisabledAtZero() {
        val increased = mutableListOf<CounterType>()
        val decreased = mutableListOf<CounterType>()
        composeRule.setContent {
            CountersScreen(
                uiState = CountersUiState.Ready(
                    CounterType.entries.associateWith { if (it == CounterType.FRUIT) 1 else 0 },
                ),
                onIncrease = increased::add,
                onDecrease = decreased::add,
            )
        }

        composeRule.onNodeWithContentDescription("Gemüse verringern").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Obst verringern").assertIsEnabled().performClick()
        composeRule.onNodeWithContentDescription("Sport erhöhen").performClick()

        assertEquals(listOf(CounterType.FRUIT), decreased)
        assertEquals(listOf(CounterType.EXERCISE), increased)
    }
}
