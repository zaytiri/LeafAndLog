package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.GetIngredientsQuery
import personal.zaytiri.foodtracker.database.tables.MealIngredientsTable
import personal.zaytiri.foodtracker.domain.mappers.toIngredientModels
import personal.zaytiri.foodtracker.domain.models.MealIngredientModel

class MealIngredientsRepository(context: Context) {
    private val ingredientsTable: MealIngredientsTable = MealIngredientsTable(context)

    fun getIngredients(): List<MealIngredientModel> {
        val query = GetIngredientsQuery(
            ingredientsTable,
        )

        val result = query.getIngredients()

        return result.toIngredientModels()
    }
}