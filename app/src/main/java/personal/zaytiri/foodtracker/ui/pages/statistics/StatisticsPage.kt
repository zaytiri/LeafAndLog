package personal.zaytiri.foodtracker.ui.pages.statistics

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.LocalFeatureFlagProvider
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.domain.models.StatisticsModel
import personal.zaytiri.foodtracker.domain.models.StatisticsTimePeriod
import personal.zaytiri.foodtracker.domain.models.Tag
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.AnimatedNumber
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.PageTitle
import personal.zaytiri.foodtracker.ui.theme.HealthyColor
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.ModeratelyHealthyColor
import personal.zaytiri.foodtracker.ui.theme.NoDataColor
import personal.zaytiri.foodtracker.ui.theme.NotHealthyColor
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatisticsPage(
    onNavigateBack: () -> Unit,
) {
    val featureFlagProvider = LocalFeatureFlagProvider.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
    ) {
        PageTitle(
            "Statistics",
        )

        if (featureFlagProvider.isAiAnalysisEnabled()) {
            AiAnalysis()
        }

        StatisticsComponent()
    }
}

@Composable
fun StatisticsComponent(
) {
    val viewModel = LocalViewModel.current
    val featureFlagProvider = LocalFeatureFlagProvider.current

    var startDate by remember { mutableStateOf(LocalDate.now().minusMonths(6)) }
    var endDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var isDataLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isDataLoaded = false

        viewModel.loadGeneralStatistics(startDate, endDate)

        if (featureFlagProvider.isAiAnalysisEnabled()) {
            viewModel.loadLastThreeMonthsMeals(LocalDate.now())
        }

        viewModel.loadDataForHeatMap(startDate, endDate)
        isDataLoaded = true
    }

    val animationTime = 1000
    val growthScale by animateFloatAsState(
        targetValue = if (isDataLoaded) 1f else 0f,
        animationSpec = tween(durationMillis = animationTime, easing = FastOutSlowInEasing),
        label = "growingAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        
        DateRangePillButton(
            startDate,
            endDate,
            onClick = { showDatePicker = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (showDatePicker) {
            MinimalDateRangePicker(
                onRangeSelected = { startMillis, endMillis ->
                    startDate = Instant.ofEpochMilli(startMillis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                    endDate = Instant.ofEpochMilli(endMillis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()

                    showDatePicker = false
                    viewModel.loadGeneralStatistics(startDate, endDate)
                    viewModel.loadDataForHeatMap(startDate, endDate)
                },
                onDismiss = { showDatePicker = false }
            )
        }

        ShowHealthScoreCircle(
            viewModel.statistics,
            growthScale,
            animationTime
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatisticsSummaryCard(
            viewModel.statistics,
            animationTime
        )

        Spacer(modifier = Modifier.height(12.dp))

        MealHealthHeatmapSection(viewModel.heatMapData, startDate, endDate)

        val featureFlagProvider = LocalFeatureFlagProvider.current

        if (featureFlagProvider.isDailyStatisticsBarChartEnabled()) {
            StackedBarChart(
                growthScale
            )
        }
    }
}

@Composable
fun DateRangePillButton(
    startDate: LocalDate,
    endDate: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val formatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val tealAccent = Color(0xFF3A94A6)

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DateRange,
                contentDescription = "Select date range",
                tint = tealAccent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "${startDate.format(formatter)} – ${endDate.format(formatter)}",
                color = Color(0xFF1E2429),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Color(0xFF6E7A84),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun MinimalDateRangePicker(
    onRangeSelected: (startMillis: Long, endMillis: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDateRangePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val start = state.selectedStartDateMillis
                    val end = state.selectedEndDateMillis
                    if (start != null && end != null) {
                        onRangeSelected(start, end)
                    }
                },
                enabled = state.selectedStartDateMillis != null && state.selectedEndDateMillis != null
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        DateRangePicker(state = state, modifier = Modifier.weight(1f))
    }
}

@Composable
fun ShowHealthScoreCircle(
    statisticsModel: StatisticsModel,
    growthScale: Float,
    animationTime: Int,
) {
    val totalMeals = statisticsModel.totalMeals

    val healthyMealsCount = statisticsModel.totalHealthyMeals
    val moderatelyHealthyMealsCount = statisticsModel.totalModeratelyHealthyMeals
    val notHealthyMealsCount = statisticsModel.totalNotHealthyMeals

    val scorePercentage =
        if (totalMeals > 0) ((statisticsModel.totalMealsScore / totalMeals) * 100) else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .padding(12.dp)
                .size(175.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize(),
            ) {
                if (totalMeals == 0) {
                    showEmptyDataCircle()
                } else {
                    var startAngle = 90f

                    val moderatelyHealthyArcLength =
                        ((moderatelyHealthyMealsCount.toFloat() / totalMeals) * 360f) * growthScale
                    if (moderatelyHealthyMealsCount > 0) {
                        showDataCircle(
                            ModeratelyHealthyColor,
                            startAngle,
                            moderatelyHealthyArcLength,
                        )
                    }
                    startAngle += moderatelyHealthyArcLength

                    val healthyArcLength =
                        ((healthyMealsCount.toFloat() / totalMeals) * 360f) * growthScale
                    if (healthyMealsCount > 0) {
                        showDataCircle(
                            HealthyColor,
                            startAngle,
                            healthyArcLength
                        )
                    }
                    startAngle += healthyArcLength

                    val notHealthyArcLength =
                        ((notHealthyMealsCount.toFloat() / totalMeals) * 360f) * growthScale
                    if (notHealthyMealsCount > 0) {
                        showDataCircle(
                            NotHealthyColor,
                            startAngle,
                            notHealthyArcLength,
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row {
                    AnimatedNumber(
                        targetValue = scorePercentage.toInt(),
                        style = MaterialTheme.typography.displayLarge,
                        animationTime = animationTime
                    )
                    Text(
                        text = "%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    text = "Health Score",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

fun DrawScope.showEmptyDataCircle() {
    drawArc(
        color = NoDataColor.copy(alpha = 0.3f),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = 40f, cap = StrokeCap.Round)
    )
}

fun DrawScope.showDataCircle(
    color: Color,
    startAngle: Float,
    arcLength: Float,
) {
    val gapDegrees = 20f
    val strokeWidth = 40f

    drawArc(
        color = color,
        startAngle = startAngle + (gapDegrees / 2),
        sweepAngle = arcLength - gapDegrees,
        useCenter = false,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
}

@Composable
fun StatisticsSummaryCard(
    statisticsModel: StatisticsModel,
    animationTime: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedNumber(
                        targetValue = statisticsModel.totalMeals,
                        style = MaterialTheme.typography.displayMedium,
                        animationTime = animationTime
                    )
                    Text(
                        text = "Total Meals",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                }
            }

            VerticalDivider(
                modifier = Modifier
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                thickness = 1.dp,
                color = Color.LightGray.copy(alpha = 0.5f)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                StatRow(
                    label = Tag.HEALTHY.label,
                    value = statisticsModel.totalHealthyMeals,
                    color = HealthyColor,
                    animationTime
                )
                StatRow(
                    label = Tag.MODERATELY_HEALTHY.label,
                    value = statisticsModel.totalModeratelyHealthyMeals,
                    color = ModeratelyHealthyColor,
                    animationTime
                )
                StatRow(
                    label = Tag.NOT_HEALTHY.label,
                    value = statisticsModel.totalNotHealthyMeals,
                    color = NotHealthyColor,
                    animationTime
                )
            }
        }
    }
}

@Composable
fun StatRow(
    label: String,
    value: Int,
    color: Color,
    animationTime: Int
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, shape = CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        AnimatedNumber(
            targetValue = value,
            color = color,
            style = MaterialTheme.typography.bodyLarge,
            animationTime = animationTime
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun StackedBarChart(
    growthScale: Float
) {
    val viewModel = LocalViewModel.current
    var timePeriodToSearch by remember { mutableStateOf(StatisticsTimePeriod.LAST_WEEK.label) }

    val maxMealsAcrossWeek =
        viewModel.lastWeekStatistics.maxOfOrNull { it.value.totalMeals }?.coerceAtLeast(1)

    LaunchedEffect(timePeriodToSearch) {
        viewModel.loadStatisticsForTimePeriod(StatisticsModel.getTimePeriod(timePeriodToSearch))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Daily Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Turquoise
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            viewModel.lastWeekStatistics.values.forEach { day ->
                StackedBar(
                    stats = day,
                    maxMeals = maxMealsAcrossWeek,
                    modifier = Modifier.weight(1f),
                    growthScale = growthScale
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            viewModel.lastWeekStatistics.map {
                it.key.dayOfWeek.getDisplayName(
                    TextStyle.SHORT,
                    Locale.ENGLISH
                )
            }.forEach { dayLabel ->
                Text(
                    text = dayLabel,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = Turquoise
                )
            }
        }
    }
}

@Composable
fun StackedBar(
    stats: StatisticsModel,
    maxMeals: Int?,
    modifier: Modifier = Modifier,
    growthScale: Float
) {

    Canvas(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 6.dp)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        val pixelPerMeal = if (maxMeals != null) canvasHeight / maxMeals else canvasHeight / 1

        val healthyH = stats.totalHealthyMeals * pixelPerMeal * growthScale
        val moderateH = stats.totalModeratelyHealthyMeals * pixelPerMeal * growthScale
        val unhealthyH = stats.totalNotHealthyMeals * pixelPerMeal * growthScale

        var currentBottom = canvasHeight

        if (stats.totalMeals == 0) {
            val defaultHeight = 2f
            drawRoundRect(
                color = NoDataColor,
                topLeft = Offset(0f, currentBottom - defaultHeight),
                size = Size(canvasWidth, defaultHeight),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        if (unhealthyH > 0) {
            drawRoundRect(
                color = NotHealthyColor,
                topLeft = Offset(0f, currentBottom - unhealthyH),
                size = Size(canvasWidth, unhealthyH),
                cornerRadius = CornerRadius(4f, 4f)
            )
            currentBottom -= unhealthyH
        }

        if (moderateH > 0) {
            drawRect(
                color = ModeratelyHealthyColor,
                topLeft = Offset(0f, currentBottom - moderateH),
                size = Size(canvasWidth, moderateH)
            )
            currentBottom -= moderateH
        }

        if (healthyH > 0) {
            drawRoundRect(
                color = HealthyColor,
                topLeft = Offset(0f, currentBottom - healthyH),
                size = Size(canvasWidth, healthyH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

