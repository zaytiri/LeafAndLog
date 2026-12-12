package personal.zaytiri.foodtracker.database.queries

import android.content.ContentValues
import personal.zaytiri.foodtracker.database.tables.MealsTable

class MarkMealAsFavoriteQuery(
    private var mealsTable: MealsTable,
) {
    fun markAsFavorite(id: String, isFavorite: Boolean) {
        val values = ContentValues().apply {
            put(MealsTable.COL_IS_FAVORITE, isFavorite)
        }

        mealsTable.update(
            values,
            "${MealsTable.COL_ID} == ?",
            arrayOf(id)
        )
    }
}