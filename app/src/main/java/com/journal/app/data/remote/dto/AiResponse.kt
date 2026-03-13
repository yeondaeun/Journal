package com.journal.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AiResponse(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: List<AiContent>,
    @SerializedName("model") val model: String,
    @SerializedName("stop_reason") val stopReason: String?,
    @SerializedName("usage") val usage: AiUsage
)

data class AiContent(
    @SerializedName("type") val type: String,
    @SerializedName("text") val text: String
)

data class AiUsage(
    @SerializedName("input_tokens") val inputTokens: Int,
    @SerializedName("output_tokens") val outputTokens: Int
)
