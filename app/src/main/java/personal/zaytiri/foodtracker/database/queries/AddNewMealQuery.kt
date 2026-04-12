package personal.zaytiri.foodtracker.database.queries

import android.content.ContentValues
import personal.zaytiri.foodtracker.database.tables.MealCategoriesTable
import personal.zaytiri.foodtracker.database.tables.MealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsMealIngredientsTable
import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.domain.models.MealModel

class AddNewMealQuery(
    private var mealsTable: MealsTable,
    private var mealsIngredientsTable: MealsMealIngredientsTable,
    private var ingredientsTable: MealIngredientsTable,
    private var categoryTable: MealCategoriesTable,
//    private var tagsTable: TagsTable,
) {
    fun addNewMeal(newMeal: MealModel) {
        val storedIngredientsIds = mutableListOf<String>()

        populateExistingIngredients(newMeal.ingredients, storedIngredientsIds)

        addEntriesToMealsIngredientsTable(newMeal.id, storedIngredientsIds)

        addEntryToMealsTable(newMeal)
    }

    fun populateExistingIngredients(
        ingredients: List<String>,
        existingIngredients: MutableList<String>
    ) {
        for (ingredient in ingredients) {
            var id = getExistingIngredientId(ingredient)
            if (id == null) {
                id = ingredientsTable.generateNewId()
                if (!insertNewIngredient(id, ingredient)) {
                    continue
                }
            }
            existingIngredients.add(id)
        }
    }

    fun addEntriesToMealsIngredientsTable(
        mealId: String,
        existingIngredients: MutableList<String>
    ) {
        for (ingredientId in existingIngredients) {
            val mealsIngredientsTableValues = ContentValues().apply {
                put(MealsMealIngredientsTable.COL_MEAL_ID, mealId)
                put(MealsMealIngredientsTable.COL_INGREDIENT_ID, ingredientId)
            }

            if (!mealsIngredientsTable.insert(mealsIngredientsTableValues)) {
                // TODO: need some kind of error handling, maybe i can have an error table and have a
                // button to check errors and there i display the messages so i know what happened?
                continue
            }
        }
    }

    fun addEntryToMealsTable(newMeal: MealModel) {
        val mealsTableValues = ContentValues().apply {
            put(MealsTable.COL_ID, newMeal.id)
            put(MealsTable.COL_USER_ID, "") // TODO: need to input user id from the beginning
            put(MealsTable.COL_NAME, newMeal.title)
            put(
                MealsTable.COL_DATE,
                newMeal.timeOfMeal.toString()
            )
            put(MealsTable.COL_CATEGORY_ID, getCategoryId(newMeal.category))
            put(MealsTable.COL_IS_FAVORITE, newMeal.isFavorite)
            put(MealsTable.COL_SCORE, newMeal.tag.score)
            put(MealsTable.COL_TAG_ID, newMeal.tag.id)
            put(MealsTable.COL_NOTES, newMeal.notes)
            put(
                MealsTable.COL_PHOTO_PATH,
                newMeal.photoPath
            )
        }

        if (!mealsTable.insert(mealsTableValues)) {
            // TODO: need some kind of error handling, maybe i can have an error table and have a
            // button to check errors and there i display the messages so i know what happened?
        }
    }

    fun getExistingIngredientId(ingredientName: String): String? {
        val ingredientsCursor = ingredientsTable.rawQuery(
            "SELECT ${MealIngredientsTable.COL_ID} FROM ${ingredientsTable.tableName()} " +
                    "WHERE ${MealIngredientsTable.COL_NAME} == ?",
            arrayOf(ingredientName)
        )

        ingredientsCursor.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getString(cursor.getColumnIndexOrThrow(MealIngredientsTable.COL_ID))
            }
            return null
        }
    }

    // commented for now but could be useful if I ever add a feature to add more tags
//    fun getTagId(tagName: String): String? {
//        val tagsCursor = tagsTable.rawQuery(
//            "SELECT ${TagsTable.COL_ID} FROM ${tagsTable.tableName()} " +
//                    "WHERE ${TagsTable.COL_NAME} == ?",
//            arrayOf(tagName)
//        )
//
//        tagsCursor.use { cursor ->
//            if (cursor.moveToFirst()) {
//                return cursor.getString(cursor.getColumnIndexOrThrow(TagsTable.COL_ID))
//            }
//            return null
//        }
//    }

    fun getCategoryId(categoryName: String): String? {
        val categoryCursor = categoryTable.rawQuery(
            "SELECT ${MealCategoriesTable.COL_ID} FROM ${categoryTable.tableName()} " +
                    "WHERE ${MealCategoriesTable.COL_NAME} == ?",
            arrayOf(categoryName)
        )

        categoryCursor.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getString(cursor.getColumnIndexOrThrow(MealCategoriesTable.COL_ID))
            }
            return null
        }
    }

    fun insertNewIngredient(ingredientId: String, ingredientName: String): Boolean {
        val ingredientsTableValues = ContentValues().apply {
            put(MealIngredientsTable.COL_ID, ingredientId)
            put(MealIngredientsTable.COL_NAME, ingredientName)
        }

        return ingredientsTable.insert(ingredientsTableValues)
    }
}