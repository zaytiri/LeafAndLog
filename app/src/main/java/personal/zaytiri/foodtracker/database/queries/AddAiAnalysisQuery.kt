package personal.zaytiri.foodtracker.database.queries

import android.content.ContentValues
import personal.zaytiri.foodtracker.database.tables.AiAnalysisTable
import personal.zaytiri.foodtracker.domain.models.AiAnalysisModel

class AddAiAnalysisQuery(
    private var aiAnalysisTable: AiAnalysisTable,
) {
    fun addAiAnalysis(aiAnalysis: AiAnalysisModel) {
        val aiAnalysisTableValues = ContentValues().apply {
            put(AiAnalysisTable.COL_ID, aiAnalysisTable.generateNewId())
            put(AiAnalysisTable.COL_ANALYSIS, aiAnalysis.analysisDescription)
            put(AiAnalysisTable.COL_GENERATED_DATE, aiAnalysis.generatedDate.toString())
        }

        aiAnalysisTable.insert(aiAnalysisTableValues)
    }
}