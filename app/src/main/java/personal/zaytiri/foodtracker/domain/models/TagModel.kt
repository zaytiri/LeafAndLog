package personal.zaytiri.foodtracker.domain.models

import androidx.compose.ui.graphics.Color
import personal.zaytiri.foodtracker.ui.theme.HealthyColor
import personal.zaytiri.foodtracker.ui.theme.ModeratelyHealthyColor
import personal.zaytiri.foodtracker.ui.theme.NoDataColor
import personal.zaytiri.foodtracker.ui.theme.NotHealthyColor

class TagModel(
    val id: String,
    val name: String,
    var score: Double = 0.0
) {
    init {
        score = when (name) {
            Tag.HEALTHY.label -> 1.0
            Tag.MODERATELY_HEALTHY.label -> 0.5
            Tag.NOT_HEALTHY.label -> 0.0
            else -> 0.0
        }
    }

    fun getTagColor(): Color {
        return getTagColor(name)
    }

    companion object {
        fun getTagColor(name: String): Color {
            return when (name) {
                Tag.HEALTHY.label -> HealthyColor
                Tag.NOT_HEALTHY.label -> NotHealthyColor
                Tag.MODERATELY_HEALTHY.label -> ModeratelyHealthyColor
                else -> NoDataColor
            }
        }
    }
}

enum class Tag(val label: String) {
    HEALTHY("Healthy"),
    MODERATELY_HEALTHY("Moderately Healthy"),
    NOT_HEALTHY("Not Healthy")
}

