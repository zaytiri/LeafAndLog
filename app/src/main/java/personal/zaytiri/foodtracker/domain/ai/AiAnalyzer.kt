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