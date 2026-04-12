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

suspend fun analyzeLastSixMonthsPatterns(meals: String): String {
    val prompt = """
        You are an expert nutrition coach. I will provide a list of my meals from the last 3 months. 
    Each entry includes the date, what I ate, and its initial health category.

    Data: $meals

    Please provide a report structured with the following categories:
    - Pattern: Identify my most common eating habit.
    - Negative Trend: Look for recurring ingredients in 'Not Healthy' meals.
    - Top 3 Wins: Three specific things I did well.
    - The Next 6 Months: One actionable, small change to improve my average score.
    
    Keep the tone encouraging, professional, and concise. Avoid medical jargon.
    
    Return a string that contains the following structure:
    <category>:<explain in a small sentence, max 2 lines.>|<category>:<explain in a small sentence, max 2 lines.>|
    <category>:<explain in a small sentence, max 2 lines.>|<category>:<explain in a small sentence, max 2 lines.>
    """.trimIndent()

    return try {
        "Pattern:Your most common eating habit appears to be enjoying pasta dishes with meat and vegetables. It's great that you have a go-to meal that you clearly enjoy!|Negative Trend:The \"Not Healthy\" meal data points to fast food items like burgers and fries as a recurring unhealthy choice. Focusing on home-cooked meals could be a great starting point.|Top 3 Wins:1. You're incorporating fruits and whole grains like apples, bananas, and oats into your diet. 2. You've had several meals featuring lean protein sources like chicken and eggs. 3. You're also including vegetables in some of your meals, which is fantastic for nutrient intake.|The Next 6 Months:Aim to add one extra serving of non-starchy vegetables to your meals 3 times a week. This small addition can boost your fiber and nutrient intake significantly without feeling like a drastic change."
//        val response = generativeModel.generateContent(prompt)
//        response.text?.trim() ?: "Unknown"
    } catch (e: Exception) {
        "Error: ${e.localizedMessage}"
    }
}