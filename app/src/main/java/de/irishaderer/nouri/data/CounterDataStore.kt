package de.irishaderer.nouri.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.counterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "counters",
    produceMigrations = ::legacyCounterMigrations,
)

/** Übernimmt die Stände aus Version 1, die in zwei SharedPreferences-Dateien lagen. */
internal fun legacyCounterMigrations(context: Context) = listOf(
    SharedPreferencesMigration(
        context = context,
        sharedPreferencesName = "sharedPrefNahrung",
        keysToMigrate = setOf(
            CounterType.VEGETABLES.storageKey,
            CounterType.FRUIT.storageKey,
            CounterType.MEAT.storageKey,
        ),
    ),
    SharedPreferencesMigration(
        context = context,
        sharedPreferencesName = "sharedPrefBewegung",
        keysToMigrate = setOf(CounterType.EXERCISE.storageKey),
    ),
)
