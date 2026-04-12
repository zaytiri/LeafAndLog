package personal.zaytiri.foodtracker.ui.pages.reusablecomponents

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight


@Composable
fun AnimatedNumber(
    targetValue: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.displayMedium,
    color: Color = Color.Black,
    fontWeight: FontWeight = FontWeight.Bold,
    animationTime: Int
) {
    var numberToAnimateBy by remember { mutableIntStateOf(0) }

    LaunchedEffect(targetValue) {
        numberToAnimateBy = targetValue
    }

    val animatedValue by animateIntAsState(
        targetValue = numberToAnimateBy,
        animationSpec = tween(durationMillis = animationTime, easing = LinearOutSlowInEasing),
        label = "numberAnimation"
    )

    Text(
        text = animatedValue.toString(),
        modifier = modifier,
        style = style,
        fontWeight = fontWeight,
        color = color
    )
}