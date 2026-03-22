package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.MealCategoriesTable

class GetCategoriesQuery(
    private var categoryTable: MealCategoriesTable,

    ) {

    fun getCategories(): List<MealCategoriesRow> {
        val mealsCursor = categoryTable.rawQuery(
            "SELECT * FROM ${categoryTable.tableName()}",
            arrayOf()
        )

        val categories = mutableListOf<MealCategoriesRow>()

        mealsCursor.use { cursor ->
            val catId = cursor.getColumnIndexOrThrow(MealCategoriesTable.COL_ID)
            val catName = cursor.getColumnIndexOrThrow(MealCategoriesTable.COL_NAME)

            while (cursor.moveToNext()) {
                categories.add(
                    MealCategoriesRow(
                        categoryId = cursor.getString(catId),
                        categoryName = cursor.getString(catName),
                    )
                )
            }
        }

        return categories
    }
}

data class MealCategoriesRow(
    var categoryId: String,
    var categoryName: String,
)