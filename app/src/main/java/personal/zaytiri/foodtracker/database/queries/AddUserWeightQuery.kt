package personal.zaytiri.foodtracker.database.queries

import android.content.ContentValues
import personal.zaytiri.foodtracker.database.tables.WeightsTable
import personal.zaytiri.foodtracker.domain.models.WeightModel

class AddUserWeightQuery(
    private var weightsTable: WeightsTable,
) {
    fun addWeight(weight: WeightModel) {
        val usersTableValues = ContentValues().apply {
            put(WeightsTable.COL_ID, weightsTable.generateNewId())
            put(WeightsTable.COL_VALUE, weight.weight)
            put(WeightsTable.COL_USER_ID, "")
            put(WeightsTable.COL_DATE, weight.date.toString())
        }

        weightsTable.insert(usersTableValues)
    }
}