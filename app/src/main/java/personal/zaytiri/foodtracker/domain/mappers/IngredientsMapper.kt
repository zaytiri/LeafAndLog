package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.MealIngredientsRow
import personal.zaytiri.foodtracker.domain.models.MealIngredientModel

fun List<MealIngredientsRow>.toIngredientModels(): List<MealIngredientModel> {
    return this.groupingBy { it.ingredientId }
        .aggregate { _, accumulator: MealIngredientModel?, element, first ->
            MealIngredientModel(
                id = element.ingredientId,
                name = element.ingredientName,
            )
        }.values
        .toList()
}