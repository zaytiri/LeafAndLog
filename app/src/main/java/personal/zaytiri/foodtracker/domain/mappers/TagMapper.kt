package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.TagsRow
import personal.zaytiri.foodtracker.domain.models.TagModel

fun List<TagsRow>.toTagModels(): List<TagModel> {
    return this.groupingBy { it.tagId }
        .aggregate { _, accumulator: TagModel?, element, first ->
            TagModel(
                id = element.tagId,
                name = element.tagName,
            )
        }.values
        .toList()
}