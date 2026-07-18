package personal.zaytiri.foodtracker.database.tables

import android.content.Context
import personal.zaytiri.foodtracker.database.base.AbstractTable

class AiAnalysisTable(context: Context) : AbstractTable(context) {
    companion object {
        const val COL_ID = "ai_analysis_id"
        const val COL_ANALYSIS = "ai_analysis_analysis"
        const val COL_GENERATED_DATE = "ai_analysis_generated_date"
    }

    override fun tableName(): String {
        return "ai_analysis"
    }

    override fun createTableSQL(): String {
        return """
            CREATE TABLE """ + tableName() + """ (
                $COL_ID TEXT PRIMARY KEY,
                $COL_ANALYSIS TEXT,
                $COL_GENERATED_DATE TEXT
            )
        """.trimIndent()
    }
}