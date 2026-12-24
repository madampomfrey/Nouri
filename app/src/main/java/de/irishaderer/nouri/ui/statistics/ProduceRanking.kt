package de.irishaderer.nouri.ui.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.ui.label
import de.irishaderer.nouri.ui.theme.NouriTheme

/** Ein Stück des Kreisdiagramms. [produce] ist null, wenn es mehrere seltenere Sorten zusammenfasst. */
internal data class RankingSlice(val produce: Produce?, val weeks: Int)

/** Die häufigsten Sorten einer Art, bei Gleichstand alphabetisch. Der Rest wird zusammengefasst. */
internal fun rankingSlices(kind: ProduceKind, weeksPerProduce: Map<Produce, Int>): List<RankingSlice> {
    val ranked = Produce.entries
        .filter { it.kind == kind }
        .map { RankingSlice(it, weeksPerProduce[it] ?: 0) }
        .filter { it.weeks > 0 }
        .sortedByDescending { it.weeks }
    if (ranked.size <= MAX_NAMED_SLICES + 1) return ranked
    val others = ranked.drop(MAX_NAMED_SLICES).sumOf { it.weeks }
    return ranked.take(MAX_NAMED_SLICES) + RankingSlice(produce = null, weeks = others)
}

/** Mehr Farben wären im Kreis nicht mehr sicher zu unterscheiden. */
private const val MAX_NAMED_SLICES = 5

// Reihenfolge so gewählt, dass benachbarte Farben auch bei Farbfehlsichtigkeit unterscheidbar sind.
// Die letzte Farbe ist neutral und steht für den Rest.
private val LightSliceColors = listOf(
    Color(0xFF257DE0), Color(0xFFF47230), Color(0xFF00B894), Color(0xFFF2A600), Color(0xFFEE7FAC), Color(0xFF72796F),
)
private val DarkSliceColors = listOf(
    Color(0xFF338CED), Color(0xFFE76624), Color(0xFF00A888), Color(0xFFD28E05), Color(0xFFE24D8B), Color(0xFF8C9388),
)

@Composable
internal fun ProduceRankingCard(kind: ProduceKind, weeksPerProduce: Map<Produce, Int>) {
    val slices = rankingSlices(kind, weeksPerProduce)
    val colors = if (isSystemInDarkTheme()) DarkSliceColors else LightSliceColors
    val title = when (kind) {
        ProduceKind.VEGETABLE -> R.string.ranking_vegetables
        ProduceKind.FRUIT -> R.string.ranking_fruits
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column {
                Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(
                        if (slices.isEmpty()) R.string.ranking_empty else R.string.ranking_explanation,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (slices.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    DonutChart(slices.map { it.weeks }, colors, Modifier.size(112.dp))
                    // Die Legende nennt alle Werte, das Diagramm braucht daher keine eigene Beschreibung.
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        slices.forEachIndexed { index, slice -> LegendRow(slice, colors[index]) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendRow(slice: RankingSlice, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(12.dp).background(color, CircleShape))
        Text(
            text = stringResource(slice.produce?.label ?: R.string.ranking_others),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.ranking_weeks, slice.weeks),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun DonutChart(values: List<Int>, colors: List<Color>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val thickness = 24.dp.toPx()
        val diameter = size.minDimension - thickness
        // Schmale Lücke zwischen den Stücken, gemessen in der Mitte des Rings.
        val gap = if (values.size > 1) Math.toDegrees(2.dp.toPx() / (diameter / 2.0)).toFloat() else 0f
        val total = values.sum()
        var start = -90f
        values.forEachIndexed { index, value ->
            val sweep = 360f * value / total
            drawArc(
                color = colors[index],
                startAngle = start + gap / 2,
                sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                useCenter = false,
                topLeft = Offset(thickness / 2, thickness / 2),
                size = Size(diameter, diameter),
                style = Stroke(thickness),
            )
            start += sweep
        }
    }
}

@PreviewLightDark
@Composable
private fun ProduceRankingCardPreview() {
    NouriTheme {
        ProduceRankingCard(
            kind = ProduceKind.VEGETABLE,
            weeksPerProduce = Produce.entries.take(8).withIndex().associate { (index, produce) -> produce to 9 - index },
        )
    }
}
