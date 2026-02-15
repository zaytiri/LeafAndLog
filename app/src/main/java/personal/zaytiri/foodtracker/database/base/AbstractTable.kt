package personal.zaytiri.foodtracker.database.base

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

abstract class AbstractTable(context: Context) {

    private val databaseConnection = DatabaseManager(context)

    init {
        ensureTableExists()
    }

    abstract fun tableName(): String
    abstract fun createTableSQL(): String

    private fun ensureTableExists() {
        val db = databaseConnection.writableDatabase
        val cursor = db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(tableName())
        )
        val exists = cursor.count > 0
        cursor.close()

        if (!exists) {
            db.execSQL(createTableSQL())
            populateDefaultsIfAny(db)
        }
    }

    open fun populateDefaultsIfAny(db: SQLiteDatabase) {}

    fun rawQuery(sql: String, values: Array<String>): Cursor {
        return databaseConnection.writableDatabase.rawQuery(sql, values)
    }

    companion object {
        const val COL_ID = "id"
    }
}