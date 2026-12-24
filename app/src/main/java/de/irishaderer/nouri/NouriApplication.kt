package de.irishaderer.nouri

import android.app.Application
import de.irishaderer.nouri.data.DailyLogRepository
import de.irishaderer.nouri.data.DataStoreDailyLogRepository
import de.irishaderer.nouri.data.counterDataStore

/** Hält die Abhängigkeiten, die während der gesamten Laufzeit der App bestehen. */
class NouriApplication : Application() {
    val dailyLogRepository: DailyLogRepository by lazy {
        DataStoreDailyLogRepository(counterDataStore)
    }
}
