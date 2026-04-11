package personal.zaytiri.foodtracker.ui.overviewPage.homepage

import androidx.compose.runtime.Composable
import personal.zaytiri.foodtracker.LocalViewModel
import personal.zaytiri.foodtracker.domain.models.MealModel

@Composable
fun EditMealPage(
    mealModel: MealModel,
    onNavigateBack: () -> Unit,
) {
    val viewModel = LocalViewModel.current
    
    MealEntryForm(
        mealModel = mealModel,
        formText = "Edit Meal",
        onSave = { newMeal ->
            viewModel.editMeal(newMeal)
        },
        viewModel.selectedDate,
        onNavigateBack,
    )
}

