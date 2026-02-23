package personal.zaytiri.foodtracker.database.tables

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
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT,
            )
        """.trimIndent()
    }

    override fun populateDefaultsIfAny(db: SQLiteDatabase) {
        val insertSQL = "INSERT INTO " + tableName() + " (" + COL_NAME + ") VALUES (?)"
        val stmt = db.compileStatement(insertSQL)
        listOf(
            "Healthy",
            "Not Healthy",
            "Moderate Healthy",
        )
            .forEach {
                stmt.bindString(1, it)
                stmt.executeInsert()
            }
    }
}