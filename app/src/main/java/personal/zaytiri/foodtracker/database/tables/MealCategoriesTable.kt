package personal.zaytiri.foodtracker.database.tables

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import personal.zaytiri.foodtracker.database.base.AbstractTable

class MealCategoriesTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "category_id"
        const val COL_NAME = "category_name"
        const val COL_USER_ID = "user_id"
    }


    override fun tableName(): String {
        return "categories"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID TEXT PRIMARY KEY,
                $COL_USER_ID TEXT,
                $COL_NAME TEXT
            )
        """.trimIndent()
    }

    override fun populateDefaultsIfAny(db: SQLiteDatabase) {
        val valuesToInsert = mutableListOf<ContentValues>()
        listOf(
            "Breakfast",
            "Lunch",
            "Snack",
            "Dinner",
        ).forEach {
            val values = ContentValues().apply {
                put(COL_ID, generateNewId())
                put(COL_NAME, it)
            }
            valuesToInsert.add(values)
        }
        insertBulk(db, valuesToInsert)
    }
}