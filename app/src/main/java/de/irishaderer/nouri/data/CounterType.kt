package de.irishaderer.nouri.data

enum class CounterCategory { FOOD, MOVEMENT }

enum class CounterUnit { TIMES, MINUTES }

/** Was gezählt wird. [storageKey] steht in gespeicherten Daten und darf sich nicht ändern. */
enum class CounterType(
    val storageKey: String,
    val category: CounterCategory,
    val unit: CounterUnit = CounterUnit.TIMES,
) {
    VEGETABLES("Gemüse", CounterCategory.FOOD),
    FRUIT("Obst", CounterCategory.FOOD),
    MEAT("Fleisch", CounterCategory.FOOD),
    EVERYDAY_MOVEMENT("Alltagsbewegung", CounterCategory.MOVEMENT, CounterUnit.MINUTES),
    EXERCISE("Sport", CounterCategory.MOVEMENT),
}
