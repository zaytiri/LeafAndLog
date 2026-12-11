package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.database.tables.TagsTable
import java.time.LocalDate

class GetStatisticsQuery(
    private var mealsTable: MealsTable,
    private var tagTable: TagsTable,
) {
    private val totalScore: String = "totalScore"
    private val totalMeals: String = "totalMeals"

    fun getStatistics(
        fromDate: LocalDate? = null,
        toDate: LocalDate? = null
    ): List<StatisticsPerTagRow> {

        var selectQuery =
            "SELECT t.${TagsTable.COL_NAME}, SUM(m.${MealsTable.COL_SCORE}) AS $totalScore, COUNT(*) as $totalMeals " +
                    "FROM ${mealsTable.tableName()} AS m " +
                    "INNER JOIN ${tagTable.tableName()} AS t ON m.${MealsTable.COL_TAG_ID} = t.${TagsTable.COL_ID} "

        var values = emptyArray<String>()
        if (fromDate != null && toDate == null) {
            selectQuery += "WHERE date(m.${MealsTable.COL_DATE}) = date(?)"
            values = arrayOf(fromDate.toString())
        }

        if (fromDate != null && toDate != null) {
            selectQuery += "WHERE date(m.${MealsTable.COL_DATE}) >= date(?) AND date(m.${MealsTable.COL_DATE}) <= date(?)"
            values = arrayOf(fromDate.toString(), toDate.toString())
        }

        selectQuery += "GROUP BY t.${TagsTable.COL_NAME}"

        val statisticsCursor = mealsTable.rawQuery(selectQuery, values)

        val statistics = mutableListOf<StatisticsPerTagRow>()


        statisticsCursor.use { cursor ->
            val tagName = cursor.getColumnIndexOrThrow(TagsTable.COL_NAME)
            val totalScore = cursor.getColumnIndexOrThrow(totalScore)
            val totalMeals = cursor.getColumnIndexOrThrow(totalMeals)

            while (cursor.moveToNext()) {
                statistics.add(
                    StatisticsPerTagRow(
                        tagName = cursor.getString(tagName),
                        totalMealsScore = cursor.getDouble(totalScore),
                        totalMeals = cursor.getInt(totalMeals),
                    )
                )
            }
        }

        return statistics
    }
}

data class StatisticsPerTagRow(
    var tagName: String,
    var totalMealsScore: Double,
    var totalMeals: Int,
)