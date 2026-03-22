package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.MealIngredientsTable

class GetIngredientsQuery(
    private var ingredientsTable: MealIngredientsTable,
) {

    fun getIngredients(): List<MealIngredientsRow> {
        val mealsCursor = ingredientsTable.rawQuery(
            "SELECT * FROM ${ingredientsTable.tableName()}",
            arrayOf()
        )

        val ingredients = mutableListOf<MealIngredientsRow>()

        mealsCursor.use { cursor ->
            val ingId = cursor.getColumnIndexOrThrow(MealIngredientsTable.COL_ID)
            val ingName = cursor.getColumnIndexOrThrow(MealIngredientsTable.COL_NAME)

            while (cursor.moveToNext()) {
                ingredients.add(
                    MealIngredientsRow(
                        ingredientId = cursor.getString(ingId),
                        ingredientName = cursor.getString(ingName),
                    )
                )
            }
        }

        return ingredients
    }
}

data class MealIngredientsRow(
    var ingredientId: String,
    var ingredientName: String,
)