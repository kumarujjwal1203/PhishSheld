package com.phishshield.data.remote

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.phishshield.utils.Constants
import com.phishshield.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.net.UnknownHostException

class GeminiService(
    private val api: GeminiApi,
    private val apiKey: String,
    private val gson: Gson = Gson()
) {

    suspend fun analyzeForPhishing(inputText: String): Resource<PhishingResult> =
        withContext(Dispatchers.IO) {

            if (apiKey.isBlank()) return@withContext Resource.Error("API key missing")

            val prompt = "${Constants.PHISHING_ANALYSIS_PROMPT}\n\nInput:\n$inputText"

            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                generationConfig = GeminiGenerationConfig(
                    temperature = 0.1f,
                    maxOutputTokens = 512
                )
            )

            try {
                val response = api.generateContent(
                    model = Constants.GEMINI_MODEL,
                    key = apiKey,
                    body = request
                )
                parseGeminiResponse(response)
            } catch (e: UnknownHostException) {
                Resource.Error("No internet connection")
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                Log.e("GeminiService", "HTTP ${e.code()} $errorBody")
                
                // Specific handling for Rate Limit (429)
                if (e.code() == 429) {
                    Resource.Error("Too many requests. Please wait 1 minute and try again.")
                } else {
                    Resource.Error("API error ${e.code()}")
                }
            } catch (e: Exception) {
                Log.e("GeminiService", "Error ${e.message}")
                Resource.Error(e.message ?: "Unknown error")
            }
        }

    private fun parseGeminiResponse(response: GeminiResponse): Resource<PhishingResult> {
        val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: return Resource.Error("Empty response from AI")

        return try {
            val cleaned = rawText.replace("```json", "").replace("```", "").trim()
            val parsed = gson.fromJson(cleaned, PhishingResponse::class.java)
            
            Resource.Success(
                PhishingResult(
                    riskScore = parsed.riskScore?.toInt() ?: 0,
                    label = parsed.label ?: "Unknown",
                    reasons = parsed.reasons ?: emptyList()
                )
            )
        } catch (e: JsonSyntaxException) {
            Log.e("GeminiService", "Parse error: $rawText")
            Resource.Error("AI returned invalid data format")
        }
    }
}
