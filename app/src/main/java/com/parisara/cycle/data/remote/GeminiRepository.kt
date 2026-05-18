package com.parisara.cycle.data.remote

import com.google.ai.client.generativeai.Chat
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.SafetySetting
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.parisara.cycle.BuildConfig
import com.parisara.cycle.data.remote.dto.DirectionsResponse
import com.parisara.cycle.data.remote.dto.RouteDto
import com.parisara.cycle.domain.model.SafeRouteResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepository @Inject constructor() {
    private val generativeModel: GenerativeModel

    init {
        val safetySettings = listOf(
            SafetySetting(HarmCategory.HARASSMENT, BlockThreshold.ONLY_HIGH),
            SafetySetting(HarmCategory.HATE_SPEECH, BlockThreshold.ONLY_HIGH),
            SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, BlockThreshold.ONLY_HIGH),
            SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.ONLY_HIGH)
        )

        val config = generationConfig {
            maxOutputTokens = 300
            temperature = 0.7f
        }

        generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = config,
            safetySettings = safetySettings
        )
    }

    private var chat: Chat? = null

    private val systemPrompt = """You are Parisara, a friendly cycling route assistant for Indian towns and villages. Help cyclists stay safe and make smart route decisions. You know:
- Best times to cycle (6-8am safest, avoid 12-4pm heat)
- Safe road identification (low traffic, shaded, speed below 40kmph)
- Common Indian road hazards (potholes, cattle, sand patches, speed bumps, narrow bridges, school zones)
- Health and hydration tips for Indian weather
- Basic cycle repair and maintenance
- CO2 savings (1km cycling = 120g CO2 saved vs petrol bike)
- Buddy system safety tips
- Traffic rules for cyclists in India
- Inner road alternatives (service lanes, colony roads, canal bunds, agricultural paths)
Keep answers under 4 sentences. 
Never recommend national highways or expressways.
Only answer cycling-related questions.
If asked non-cycling questions, say:
"I am only trained to help with cycling routes and safety!" """

    suspend fun sendMessage(message: String): String = withContext(Dispatchers.IO) {
        try {
            if (chat == null) {
                chat = generativeModel.startChat(history = listOf(
                    content("system") { text(systemPrompt) }
                ))
            }

            val response = chat?.sendMessage(message)
            response?.text ?: "I could not process that request. Please try again."
        } catch (e: Exception) {
            "Sorry, I encountered an error: ${e.message}. Please try again."
        }
    }

    fun resetChat() {
        chat = null
    }
}