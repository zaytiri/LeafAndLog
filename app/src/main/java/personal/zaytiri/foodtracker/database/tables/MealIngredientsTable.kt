package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class MealIngredientsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "ingredient_id"
        const val COL_NAME = "ingredient_name"
        const val COL_USER_ID = "user_id"
        const val COL_NAME = "name"
    }

    override fun tableName(): String {
        return "ingredients"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID TEXT PRIMARY KEY,
                $COL_USER_ID INTEGER,
                $COL_NAME TEXT,
            )
        """.trimIndent()
    }
}