package personal.zaytiri.foodtracker.domain.models

class StatisticsModel(
    var totalMealsScore: Double = 0.0,
    var totalMeals: Int = 0,
    var totalHealthyMeals: Int = 0,
    var totalNotHealthyMeals: Int = 0,
    var totalModeratelyHealthyMeals: Int = 0,
) {
}