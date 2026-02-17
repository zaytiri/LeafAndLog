package personal.zaytiri.foodtracker.ui.models

import android.R.attr.category
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class MealModel(
    val id: Int,
    val category: String,
    val title: String,
    val ingredients: List<String>,
    val timeOfMeal: LocalDateTime
) {
    companion object {
        fun getPreviewData(): List<MealModel> {
            return listOf(
                MealModel(
                    id = 1,
                    title = "Morning Power Bowl",
                    category = "Breakfast",
                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(10,30))
                ),
                MealModel(
                    id = 2,
                    title = "Mediterranean Salad",
                    category = "Lunch",
                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(13,30))
                ),
                MealModel(
                    id = 3,
                    title = "Grilled Salmon",
                    category = "Dinner",
                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(19,30))
                ),
                MealModel(
                    id = 4,
                    title = "Berry Smoothie",
                    category = "Snack",
                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(15,30))
                ),
                MealModel(
                    id = 1,
                    title = "Morning Power Bowl",
                    category = "Breakfast",
                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(10,30))
                ),
                MealModel(
                    id = 2,
                    title = "Mediterranean Salad",
                    category = "Lunch",
                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(13,30))
                ),
                MealModel(
                    id = 3,
                    title = "Grilled Salmon",
                    category = "Dinner",
                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(19,30))
                ),
                MealModel(
                    id = 4,
                    title = "Berry Smoothie",
                    category = "Snack",
                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach"),
                    timeOfMeal = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(15,30))
                ),
            )
        }
        fun getOrderedMealsGroupedByDate(meals: List<MealModel>): Map<LocalDate, List<MealModel>> {
            val mappedMeals = mutableMapOf<LocalDate, MutableList<MealModel>>()
            for (meal in meals){
                val mapKey = LocalDate.of(meal.timeOfMeal.year, meal.timeOfMeal.month, meal.timeOfMeal.dayOfMonth)

                val list = mappedMeals.getOrPut(mapKey) { mutableListOf() }
                list.add(meal)
            }

            mappedMeals.forEach { (date, meals) ->
                mappedMeals[date] = meals.sortedBy { it.timeOfMeal }.toMutableList()
            }

            return mappedMeals.toMap()
        }
    }

    fun getIngredientsFormatted(): String {
        return ingredients.joinToString(separator = ", ")
    }
}