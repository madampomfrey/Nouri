package de.irishaderer.nouri.data

enum class CounterCategory { FOOD, MOVEMENT }

/** Was gezählt wird. [storageKey] steht in gespeicherten Daten und darf sich nicht ändern. */
enum class CounterType(val storageKey: String, val category: CounterCategory) {
    VEGETABLES("Gemüse", CounterCategory.FOOD),
    FRUIT("Obst", CounterCategory.FOOD),
    MEAT("Fleisch", CounterCategory.FOOD),
    EXERCISE("Sport", CounterCategory.MOVEMENT),
}
