package personal.zaytiri.foodtracker.domain.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import org.json.JSONObject

data class MealAnalysisResult(
    val category: String,
    val explanation: String
)

suspend fun analyzeMealTag(
    apiKey: String,
    modelName: String,
    ingredients: String,
    notes: String
): Result<MealAnalysisResult> = runCatching {
    require(apiKey.isNotBlank()) { "No API key configured. Add one in Settings." }

    val model = GenerativeModel(
        modelName = modelName.ifBlank { "gemini-2.5-flash-lite" },
        apiKey = apiKey.trim(),
        generationConfig = generationConfig {
            temperature = 0.2f
            maxOutputTokens = 200
            responseMimeType = "application/json"
        }
    )

    val prompt = """
        You are a professional clinical nutritionist and dietary expert. Categorize this meal into exactly one of three health categories:
        "Healthy", "Moderately Healthy", or "Not Healthy".
        Detailed Nutrition Criteria:
        1. Healthy:
           - Focuses on whole, unprocessed, or minimally processed foods.
           - Rich in lean proteins (chicken, fish, tofu, eggs), high fiber (vegetables, whole grains, legumes), and healthy fats (avocado, olive oil, nuts).
           - Free from added sugars, artificial additives, or excessive sodium.
           - Cooking methods: steamed, grilled, baked, or raw.
        2. Moderately Healthy:
           - A balanced mix of nutritious foods with occasional moderate indulgences.
           - May contain refined carbohydrates (white rice, pasta, white bread), moderate amounts of cheese, dairy, or healthy meals cooked with extra butter, oil, or rich sauces.
           - Processed meats or moderate treats consumed in controlled portions.
        3. Not Healthy:
           - Dominated by ultra-processed foods, deep-fried items, heavy trans fats, or high added sugars.
           - Fast food, sugary beverages, sweets, pastries, highly refined snacks, or excessive sodium and saturated fats.
        Ingredients: $ingredients
        Notes: ${notes.ifBlank { "None" }}
        Respond ONLY with valid JSON:
        {"category": "<one of the 3>", "explanation": "<one paragraph explaining the chosen category based on the nutritional criteria>"}
    """.trimIndent()

    val response = model.generateContent(prompt)
    val rawText = response.text?.trim() ?: error("Empty response from AI")
    val json = JSONObject(rawText)

    MealAnalysisResult(
        category = json.getString("category"),
        explanation = json.getString("explanation")
    )
}

//suspend fun analyzeLastMonthsPatterns(meals: String): String {
//    val prompt = """
//        You are an expert nutrition coach. I will provide a list of my meals from the last 3 months.
//    Each entry includes the date, the ingredients, and the initial health category.
//
//    Data: $meals
//
//    CATEGORIES:
//    - PATTERN: Good and Bad eating patterns throughout the time period.
//    - NEGATIVE TREND: Recurring bad ingredients in 'Not Healthy' meals.
//    - TOP 3 WINS: 3 specific positive habits (combined into one sentence).
//    - THE NEXT 6 MONTHS: One actionable change.
//
//    CONSTRAINTS:
//        1. Use exactly this format: <PATTERN:text|NEGATIVE TREND:text|TOP 3 WINS:text|THE NEXT 6 MONTHS:text>
//        2. For 'TOP 3 WINS', combine all three wins into one continuous sentence separated by semicolons.
//
//    Keep the tone encouraging, professional, and concise. Avoid medical jargon.
//    """.trimIndent()
//
//    return try {
//        val response = generativeModel.generateContent(prompt)
//        response.text?.trim() ?: "Unknown"
//    } catch (e: Exception) {
//        "Error: ${e.localizedMessage}"
//    }
//}