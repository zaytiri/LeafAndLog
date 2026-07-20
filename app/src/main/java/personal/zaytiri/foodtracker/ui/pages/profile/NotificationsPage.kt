package personal.zaytiri.foodtracker.ui.pages.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.ui.notifications.NotificationScheduler
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.PageTitle
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.TextColor
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import java.time.LocalDateTime
import java.util.Locale.getDefault


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsPage() {

    val viewModel = LocalViewModel.current
    val context = LocalContext.current
    val selectedTime = remember { mutableStateOf("Disabled") }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
    ) {

        PageTitle(
            "Notifications Preferences",
        )

        Column(
            modifier = Modifier
                .padding(top = 8.dp, start = 18.dp, end = 18.dp, bottom = 18.dp)
        ) {

            Text(
                text = "Set daily reminders so you never forget to log a meal.",
                fontSize = 14.sp,
                color = TextColor,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            viewModel.categories.forEach { category ->

                val timePickerState = rememberTimePickerState(
                    initialHour = LocalDateTime.now().hour,
                    initialMinute = LocalDateTime.now().minute,
                    is24Hour = false,
                )

                OutlinedButton(onClick = { showTimePicker = true }) {
                    Text(
                        text = category.name.uppercase(getDefault()) + " - Select Time: ${timePickerState.hour}:${
                            timePickerState.minute.toString().padStart(2, '0')
                        }",
                        color = Turquoise
                    )
                }

                if (showTimePicker) {
                    DatePickerDialog(
                        onDismissRequest = { showTimePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                showTimePicker = false
                                NotificationScheduler().scheduleMealReminder(
                                    context,
                                    timePickerState.hour,
                                    timePickerState.minute
                                )
                            }) { Text("OK") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                        }
                    ) {
                        Box(modifier = Modifier.padding(24.dp)) {
                            TimePicker(state = timePickerState)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

        }
    }
}
