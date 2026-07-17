package com.silverguard.app.data.remote

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    val model: String = "qwen-plus",
    val messages: List<ChatMessageDto>,
    val temperature: Double = 0.7,
    @SerializedName("max_tokens")
    val maxTokens: Int = 512
)

data class ChatMessageDto(
    val role: String,
    val content: String
)
