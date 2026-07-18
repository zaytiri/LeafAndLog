package personal.zaytiri.foodtracker.domain.models

import java.time.LocalDate

class AiAnalysisModel(
    val analysisId: String = "",
    val analysisDescription: String = "",
    val generatedDate: LocalDate = LocalDate.MAX,
) {
}