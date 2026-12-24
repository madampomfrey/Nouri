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
import de.irishaderer.nouri.data.Vegetable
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

    fun increase(type: CounterType) {
        viewModelScope.launch { repository.increase(type) }
    }

    fun decrease(type: CounterType) {
        viewModelScope.launch { repository.decrease(type) }
    }

    fun setEaten(vegetable: Vegetable, eaten: Boolean) {
        viewModelScope.launch { repository.setEaten(vegetable, eaten) }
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
