package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.AiAnalysisRow
import personal.zaytiri.foodtracker.domain.models.AiAnalysisModel
import java.time.LocalDate

fun List<AiAnalysisRow>.toAiAnalysisModels(): List<AiAnalysisModel> {
    return this.groupingBy { it.analysisId }
        .aggregate { _, _: AiAnalysisModel?, element, _ ->
            AiAnalysisModel(
                analysisId = element.analysisId,
                analysisDescription = element.analysisDescription,
                generatedDate = LocalDate.parse(element.generatedDate),
            )
        }.values
        .sortedByDescending { it.generatedDate }
        .toList()
}