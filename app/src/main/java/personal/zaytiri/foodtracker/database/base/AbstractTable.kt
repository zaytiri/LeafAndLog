package personal.zaytiri.foodtracker.database.base

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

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
            val count = DatabaseUtils.queryNumEntries(db, tableName())
            if (count == 0L) {
                populateDefaultsIfAny(db)
            }
        }
        db.close()
    }

    open fun populateDefaultsIfAny(db: SQLiteDatabase) {}

    fun rawQuery(sql: String, values: Array<String>): Cursor {
        return databaseConnection.writableDatabase.rawQuery(sql, values)
    }

    fun insert(values: ContentValues): Boolean {
        val db = databaseConnection.writableDatabase
        val newRowId = db.insert(tableName(), null, values)
        db.close()
        return newRowId != -1L
    }

    fun update(values: ContentValues, where: String, whereArgs: Array<String>) {
        val db = databaseConnection.writableDatabase
        db.update(tableName(), values, where, whereArgs)
        db.close()
    }

    fun insertBulk(db: SQLiteDatabase, values: List<ContentValues>) {
        values.forEach { values ->
            db.insert(tableName(), null, values)
        }
    }

    fun delete(columnValue: String, columnName: String) {
        val db = databaseConnection.writableDatabase
        db.delete(tableName(), "$columnName = ?", arrayOf(columnValue))
        db.close()
    }

    fun generateNewId(): String {
        return UUID.randomUUID().toString()
    }
}