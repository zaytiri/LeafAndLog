package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.StatisticsPerTagRow
import personal.zaytiri.foodtracker.domain.models.StatisticsModel
import personal.zaytiri.foodtracker.domain.models.Tag

fun List<StatisticsPerTagRow>.toStatisticsModel(): StatisticsModel {

    var statisticsModel = StatisticsModel()

    this.forEach {
        statisticsModel.totalMeals += it.totalMeals
        statisticsModel.totalMealsScore += it.totalMealsScore

        when (it.tagName) {
            Tag.HEALTHY.label -> statisticsModel.totalHealthyMeals = it.totalMeals
            Tag.NOT_HEALTHY.label -> statisticsModel.totalNotHealthyMeals = it.totalMeals
            Tag.MODERATELY_HEALTHY.label -> statisticsModel.totalModeratelyHealthyMeals =
                it.totalMeals
        }
    }

    return statisticsModel
}