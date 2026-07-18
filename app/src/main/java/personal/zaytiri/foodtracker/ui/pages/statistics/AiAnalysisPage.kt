package personal.zaytiri.foodtracker.ui.pages.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.LocalShowSnackbar
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.R
import personal.zaytiri.foodtracker.domain.ai.analyzeLastMonthsPatterns
import personal.zaytiri.foodtracker.domain.models.AiAnalysisModel
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.formatAnalysisResult
import personal.zaytiri.foodtracker.domain.models.MealModel.Companion.formatMeals
import personal.zaytiri.foodtracker.ui.theme.Black
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White
import java.time.LocalDate

@Composable
fun AiAnalysis() {
    val viewModel = LocalViewModel.current
    val onShowMessage = LocalShowSnackbar.current

    val scope = rememberCoroutineScope()

    var showAnalysisDialog by remember { mutableStateOf(false) }
    var showWarningDialog by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisResult = remember { mutableStateMapOf<String, String>() }

    fun abortAnalysis(message: String) {
        onShowMessage(message)
        isAnalyzing = false
        showAnalysisDialog = false
    }

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(
            onClick = {
                showWarningDialog = true
                viewModel.loadLastAiAnalysis()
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
                            if (formattedMeals == "") {
                                abortAnalysis("No meals to analyze. Try adding more meals.")
                                return@launch
                            }

                            if (viewModel.lastAiAnalysis.isValid()) {
                                val formattedResult =
                                    formatAnalysisResult(viewModel.lastAiAnalysis.analysisDescription)

                                if (formattedResult == null) {
                                    abortAnalysis("Something went wrong while analyzing. Please try again.")
                                    return@launch
                                }

                                analysisResult.putAll(formattedResult)
                                onShowMessage("The analysis was generated on " + viewModel.lastAiAnalysis.generatedDate.toString() + ".")
                                isAnalyzing = false
                                return@launch
                            }

                            val analysis = analyzeLastMonthsPatterns(formattedMeals)
                            val formattedResult = formatAnalysisResult(analysis)

                            if (formattedResult == null) {
                                abortAnalysis("Something went wrong while analyzing. Please try again.")
                                return@launch
                            }
                            viewModel.addAiAnalysis(
                                AiAnalysisModel(
                                    analysisDescription = analysis,
                                    generatedDate = LocalDate.now()
                                )
                            )
                            analysisResult.putAll(formattedResult)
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

