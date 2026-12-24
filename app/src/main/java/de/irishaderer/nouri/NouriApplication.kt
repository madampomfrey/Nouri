package de.irishaderer.nouri

import android.app.Application
import de.irishaderer.nouri.data.TrackingRepository
import de.irishaderer.nouri.data.DataStoreTrackingRepository
import de.irishaderer.nouri.data.counterDataStore

/** Hält die Abhängigkeiten, die während der gesamten Laufzeit der App bestehen. */
class NouriApplication : Application() {
    val trackingRepository: TrackingRepository by lazy {
        DataStoreTrackingRepository(counterDataStore)
    }
}
