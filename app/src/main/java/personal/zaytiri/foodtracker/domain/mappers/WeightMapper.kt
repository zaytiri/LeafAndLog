package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.WeightRow
import personal.zaytiri.foodtracker.domain.models.WeightModel
import java.time.LocalDate

fun List<WeightRow>.toWeightModels(date: LocalDate): Map<LocalDate, WeightModel> {

    val last30Days = (0..30).map { date.minusDays(it.toLong()) }

    val weightsMap = this.associateBy { LocalDate.parse(it.weightDate) }
    val fullWeightList = mutableMapOf<LocalDate, WeightModel>()
    var lastKnownWeight = 0f

    last30Days.reversed().forEach {
        val weightEntry = weightsMap[it]

        if (weightEntry == null) {
            fullWeightList[it] = WeightModel("", lastKnownWeight, it)
        } else {
            fullWeightList[it] = WeightModel(
                weightEntry.id,
                weightEntry.weight.toFloat(),
                it
            )
            lastKnownWeight = weightEntry.weight.toFloat()
        }
    }

    return fullWeightList
}