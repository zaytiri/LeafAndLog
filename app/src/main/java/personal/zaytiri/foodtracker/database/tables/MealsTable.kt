package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class MealsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "meal_id"
        const val COL_USER_ID = "user_id"
        const val COL_NAME = "meal_name"
        const val COL_DATE = "meal_date"
        const val COL_CATEGORY_ID = "meal_category_id"
        const val COL_IS_FAVORITE = "meal_is_favorite"
        const val COL_SCORE = "meal_score"
        const val COL_TAG_ID = "meal_tag_id"
        const val COL_PHOTO_PATH = "meal_photo_path"
        const val COL_NOTES = "meal_notes"
    }

    override fun tableName(): String {
        return "meals"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID TEXT PRIMARY KEY,
                $COL_USER_ID INTEGER,
                $COL_NAME TEXT,
                $COL_DATE TEXT,
                $COL_CATEGORY_ID INTEGER,
                $COL_IS_FAVORITE BOOLEAN,
                $COL_SCORE REAL,
                $COL_TAG_ID INTEGER,
                $COL_PHOTO_PATH TEXT,
                $COL_NOTES TEXT
            )
        """.trimIndent()
    }
}