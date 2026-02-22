package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class MealsMealIngredientsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_MEALS_ID = "meals_id"

        const val COL_MEAL_INGREDIENTS_ID = "meal_ingredients_id"
    }

    override fun tableName(): String {
        return "meals_meal_components"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MEALS_ID INTEGER,
                $COL_MEAL_INGREDIENTS_ID INTEGER,
            )
        """.trimIndent()
    }
}