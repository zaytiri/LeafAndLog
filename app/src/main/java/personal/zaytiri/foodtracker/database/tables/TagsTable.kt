package personal.zaytiri.foodtracker.database.tables

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import personal.zaytiri.foodtracker.database.base.AbstractTable

class TagsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "tag_id"
        const val COL_NAME = "tag_name"
    }

    override fun tableName(): String {
        return "tags"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID TEXT PRIMARY KEY,
                $COL_NAME TEXT
            )
        """.trimIndent()
    }

    override fun populateDefaultsIfAny(db: SQLiteDatabase) {
        val valuesToInsert = mutableListOf<ContentValues>()
        listOf(
            "Healthy",
            "Not Healthy",
            "Moderately Healthy",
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