package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.AddUserWeightQuery
import personal.zaytiri.foodtracker.database.queries.EditUserWeightQuery
import personal.zaytiri.foodtracker.database.queries.GetUserWeightsQuery
import personal.zaytiri.foodtracker.database.tables.WeightsTable
import personal.zaytiri.foodtracker.domain.mappers.toWeightModels
import personal.zaytiri.foodtracker.domain.models.WeightModel
import java.time.LocalDate

class WeightsRepository(context: Context) {
    private val weightTable: WeightsTable = WeightsTable(context)

    fun getWeights(): Map<LocalDate, WeightModel> {
        val query = GetUserWeightsQuery(
            weightTable,
        )

        val result = query.getUserWeights(LocalDate.now())

        return result.toWeightModels(LocalDate.now())
    }

    fun addWeight(weight: WeightModel) {
        val query = AddUserWeightQuery(
            weightTable,
        )

        query.addWeight(weight)
    }

    fun editWeight(id: String, name: String) {
        val query = EditUserWeightQuery(
            weightTable,
        )

        query.editWeight(id, name)
    }
}