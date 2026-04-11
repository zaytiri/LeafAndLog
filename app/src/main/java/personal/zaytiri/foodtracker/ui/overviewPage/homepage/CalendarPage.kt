package personal.zaytiri.foodtracker.ui.overviewPage.homepage

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.yield
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.ui.theme.LightGray
import java.time.DayOfWeek

@SuppressLint("MutableCollectionMutableState")
@Composable
fun CalendarPage(
    onNavigateToAddMeal: () -> Unit,
    onNavigateToEditMeal: (MealModel) -> Unit,
) {
    val viewModel = LocalViewModel.current

    var selectedDateOffset by remember { mutableStateOf(Offset.Zero) }
    val pathProgress = remember { Animatable(0f) }

    val startOfWeek = viewModel.selectedDate.with(DayOfWeek.MONDAY)
    val days = (0..6).map { startOfWeek.plusDays(it.toLong()) }

    LaunchedEffect(startOfWeek) {
        viewModel.loadMeals(days[0], days[6])
        viewModel.loadCategories()
        viewModel.loadIngredients() // i should only load again is there are new ingredients // or i should just update the list when adding a new ingredient
        viewModel.loadTags()
    }

    val meals = viewModel.meals
    val currentMeals = meals.getOrDefault(viewModel.selectedDate, emptyList())

    LaunchedEffect(viewModel.selectedDate) {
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
            .padding(top = 20.dp)
    ) {
        WelcomeSection(
            "catarina"
        )

        MonthHeader(
            currentMonth = viewModel.selectedDate,
            onPrevious = { viewModel.selectedDate = viewModel.selectedDate.minusDays(7) },
            onNext = { viewModel.selectedDate = viewModel.selectedDate.plusDays(7) },
            onToday = { viewModel.selectedDate = it }
        )

        DateSelector(
            selectedDate = viewModel.selectedDate,
            onDateSelected = { viewModel.selectedDate = it },
            onOffsetChanged = { newOffset ->
                selectedDateOffset = newOffset
            }
        )

        Spacer(modifier = Modifier.height(70.dp))

        if (viewModel.isLoading) {
            LoadingCircle()
        } else {
            ShowMealCardsAnimation(
                viewModel.selectedDate,
                currentMeals,
                onNavigateToEditMeal,
            )
        }
    }

    if (!currentMeals.isEmpty()) {
        TrailLayer(
            selectedDateOffset,
            pathProgress
        )
    }

    AddMealFloatingButtonComponent(
        onNavigateTo = { onNavigateToAddMeal() }
    )
}


@Composable
fun WelcomeSection(
    userName: String
) {
    Row(
        Modifier
            .padding(top = 5.dp, start = 20.dp, bottom = 20.dp),
    ) {

        Text(
            text = "Hello $userName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
        )
    }
}

@Composable
fun LoadingCircle() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
    }
}