package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class MealsMealIngredientsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "meals_ingredients_id"
        const val COL_MEAL_ID = "meals_ingredients_meal_id"
        const val COL_INGREDIENT_ID = "meals_ingredients_ingredient_id"
    }

    override fun tableName(): String {
        return "meals_ingredients"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MEAL_ID INTEGER,
                $COL_INGREDIENT_ID INTEGER
            )
        """.trimIndent()
    }
}