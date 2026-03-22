package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.GetCategoriesQuery
import personal.zaytiri.foodtracker.database.tables.MealCategoriesTable
import personal.zaytiri.foodtracker.domain.mappers.toCategoryModels
import personal.zaytiri.foodtracker.domain.models.MealCategoryModel

class MealCategoryRepository(context: Context) {
    private val categoriesTable: MealCategoriesTable = MealCategoriesTable(context)

    fun getCategories(): List<MealCategoryModel> {
        val query = GetCategoriesQuery(
            categoriesTable,
        )

        val result = query.getCategories()

        return result.toCategoryModels()
    }
}