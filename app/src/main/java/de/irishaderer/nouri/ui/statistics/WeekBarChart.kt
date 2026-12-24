package de.irishaderer.nouri.ui.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val MaxBarHeight = 72.dp

/** Ein Balken je Tag. Die Werte stehen direkt darüber, eine Achse ist deshalb nicht nötig. */
@Composable
internal fun WeekBarChart(
    start: LocalDate,
    counts: List<Int>,
    today: LocalDate,
    scaleMax: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Bottom) {
            counts.forEachIndexed { index, count ->
                val day = start.plusDays(index.toLong())
                val isFuture = day > today
                val description = "${day.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.GERMAN)}: $count"
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clearAndSetSemantics { if (!isFuture) contentDescription = description },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (isFuture) "" else count.toString(),
                        modifier = Modifier.padding(bottom = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(MaxBarHeight * (count.toFloat() / scaleMax))
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
                            ),
                    )
                }
            }
        }
        HorizontalDivider()
        Row(Modifier.padding(top = 4.dp).clearAndSetSemantics {}) {
            counts.indices.forEach { index ->
                val day = start.plusDays(index.toLong())
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.GERMAN).removeSuffix("."),
                        fontWeight = if (day == today) FontWeight.Bold else null,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}
