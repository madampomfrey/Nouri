package de.irishaderer.nouri.ui.counters

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import de.irishaderer.nouri.data.CounterCategory
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.ExerciseSession
import de.irishaderer.nouri.data.TrackingData
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.data.Sport
import de.irishaderer.nouri.ui.MovementGoalCard
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CountersScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val changes = mutableListOf<Pair<CounterType, Int>>()
    private val eatenChanges = mutableListOf<Pair<Produce, Boolean>>()
    private val addedSessions = mutableListOf<Pair<Sport, Int>>()
    private val removedSessions = mutableListOf<Long>()

    private fun showScreen(category: CounterCategory) = composeRule.setContent {
        CountersScreen(
            category = category,
            uiState = CountersUiState.Ready(
                TrackingData(CounterType.entries.associateWith { if (it == CounterType.FRUIT) 1 else 0 }),
            ),
            onChange = { type, by -> changes += type to by },
            onEatenChange = { produce, eaten -> eatenChanges += produce to eaten },
            onAddSession = { sport, minutes -> addedSessions += sport to minutes },
            onRemoveSession = removedSessions::add,
        )
    }

    @Test
    fun buttonsReportTheirCounterAndMinusIsDisabledAtZero() {
        showScreen(CounterCategory.FOOD)

        composeRule.onNodeWithContentDescription("Gemüse verringern").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Obst verringern").assertIsEnabled().performClick()
        composeRule.onNodeWithContentDescription("Fleisch erhöhen").performClick()

        assertEquals(listOf(CounterType.FRUIT to -1, CounterType.MEAT to 1), changes)
    }

    @Test
    fun onlyCountersOfTheCategoryAreShown() {
        showScreen(CounterCategory.MOVEMENT)

        composeRule.onNodeWithText("Sporteinheiten").assertIsDisplayed()
        composeRule.onNodeWithText("Gemüse").assertDoesNotExist()
    }

    @Test
    fun vegetablesAreShownOnlyWhenExpandedAndCanBeChecked() {
        showScreen(CounterCategory.FOOD)
        composeRule.onNodeWithText("Aubergine").assertDoesNotExist()

        composeRule.onNodeWithText("Gemüsesorten").performClick()
        composeRule.onNodeWithText("Aubergine").performScrollTo().performClick()

        assertEquals(listOf(Produce.AUBERGINE to true), eatenChanges)
    }

    @Test
    fun weeklyGoalIsReachedWithTenVegetables() {
        var eaten by mutableStateOf(Produce.entries.take(9).toSet() + Produce.APPLE)
        composeRule.setContent { ProduceCard(ProduceKind.VEGETABLE, eaten, onEatenChange = { _, _ -> }) }
        composeRule.onNodeWithText("Diese Woche: 9/10").assertIsDisplayed()

        eaten = Produce.entries.take(10).toSet()

        composeRule.onNodeWithText("Diese Woche: 10/10 – Ziel erreicht!").assertIsDisplayed()
    }

    @Test
    fun fruitsHaveTheirOwnList() {
        showScreen(CounterCategory.FOOD)

        composeRule.onNodeWithText("Obstsorten").performScrollTo().performClick()
        composeRule.onNodeWithText("Aubergine").assertDoesNotExist()
        composeRule.onNodeWithText("Ananas").performScrollTo().performClick()

        assertEquals(listOf(Produce.PINEAPPLE to true), eatenChanges)
    }

    @Test
    fun minutesCanBeAddedInStepsOrTyped() {
        showScreen(CounterCategory.MOVEMENT)

        composeRule.onNodeWithText("+10").performClick()
        composeRule.onNodeWithText("+30").performClick()
        composeRule.onNodeWithText("Eingeben").performClick()
        composeRule.onNodeWithText("Hinzufügen").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("4x5")
        composeRule.onNodeWithText("Abziehen").assertIsNotEnabled()
        composeRule.onNodeWithText("Hinzufügen").performClick()

        assertEquals(listOf(10, 30, 45).map { CounterType.EVERYDAY_MOVEMENT to it }, changes)
        composeRule.onNodeWithText("Hinzufügen").assertDoesNotExist()
    }

    @Test
    fun typedMinutesCanBeSubtracted() {
        composeRule.setContent {
            MinutesCard("Alltagsbewegung", minutes = 40, onChange = { changes += CounterType.EVERYDAY_MOVEMENT to it })
        }
        composeRule.onNodeWithText("40 Min.").assertIsDisplayed()

        composeRule.onNodeWithText("Eingeben").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("15")
        composeRule.onNodeWithText("Abziehen").performClick()

        assertEquals(listOf(CounterType.EVERYDAY_MOVEMENT to -15), changes)
    }

    @Test
    fun sessionNeedsSportAndMinutes() {
        showScreen(CounterCategory.MOVEMENT)

        composeRule.onNodeWithText("Einheit hinzufügen").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("45")
        composeRule.onNodeWithText("Hinzufügen").assertIsNotEnabled()
        composeRule.onNodeWithText("Krafttraining").performClick()
        composeRule.onNodeWithText("Hinzufügen").performClick()

        assertEquals(listOf(Sport.STRENGTH to 45), addedSessions)
    }

    @Test
    fun sessionsAreListedAndCanBeRemoved() {
        composeRule.setContent {
            ExerciseCard(
                name = "Sporteinheiten",
                sessions = listOf(ExerciseSession(1, Sport.HIIT, 20), ExerciseSession(2, Sport.SWIMMING, 40)),
                onAdd = { _, _ -> },
                onRemove = removedSessions::add,
            )
        }
        composeRule.onNodeWithText("60 Min.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Schwimmen entfernen").performClick()

        assertEquals(listOf(2L), removedSessions)
    }

    @Test
    fun movementGoalShowsProgressUntilReached() {
        var minutes by mutableStateOf(149)
        composeRule.setContent { MovementGoalCard(minutes) }
        composeRule.onNodeWithText("149 von 150 Min.").assertIsDisplayed()

        minutes = 150

        composeRule.onNodeWithText("150 von 150 Min. – Ziel erreicht!").assertIsDisplayed()
    }
}
