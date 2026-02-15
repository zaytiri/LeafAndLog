package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class MealIngredientsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_USER_ID = "user_id"
        const val COL_NAME = "name"
        const val COL_MEALS_MEAL_CATEGORY_ID = "meals_meal_category_id"
    }

    override fun tableName(): String {
        return "meal_ingredient"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER,
                $COL_NAME TEXT,
                $COL_MEALS_MEAL_CATEGORY_ID INTEGER,
            )
        """.trimIndent()
    }
}