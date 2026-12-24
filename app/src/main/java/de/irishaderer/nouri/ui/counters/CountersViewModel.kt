package de.irishaderer.nouri.ui.counters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.irishaderer.nouri.NouriApplication
import de.irishaderer.nouri.data.CounterRepository
import de.irishaderer.nouri.data.CounterType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CountersUiState {
    data object Loading : CountersUiState
    data class Ready(val counts: Map<CounterType, Int>) : CountersUiState
}

class CountersViewModel(private val repository: CounterRepository) : ViewModel() {

    val uiState: StateFlow<CountersUiState> = repository.counts
        .map { CountersUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CountersUiState.Loading)

    fun increase(type: CounterType) {
        viewModelScope.launch { repository.increase(type) }
    }

    fun decrease(type: CounterType) {
        viewModelScope.launch { repository.decrease(type) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY]) as NouriApplication
                CountersViewModel(application.counterRepository)
            }
        }
    }
}
