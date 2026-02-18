package personal.zaytiri.foodtracker.ui.models

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class MealModel(
    val id: String,
    val category: String,
    val title: String,
    val ingredients: List<String>,
    val timeOfMeal: LocalDateTime
) {
    companion object {
        fun getPreviewData(): List<MealModel> {
            return listOf(
                MealModel(
                    id = generateNewId(),
                    title = "Morning Power Bowl",
                    category = "Breakfast",
                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(10,30))
                ),
                MealModel(
                    id = generateNewId(),
                    title = "Mediterranean Salad",
                    category = "Lunch",
                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(13,30))
                ),
                MealModel(
                    id = generateNewId(),
                    title = "Grilled Salmon",
                    category = "Dinner",
                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(19,30))
                ),
                MealModel(
                    id = generateNewId(),
                    title = "Berry Smoothie",
                    category = "Snack",
                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(15,30))
                ),
                MealModel(
                    id = generateNewId(),
                    title = "Morning Power Bowl",
                    category = "Breakfast",
                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(10,30))
                ),
                MealModel(
                    id = generateNewId(),
                    title = "Mediterranean Salad",
                    category = "Lunch",
                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(13,30))
                ),
                MealModel(
                    id = generateNewId(),
                    title = "Grilled Salmon",
                    category = "Dinner",
                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(19,30))
                ),
                MealModel(
                    id = generateNewId(),
                    title = "Berry Smoothie",
                    category = "Snack",
                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(15,30))
                ),
            )
        }
        fun getOrderedMealsGroupedByDate(meals: List<MealModel>): MutableMap<LocalDate, MutableList<MealModel>> {
            val mappedMeals = mutableMapOf<LocalDate, MutableList<MealModel>>()
            for (meal in meals){
                val mapKey = meal.getMealKey()

                val list = mappedMeals.getOrPut(mapKey) { mutableListOf() }
                list.add(meal)
            }

            mappedMeals.forEach { (date, meals) ->
                mappedMeals[date] = meals.sortedBy { it.timeOfMeal }.toMutableList()
            }

            return mappedMeals
        }

        fun generateNewId(): String {
            return UUID.randomUUID().toString()
        }
    }

    fun getMealKey(): LocalDate{
        return LocalDate.of(timeOfMeal.year, timeOfMeal.month, timeOfMeal.dayOfMonth)
    }

    fun getIngredientsFormatted(): String {
        return ingredients.joinToString(separator = ", ")
    }

    fun getTimeOfMealFormatted(): String {
        val hour = timeOfMeal.hour.toString().padStart(2, '0')
        val minute = timeOfMeal.minute.toString().padStart(2, '0')

        return "$hour:$minute"
    }
}