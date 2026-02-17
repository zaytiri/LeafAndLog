package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.yield
import personal.zaytiri.foodtracker.ui.models.MealModel
import personal.zaytiri.foodtracker.ui.theme.Gray
import personal.zaytiri.foodtracker.ui.theme.LightGray
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import java.time.LocalDate

@Preview
@Composable
fun CalendarPage() {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedDateOffset by remember { mutableStateOf(Offset.Zero) }

    val pathProgress = remember { Animatable(0f) }

    val meals = MealModel.getPreviewData()

    LaunchedEffect(selectedDate) {
        pathProgress.snapTo(0f)
        yield()
        pathProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2500, easing = LinearEasing)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(top = 100.dp)
    ) {
        WelcomeSection(
            "catarina"
        )

        MonthHeader(
            currentMonth = selectedDate,
            onPrevious = { selectedDate = selectedDate.minusDays(7) },
            onNext = { selectedDate = selectedDate.plusDays(7) },
            onToday = { selectedDate = it }
        )

        DateSelector(
            selectedDate = selectedDate,
            onDateSelected = { selectedDate = it },
            onOffsetChanged = { newOffset ->
                selectedDateOffset = newOffset
            }
        )

        Spacer(modifier = Modifier.height(70.dp))

        FadeInAnimation(
            selectedDate,
            meals
        )

    }


    TrailLayer(
        selectedDateOffset,
        pathProgress
    )

    ManageMealComponent(onClick = {selectedDate})
}

@Composable
fun WelcomeSection(
    userName: String
){
    Row(
        Modifier.padding(start = 20.dp, bottom = 20.dp)
    ){

        Text(
            text = "Hello $userName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
        )
    }
}

@Composable
fun ManageMealComponent(
    onClick: () -> Unit
){
    Box(modifier = Modifier.fillMaxSize()) {
        SmallFloatingActionButton(
            onClick = { onClick() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            containerColor = Turquoise,
            contentColor = LightGray,
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Add, "Add new meal entry.")
        }
    }
}