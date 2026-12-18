package personal.zaytiri.foodtracker.domain.ai

import com.google.ai.client.generativeai.GenerativeModel

val generativeModel = GenerativeModel(
    modelName = "gemini-2.5-flash-lite",
    apiKey = ""
)

suspend fun analyzeMealTag(ingredients: String, notes: String): String {
    val prompt = """
        You are a nutritionist. Analyze the following list of ingredients and categorize the meal into exactly one of these three categories: 
        'Healthy', 'Moderately Healthy', or 'Not Healthy'.
        
        Criteria:
        - Healthy: Whole foods, lean proteins, high fiber, no added sugars.
        - Not Healthy: Deep fried, ultra-processed, high trans fats, or high added sugar.
        - Moderately Healthy: A mix, or contains refined carbs/processed meat in moderation.
        
        Possible relevant notes about the meal: $notes.
        Ingredients: $ingredients.
        Return a string that looks like: <category name>|<explain in a small sentence why>.
    """.trimIndent()

    return try {
        val response = generativeModel.generateContent(prompt)
        response.text?.trim() ?: "Unknown"
    } catch (e: Exception) {
        "Error: ${e.localizedMessage}"
    }
}

suspend fun analyzeLastMonthsPatterns(meals: String): String {
    val prompt = """
        You are an expert nutrition coach. I will provide a list of my meals from the last 3 months. 
    Each entry includes the date, the ingredients, and the initial health category.

    Data: $meals
    
    CATEGORIES:
    - PATTERN: Good and Bad eating patterns throughout the time period.
    - NEGATIVE TREND: Recurring bad ingredients in 'Not Healthy' meals.
    - TOP 3 WINS: 3 specific positive habits (combined into one sentence).
    - THE NEXT 6 MONTHS: One actionable change.
    
    CONSTRAINTS:
        1. Use exactly this format: <PATTERN:text|NEGATIVE TREND:text|TOP 3 WINS:text|THE NEXT 6 MONTHS:text>
        2. For 'TOP 3 WINS', combine all three wins into one continuous sentence separated by semicolons.
        
    Keep the tone encouraging, professional, and concise. Avoid medical jargon.
    """.trimIndent()

    return try {
        val response = generativeModel.generateContent(prompt)
        response.text?.trim() ?: "Unknown"
    } catch (e: Exception) {
        "Error: ${e.localizedMessage}"
    }
}//suspend fun analyzeLastMonthsPatterns(meals: String): String {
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