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

        val meals = mutableListOf<MealCategoriesRow>()

        mealsCursor.use { cursor ->
            val catId = cursor.getColumnIndexOrThrow(MealCategoriesTable.COL_ID)
            val catName = cursor.getColumnIndexOrThrow(MealCategoriesTable.COL_NAME)

            while (cursor.moveToNext()) {
                meals.add(
                    MealCategoriesRow(
                        categoryId = cursor.getString(catId),
                        categoryName = cursor.getString(catName),
                    )
                )
            }
        }

        return meals
    }
}

data class MealCategoriesRow(
    var categoryId: String,
    var categoryName: String,
)