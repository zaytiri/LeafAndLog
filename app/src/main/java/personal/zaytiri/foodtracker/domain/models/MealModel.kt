package personal.zaytiri.foodtracker.domain.models

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import personal.zaytiri.foodtracker.ui.theme.HealthyColor
import personal.zaytiri.foodtracker.ui.theme.ModeratelyHealthyColor
import personal.zaytiri.foodtracker.ui.theme.NoDataColor
import personal.zaytiri.foodtracker.ui.theme.NotHealthyColor
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class MealModel(
    var id: String,
    val category: String,
    val title: String,
    val ingredients: List<String>,
    val timeOfMeal: LocalDateTime,
    val photoPath: String,
    val isFavorite: Boolean = false,
    val tag: TagModel,
    val notes: String,
) {
    fun getMealKey(): LocalDate {
        return LocalDate.of(timeOfMeal.year, timeOfMeal.month, timeOfMeal.dayOfMonth)
    }

    fun getIngredientsFormatted(): String {
        return ingredients.joinToString(separator = ", ")
    }

    fun getTimeOfMealFormatted(): String {
        val hour = timeOfMeal.hour.toString().padStart(2, '0')
        val minute = timeOfMeal.minute.toString().padStart(2, '0')

        return "$hour:$minute"
    }

    fun isPhotoPathValid(): Boolean {
        return photoPath != ""
    }

    companion object {
        //        fun getPreviewData(): List<MealModel> {
//            return listOf(
//                MealModel(
//                    id = generateNewId(),
//                    title = "Morning Power Bowl",
//                    category = "Breakfast",
//                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds"),
//                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(10, 30)),
//                    photoPath = ""
//                ),
//                MealModel(
//                    id = generateNewId(),
//                    title = "Mediterranean Salad",
//                    category = "Lunch",
//                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives"),
//                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(13, 30)),
//                    photoPath = ""
//                ),
//                MealModel(
//                    id = generateNewId(),
//                    title = "Grilled Salmon",
//                    category = "Dinner",
//                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs"),
//                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(19, 30)),
//                    photoPath = ""
//                ),
//                MealModel(
//                    id = generateNewId(),
//                    title = "Berry Smoothie",
//                    category = "Snack",
//                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach"),
//                    timeOfMeal = LocalDateTime.of(LocalDate.now(), LocalTime.of(15, 30)),
//                    photoPath = ""
//                ),
//                MealModel(
//                    id = generateNewId(),
//                    title = "Morning Power Bowl",
//                    category = "Breakfast",
//                    ingredients = listOf("oats", "milk", "walnuts", "banana", "chia seeds"),
//                    timeOfMeal = LocalDateTime.of(
//                        LocalDate.now().minusDays(1),
//                        LocalTime.of(10, 30)
//                    ),
//                    photoPath = ""
//                ),
//                MealModel(
//                    id = generateNewId(),
//                    title = "Mediterranean Salad",
//                    category = "Lunch",
//                    ingredients = listOf("quinoa", "chickpeas", "cucumber", "feta", "olives"),
//                    timeOfMeal = LocalDateTime.of(
//                        LocalDate.now().minusDays(1),
//                        LocalTime.of(13, 30)
//                    ),
//                    photoPath = ""
//                ),
//                MealModel(
//                    id = generateNewId(),
//                    title = "Grilled Salmon",
//                    category = "Dinner",
//                    ingredients = listOf("salmon", "asparagus", "lemon", "garlic", "herbs"),
//                    timeOfMeal = LocalDateTime.of(
//                        LocalDate.now().minusDays(1),
//                        LocalTime.of(19, 30)
//                    ),
//                    photoPath = ""
//                ),
//                MealModel(
//                    id = generateNewId(),
//                    title = "Berry Smoothie",
//                    category = "Snack",
//                    ingredients = listOf("blueberries", "yogurt", "honey", "spinach"),
//                    timeOfMeal = LocalDateTime.of(
//                        LocalDate.now().minusDays(1),
//                        LocalTime.of(15, 30)
//                    ),
//                    photoPath = ""
//                ),
//            )
//        }
        fun buildHeatmapData(meals: Map<LocalDate, List<MealModel>>): Map<LocalDate, Color> {
            return meals.mapValues { [_, dayMeals] ->
                val scores = dayMeals.map { meal -> meal.tag.score }
                calculateColorOfGroupedMeals(scores)
            }
        }

        fun calculateColorOfGroupedMeals(mealScores: List<Double>): Color {
            if (mealScores.isEmpty()) return NoDataColor

            val average = mealScores.average().toFloat().coerceIn(0f, 1f)

            return if (average < 0.5f) {
                val fraction = average / 0.5f
                lerp(start = NotHealthyColor, stop = ModeratelyHealthyColor, fraction = fraction)
            } else {
                val fraction = (average - 0.5f) / 0.5f
                lerp(start = ModeratelyHealthyColor, stop = HealthyColor, fraction = fraction)
            }
        }

        fun getOrderedMealsGroupedByDate(meals: List<MealModel>): Map<LocalDate, List<MealModel>> {
            val mutableMappedMeals = mutableMapOf<LocalDate, MutableList<MealModel>>()
            for (meal in meals) {
                val mapKey = meal.getMealKey()

                val list = mutableMappedMeals.getOrPut(mapKey) { mutableListOf() }
                list.add(meal)
            }

            val mappedMeals = mutableMapOf<LocalDate, List<MealModel>>()

            mutableMappedMeals.forEach { (date, meals) ->
                mappedMeals[date] = meals.sortedBy { it.timeOfMeal }.toList()
            }

            return mappedMeals.toMap()
        }

        fun generateNewId(): String {
            return UUID.randomUUID().toString()
        }

        fun saveImageToInternalStorage(
            context: Context,
            uri: Uri,
            maxDimension: Int = 720,
            quality: Int = 75
        ): String? {
            val file = File(context.filesDir, "meal_${System.currentTimeMillis()}.webp")

            return try {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val maxSide = maxOf(info.size.width, info.size.height)
                    if (maxSide > maxDimension) {
                        val scale = maxDimension.toFloat() / maxSide
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt(),
                            (info.size.height * scale).toInt()
                        )
                    }
                }

                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, quality, out)
                }
                bitmap.recycle()

                file.absolutePath
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun deletePhotoFile(path: String?) {
            if (path.isNullOrBlank()) return
            if (!path.contains("personal.zaytiri.foodtracker")) return

            try {
                val file = File(path)
                if (file.exists()) {
                    val deleted = file.delete()
                    if (deleted) {
                        println("DEBUG: Photo deleted successfully: $path")
                    }
                }
            } catch (e: Exception) {
                println("DEBUG: Failed to delete photo: ${e.message}")
            }
        }

        fun formatMeals(meals: List<MealModel>): String {
            val formattedMeals = mutableListOf<String>()

            meals.forEach {
                formattedMeals.add(
                    "${it.timeOfMeal.toLocalDate()}" +
                            "(${it.tag.name}):" +
                            " ${it.ingredients.joinToString(",")}"
                )
            }

            return formattedMeals.joinToString("|")
        }

        fun formatAnalysisResult(analysisResult: String): Map<String, String>? {
            val formattedResult = mutableMapOf<String, String>()

            val result = analysisResult.split("|")

            if (result.size <= 1) {
                return null
            }

            result.forEach {
                val splitResult = it.split(":")

                formattedResult[splitResult[0]] = splitResult[1]
            }

            return formattedResult
        }
    }
}