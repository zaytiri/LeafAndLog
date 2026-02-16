package personal.zaytiri.foodtracker.ui

import android.R
import android.R.attr.label
import android.R.attr.onClick
import android.R.attr.path
import android.R.attr.startX
import android.R.attr.startY
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.nio.file.Files.size
import java.time.DayOfWeek
import java.time.LocalDate

@Preview
@Composable
fun CalendarPage() {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedDateOffset by remember { mutableStateOf(Offset.Zero) }

    val pathProgress = remember { Animatable(0f) }

    LaunchedEffect(selectedDate) {
        pathProgress.snapTo(0f)
        kotlinx.coroutines.yield()
        pathProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2500, easing = LinearEasing)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAFF7F9FC))
            .padding(top = 100.dp)
    ) {
        WelcomeSection()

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

        Column() {
            val items = listOf("Breakfast", "Lunch", "Dinner")

            items.forEachIndexed { index, title ->
                StaggeredCardWrapper(index = index, trigger = selectedDate) {
                    MealCard(title = title)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    TrailLayer(
        selectedDateOffset,
        pathProgress
    )
}

@Composable
fun WelcomeSection(){
    Row(
        Modifier.padding(start = 20.dp, bottom = 20.dp)
    ){

        Text(
            text = "Hello <username>",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
        )
    }
}

@Composable
fun MonthHeader(
    currentMonth: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: (LocalDate) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null)
            }

            Column (
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Text(
                    text = currentMonth.month.name.lowercase()
                        .replaceFirstChar { it.uppercase() },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(63, 154, 174)
                )
                TextButton (
                    onClick = { onToday(LocalDate.now()) },
                    contentPadding = PaddingValues(0.dp),){
                    Text(
                        text = "Today",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(63, 154, 174)
                    )
                }
            }

            IconButton(onClick = onNext) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
            }
        }
    }

}

@Composable
fun DateSelector(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onOffsetChanged: (Offset) -> Unit
) {
    val startOfWeek = selectedDate.with(DayOfWeek.MONDAY)
    val days = (0..6).map { startOfWeek.plusDays(it.toLong()) }


    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(days) { date ->
            key(date){
                DateItem(
                    date = date,
                    isSelected = date == selectedDate,
                    onClick = { onDateSelected(date) },
                    onPositionCalculated = onOffsetChanged
                )
            }
        }
    }
}

@Composable
fun DateItem(
    date: LocalDate,
    isSelected: Boolean,
    onClick: () -> Unit,
    onPositionCalculated: (Offset) -> Unit,
) {
    val backgroundColor = if (isSelected) Color(63, 154, 174) else Color.White
    val textColor = if (isSelected) Color.White else Color.Black
    val dayOfTheWeekColor = if (isSelected) Color.White else Color.DarkGray
    val daySize = if (isSelected) 30.sp else 20.sp
    val scale by animateFloatAsState(if (isSelected) 1.3f else 1f)
    val interactionSource = remember { MutableInteractionSource() }


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .onPlaced { coordinates ->
                if (isSelected) {
                    val centerX = coordinates.size.width / 2f
                    val bottomY = coordinates.size.height.toFloat()

                    val screenPosition = coordinates.positionInRoot()
                    onPositionCalculated(screenPosition + Offset(centerX, bottomY))
                }
            }
    ) {
        Column(
            modifier = Modifier
                .width(40.dp)
                .height(60.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .dropShadow(
                    shape = RoundedCornerShape(20.dp),
                    shadow = Shadow(
                        radius = 3.dp,
                        spread = 1.dp,
                        color = Color(0x40000000),
                        offset = DpOffset(x = 2.dp, 4.dp)
                    )
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    onClick()
                }
                .clip(RoundedCornerShape(20.dp))
                .background(backgroundColor),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = daySize,
            )
            Text(
                text = date.dayOfWeek.name.lowercase()
                    .replaceFirstChar { it.uppercase() }.take(3),
                color = dayOfTheWeekColor,
                fontSize = 11.sp,
            )
        }

    }
}

@Composable
fun TrailLayer(
    selectedDateOffset: Offset,
    pathProgress: Animatable<Float, AnimationVector1D>
){
    if (selectedDateOffset == Offset.Zero) return

    val density = LocalDensity.current

    val path = remember(selectedDateOffset) {
        with(density) {
            val startX = selectedDateOffset.x
            val startY = selectedDateOffset.y + 10.dp.toPx()

            Path().apply {
                moveTo(startX, startY)
                lineTo(startX, startY + 20.dp.toPx())
                lineTo(50f, startY + 20.dp.toPx())
                lineTo(50f, 5000f)
            }
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (selectedDateOffset != Offset.Zero && pathProgress.value > 0f) {

            val pathMeasure = android.graphics.PathMeasure(path.asAndroidPath(), false)
            val drawPath = Path()
            pathMeasure.getSegment(0f, pathMeasure.length * pathProgress.value, drawPath.asAndroidPath(), true)

            drawPath(
                path = drawPath,
                color = Color(68, 161, 148).copy(alpha = 0.6f),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.chainPathEffect(
                        outer = PathEffect.dashPathEffect(floatArrayOf(10f, 20f), 0f),
                        inner = PathEffect.cornerPathEffect(20.dp.toPx())
                    )
                )
            )
        }
    }
}

@Composable
fun MealCard(
title: String
){
    Column(
        modifier = Modifier
            .padding(start = 40.dp, end = 20.dp)
            .height(100.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ){
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = Color(68, 161, 148),
                        shape = CircleShape
                    ),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 12.sp,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .padding(start = 20.dp)
                .fillMaxWidth()
                .height(75.dp)
                .dropShadow(
                    shape = RoundedCornerShape(20.dp),
                    shadow = Shadow(
                        radius = 3.dp,
                        spread = 1.dp,
                        color = Color(0x40000000),
                        offset = DpOffset(x = 2.dp, 4.dp)
                    )
                )
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .width(230.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ){
                    Text(
                        text = "title of the meal",
                        fontSize = 15.sp,
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "list of ingredients separated by comma, alphabetically ordered, " +
                                "like a looooooooot of ingredients, imagine its a lot of ingredients " +
                                "and i want to have a defined height and width and i want to have an " +
                                "eliipsis at the end of it.",
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = {}) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                }
            }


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