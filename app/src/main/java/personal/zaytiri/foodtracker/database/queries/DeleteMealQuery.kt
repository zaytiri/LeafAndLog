package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.MealsMealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsTable

class DeleteMealQuery(
    private var mealsTable: MealsTable,
    private var mealsIngredientsTable: MealsMealIngredientsTable,
) {
    fun deleteMeal(mealId: String) {
        mealsIngredientsTable.delete(mealId, MealsMealIngredientsTable.COL_MEAL_ID)

        mealsTable.delete(mealId, MealsTable.COL_ID)
    }

}