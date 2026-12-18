package personal.zaytiri.foodtracker.ui.configurations


class FeatureFlagProvider {
    fun isAiAnalysisEnabled(): Boolean = true
    fun areNotificationsEnabled(): Boolean = false
    fun isDailyStatisticsBarChartEnabled(): Boolean = false
    fun isWeightOverviewChartEnabled(): Boolean = false
}