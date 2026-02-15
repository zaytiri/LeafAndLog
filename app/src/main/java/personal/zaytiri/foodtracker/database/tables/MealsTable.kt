package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class MealsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_USER_ID = "user_id"
        const val COL_NAME = "name"
        const val COL_DATE = "date"
        const val COL_MEAL_CATEGORY_ID = "meal_category_id"
        const val COL_MEALS_MEAL_COMPONENTS_ID = "meals_meal_components_id"
        const val COL_IS_FAVORITE = "is_favorite"
        const val COL_SCORE = "score"
        const val COL_TAG_ID = "tag_id"
        const val COL_PHOTO_PATH = "photo_path"
    }

    override fun tableName(): String {
        return "meals"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER,
                $COL_NAME TEXT,
                $COL_DATE DATE,
                $COL_MEAL_CATEGORY_ID INTEGER,
                $COL_MEALS_MEAL_COMPONENTS_ID INTEGER,
                $COL_IS_FAVORITE BOOLEAN,
                $COL_SCORE INTEGER,
                $COL_TAG_ID INTEGER,
                $COL_PHOTO_PATH TEXT,
            )
        """.trimIndent()
    }
}