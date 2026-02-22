package personal.zaytiri.foodtracker.ui.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.repositories.IMealRepository
import personal.zaytiri.foodtracker.domain.repositories.MealRepository
import java.time.LocalDate
import kotlin.collections.sortedBy

class ViewModel(
    application: Application
) : AndroidViewModel(application) {
    private var mealsRepository: MealRepository = MealRepository(application.applicationContext)
    var meals by mutableStateOf(mapOf<LocalDate, List<MealModel>>())
        private set

    fun loadMeals(fromDate: LocalDate, toDate: LocalDate, isPreview: Boolean = false) {
        if(isPreview){
            meals = MealModel.getOrderedMealsGroupedByDate(MealModel.getPreviewData())
            return
        }

        viewModelScope.launch {
            meals = MealModel.getOrderedMealsGroupedByDate(mealsRepository.getMeals(fromDate, toDate))
        }
    }

    fun addMeal(meal: MealModel) {
        viewModelScope.launch {
            mealsRepository.add(meal)

            val timeOfMeal = meal.timeOfMeal.toLocalDate()
            val currentList = meals[timeOfMeal] ?: emptyList()

            meals = meals + (timeOfMeal to (currentList + meal).sortedBy { it.timeOfMeal })
        }
    }
}