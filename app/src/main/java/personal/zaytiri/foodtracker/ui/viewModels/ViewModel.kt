package personal.zaytiri.foodtracker.ui.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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
import kotlin.time.Duration.Companion.milliseconds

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

    var favoriteMeals by mutableStateOf<List<MealModel>>(emptyList())
        private set

    private var currentFromDate: LocalDate? = null
    private var currentToDate: LocalDate? = null
    fun loadMeals(fromDate: LocalDate, toDate: LocalDate) {
        currentFromDate = fromDate
        currentToDate = toDate
        viewModelScope.launch {
            isLoading = true
            val grouped = withContext(Dispatchers.IO) {
                val meals = mealsRepository.get(fromDate, toDate)
                delay(300L.milliseconds)
                MealModel.getOrderedMealsGroupedByDate(meals)
            }
            meals = grouped
            isLoading = false
        }
    }

    fun markAsFavorite(mealId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                mealsRepository.markAsFavorite(mealId, isFavorite)
            }
            loadMeals(currentFromDate!!, currentToDate!!)
        }
    }

    fun loadDataForHeatMap(fromDate: LocalDate, toDate: LocalDate) {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                val meals = mealsRepository.get(fromDate, toDate)
                val groupedMeals = MealModel.getOrderedMealsGroupedByDate(meals)
                MealModel.buildHeatmapData(groupedMeals)
            }
            heatMapData = data
        }
    }

    fun loadFavoriteMeals() {
        viewModelScope.launch {
            val favorites = withContext(Dispatchers.IO) {
                mealsRepository.getFavoriteMeals()
            }
            favoriteMeals = favorites
        }
    }

    fun deleteMeal(meal: MealModel) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                mealsRepository.delete(meal.id)
            }
            loadMeals(currentFromDate!!, currentToDate!!)
        }
    }

    fun addMeal(meal: MealModel) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                mealsRepository.add(meal)
            }
            loadMeals(currentFromDate!!, currentToDate!!)
            loadIngredients()
        }
    }

    fun editMeal(meal: MealModel) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                mealsRepository.delete(meal.id)
                mealsRepository.add(meal)
            }
            loadMeals(currentFromDate!!, currentToDate!!)
            loadIngredients()
        }
    }

    fun addUser(name: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                userRepository.addUser(name)
            }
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

            withContext(Dispatchers.IO) {
                userRepository.editUser(id, name)
            }
            loadUser()
        }
    }

    fun addWeight(newWeight: WeightModel) {
        viewModelScope.launch {

            val existentWeight = lastMonthWeights[newWeight.date]

            withContext(Dispatchers.IO) {
                if (existentWeight != null && existentWeight.id.isNotEmpty()) {
                    weightsRepository.editWeight(existentWeight.id, newWeight.weight.toString())
                } else {
                    weightsRepository.addWeight(newWeight)
                }
            }

            loadUserWeights()
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                mealsCategoryRepository.getCategories()
            }
            categories = data
        }
    }

    fun loadIngredients() {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                mealsIngredientsRepository.getIngredients()
            }
            ingredients = data
        }
    }

    fun loadTags() {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                tagsRepository.getTags()
            }
            tags = data
        }
    }

    fun loadGeneralStatistics(fromDate: LocalDate, toDate: LocalDate) {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                statisticsRepository.getStatistics(fromDate, toDate)
            }
            statistics = data
        }
    }

    fun loadStatisticsForTimePeriod(timePeriod: List<LocalDate>) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                timePeriod.reversed().forEach { day ->
                    val dayStats = statisticsRepository.getStatistics(day)

                    lastWeekStatistics = lastWeekStatistics + (day to dayStats)
                }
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
            val data = withContext(Dispatchers.IO) {
                weightsRepository.getWeights()
            }
            lastMonthWeights = data
        }
    }

    fun loadLastThreeMonthsMeals(date: LocalDate) {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                mealsRepository.get(date.minusMonths(3), date)
            }
            lastThreeMonthsMeals = data
        }
    }

    fun loadLastAiAnalysis() {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                aiAnalysisRepository.getAiAnalysis()
            }

            if (data.isNotEmpty()) {
                lastAiAnalysis = data[0]
            }
        }
    }

    fun loadAiAnalysis() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                aiAnalysis = aiAnalysisRepository.getAiAnalysis()
            }
        }
    }

    fun addAiAnalysis(newAiAnalysis: AiAnalysisModel) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                aiAnalysisRepository.addAiAnalysis(newAiAnalysis)
            }
            loadAiAnalysis()
            loadLastAiAnalysis()
        }
    }
}