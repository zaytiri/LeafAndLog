package personal.zaytiri.foodtracker.ui.pages.homepage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import personal.zaytiri.foodtracker.domain.models.MealModel
import java.time.LocalDate

@Composable
fun ShowMealCardsAnimation(
    selectedDate: LocalDate,
    currentMeals: List<MealModel>,
    onNavigateToEditMeal: (MealModel) -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {

        if (currentMeals.isEmpty()) {
            NoDataError()
            return
        }

        val groupedCurrentMeals = currentMeals.groupBy { it.timeOfMeal to it.category }

        groupedCurrentMeals.entries.forEachIndexed { index, entry ->
            val meals = entry.value

            StaggeredCardWrapper(index = index, trigger = selectedDate) {
                if (meals.size > 1) {
                    MealCardGroupComponent(
                        meals = meals,
                        onNavigateToEditMeal = onNavigateToEditMeal
                    )
                } else {
                    MealCardComponent(
                        mealDataModel = meals.first(),
                        onNavigateToEditMeal = onNavigateToEditMeal
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun NoDataError() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Default.Warning,
            contentDescription = null,
            Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No entries found. Try adding a new meal entry.",
            fontSize = 12.sp,
        )
    }
}

@Composable
fun StaggeredCardWrapper(
    index: Int,
    trigger: Any,
    content: @Composable () -> Unit
) {
    val animatable = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        animatable.snapTo(0f)
        delay(index * 250L)
        animatable.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 250, easing = LinearEasing)
        )
    }

    Box(
        modifier = Modifier.graphicsLayer {
            alpha = animatable.value
            translationY = (1f - animatable.value) * 30.dp.toPx()
            clip = false
        }
    ) {
        content()
    }
}