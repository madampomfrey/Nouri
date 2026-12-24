package de.irishaderer.nouri.ui

import androidx.annotation.StringRes
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.data.Sport

/** So viele verschiedene Sorten sollen es pro Woche und Art sein. */
internal const val WEEKLY_GOAL = 10

@get:StringRes
internal val CounterType.label: Int
    get() = when (this) {
        CounterType.VEGETABLES -> R.string.counter_vegetables
        CounterType.FRUIT -> R.string.counter_fruit
        CounterType.MEAT -> R.string.counter_meat
        CounterType.EVERYDAY_MOVEMENT -> R.string.counter_everyday_movement
        CounterType.EXERCISE -> R.string.counter_exercise
    }

@get:StringRes
internal val ProduceKind.title: Int
    get() = when (this) {
        ProduceKind.VEGETABLE -> R.string.vegetables_title
        ProduceKind.FRUIT -> R.string.fruits_title
    }

@get:StringRes
internal val Produce.label: Int
    get() = when (this) {
        Produce.AUBERGINE -> R.string.vegetable_aubergine
        Produce.CAULIFLOWER -> R.string.vegetable_cauliflower
        Produce.BEANS -> R.string.vegetable_beans
        Produce.BROCCOLI -> R.string.vegetable_broccoli
        Produce.PEAS -> R.string.vegetable_peas
        Produce.GREEN_BEANS -> R.string.vegetable_green_beans
        Produce.CUCUMBER -> R.string.vegetable_cucumber
        Produce.CARROT -> R.string.vegetable_carrot
        Produce.KOHLRABI -> R.string.vegetable_kohlrabi
        Produce.PUMPKIN -> R.string.vegetable_pumpkin
        Produce.LEEK -> R.string.vegetable_leek
        Produce.BELL_PEPPER -> R.string.vegetable_bell_pepper
        Produce.MUSHROOMS -> R.string.vegetable_mushrooms
        Produce.RED_CABBAGE -> R.string.vegetable_red_cabbage
        Produce.LETTUCE -> R.string.vegetable_lettuce
        Produce.SPINACH -> R.string.vegetable_spinach
        Produce.POINTED_CABBAGE -> R.string.vegetable_pointed_cabbage
        Produce.TOMATO -> R.string.vegetable_tomato
        Produce.ZUCCHINI -> R.string.vegetable_zucchini
        Produce.ONION -> R.string.vegetable_onion

        Produce.PINEAPPLE -> R.string.fruit_pineapple
        Produce.APPLE -> R.string.fruit_apple
        Produce.APRICOT -> R.string.fruit_apricot
        Produce.BANANA -> R.string.fruit_banana
        Produce.PEAR -> R.string.fruit_pear
        Produce.BLUEBERRIES -> R.string.fruit_blueberries
        Produce.BLACKBERRIES -> R.string.fruit_blackberries
        Produce.STRAWBERRIES -> R.string.fruit_strawberries
        Produce.GRAPEFRUIT -> R.string.fruit_grapefruit
        Produce.RASPBERRIES -> R.string.fruit_raspberries
        Produce.CURRANTS -> R.string.fruit_currants
        Produce.CHERRIES -> R.string.fruit_cherries
        Produce.KIWI -> R.string.fruit_kiwi
        Produce.MANDARIN -> R.string.fruit_mandarin
        Produce.MANGO -> R.string.fruit_mango
        Produce.MELON -> R.string.fruit_melon
        Produce.ORANGE -> R.string.fruit_orange
        Produce.PEACH -> R.string.fruit_peach
        Produce.PLUM -> R.string.fruit_plum
        Produce.GRAPES -> R.string.fruit_grapes
    }

@get:StringRes
internal val Sport.label: Int
    get() = when (this) {
        Sport.STRENGTH -> R.string.sport_strength
        Sport.HIIT -> R.string.sport_hiit
        Sport.CARDIO -> R.string.sport_cardio
        Sport.JOGGING -> R.string.sport_jogging
        Sport.SWIMMING -> R.string.sport_swimming
    }
