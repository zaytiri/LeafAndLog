package personal.zaytiri.foodtracker.ui.models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.ui.repositories.MealRepository
import java.time.LocalDate

class MealViewModel(private val repository: MealRepository) : ViewModel() {
    var meals by mutableStateOf(mapOf<LocalDate, List<MealModel>>())
        private set

    fun loadMeals(isPreview: Boolean = false) {
        if(isPreview){
            meals = MealModel.getOrderedMealsGroupedByDate(MealModel.getPreviewData())
            return
        }

        viewModelScope.launch {
            meals = MealModel.getOrderedMealsGroupedByDate(repository.getMeals())
        }
    }

    fun addMeal(date: LocalDate, meal: MealModel) {
        viewModelScope.launch {
            repository.add(meal)
            loadMeals()
        }
    }
}