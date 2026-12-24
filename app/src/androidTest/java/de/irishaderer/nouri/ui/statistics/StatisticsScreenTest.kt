package de.irishaderer.nouri.ui.statistics

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.ExerciseSession
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.data.Sport
import de.irishaderer.nouri.data.WeekStatistics
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

class StatisticsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsTheDaysOfTheCurrentWeek() {
        val monday = LocalDate.of(2026, 12, 21)
        val vegetables = listOf(3, 0, 1, 2, 0, 0, 0)
        composeRule.setContent {
            StatisticsScreen(
                uiState = StatisticsUiState.Ready(
                    week = WeekStatistics(
                        start = monday,
                        counts = CounterType.entries.associateWith { if (it == CounterType.VEGETABLES) vegetables else List(7) { 0 } },
                        sessions = List(7) { day -> if (day == 1) listOf(ExerciseSession(1, Sport.JOGGING, 30), ExerciseSession(2, Sport.JOGGING, 25)) else emptyList() },
                        varieties = ProduceKind.entries.associateWith { 4 },
                    ),
                    today = monday.plusDays(3),
                    hasPrevious = true,
                    weeksPerProduce = emptyMap(),
                ),
                onPreviousWeek = {},
                onNextWeek = {},
            )
        }

        composeRule.onNodeWithText("Diese Woche").assertIsDisplayed()
        composeRule.onNodeWithText("Gesamt: 6").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Montag: 3").assertExists()
        composeRule.onNodeWithContentDescription("Freitag: 0").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Vorherige Woche").assertIsEnabled()
        composeRule.onNodeWithContentDescription("Nächste Woche").assertIsNotEnabled()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Sportminuten"))
        composeRule.onNodeWithText("Gesamt: 55 Min.").assertExists()
        composeRule.onNodeWithText("2× · 55 Min.").assertExists()
    }

    @Test
    fun rankingShowsNamesAndWeeks() {
        composeRule.setContent {
            ProduceRankingCard(ProduceKind.FRUIT, mapOf(Produce.APPLE to 3, Produce.CARROT to 8))
        }

        composeRule.onNodeWithText("Häufigste Obstsorten").assertIsDisplayed()
        composeRule.onNodeWithText("Apfel").assertTextContains("3×")
        composeRule.onNodeWithText("Karotte").assertDoesNotExist()
    }
}
