package com.smartbite.app.ui.stats

import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLineComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.compose.common.insets
import com.patrykandpatrick.vico.compose.common.shape.dashedShape
import com.patrykandpatrick.vico.compose.common.shape.rounded
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.ColumnCartesianLayerModel
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.decoration.HorizontalLine
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.common.Position
import com.patrykandpatrick.vico.core.common.component.LineComponent
import com.patrykandpatrick.vico.core.common.data.ExtraStore
import com.patrykandpatrick.vico.core.common.shape.CorneredShape
import com.patrykandpatrick.vico.core.common.shape.Shape
import com.smartbite.app.domain.model.DailyNutrition
import com.smartbite.app.domain.model.MacroSummary
import com.smartbite.app.ui.theme.SmartBiteTheme
import com.smartbite.app.util.SmartBiteFormatters
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private const val MinChartMaxCalories = 2000.0

internal fun formatCaloriesThousands(value: Int): String {
    val formatter = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
    return formatter.format(value)
}

@Composable
fun WeeklyCaloriesBarChart(
    weeklyNutrition: List<DailyNutrition>,
    dailyCalorieGoal: Int,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val isPreview = LocalInspectionMode.current

    val normalizedDays = remember(weeklyNutrition) {
        val byDay = weeklyNutrition.associateBy { it.dayOfWeek }
        (1..7).map { day ->
            byDay[day] ?: DailyNutrition(
                dayOfWeek = day,
                calories = 0,
                protein = 0f,
                carbs = 0f,
                fat = 0f
            )
        }
    }

    val yAxisMax = remember(normalizedDays, dailyCalorieGoal) {
        val highestDay = normalizedDays.maxOfOrNull { it.calories } ?: 0
        val peak = max(highestDay, dailyCalorieGoal).toDouble()
        if (peak <= 0.0) {
            MinChartMaxCalories
        } else {
            ceil((peak * 1.2) / 500.0) * 500.0
        }
    }

    val normalColumn = rememberLineComponent(
        fill = fill(colorScheme.primaryContainer),
        thickness = 22.dp,
        shape = CorneredShape.rounded(all = 7.dp)
    )
    val overGoalColumn = rememberLineComponent(
        fill = fill(colorScheme.primary),
        thickness = 22.dp,
        shape = CorneredShape.rounded(all = 7.dp)
    )

    val columnProvider = remember(normalColumn, overGoalColumn, dailyCalorieGoal) {
        object : ColumnCartesianLayer.ColumnProvider {
            override fun getColumn(
                entry: ColumnCartesianLayerModel.Entry,
                seriesIndex: Int,
                extraStore: ExtraStore
            ): LineComponent {
                return if (dailyCalorieGoal > 0 && entry.y > dailyCalorieGoal) {
                    overGoalColumn
                } else {
                    normalColumn
                }
            }

            override fun getWidestSeriesColumn(
                seriesIndex: Int,
                extraStore: ExtraStore
            ): LineComponent = normalColumn
        }
    }

    val rangeProvider = remember(yAxisMax) {
        CartesianLayerRangeProvider.fixed(
            minX = 1.0,
            maxX = 7.0,
            minY = 0.0,
            maxY = yAxisMax
        )
    }

    val dataLabelComponent = rememberTextComponent(
        color = colorScheme.onSurface,
        textSize = typography.labelSmall.fontSize,
        typeface = Typeface.DEFAULT_BOLD,
        margins = insets(bottom = 4.dp)
    )

    val dataLabelFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            val kcal = value.roundToInt()
            if (kcal > 0) kcal.toString() else " "
        }
    }

    val goalLineComponent = rememberLineComponent(
        fill = fill(colorScheme.primary),
        thickness = 1.5.dp,
        shape = dashedShape(dashLength = 6.dp, gapLength = 4.dp)
    )

    val goalLabelBackground = rememberShapeComponent(
        fill = fill(colorScheme.primary),
        shape = CorneredShape.rounded(all = 8.dp)
    )

    val goalLabelComponent = rememberTextComponent(
        color = colorScheme.onPrimary,
        textSize = typography.labelSmall.fontSize,
        typeface = Typeface.DEFAULT_BOLD,
        padding = insets(horizontal = 6.dp, vertical = 2.dp),
        margins = insets(bottom = 3.dp),
        background = goalLabelBackground
    )

    val goalDecoration = remember(dailyCalorieGoal, goalLineComponent, goalLabelComponent) {
        HorizontalLine(
            y = { dailyCalorieGoal.toDouble() },
            line = goalLineComponent,
            labelComponent = goalLabelComponent,
            label = { "Mục tiêu ${formatCaloriesThousands(dailyCalorieGoal)}" },
            horizontalLabelPosition = Position.Horizontal.End,
            verticalLabelPosition = Position.Vertical.Top
        )
    }

    val startAxisLabel = rememberAxisLabelComponent(
        color = colorScheme.onSurface.copy(alpha = 0.65f),
        textSize = typography.labelSmall.fontSize
    )
    val startAxisGuideline = rememberAxisGuidelineComponent(
        fill = fill(colorScheme.onSurface.copy(alpha = 0.08f)),
        thickness = 1.dp,
        shape = Shape.Rectangle
    )
    val startAxisFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            val v = value.roundToInt()
            when {
                v == 0 -> "0"
                v % 1000 == 0 -> "${v / 1000}k"
                v >= 1000 -> String.format(Locale.US, "%.1fk", v / 1000f)
                else -> v.toString()
            }
        }
    }

    val bottomAxisLine = rememberAxisLineComponent(
        fill = fill(colorScheme.onSurface.copy(alpha = 0.18f)),
        thickness = 1.dp
    )
    val bottomAxisLabel = rememberAxisLabelComponent(
        color = colorScheme.onSurface,
        textSize = typography.labelMedium.fontSize
    )
    val bottomAxisFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            SmartBiteFormatters.dayOfWeekShortLabel(value.roundToInt()).ifEmpty { " " }
        }
    }

    val vicoTheme = rememberM3VicoTheme(
        columnCartesianLayerColors = listOf(colorScheme.primaryContainer, colorScheme.primary),
        lineColor = colorScheme.onSurface.copy(alpha = 0.14f),
        textColor = colorScheme.onSurface
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nạp mỗi ngày",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface
                )
                Text(
                    text = "kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }

            ProvideVicoTheme(vicoTheme) {
                val columnLayer = rememberColumnCartesianLayer(
                    columnProvider = columnProvider,
                    dataLabel = dataLabelComponent,
                    dataLabelPosition = Position.Vertical.Top,
                    dataLabelValueFormatter = dataLabelFormatter,
                    rangeProvider = rangeProvider
                )
                val chart = rememberCartesianChart(
                    columnLayer,
                    startAxis = VerticalAxis.rememberStart(
                        line = null,
                        tick = null,
                        label = startAxisLabel,
                        guideline = startAxisGuideline,
                        valueFormatter = startAxisFormatter,
                        itemPlacer = remember { VerticalAxis.ItemPlacer.count(count = { 4 }) }
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(
                        line = bottomAxisLine,
                        tick = null,
                        guideline = null,
                        label = bottomAxisLabel,
                        valueFormatter = bottomAxisFormatter
                    ),
                    decorations = remember(goalDecoration) { listOf(goalDecoration) }
                )
                val scrollState = rememberVicoScrollState(scrollEnabled = false)

                if (isPreview) {
                    val previewModel = remember(normalizedDays) {
                        CartesianChartModel(
                            ColumnCartesianLayerModel.build {
                                series(
                                    x = normalizedDays.map { it.dayOfWeek },
                                    y = normalizedDays.map { it.calories }
                                )
                            }
                        )
                    }
                    CartesianChartHost(
                        chart = chart,
                        model = previewModel,
                        scrollState = scrollState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                } else {
                    val modelProducer = remember { CartesianChartModelProducer() }
                    LaunchedEffect(normalizedDays) {
                        modelProducer.runTransaction {
                            columnSeries {
                                series(
                                    x = normalizedDays.map { it.dayOfWeek },
                                    y = normalizedDays.map { it.calories }
                                )
                            }
                        }
                    }
                    CartesianChartHost(
                        chart = chart,
                        modelProducer = modelProducer,
                        scrollState = scrollState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendDot(
                    color = colorScheme.primaryContainer,
                    label = "Trong mục tiêu"
                )
                ChartLegendDot(
                    color = colorScheme.primary,
                    label = "Vượt mục tiêu"
                )
            }
        }
    }
}

@Composable
private fun ChartLegendDot(
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class MacroSlice(
    val label: String,
    val grams: Float,
    val percent: Float,
    val color: Color
)

@Composable
fun WeeklyMacroBreakdownChart(
    macroSummary: MacroSummary,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val percentages = remember(macroSummary) {
        SmartBiteFormatters.calculateMacroPercentages(macroSummary)
    }
    val totalGrams = macroSummary.totalCarbs + macroSummary.totalProtein + macroSummary.totalFat

    val slices = listOf(
        MacroSlice(
            label = "Carbs",
            grams = macroSummary.totalCarbs,
            percent = percentages.carbsPercent,
            color = colorScheme.primary
        ),
        MacroSlice(
            label = "Protein",
            grams = macroSummary.totalProtein,
            percent = percentages.proteinPercent,
            color = colorScheme.onSurface
        ),
        MacroSlice(
            label = "Fat",
            grams = macroSummary.totalFat,
            percent = percentages.fatPercent,
            color = colorScheme.secondary
        )
    )

    val trackColor = colorScheme.primaryContainer.copy(alpha = 0.45f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Cơ cấu Macro tuần",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Tỷ lệ theo khối lượng (g)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface.copy(alpha = 0.72f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${SmartBiteFormatters.formatQuantity(totalGrams)} g",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Donut chart
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        val arcSize = Size(diameter, diameter)

                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )

                        if (totalGrams > 0f) {
                            var startAngle = -90f
                            val activeSlices = slices.filter { it.percent > 0f }
                            val gapDegrees = if (activeSlices.size > 1) 4f else 0f
                            activeSlices.forEach { slice ->
                                val rawSweep = (slice.percent / 100f) * 360f
                                val sweep = (rawSweep - gapDegrees).coerceAtLeast(2f)
                                drawArc(
                                    color = slice.color,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(
                                        width = strokeWidth,
                                        cap = StrokeCap.Butt
                                    )
                                )
                                startAngle += rawSweep
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = SmartBiteFormatters.formatQuantity(totalGrams),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = "gram",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurface.copy(alpha = 0.68f)
                        )
                    }
                }

                // Legend list with % and grams
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    slices.forEach { slice ->
                        MacroLegendRow(slice = slice)
                    }
                }
            }

            // Horizontal proportional stacked bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(trackColor),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (totalGrams > 0f) {
                    slices.filter { it.percent > 0f }.forEach { slice ->
                        Box(
                            modifier = Modifier
                                .weight(slice.percent.coerceAtLeast(0.5f))
                                .fillMaxHeight()
                                .background(slice.color)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroLegendRow(
    slice: MacroSlice,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(slice.color)
            )
            Text(
                text = slice.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${slice.percent.roundToInt()}%",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${SmartBiteFormatters.formatQuantity(slice.grams)}g",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
            )
        }
    }
}

@Preview(
    name = "Nutrition Charts Preview",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun NutritionChartsPreview() {
    val sampleWeekly = listOf(
        DailyNutrition(dayOfWeek = 1, calories = 1740, protein = 95f, carbs = 210f, fat = 55f),
        DailyNutrition(dayOfWeek = 2, calories = 1890, protein = 110f, carbs = 230f, fat = 58f),
        DailyNutrition(dayOfWeek = 3, calories = 1660, protein = 92f, carbs = 195f, fat = 52f),
        DailyNutrition(dayOfWeek = 4, calories = 2020, protein = 120f, carbs = 245f, fat = 62f),
        DailyNutrition(dayOfWeek = 5, calories = 1850, protein = 105f, carbs = 220f, fat = 60f),
        DailyNutrition(dayOfWeek = 6, calories = 2130, protein = 125f, carbs = 260f, fat = 65f),
        DailyNutrition(dayOfWeek = 7, calories = 1550, protein = 88f, carbs = 185f, fat = 48f)
    )
    val sampleMacro = MacroSummary(
        totalProtein = 735f,
        totalCarbs = 1545f,
        totalFat = 400f
    )

    SmartBiteTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WeeklyCaloriesBarChart(
                weeklyNutrition = sampleWeekly,
                dailyCalorieGoal = 2000
            )
            WeeklyMacroBreakdownChart(
                macroSummary = sampleMacro
            )
        }
    }
}
