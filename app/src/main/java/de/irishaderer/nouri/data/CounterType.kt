package de.irishaderer.nouri.data

/** Was gezählt wird. [storageKey] steht in gespeicherten Daten und darf sich nicht ändern. */
enum class CounterType(val storageKey: String) {
    VEGETABLES("Gemüse"),
    FRUIT("Obst"),
    MEAT("Fleisch"),
    EXERCISE("Sport"),
}
