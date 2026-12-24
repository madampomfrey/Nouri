package de.irishaderer.nouri.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreCounterRepository(
    private val dataStore: DataStore<Preferences>,
) : CounterRepository {

    override val counts: Flow<Map<CounterType, Int>> = dataStore.data.map { preferences ->
        CounterType.entries.associateWith { preferences[it.preferencesKey] ?: 0 }
    }

    override suspend fun increase(type: CounterType) = change(type, by = 1)

    override suspend fun decrease(type: CounterType) = change(type, by = -1)

    private suspend fun change(type: CounterType, by: Int) {
        dataStore.edit { preferences ->
            val current = preferences[type.preferencesKey] ?: 0
            preferences[type.preferencesKey] = (current + by).coerceAtLeast(0)
        }
    }
}

private val CounterType.preferencesKey get() = intPreferencesKey(storageKey)
