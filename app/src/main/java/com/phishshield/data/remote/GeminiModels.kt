package com.phishshield.data.remote

import com.google.gson.annotations.SerializedName

data class PhishingResult(
    val riskScore: Int,
    val label: String,
    val reasons: List<String>
)

data class GeminiRequest(
    val contents: List<GeminiContent>,
    @SerializedName("generation_config")
    val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)
data class GeminiGenerationConfig(
    val temperature: Float? = null,

    @SerializedName("max_output_tokens")
    val maxOutputTokens: Int? = null,

    @SerializedName("response_mime_type")
    val responseMimeType: String? = null,

    // ⭐ VERY IMPORTANT FOR GEMINI-2.5
    @SerializedName("response_schema")
    val responseSchema: Map<String, Any>? = null
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiCandidateContent?,
    val finishReason: String? = null // ⭐ ADDED (FIXES ERROR)
)

data class GeminiCandidateContent(
    val parts: List<GeminiPart>?
)

data class PhishingResponse(
    val riskScore: Double?,
    val label: String?,
    val reasons: List<String>?
)

data class GeminiErrorResponse(
    val error: GeminiErrorDetail?
)

data class GeminiErrorDetail(
    val message: String?
)