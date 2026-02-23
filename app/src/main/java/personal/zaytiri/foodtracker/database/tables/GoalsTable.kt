package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class GoalsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "goal_id"
        const val COL_NAME = "goal_name"
        const val COL_USER_ID = "user_id"
    }

    override fun tableName(): String {
        return "goals"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER                
                $COL_NAME TEXT,
            )
        """.trimIndent()
    }
}