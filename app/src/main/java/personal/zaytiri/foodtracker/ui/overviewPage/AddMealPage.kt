package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import personal.zaytiri.foodtracker.LocalViewModel

@Composable
fun AddMealPage(

    onNavigateBack: () -> Unit,
) {
    val viewModel = LocalViewModel.current

    BackHandler { onNavigateBack() }

    MealEntryForm(
        mealModel = null,
        formText = "Add New Meal",
        onSave = { newMeal ->
            viewModel.addMeal(newMeal)
        },
        viewModel.selectedDate,
        onNavigateBack,
    )
}