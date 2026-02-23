package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class WeightsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "weight_id"
        const val COL_NAME = "weight_name"
        const val COL_USER_ID = "user_id"
        const val COL_DATE = "date"
    }

    override fun tableName(): String {
        return "weights"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER,
                $COL_NAME TEXT,
                $COL_DATE DATE                
            )
        """.trimIndent()
    }
}