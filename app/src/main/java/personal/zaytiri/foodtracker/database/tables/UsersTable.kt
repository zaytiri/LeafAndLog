package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class UsersTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "user_id"
        const val COL_NAME = "user_name"
    }

    override fun tableName(): String {
        return "users"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT
            )
        """.trimIndent()
    }
}