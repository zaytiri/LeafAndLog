package personal.zaytiri.foodtracker.domain.models

import java.time.LocalDate

class StatisticsModel(
    var totalMealsScore: Double = 0.0,
    var totalMeals: Int = 0,
    var totalHealthyMeals: Int = 0,
    var totalNotHealthyMeals: Int = 0,
    var totalModeratelyHealthyMeals: Int = 0,
) {
    companion object {
        fun getTimePeriod(timePeriod: String): List<LocalDate> {

            val now = LocalDate.now()
            val weekDays = 7
            val monthDays = now.lengthOfMonth()
            val yearDays = now.lengthOfYear()

            return when (timePeriod) {
                StatisticsTimePeriod.LAST_WEEK.label -> (0..<weekDays).map {
                    now.minusDays(it.toLong())
                }

                StatisticsTimePeriod.LAST_MONTH.label -> (0..<monthDays).map {
                    now.minusDays(it.toLong())
                }

                StatisticsTimePeriod.LAST_YEAR.label -> (0..<yearDays).map {
                    now.minusDays(it.toLong())
                }

                else -> (0..6).map { now.minusDays(it.toLong()) }
            }
        }
    }
}

enum class StatisticsTimePeriod(var label: String) {
    LAST_WEEK("Last Week"),
    LAST_MONTH("Last Month"),
    LAST_YEAR("Last Year"),
}