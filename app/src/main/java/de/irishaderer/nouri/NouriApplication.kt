package de.irishaderer.nouri

import android.app.Application
import de.irishaderer.nouri.data.CounterRepository
import de.irishaderer.nouri.data.DataStoreCounterRepository
import de.irishaderer.nouri.data.counterDataStore

/** Hält die Abhängigkeiten, die während der gesamten Laufzeit der App bestehen. */
class NouriApplication : Application() {
    val counterRepository: CounterRepository by lazy {
        DataStoreCounterRepository(counterDataStore)
    }
}
