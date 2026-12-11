package personal.zaytiri.foodtracker.ui.pages.homepage

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.yield
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.UserModel.Companion.DEFAULT_USER_NAME
import personal.zaytiri.foodtracker.ui.pages.profile.FirstTimePopUp
import personal.zaytiri.foodtracker.ui.pages.reusablecomponents.PageTitle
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
        viewModel.loadIngredients() // TODO: i should only load again is there are new ingredients // or i should just update the list when adding a new ingredient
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
    ) {
        PageTitle(
            "Hello ${viewModel.user.userName}",
        )

        if (viewModel.user.userName == DEFAULT_USER_NAME) {
            FirstTimePopUp(
                onNameSubmitted = { name ->
                    viewModel.addUser(name)
                }
            )
        }

        MonthSelector(
            currentMonth = viewModel.selectedDate.month,
            onPrevious = {
                viewModel.selectedDate =
                    viewModel.selectedDate.minusDays(7)
            },
            onNext = {
                viewModel.selectedDate =
                    viewModel.selectedDate.plusDays(7)
            },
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

        ScrollHorizontal(
            swipeLeft = {
                viewModel.selectedDate = viewModel.selectedDate.plusDays(1)
            },
            swipeRight = {
                viewModel.selectedDate = viewModel.selectedDate.minusDays(1)
            },
            action = {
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
        )
    }

    if (currentMeals.isNotEmpty()) {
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
fun ScrollHorizontal(
    swipeLeft: () -> Unit,
    swipeRight: () -> Unit,
    action: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDragAmount = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDragAmount = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDragAmount += dragAmount
                    },
                    onDragEnd = {
                        val threshold = 50.dp.toPx()
                        if (totalDragAmount > threshold) {
                            swipeRight()
                        } else if (totalDragAmount < -threshold) {
                            swipeLeft()
                        }
                    },
                    onDragCancel = { totalDragAmount = 0f }
                )
            }
    ) {
        action()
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