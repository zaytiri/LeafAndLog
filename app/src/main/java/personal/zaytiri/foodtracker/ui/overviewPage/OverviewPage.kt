package personal.zaytiri.foodtracker.ui.overviewPage

import android.R.attr.text
import android.graphics.drawable.Icon
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.yield
import personal.zaytiri.foodtracker.ui.models.MealModel
import personal.zaytiri.foodtracker.ui.theme.LightGray
import java.time.LocalDate

@Preview
@Composable
fun CalendarPage() {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedDateOffset by remember { mutableStateOf(Offset.Zero) }

    val pathProgress = remember { Animatable(0f) }

    val previewData = MealModel.getPreviewData()
    val meals = MealModel.getOrderedMealsGroupedByDate(previewData)
    val currentMeals = if(meals.containsKey(selectedDate)) meals[selectedDate] else emptyList()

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

        ShowMealCardsAnimation(
            selectedDate,
            currentMeals
        )

    }


    TrailLayer(
        selectedDateOffset,
        pathProgress
    )

    FloatingButtonComponent(onClick = {selectedDate})
}

@Composable
fun WelcomeSection(
    userName: String
) {
    Row(
        Modifier.padding(start = 20.dp, bottom = 20.dp)
    ) {

        Text(
            text = "Hello $userName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
        )
    }
}