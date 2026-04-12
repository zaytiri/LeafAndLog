package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.MealsCategoriesIngredientsJoinedRow
import personal.zaytiri.foodtracker.domain.models.MealModel
import personal.zaytiri.foodtracker.domain.models.TagModel
import java.time.LocalDateTime

fun List<MealsCategoriesIngredientsJoinedRow>.toMealModels(): List<MealModel> {
    return this.groupingBy { it.mealId }
        .aggregate { _, accumulator: MealModel?, element, first ->
            if (first) {
                MealModel(
                    id = element.mealId,
                    title = element.mealName,
                    timeOfMeal = LocalDateTime.parse(element.mealDate),
                    category = element.categoryName,
                    ingredients = mutableListOf(element.ingredientName),
                    photoPath = element.photoPath,
                    isFavorite = element.isFavorite != 0,
                    tag = TagModel(element.tagId, element.tagName, element.score),
                    notes = element.mealNotes
                )
            } else {
                accumulator?.apply {
                    (ingredients as MutableList).add(element.ingredientName)
                }
            }
        }.values
        .filterNotNull()
        .toList()
}

