package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.AiAnalysisTable

class GetAiAnalysisQuery(
    private var aiAnalysisTable: AiAnalysisTable,
) {

    fun getAllAnalysis(): List<AiAnalysisRow> {
        val analysisCursor = aiAnalysisTable.rawQuery(
            "SELECT * FROM ${aiAnalysisTable.tableName()}",
            arrayOf()
        )

        val analysis = mutableListOf<AiAnalysisRow>()

        analysisCursor.use { cursor ->
            val id = cursor.getColumnIndexOrThrow(AiAnalysisTable.COL_ID)
            val analysisName = cursor.getColumnIndexOrThrow(AiAnalysisTable.COL_ANALYSIS)
            val date = cursor.getColumnIndexOrThrow(AiAnalysisTable.COL_GENERATED_DATE)

            while (cursor.moveToNext()) {
                analysis.add(
                    AiAnalysisRow(
                        analysisId = cursor.getString(id),
                        analysisDescription = cursor.getString(analysisName),
                        generatedDate = cursor.getString(date),
                    )
                )
            }
        }

        return analysis
    }
}

data class AiAnalysisRow(
    var analysisId: String,
    var analysisDescription: String,
    var generatedDate: String,
)