package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.AddNewMealQuery
import personal.zaytiri.foodtracker.database.queries.DeleteMealQuery
import personal.zaytiri.foodtracker.database.queries.GetFavoriteMealsQuery
import personal.zaytiri.foodtracker.database.queries.GetMealsFromRange
import personal.zaytiri.foodtracker.database.queries.MarkMealAsFavoriteQuery
import personal.zaytiri.foodtracker.database.tables.MealCategoriesTable
import personal.zaytiri.foodtracker.database.tables.MealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsMealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.database.tables.TagsTable
import personal.zaytiri.foodtracker.domain.mappers.toMealModels
import personal.zaytiri.foodtracker.domain.models.MealModel
import java.time.LocalDate

class MealRepository(context: Context) {
    private val mealsTable: MealsTable = MealsTable(context)
    private val mealsIngredientsTable: MealsMealIngredientsTable =
        MealsMealIngredientsTable(context)
    private val ingredientsTable: MealIngredientsTable = MealIngredientsTable(context)
    private val categoriesTable: MealCategoriesTable = MealCategoriesTable(context)
    private val tagsTable: TagsTable = TagsTable(context)

    fun get(
        fromDate: LocalDate,
        toDate: LocalDate
    ): List<MealModel> {

        val query = GetMealsFromRange(
            mealsTable,
            mealsIngredientsTable,
            ingredientsTable,
            categoriesTable,
            tagsTable
        )

        val result = query.getMealsFromRange(fromDate, toDate)

        return result.toMealModels()
    }

    fun add(newMeal: MealModel) {
        val query = AddNewMealQuery(
            mealsTable,
            mealsIngredientsTable,
            ingredientsTable,
            categoriesTable,
//            tagsTable
        )

        query.addNewMeal(newMeal)
    }

    fun delete(mealId: String) {
        val query = DeleteMealQuery(
            mealsTable,
            mealsIngredientsTable
        )

        query.deleteMeal(mealId)
    }

    fun markAsFavorite(mealId: String, isFavorite: Boolean) {
        val query = MarkMealAsFavoriteQuery(
            mealsTable
        )

        query.markAsFavorite(mealId, isFavorite)
    }

    fun getFavoriteMeals(): List<MealModel> {
        val query = GetFavoriteMealsQuery(
            mealsTable,
            mealsIngredientsTable,
            ingredientsTable,
            categoriesTable,
            tagsTable
        )
        return query.getFavoriteMeals().toMealModels()
    }
}