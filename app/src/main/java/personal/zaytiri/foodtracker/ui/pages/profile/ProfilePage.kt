package personal.zaytiri.foodtracker.ui.pages.profile

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.LocalFeatureFlagProvider
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.domain.models.WeightModel
import personal.zaytiri.foodtracker.ui.notifications.NotificationReceiver
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.PageTitle
import personal.zaytiri.foodtracker.ui.theme.Black
import personal.zaytiri.foodtracker.ui.theme.Gray
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

@Composable
fun ProfilePage(
    onNavigateBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
    ) {

        PageTitle(
            "Profile",
        )

        TestNotification()

        UserCardComponent()

        val featureFlagProvider = LocalFeatureFlagProvider.current

        if (featureFlagProvider.isWeightOverviewChartEnabled()) {
            MonthlyWeightChartWithAdd()
        }
    }
}

@Composable
fun TestNotification() {
    val context = LocalContext.current
    val featureFlagProvider = LocalFeatureFlagProvider.current

    if (featureFlagProvider.areNotificationsEnabled()) {
        Button(onClick = {
            val testIntent = Intent(context, NotificationReceiver::class.java).apply {
                `package` = context.packageName
                action = "ADD_MEAL"
            }
            context.sendBroadcast(testIntent)
        }) {
            Text("Test Notification Instantly")
        }
    }
}

@Composable
fun UserCardComponent(
) {
    val viewModel = LocalViewModel.current

    var isEditing by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf(viewModel.user.userName) }

    Column(
        modifier = Modifier
            .padding(top = 8.dp, start = 18.dp, end = 18.dp, bottom = 18.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                IconButton(
                    onClick = {
                        if (isEditing) viewModel.editUser(viewModel.user.userId, username)
                        isEditing = !isEditing
                    },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                        contentDescription = "Edit Username",
                        tint = Turquoise
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(vertical = 16.dp),
                ) {
                    if (isEditing) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Start),
                            modifier = Modifier
                                .width(200.dp)
                                .padding(vertical = 4.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = Turquoise,
                                focusedLabelColor = Turquoise
                            )
                        )
                    } else {
                        Text(
                            text = username,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                    }

                    Text(
                        text = "Username",
                        style = MaterialTheme.typography.labelMedium,
                        color = Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyWeightChartWithAdd(
) {
    val viewModel = LocalViewModel.current
    var showDialog by remember { mutableStateOf(false) }
    var weightInput by remember { mutableStateOf("") }
    var weightDateInput by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = weightDateInput.atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = millis
                        }
                        weightDateInput = LocalDate.of(
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH) + 1,
                            calendar.get(Calendar.DAY_OF_MONTH)
                        )
                    }
                    showDatePicker = false
                }) { Text("OK", color = Turquoise) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    text = "Add Weight Entry",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Turquoise
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Note: If a weight value already exists associated to the date, it will replace the existent weight value.",
                        modifier = Modifier.padding(bottom = 8.dp),
                        Black
                    )
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Enter weight (kg)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Turquoise,
                            focusedLabelColor = Turquoise,
                            focusedTextColor = Black,
                            unfocusedTextColor = Black,
                        )
                    )
                    OutlinedTextField(
                        value = weightDateInput.toString(),
                        onValueChange = { },
                        label = { Text("Enter date") },
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true },
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Turquoise,
                            focusedLabelColor = Turquoise,
                            focusedTextColor = Black,
                            unfocusedTextColor = Gray,
                            disabledTextColor = Black,
                            disabledBorderColor = Gray,
                            disabledLabelColor = Gray
                        ),
                        trailingIcon = {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = null,
                                tint = Turquoise
                            )
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val value = weightInput.toFloatOrNull()
                        if (value != null) {
                            viewModel.addWeight(
                                WeightModel(
                                    id = "",
                                    weight = value,
                                    date = weightDateInput
                                )
                            )
                            showDialog = false
                            weightInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Turquoise)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            containerColor = White
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Weight Overview (Last 30 days)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Turquoise
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = { showDialog = true },
                modifier = Modifier
                    .background(Turquoise.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Weight",
                    tint = Turquoise
                )
            }
        }

        MonthlyWeightChart()
    }
}

@Composable
fun MonthlyWeightChart() {
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState.maxValue) {
        if (scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    val viewModel = LocalViewModel.current
    LaunchedEffect(Unit) {
        viewModel.loadUserWeights()
    }

    val sortedDataMap = viewModel.lastMonthWeights
    val sortedEntries = sortedDataMap.entries.sortedBy { it.key }

    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)

    val weights = sortedEntries.map { it.value.weight }
    val maxWeight = (weights.maxOrNull() ?: 100f) + 5f
    val minWeight = (weights.minOrNull() ?: 0f) - 5f
    val weightRange = (maxWeight - minWeight).coerceAtLeast(1f)

    val dayWidth = 25.dp
    val totalWidth = dayWidth * sortedEntries.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .horizontalScroll(scrollState)
        ) {
            Canvas(
                modifier = Modifier
                    .width(totalWidth)
                    .fillMaxHeight()
                    .padding(top = 25.dp, bottom = 10.dp)
            ) {
                val canvasHeight = size.height
                val dayWidthPx = dayWidth.toPx()

                val points = sortedEntries.mapIndexed { index, entry ->
                    val x = (index * dayWidthPx) + (dayWidthPx / 2f)
                    val normalizedWeight = (entry.value.weight - minWeight) / weightRange
                    val y = canvasHeight - (normalizedWeight * canvasHeight)
                    Offset(x, y)
                }

                if (points.size > 1) {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Turquoise,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                points.forEachIndexed { index, point ->
                    drawCircle(color = Turquoise, radius = 4.dp.toPx(), center = point)
                    drawCircle(color = Color.White, radius = 2.dp.toPx(), center = point)

                    val weightValue = sortedEntries[index].value.weight.toString()
                    val textLayoutResult = textMeasurer.measure(weightValue, labelStyle)

                    drawText(
                        textLayoutResult = textLayoutResult,
                        color = Color.DarkGray,
                        topLeft = Offset(
                            x = point.x - (textLayoutResult.size.width / 2),
                            y = point.y - textLayoutResult.size.height - 5.dp.toPx()
                        )
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .width(totalWidth)
                .horizontalScroll(scrollState)
        ) {
            sortedEntries.forEach { entry ->
                Text(
                    text = entry.key.dayOfMonth.toString(),
                    modifier = Modifier.width(dayWidth),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}