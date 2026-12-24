package de.irishaderer.nouri.ui

import androidx.annotation.StringRes
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.ProduceKind

/** So viele verschiedene Sorten sollen es pro Woche und Art sein. */
internal const val WEEKLY_GOAL = 10

@get:StringRes
internal val CounterType.label: Int
    get() = when (this) {
        CounterType.VEGETABLES -> R.string.counter_vegetables
        CounterType.FRUIT -> R.string.counter_fruit
        CounterType.MEAT -> R.string.counter_meat
        CounterType.EXERCISE -> R.string.counter_exercise
    }

@get:StringRes
internal val ProduceKind.title: Int
    get() = when (this) {
        ProduceKind.VEGETABLE -> R.string.vegetables_title
        ProduceKind.FRUIT -> R.string.fruits_title
    }
