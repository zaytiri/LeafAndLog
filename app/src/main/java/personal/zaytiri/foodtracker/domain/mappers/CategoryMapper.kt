package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.MealCategoriesRow
import personal.zaytiri.foodtracker.domain.models.MealCategoryModel

fun List<MealCategoriesRow>.toCategoryModels(): List<MealCategoryModel> {
    return this.groupingBy { it.categoryId }
        .aggregate { _, accumulator: MealCategoryModel?, element, first ->
            MealCategoryModel(
                id = element.categoryId,
                name = element.categoryName,
            )
        }.values
        .toList()
}