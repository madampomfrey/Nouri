package de.irishaderer.nouri

import android.app.Application
import de.irishaderer.nouri.data.RoomTrackingRepository
import de.irishaderer.nouri.data.StatisticsRepository
import de.irishaderer.nouri.data.TrackingDatabase
import de.irishaderer.nouri.data.TrackingRepository
import de.irishaderer.nouri.data.legacyDataStore
import de.irishaderer.nouri.data.moveTo

/** Hält die Abhängigkeiten, die während der gesamten Laufzeit der App bestehen. */
class NouriApplication : Application() {
    private val repository by lazy {
        val dao = TrackingDatabase.create(this).trackingDao()
        RoomTrackingRepository(dao, importLegacy = { legacyDataStore.moveTo(dao) })
    }

    val trackingRepository: TrackingRepository get() = repository
    val statisticsRepository: StatisticsRepository get() = repository
}
