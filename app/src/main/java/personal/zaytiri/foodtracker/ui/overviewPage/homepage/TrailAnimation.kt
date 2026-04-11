package personal.zaytiri.foodtracker.ui.overviewPage.homepage

import android.graphics.PathMeasure
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import personal.zaytiri.foodtracker.ui.theme.Turquoise

@Composable
fun TrailLayer(
    selectedDateOffset: Offset,
    pathProgress: Animatable<Float, AnimationVector1D>
) {
    if (selectedDateOffset == Offset.Zero) return

    val density = LocalDensity.current

    val path = remember(selectedDateOffset) {
        with(density) {
            val startX = selectedDateOffset.x
            val startY = selectedDateOffset.y - 10.dp.toPx()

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

            val pathMeasure = PathMeasure(path.asAndroidPath(), false)
            val drawPath = Path()
            pathMeasure.getSegment(
                0f,
                pathMeasure.length * pathProgress.value,
                drawPath.asAndroidPath(),
                true
            )

            drawPath(
                path = drawPath,
                color = Turquoise.copy(alpha = 0.6f),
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