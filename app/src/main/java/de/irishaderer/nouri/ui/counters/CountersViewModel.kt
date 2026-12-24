package de.irishaderer.nouri.ui.counters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.irishaderer.nouri.NouriApplication
import de.irishaderer.nouri.data.TrackingData
import de.irishaderer.nouri.data.TrackingRepository
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.Sport
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CountersUiState {
    data object Loading : CountersUiState
    data class Ready(val data: TrackingData) : CountersUiState
}

class CountersViewModel(private val repository: TrackingRepository) : ViewModel() {

    val uiState: StateFlow<CountersUiState> = repository.data
        .map { CountersUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CountersUiState.Loading)

    fun change(type: CounterType, by: Int) {
        viewModelScope.launch { repository.change(type, by) }
    }

    fun setEaten(produce: Produce, eaten: Boolean) {
        viewModelScope.launch { repository.setEaten(produce, eaten) }
    }

    fun addSession(sport: Sport, minutes: Int) {
        viewModelScope.launch { repository.addSession(sport, minutes) }
    }

    fun removeSession(id: Long) {
        viewModelScope.launch { repository.removeSession(id) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY]) as NouriApplication
                CountersViewModel(application.trackingRepository)
            }
        }
    }
}
