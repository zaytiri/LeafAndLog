package personal.zaytiri.foodtracker.domain.models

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
}

enum class Tag(val label: String) {
    HEALTHY("Healthy"),
    MODERATELY_HEALTHY("Moderately Healthy"),
    NOT_HEALTHY("Not Healthy")
}