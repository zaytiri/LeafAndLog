package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.TagsTable

class GetTagsQuery(
    private var tagsTable: TagsTable,
) {
    fun getTags(): List<TagsRow> {
        val mealsCursor = tagsTable.rawQuery(
            "SELECT * FROM ${tagsTable.tableName()}",
            arrayOf()
        )

        val tags = mutableListOf<TagsRow>()

        mealsCursor.use { cursor ->
            val tagId = cursor.getColumnIndexOrThrow(TagsTable.COL_ID)
            val tagName = cursor.getColumnIndexOrThrow(TagsTable.COL_NAME)

            while (cursor.moveToNext()) {
                tags.add(
                    TagsRow(
                        tagId = cursor.getString(tagId),
                        tagName = cursor.getString(tagName),
                    )
                )
            }
        }

        return tags
    }
}

data class TagsRow(
    var tagId: String,
    var tagName: String,
)