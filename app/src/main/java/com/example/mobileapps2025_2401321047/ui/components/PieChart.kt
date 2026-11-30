package com.example.mobileapps2025_2401321047.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileapps2025_2401321047.ui.theme.FinanceAdvisorTheme

data class PieSlice(val value: Long, val color: Color)

/**
 * Colors for chart slices, taken from the theme (no hardcoded colors), so they adapt to
 * light and dark mode. If there are more slices than colors, the list repeats.
 */
@Composable
fun chartColors(): List<Color> = with(MaterialTheme.colorScheme) {
    listOf(primary, tertiary, error, secondary, primaryContainer, tertiaryContainer, errorContainer, outline)
}

/**
 * Pie chart drawn by hand: every slice is an arc (Canvas.drawArc) whose angle is
 * proportional to its share: sweep = 360° × value / total. Drawing starts at 12 o'clock (−90°).
 * A thin line in the surface color separates the slices.
 */
@Composable
fun PieChart(slices: List<PieSlice>, description: String, modifier: Modifier = Modifier) {
    val separatorColor = MaterialTheme.colorScheme.surface
    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            // Screen readers cannot "see" a drawing, so the chart gets a text description.
            .semantics { contentDescription = description },
    ) {
        val total = slices.sumOf { it.value }.toFloat()
        if (total <= 0f) return@Canvas

        val diameter = size.minDimension
        val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
        val arcSize = Size(diameter, diameter)
        var startAngle = -90f

        slices.forEach { slice ->
            val sweep = 360f * slice.value / total
            drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
            )
            if (slices.size > 1) {
                drawArc(
                    color = separatorColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            startAngle += sweep
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PieChartPreview() {
    FinanceAdvisorTheme {
        Surface {
            val colors = chartColors()
            PieChart(
                slices = listOf(500L, 290L, 135L, 72L).mapIndexed { i, v -> PieSlice(v, colors[i]) },
                description = "",
                modifier = Modifier.size(180.dp),
            )
        }
    }
}
