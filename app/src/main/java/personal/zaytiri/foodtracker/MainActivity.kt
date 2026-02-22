package personal.zaytiri.foodtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import personal.zaytiri.foodtracker.ui.overviewPage.CalendarPage
import personal.zaytiri.foodtracker.ui.theme.FoodTrackerAppTheme
import personal.zaytiri.foodtracker.ui.viewModels.ViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: ViewModel = viewModel()

            FoodTrackerAppTheme {
                CalendarPage(viewModel)
            }
        }
    }
}
