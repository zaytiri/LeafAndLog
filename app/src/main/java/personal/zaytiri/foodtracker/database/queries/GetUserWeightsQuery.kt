package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.WeightsTable
import java.time.LocalDate

class GetUserWeightsQuery(
    private var weightsTable: WeightsTable,
) {
    fun getUserWeights(date: LocalDate): List<WeightRow> {
        val mealsCursor = weightsTable.rawQuery(
            "SELECT * FROM ${weightsTable.tableName()} " +
                    "WHERE date(${WeightsTable.COL_DATE}) BETWEEN date(?) AND date(?)",
            arrayOf(date.minusMonths(1).toString(), date.toString())
        )

        val weights = mutableListOf<WeightRow>()

        mealsCursor.use { cursor ->
            val weight = cursor.getColumnIndexOrThrow(WeightsTable.COL_VALUE)
            val weightDate = cursor.getColumnIndexOrThrow(WeightsTable.COL_DATE)
            val id = cursor.getColumnIndexOrThrow(WeightsTable.COL_ID)

            while (cursor.moveToNext()) {
                weights.add(
                    WeightRow(
                        id = cursor.getString(id),
                        weight = cursor.getString(weight),
                        weightDate = cursor.getString(weightDate),
                    )
                )
            }
        }

        return weights
    }
}

data class WeightRow(
    var id: String,
    var weight: String,
    var weightDate: String,
)