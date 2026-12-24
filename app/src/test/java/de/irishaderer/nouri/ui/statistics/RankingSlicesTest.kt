package de.irishaderer.nouri.ui.statistics

import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import org.junit.Assert.assertEquals
import org.junit.Test

class RankingSlicesTest {
    private val vegetables = Produce.entries.filter { it.kind == ProduceKind.VEGETABLE }

    @Test
    fun mostEatenComesFirstAndOtherKindIsIgnored() {
        val weeks = mapOf(Produce.APPLE to 9, Produce.CARROT to 2, Produce.LEEK to 5, Produce.ONION to 2)

        assertEquals(
            listOf(RankingSlice(Produce.LEEK, 5), RankingSlice(Produce.CARROT, 2), RankingSlice(Produce.ONION, 2)),
            rankingSlices(ProduceKind.VEGETABLE, weeks),
        )
    }

    @Test
    fun rareVarietiesAreCombined() {
        val slices = rankingSlices(ProduceKind.VEGETABLE, vegetables.take(8).associateWith { 2 })

        assertEquals(vegetables.take(5) + null, slices.map { it.produce })
        assertEquals(6, slices.last().weeks)
    }

    @Test
    fun singleRemainingVarietyKeepsItsName() {
        val slices = rankingSlices(ProduceKind.VEGETABLE, vegetables.take(6).associateWith { 1 })

        assertEquals(vegetables.take(6), slices.map { it.produce })
    }
}
