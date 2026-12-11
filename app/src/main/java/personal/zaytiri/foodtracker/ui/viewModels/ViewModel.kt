package personal.zaytiri.foodtracker.ui.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import personal.zaytiri.foodtracker.domain.models.AiAnalysisModel
import personal.zaytiri.foodtracker.domain.models.MealCategoryModel
import personal.zaytiri.foodtracker.domain.models.MealIngredientModel
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.StatisticsModel
import personal.zaytiri.foodtracker.domain.models.TagModel
import personal.zaytiri.foodtracker.domain.models.UserModel
import personal.zaytiri.foodtracker.domain.models.WeightModel
import personal.zaytiri.foodtracker.domain.repositories.AiAnalysisRepository
import personal.zaytiri.foodtracker.domain.repositories.MealCategoryRepository
import personal.zaytiri.foodtracker.domain.repositories.MealIngredientsRepository
import personal.zaytiri.foodtracker.domain.repositories.MealRepository
import personal.zaytiri.foodtracker.domain.repositories.StatisticsRepository
import personal.zaytiri.foodtracker.domain.repositories.TagsRepository
import personal.zaytiri.foodtracker.domain.repositories.UserRepository
import personal.zaytiri.foodtracker.domain.repositories.WeightsRepository
import java.time.LocalDate

class ViewModel(
    application: Application
) : AndroidViewModel(application) {
    private var mealsRepository: MealRepository = MealRepository(application.applicationContext)
    private var mealsCategoryRepository: MealCategoryRepository =
        MealCategoryRepository(application.applicationContext)
    private var mealsIngredientsRepository: MealIngredientsRepository =
        MealIngredientsRepository(application.applicationContext)
    private var tagsRepository: TagsRepository =
        TagsRepository(application.applicationContext)

    private var statisticsRepository: StatisticsRepository =
        StatisticsRepository(application.applicationContext)

    private var userRepository: UserRepository =
        UserRepository(application.applicationContext)

    private var weightsRepository: WeightsRepository =
        WeightsRepository(application.applicationContext)

    private var aiAnalysisRepository: AiAnalysisRepository =
        AiAnalysisRepository(application.applicationContext)

    var meals by mutableStateOf(mapOf<LocalDate, List<MealModel>>())
        private set

    var heatMapData by mutableStateOf(mapOf<LocalDate, Color>())
        private set

    var categories by mutableStateOf<List<MealCategoryModel>>(emptyList())
        private set

    var ingredients by mutableStateOf<List<MealIngredientModel>>(emptyList())
        private set

    var tags by mutableStateOf<List<TagModel>>(emptyList())
        private set

    var lastAiAnalysis by mutableStateOf(AiAnalysisModel())
        private set

    var aiAnalysis by mutableStateOf<List<AiAnalysisModel>>(emptyList())
        private set

    var statistics by mutableStateOf(StatisticsModel())
        private set

    var user by mutableStateOf(UserModel())
        private set

    var lastWeekStatistics by mutableStateOf<Map<LocalDate, StatisticsModel>>(emptyMap())
        private set

    var lastMonthWeights by mutableStateOf<Map<LocalDate, WeightModel>>(emptyMap())
        private set

    var lastThreeMonthsMeals by mutableStateOf<List<MealModel>>(emptyList())
        private set

    var selectedDate: LocalDate by mutableStateOf(LocalDate.now())

    var isLoading by mutableStateOf(false)

    fun loadMeals(fromDate: LocalDate, toDate: LocalDate) {
        viewModelScope.launch {
            isLoading = true
            val grouped = withContext(Dispatchers.Default) {
                val meals = mealsRepository.get(fromDate, toDate)
                MealModel.getOrderedMealsGroupedByDate(meals)
            }
            meals = grouped
            isLoading = false
        }
    }

    fun loadDataForHeatMap(fromDate: LocalDate, toDate: LocalDate) {
        viewModelScope.launch {
            val grouped = withContext(Dispatchers.Default) {
                val meals = mealsRepository.get(fromDate, toDate)
                val groupedMeals = MealModel.getOrderedMealsGroupedByDate(meals)
                MealModel.buildHeatmapData(groupedMeals)
            }
            heatMapData = grouped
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

    fun deleteMeal(meal: MealModel) {
        viewModelScope.launch {
            mealsRepository.delete(meal.id)

            val timeOfMeal = meal.timeOfMeal.toLocalDate()
            val currentList = meals[timeOfMeal] ?: emptyList()

            val updatedList = currentList.filter { it.id != meal.id }

            meals = if (updatedList.isEmpty()) {
                meals - timeOfMeal
            } else {
                meals + (timeOfMeal to updatedList)
            }
        }
    }

    fun editMeal(
        meal: MealModel,
    ) {
        deleteMeal(meal)
        meal.id = MealModel.generateNewId()
        addMeal(meal)
    }

    fun addUser(name: String) {
        viewModelScope.launch {
            userRepository.addUser(name)

            loadUser()
        }
    }

    fun editUser(
        id: String,
        name: String,
    ) {
        viewModelScope.launch {
            if (name == user.userName) {
                return@launch
            }

            userRepository.editUser(id, name)
            loadUser()
        }
    }

    fun addWeight(newWeight: WeightModel) {
        viewModelScope.launch {

            val existentWeight = lastMonthWeights[newWeight.date]

            if (existentWeight != null && existentWeight.id.isNotEmpty()) {
                weightsRepository.editWeight(existentWeight.id, newWeight.weight.toString())
            } else {
                weightsRepository.addWeight(newWeight)
            }

            loadUserWeights()
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            categories = mealsCategoryRepository.getCategories()
        }
    }

    fun loadIngredients() {
        viewModelScope.launch {
            ingredients = mealsIngredientsRepository.getIngredients()
        }
    }

    fun loadTags() {
        viewModelScope.launch {
            tags = tagsRepository.getTags()
        }
    }

    fun loadGeneralStatistics(fromDate: LocalDate, toDate: LocalDate) {
        viewModelScope.launch {
            statistics = statisticsRepository.getStatistics(fromDate, toDate)
        }
    }

    fun loadStatisticsForTimePeriod(timePeriod: List<LocalDate>) {
        viewModelScope.launch {
            timePeriod.reversed().forEach { day ->
                val dayStats = statisticsRepository.getStatistics(day)

                lastWeekStatistics = lastWeekStatistics + (day to dayStats)
            }
        }
    }

    fun loadUser() {
        viewModelScope.launch {
            val retrievedUser = userRepository.getUser() ?: return@launch
            user = retrievedUser
        }
    }

    fun loadUserWeights() {
        viewModelScope.launch {
            lastMonthWeights = weightsRepository.getWeights()
        }
    }

    fun loadLastThreeMonthsMeals(date: LocalDate) {
        viewModelScope.launch {
            lastThreeMonthsMeals = mealsRepository.get(date.minusMonths(3), date)
        }
    }

    fun loadLastAiAnalysis() {
        viewModelScope.launch {
            val aiAnalysis = aiAnalysisRepository.getAiAnalysis()
            if (!aiAnalysis.isEmpty()) {
                lastAiAnalysis = aiAnalysis[0]
            }
        }
    }

    fun loadAiAnalysis() {
        viewModelScope.launch {
            aiAnalysis = aiAnalysisRepository.getAiAnalysis()
        }
    }

    fun addAiAnalysis(newAiAnalysis: AiAnalysisModel) {
        viewModelScope.launch {
            aiAnalysisRepository.addAiAnalysis(newAiAnalysis)
            loadAiAnalysis()
            loadLastAiAnalysis()
        }
    }
}