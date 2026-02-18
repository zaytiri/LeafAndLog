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
                    id = 3,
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

        fun generateNewId(): String {
            return UUID.randomUUID().toString()
        }
    }

    fun getIngredientsFormatted(): String {
        return ingredients.joinToString(separator = ", ")
    }
}