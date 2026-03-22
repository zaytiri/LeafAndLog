package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.GetTagsQuery
import personal.zaytiri.foodtracker.database.tables.TagsTable
import personal.zaytiri.foodtracker.domain.mappers.toTagModels
import personal.zaytiri.foodtracker.domain.models.TagModel

class TagsRepository(context: Context) {
    private val tagsTable: TagsTable = TagsTable(context)

    fun getTags(): List<TagModel> {
        val query = GetTagsQuery(
            tagsTable,
        )

        val result = query.getTags()

        return result.toTagModels()
    }
}