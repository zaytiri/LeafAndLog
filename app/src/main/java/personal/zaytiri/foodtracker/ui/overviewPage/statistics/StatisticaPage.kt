package personal.zaytiri.foodtracker.ui.overviewPage.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.domain.models.StatisticsModel
import personal.zaytiri.foodtracker.ui.overviewPage.PageTitle
import personal.zaytiri.foodtracker.ui.theme.HealthyColor
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.ModeratelyHealthyColor
import personal.zaytiri.foodtracker.ui.theme.NotHealthyColor

@Composable
fun StatisticsPage(
    onNavigateBack: () -> Unit,
) {
    val viewModel = LocalViewModel.current

    LaunchedEffect(Unit) {
        viewModel.loadStatistics()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(top = 20.dp)
    ) {
        PageTitle(
            "Statistics"
        )

        HealthScoreChart(
            viewModel.statistics
        )
    }
}

@Composable
fun HealthScoreChart(
    statisticsModel: StatisticsModel,
) {
    val totalMeals = statisticsModel.totalMeals

    val healthyMealsCount = statisticsModel.totalHealthyMeals
    val moderatelyHealthyMealsCount = statisticsModel.totalModeratelyHealthyMeals
    val notHealthyMealsCount = statisticsModel.totalNotHealthyMeals

    val scorePercentage =
        if (totalMeals > 0) ((statisticsModel.totalMealsScore / totalMeals) * 100) else 0f

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .padding(24.dp)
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
                        (moderatelyHealthyMealsCount.toFloat() / totalMeals) * 360f
                    if (moderatelyHealthyMealsCount > 0) {
                        showDataCircle(
                            ModeratelyHealthyColor,
                            startAngle,
                            moderatelyHealthyArcLength,
                        )
                    }
                    startAngle += moderatelyHealthyArcLength

                    val healthyArcLength = (healthyMealsCount.toFloat() / totalMeals) * 360f
                    if (healthyMealsCount > 0) {
                        showDataCircle(
                            HealthyColor,
                            startAngle,
                            healthyArcLength
                        )
                    }
                    startAngle += healthyArcLength

                    val notHealthyArcLength = (notHealthyMealsCount.toFloat() / totalMeals) * 360f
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
                    Text(
                        text = "${scorePercentage.toInt()}",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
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
        color = Color.LightGray.copy(alpha = 0.3f),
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