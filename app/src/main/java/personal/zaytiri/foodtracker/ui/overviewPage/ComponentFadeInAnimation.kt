package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import personal.zaytiri.foodtracker.ui.models.MealModel
import java.time.LocalDate

@Composable
fun FadeInAnimation(
    selectedDate: LocalDate,
    meals: List<MealModel>
){
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        meals.forEachIndexed { index, meal ->
            StaggeredCardWrapper(index = index, trigger = selectedDate) {
                MealComponent(meal)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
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
        delay(index * 500L)
        animatable.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500, easing = LinearEasing)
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