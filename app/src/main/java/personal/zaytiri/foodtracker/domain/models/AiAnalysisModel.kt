package personal.zaytiri.foodtracker.domain.models

import java.time.LocalDate

class AiAnalysisModel(
    val analysisId: String = "",
    val analysisDescription: String = "",
    val generatedDate: LocalDate = LocalDate.MAX,
) {
    fun isValid(): Boolean {
        return analysisId != "" &&
                !generatedDate.isBefore(LocalDate.now().minusMonths(3)) &&
                !generatedDate.isAfter(LocalDate.now())
    }
}