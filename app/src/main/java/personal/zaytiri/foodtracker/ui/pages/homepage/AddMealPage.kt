package personal.zaytiri.foodtracker.ui.pages.homepage

import androidx.compose.runtime.Composable
import personal.zaytiri.foodtracker.LocalViewModel

@Composable
fun AddMealPage(

    onNavigateBack: () -> Unit,
) {
    val viewModel = LocalViewModel.current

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