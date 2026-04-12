package personal.zaytiri.foodtracker.database.queries

import android.content.ContentValues
import personal.zaytiri.foodtracker.database.tables.WeightsTable

class EditUserWeightQuery(
    private var weightsTable: WeightsTable,
) {
    fun editWeight(id: String, weight: String) {
        val values = ContentValues().apply {
            put(WeightsTable.COL_VALUE, weight)
        }

        weightsTable.update(
            values,
            "${WeightsTable.COL_ID} == ?",
            arrayOf(id)
        )
    }
}