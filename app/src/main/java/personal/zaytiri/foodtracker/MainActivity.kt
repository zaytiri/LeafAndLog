package personal.zaytiri.foodtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import personal.zaytiri.foodtracker.ui.overviewPage.CalendarPage
import personal.zaytiri.foodtracker.ui.theme.FoodTrackerAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FoodTrackerAppTheme {
                CalendarPage()
            }
        }
    }
}
