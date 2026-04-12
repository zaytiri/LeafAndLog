package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class WeightsTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "weight_id"
        const val COL_VALUE = "weight_value"
        const val COL_USER_ID = "user_id"
        const val COL_DATE = "weight_date"
    }

    override fun tableName(): String {
        return "weights"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID TEXT PRIMARY KEY,
                $COL_USER_ID INTEGER,
                $COL_VALUE TEXT,
                $COL_DATE TEXT                
            )
        """.trimIndent()
    }
}