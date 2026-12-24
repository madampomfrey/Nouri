package de.irishaderer.nouri.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.irishaderer.nouri.NouriApplication
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.StatisticsRepository
import de.irishaderer.nouri.data.WeekStatistics
import de.irishaderer.nouri.data.startOfWeek
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

sealed interface StatisticsUiState {
    data object Loading : StatisticsUiState
    data class Ready(
        val week: WeekStatistics,
        val today: LocalDate,
        val hasPrevious: Boolean,
        val weeksPerProduce: Map<Produce, Int>,
    ) : StatisticsUiState {
        val isCurrentWeek get() = week.start == today.startOfWeek()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModel(repository: StatisticsRepository) : ViewModel() {

    /** null folgt der aktuellen Woche, auch über den Wochenwechsel hinweg. */
    private val selectedWeek = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<StatisticsUiState> =
        combine(repository.today, repository.firstWeek, selectedWeek, ::Triple)
            .flatMapLatest { (today, firstWeek, selected) ->
                val start = selected ?: today.startOfWeek()
                combine(repository.week(start), repository.weeksPerProduce) { week, weeksPerProduce ->
                    StatisticsUiState.Ready(
                        week = week,
                        today = today,
                        hasPrevious = firstWeek != null && firstWeek < start,
                        weeksPerProduce = weeksPerProduce,
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsUiState.Loading)

    fun showPreviousWeek() {
        val state = uiState.value as? StatisticsUiState.Ready ?: return
        if (state.hasPrevious) selectedWeek.value = state.week.start.minusWeeks(1)
    }

    fun showNextWeek() {
        val state = uiState.value as? StatisticsUiState.Ready ?: return
        val next = state.week.start.plusWeeks(1)
        selectedWeek.value = next.takeIf { it < state.today.startOfWeek() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY]) as NouriApplication
                StatisticsViewModel(application.statisticsRepository)
            }
        }
    }
}
