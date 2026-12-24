package de.irishaderer.nouri.ui.counters

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import de.irishaderer.nouri.data.CounterCategory
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.TrackingData
import de.irishaderer.nouri.data.Vegetable
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CountersScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val increased = mutableListOf<CounterType>()
    private val decreased = mutableListOf<CounterType>()
    private val eatenChanges = mutableListOf<Pair<Vegetable, Boolean>>()

    private fun showScreen(category: CounterCategory) = composeRule.setContent {
        CountersScreen(
            category = category,
            uiState = CountersUiState.Ready(
                TrackingData(CounterType.entries.associateWith { if (it == CounterType.FRUIT) 1 else 0 }),
            ),
            onIncrease = increased::add,
            onDecrease = decreased::add,
            onEatenChange = { vegetable, eaten -> eatenChanges += vegetable to eaten },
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

    @Test
    fun vegetablesAreShownOnlyWhenExpandedAndCanBeChecked() {
        showScreen(CounterCategory.FOOD)
        composeRule.onNodeWithText("Aubergine").assertDoesNotExist()

        composeRule.onNodeWithText("Gemüsesorten").performClick()
        composeRule.onNodeWithText("Aubergine").performScrollTo().performClick()

        assertEquals(listOf(Vegetable.AUBERGINE to true), eatenChanges)
    }

    @Test
    fun weeklyGoalIsReachedWithTenVegetables() {
        var eaten by mutableStateOf(Vegetable.entries.take(9).toSet())
        composeRule.setContent { VegetableCard(eaten, onEatenChange = { _, _ -> }) }
        composeRule.onNodeWithText("Diese Woche: 9/10").assertIsDisplayed()

        eaten = Vegetable.entries.take(10).toSet()

        composeRule.onNodeWithText("Diese Woche: 10/10 – Ziel erreicht!").assertIsDisplayed()
    }
}
