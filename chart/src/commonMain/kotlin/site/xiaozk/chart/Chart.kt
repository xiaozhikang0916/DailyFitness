package site.xiaozk.chart

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.vicoTheme
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import kotlin.jvm.JvmInline
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toLocalDateTime
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/4/5
 */

@Composable
fun LineChart(
    line: BodyChartLine,
    displayMonth: YearMonth,
    modifier: Modifier = Modifier,
) {
    val model = remember(line) { line.chartModel }
    val points = remember(line) { line.points }
    val rangeProvider = remember(line, displayMonth) {
        CartesianLayerRangeProvider.fixed(
            minX = 1.0,
            maxX = displayMonth.numberOfDays.toDouble(),
            minY = line.minY.displayFloor().coerceAtLeast(0f).toDouble(),
            // Vico requires a non-zero-height y range, so fall back to 0..1 when there’s no data.
            maxY = if (points.isEmpty()) 1.0 else line.maxY.displayCeil().toDouble(),
        )
    }
    val guidelineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
    ProvideVicoTheme(rememberM3VicoTheme()) {
        val lineColor = vicoTheme.lineCartesianLayerColors.first()
        val singlePoint =
            if (points.size == 1) {
                // A single entry can’t be drawn as a line, so add a point marker for it.
                LineCartesianLayer.PointProvider.single(
                    LineCartesianLayer.Point(rememberShapeComponent(Fill(lineColor), CircleShape))
                )
            } else {
                null
            }
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberLineCartesianLayer(
                    lineProvider = LineCartesianLayer.LineProvider.series(
                        LineCartesianLayer.rememberLine(
                            fill = LineCartesianLayer.LineFill.single(Fill(lineColor)),
                            pointProvider = singlePoint,
                        )
                    ),
                    rangeProvider = rangeProvider,
                ),
                startAxis = VerticalAxis.rememberStart(
                    valueFormatter = CartesianValueFormatter { _, value, _ ->
                        formatTwoDecimals(value)
                    },
                    guideline = rememberAxisGuidelineComponent(fill = Fill(guidelineColor)),
                ),
                bottomAxis = HorizontalAxis.rememberBottom(),
            ),
            model = model,
            modifier = modifier,
            // Match the previous non-scrollable chart: fixed point spacing, no pan or zoom.
            scrollState = rememberVicoScrollState(scrollEnabled = false),
            zoomState = rememberVicoZoomState(zoomEnabled = false),
        )
    }
}

@JvmInline
value class BodyChartLine(
    val line: List<BodyChartPoint>,
) {
    val minY: Float
        get() = line.minByOrNull { it.value }?.value ?: 0f
    val maxY: Float
        get() = line.maxByOrNull { it.value }?.value ?: 0f
    val chartModel: CartesianChartModel
        get() = CartesianChartModel(
            LineCartesianLayerModel.build {
                if (points.isEmpty()) {
                    // Vico rejects empty series, so use a single invisible point to keep the axes
                    // visible when the month has no data.
                    series(listOf(1), listOf(0))
                } else {
                    series(
                        points.map { it.first },
                        points.map { it.second },
                    )
                }
            }
        )

    /** The day-to-value points of the chart, with one point per day and non-positive values dropped. */
    val points: List<Pair<Int, Float>>
        get() = line.groupBy { it.date }
            .entries
            .sortedBy { it.key }
            .mapNotNull { (date, points) ->
                points.filter { it.value > 0 }
                    .minByOrNull { it.value }
                    ?.let { date to it.value }
            }
}

data class BodyChartPoint(
    val instant: Instant,
    val value: Float,
) {
    val date: Int
        get() = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date.day
}

internal fun Float.displayFloor(): Float {
    if (this == 0f) return 0f
    val digits = log10(this).toInt()
    return this - this.mod(10f.pow(digits))
}

internal fun Float.displayCeil(): Float {
    if (this == 0f) return 0f
    val digits = log10(this).toInt()
    return (this.div(10f.pow(digits)) + 1).toInt().times(10f.pow(digits))
}


private fun formatTwoDecimals(value: Double): String {
    val rounded = (value * 100.0).roundToLong()
    val sign = if (rounded < 0) "-" else ""
    val absolute = if (rounded < 0) -rounded else rounded
    return "$sign${absolute / 100}.${(absolute % 100).toString().padStart(2, '0')}"
}
