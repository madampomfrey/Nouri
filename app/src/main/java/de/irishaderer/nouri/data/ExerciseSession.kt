package de.irishaderer.nouri.data

/** Auswählbare Sportarten. Die Namen stehen in gespeicherten Daten und dürfen sich nicht ändern. */
enum class Sport { STRENGTH, HIIT, CARDIO, JOGGING, SWIMMING }

data class ExerciseSession(val id: Long, val sport: Sport, val minutes: Int)
