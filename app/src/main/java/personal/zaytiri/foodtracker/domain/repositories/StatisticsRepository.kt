package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.GetStatisticsQuery
import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.database.tables.TagsTable
import personal.zaytiri.foodtracker.domain.mappers.toStatisticsModel
import personal.zaytiri.foodtracker.domain.models.StatisticsModel
import java.time.LocalDate

class StatisticsRepository(context: Context) {
    private val mealsTable: MealsTable = MealsTable(context)
    private val tagsTable: TagsTable = TagsTable(context)

    fun getStatistics(
        date: LocalDate? = null
    ): StatisticsModel {
        val query = GetStatisticsQuery(
            mealsTable,
            tagsTable,
        )

        val result = query.getStatistics(date)

        return result.toStatisticsModel()
    }

    fun getStatistics(
        fromDate: LocalDate? = null,
        toDate: LocalDate? = null
    ): StatisticsModel {
        val query = GetStatisticsQuery(
            mealsTable,
            tagsTable,
        )

        val result = query.getStatistics(fromDate, toDate)

        return result.toStatisticsModel()
    }
}