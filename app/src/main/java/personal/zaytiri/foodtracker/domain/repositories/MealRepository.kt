package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.tables.MealsTable
import personal.zaytiri.foodtracker.domain.models.MealModel
import java.time.LocalDate

class MealRepository(context: Context) {

    private val mealsTable: MealsTable = MealsTable(context)

    fun get(
        fromDate: LocalDate,
        toDate: LocalDate
    ): List<MealModel> {
        TODO("Not yet implemented")
//        return mealsTable.getMeals(fromDate, toDate)
    }

    fun add(newMeal: MealModel) {
        TODO("Not yet implemented")
    }
}