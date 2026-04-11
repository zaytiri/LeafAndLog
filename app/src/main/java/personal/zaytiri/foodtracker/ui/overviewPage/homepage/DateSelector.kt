package personal.zaytiri.foodtracker.ui.overviewPage.homepage

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.ui.theme.Black
import personal.zaytiri.foodtracker.ui.theme.Gray
import personal.zaytiri.foodtracker.ui.theme.ShadowColor
import personal.zaytiri.foodtracker.ui.theme.Turquoise
import personal.zaytiri.foodtracker.ui.theme.White
import java.time.DayOfWeek
import java.time.LocalDate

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
            key(date) {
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
    val viewModel = LocalViewModel.current
    val numberOfMeals = viewModel.meals[date]?.size ?: 0

    val backgroundColor = if (isSelected) Turquoise else White
    val textColor = if (isSelected) White else Black
    val dayOfTheWeekColor = if (isSelected) White else Gray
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
        Box {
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
                            color = ShadowColor,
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

            if (numberOfMeals > 0) {
                Badge(
                    containerColor = if (isSelected) White else Turquoise,
                    contentColor = if (isSelected) Turquoise else White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (if (isSelected) 10 else 2).dp, y = (2).dp)
                ) {
                    Text(numberOfMeals.toString())
                }
            }
        }


    }
}