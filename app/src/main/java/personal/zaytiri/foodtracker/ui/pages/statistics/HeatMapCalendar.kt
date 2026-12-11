package personal.zaytiri.foodtracker.ui.pages.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.HeatMapCalendar
import com.kizitonwose.calendar.compose.heatmapcalendar.rememberHeatMapCalendarState
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import personal.zaytiri.foodtracker.ui.theme.HealthyColor
import personal.zaytiri.foodtracker.ui.theme.ModeratelyHealthyColor
import personal.zaytiri.foodtracker.ui.theme.NoDataColor
import personal.zaytiri.foodtracker.ui.theme.NotHealthyColor
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

@Composable
fun MealHealthHeatmapSection(
    heatmapColors: Map<LocalDate, Color>,
    fromDate: LocalDate,
    toDate: LocalDate,
    modifier: Modifier = Modifier
) {
    val startMonth = remember(fromDate) { YearMonth.from(fromDate) }
    val endMonth = remember(toDate) { YearMonth.from(toDate) }
    val firstDayOfWeek = remember { firstDayOfWeekFromLocale() }

    val state = rememberHeatMapCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = endMonth,
        firstDayOfWeek = firstDayOfWeek
    )

    Column(modifier = modifier.fillMaxWidth()) {
        HeatMapCalendar(
            modifier = Modifier.fillMaxWidth(),
            state = state,
            contentPadding = PaddingValues(horizontal = 16.dp),
            weekHeader = { dayOfWeek ->
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .padding(end = 6.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = dayOfWeek.getDisplayName(
                            TextStyle.SHORT,
                            LocalLocale.current.platformLocale
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            monthHeader = { month ->
                Text(
                    text = month.yearMonth.month.getDisplayName(
                        TextStyle.SHORT,
                        LocalLocale.current.platformLocale
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            },
            dayContent = { day, _ ->
                val isInRange = day.date in fromDate..toDate
                val cellColor = if (isInRange) {
                    heatmapColors[day.date] ?: NoDataColor
                } else {
                    Color.Transparent
                }

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .padding(2.dp)
                        .alpha(if (isInRange) 1f else 0f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(cellColor)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(NoDataColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "No entries",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Unhealthy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .width(72.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NotHealthyColor,
                                    ModeratelyHealthyColor,
                                    HealthyColor
                                )
                            )
                        )
                )
                Text(
                    text = "Healthy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}