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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.R
import personal.zaytiri.foodtracker.domain.ai.analyzeLastSixMonthsPatterns
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.formatAnalysisResult
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.formatMeals
import personal.zaytiri.foodtracker.domain.models.StatisticsModel
import personal.zaytiri.foodtracker.domain.models.StatisticsTimePeriod
import personal.zaytiri.foodtracker.domain.models.Tag
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.AnimatedNumber
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.PageTitle
import personal.zaytiri.foodtracker.ui.theme.Black
import personal.zaytiri.foodtracker.ui.theme.HealthyColor
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.ModeratelyHealthyColor
import personal.zaytiri.foodtracker.ui.theme.NoDataColor
import personal.zaytiri.foodtracker.ui.theme.NotHealthyColor
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatisticsPage(
    onNavigateBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
    ) {
        PageTitle(
            "Statistics",
        )

        AiAnalysis()

        StatisticsComponent()
    }
}

@Composable
fun StatisticsComponent(
) {
    val viewModel = LocalViewModel.current

    var animationTriggered by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        viewModel.loadAllTimeStatistics()
        viewModel.loadLastThreeMonthsMeals(LocalDate.now())
        animationTriggered = 1f
    }

    val animationTime = 1000

    val growthScale by animateFloatAsState(
        targetValue = animationTriggered,
        animationSpec = tween(durationMillis = animationTime, easing = FastOutSlowInEasing),
        label = "growingAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "All Time Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Turquoise
            )
        }

        ShowHealthScoreCircle(
            viewModel.statistics,
            growthScale,
            animationTime
        )

        StatisticsSummaryCard(
            viewModel.statistics,
            animationTime
        )

        StackedBarChart(
            growthScale
        )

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

@Composable
fun AiAnalysis() {
    val viewModel = LocalViewModel.current

    val scope = rememberCoroutineScope()

    var showAnalysisDialog by remember { mutableStateOf(false) }
    var showWarningDialog by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisResult = remember { mutableStateMapOf<String, String>() }

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(
            onClick = {
                showWarningDialog = true
            },
        ) {
            Icon(
                ImageVector.vectorResource(id = R.drawable.generative),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
    }

    if (showWarningDialog) {
        AlertDialog(
            onDismissRequest = { showWarningDialog = false },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "This app uses an AI model to analyze all your meal entries made in the last 3 months." +
                                "\nIf you are NOT OK with this, simply 'Dismiss' this warning.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                        color = Black
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showWarningDialog = false }) {
                    Text("Dismiss", color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWarningDialog = false
                        showAnalysisDialog = true
                        isAnalyzing = true
                        scope.launch {
                            val formattedMeals = formatMeals(viewModel.lastThreeMonthsMeals)
                            analysisResult.putAll(
                                formatAnalysisResult(analyzeLastSixMonthsPatterns(formattedMeals))
                            )
                            isAnalyzing = false
                        }
                    },
                    enabled = !isAnalyzing
                ) { Text("Continue") }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = White
        )
    }

    if (showAnalysisDialog) {
        AlertDialog(
            onDismissRequest = { if (!isAnalyzing) showAnalysisDialog = false },
            title = {
                Text(
                    text = "Analysis (last 3 months)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Turquoise
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Here you can learn about your eating patterns and what to improve.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                        color = Black
                    )

                    if (isAnalyzing) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Turquoise)
                            Text(
                                "Analyzing your meal entries...",
                                modifier = Modifier.padding(top = 8.dp),
                                color = Black
                            )
                        }
                    } else {
                        SelectionContainer {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                analysisResult.forEach { (category, explanation) ->
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Turquoise
                                    )
                                    Text(
                                        text = explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Black.copy(alpha = 0.8f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "AI analysis is based on your logged entries and should not replace professional medical advice.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Turquoise
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showAnalysisDialog = false },
                    enabled = !isAnalyzing
                ) { Text("Ok") }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = White
        )
    }
}