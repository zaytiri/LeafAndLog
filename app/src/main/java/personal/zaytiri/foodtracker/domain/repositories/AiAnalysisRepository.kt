package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.AddAiAnalysisQuery
import personal.zaytiri.foodtracker.database.queries.GetAiAnalysisQuery
import personal.zaytiri.foodtracker.database.tables.AiAnalysisTable
import personal.zaytiri.foodtracker.domain.mappers.toAiAnalysisModels
import personal.zaytiri.foodtracker.domain.models.AiAnalysisModel

class AiAnalysisRepository(context: Context) {
    private val aiAnalysisTable: AiAnalysisTable = AiAnalysisTable(context)

    fun getAiAnalysis(): List<AiAnalysisModel> {
        val query = GetAiAnalysisQuery(
            aiAnalysisTable,
        )

        val result = query.getAllAnalysis()

        return result.toAiAnalysisModels()
    }

    fun addAiAnalysis(aiAnalysis: AiAnalysisModel) {
        val query = AddAiAnalysisQuery(
            aiAnalysisTable,
        )

        query.addAiAnalysis(aiAnalysis)
    }
}