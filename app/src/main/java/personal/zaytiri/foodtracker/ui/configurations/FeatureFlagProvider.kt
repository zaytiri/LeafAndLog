package personal.zaytiri.foodtracker.ui.configurations


class FeatureFlagProvider {
    fun isAiAnalysisEnabled(): Boolean = false
    fun isFavoriteMealEnabled(): Boolean = false
    fun areNotificationsEnabled(): Boolean = false
    fun isDailyStatisticsBarChartEnabled(): Boolean = false
    fun isWeightOverviewChartEnabled(): Boolean = false
}