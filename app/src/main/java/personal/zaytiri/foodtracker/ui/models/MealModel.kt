package personal.zaytiri.foodtracker.ui.models

data class MealModel(
    val id: Int,
    val category: String,
    val title: String,
    val ingredients: List<String>
) {
    companion object {
        fun getPreviewData(): List<MealModel> {
            return listOf(
                MealModel(
                    id = 1,
                    title = "Morning Power Bowl",
                    category = "Breakfast",
                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds")
                ),
                MealModel(
                    id = 2,
                    title = "Mediterranean Salad",
                    category = "Lunch",
                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives")
                ),
                MealModel(
                    id = 3,
                    title = "Grilled Salmon",
                    category = "Dinner",
                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs")
                ),
                MealModel(
                    id = 4,
                    title = "Berry Smoothie",
                    category = "Snack",
                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach")
                ),
                MealModel(
                    id = 1,
                    title = "Morning Power Bowl",
                    category = "Breakfast",
                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds")
                ),
                MealModel(
                    id = 2,
                    title = "Mediterranean Salad",
                    category = "Lunch",
                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives")
                ),
                MealModel(
                    id = 3,
                    title = "Grilled Salmon",
                    category = "Dinner",
                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs")
                ),
                MealModel(
                    id = 4,
                    title = "Berry Smoothie",
                    category = "Snack",
                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach")
                )
            )
        }
    }

    fun getIngredientsFormatted(): String {
        return ingredients.joinToString(separator = ", ")
    }
}