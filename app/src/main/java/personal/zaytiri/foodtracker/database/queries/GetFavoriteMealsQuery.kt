package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.MealCategoriesTable
import personal.zaytiri.foodtracker.database.tables.MealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsMealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.database.tables.TagsTable

class GetFavoriteMealsQuery(
    private var mealsTable: MealsTable,
    private var mealsIngredientsTable: MealsMealIngredientsTable,
    private var ingredientsTable: MealIngredientsTable,
    private var categoriesTable: MealCategoriesTable,
    private var tagsTable: TagsTable,
) {
    fun getFavoriteMeals(): List<MealsCategoriesIngredientsJoinedRow> {
        val mealsCursor = mealsTable.rawQuery(
            "SELECT * FROM ${mealsTable.tableName()} m " +
                    "INNER JOIN ${categoriesTable.tableName()} c ON c.${MealCategoriesTable.COL_ID} = m.${MealsTable.COL_CATEGORY_ID} " +
                    "INNER JOIN ${tagsTable.tableName()} t ON t.${TagsTable.COL_ID} = m.${MealsTable.COL_TAG_ID} " +
                    "LEFT JOIN ${mealsIngredientsTable.tableName()} mi ON mi.${MealsMealIngredientsTable.COL_MEAL_ID} = m.${MealsTable.COL_ID} " +
                    "LEFT JOIN ${ingredientsTable.tableName()} i ON i.${MealIngredientsTable.COL_ID} = mi.${MealsMealIngredientsTable.COL_INGREDIENT_ID} " +
                    "WHERE m.${MealsTable.COL_IS_FAVORITE} = 1",
            emptyArray()
        )

        val meals = mutableListOf<MealsCategoriesIngredientsJoinedRow>()
        mealsCursor.use { cursor ->
            val mealId = cursor.getColumnIndexOrThrow(MealsTable.COL_ID)
            val mealName = cursor.getColumnIndexOrThrow(MealsTable.COL_NAME)
            val mealDate = cursor.getColumnIndexOrThrow(MealsTable.COL_DATE)
            val mealNotes = cursor.getColumnIndexOrThrow(MealsTable.COL_NOTES)
            val catId = cursor.getColumnIndexOrThrow(MealCategoriesTable.COL_ID)
            val catName = cursor.getColumnIndexOrThrow(MealCategoriesTable.COL_NAME)
            val ingId = cursor.getColumnIndexOrThrow(MealIngredientsTable.COL_ID)
            val ingName = cursor.getColumnIndexOrThrow(MealIngredientsTable.COL_NAME)
            val photoPath = cursor.getColumnIndexOrThrow(MealsTable.COL_PHOTO_PATH)
            val isFavorite = cursor.getColumnIndexOrThrow(MealsTable.COL_IS_FAVORITE)
            val tagId = cursor.getColumnIndexOrThrow(TagsTable.COL_ID)
            val tagName = cursor.getColumnIndexOrThrow(TagsTable.COL_NAME)
            val score = cursor.getColumnIndexOrThrow(MealsTable.COL_SCORE)

            while (cursor.moveToNext()) {
                meals.add(
                    MealsCategoriesIngredientsJoinedRow(
                        mealId = cursor.getString(mealId),
                        mealName = cursor.getString(mealName),
                        mealDate = cursor.getString(mealDate),
                        mealNotes = cursor.getString(mealNotes),
                        categoryId = cursor.getInt(catId),
                        categoryName = cursor.getString(catName),
                        ingredientId = cursor.getInt(ingId),
                        ingredientName = cursor.getString(ingName),
                        photoPath = cursor.getString(photoPath),
                        isFavorite = cursor.getInt(isFavorite),
                        tagId = cursor.getString(tagId),
                        tagName = cursor.getString(tagName),
                        score = cursor.getDouble(score),
                    )
                )
            }
        }
        return meals
    }
}