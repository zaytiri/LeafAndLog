package personal.zaytiri.foodtracker.ui.configurations

import android.content.Context
import androidx.core.content.edit

class AiPreferences(context: Context) {
    private val prefs =
        context.applicationContext.getSharedPreferences("ai_prefs", Context.MODE_PRIVATE)

    fun saveApiKey(apiKey: String) = prefs.edit { putString("api_key", apiKey.trim()) }
    fun getApiKey(): String = prefs.getString("api_key", "") ?: ""

    fun saveModelName(modelName: String) =
        prefs.edit { putString("model_name", modelName.trim().ifBlank { DEFAULT_MODEL }) }

    fun getModelName(): String = prefs.getString("model_name", DEFAULT_MODEL) ?: DEFAULT_MODEL

    companion object {
        const val DEFAULT_MODEL = "gemini-2.5-flash-lite"
    }
}