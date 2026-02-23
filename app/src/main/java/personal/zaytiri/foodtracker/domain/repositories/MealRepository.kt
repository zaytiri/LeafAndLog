package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.AddNewMeal
import personal.zaytiri.foodtracker.database.queries.GetMealsFromRange
import personal.zaytiri.foodtracker.database.tables.MealCategoriesTable
import personal.zaytiri.foodtracker.database.tables.MealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsMealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.mappers.toMealModels
import java.time.LocalDate

class MealRepository(context: Context) {
    private val mealsTable: MealsTable = MealsTable(context)
    private val mealsIngredientsTable: MealsMealIngredientsTable = MealsMealIngredientsTable(context)
    private val ingredientsTable: MealIngredientsTable = MealIngredientsTable(context)
    private val categoriesTable: MealCategoriesTable = MealCategoriesTable(context)

    fun get(
        fromDate: LocalDate,
        toDate: LocalDate
    ): List<MealModel> {

        var query = GetMealsFromRange(
                mealsTable,
                mealsIngredientsTable,
                ingredientsTable,
                categoriesTable,
            )

        var result = query.getMealsFromRange(fromDate, toDate)

        return result.toMealModels()
    }

    fun add(newMeal: MealModel) {
        var query = AddNewMeal(
            mealsTable,
            mealsIngredientsTable,
            ingredientsTable,
        )

        query.addNewMeal(newMeal)
    }


}