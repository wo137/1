package com.silverguard.app.data.remote

import com.google.gson.annotations.SerializedName

data class ChatResponse(
    val id: String = "",
    val choices: List<ChatChoice> = emptyList(),
    val usage: ChatUsage? = null
)

data class ChatChoice(
    val index: Int = 0,
    val message: ChatMessageDto = ChatMessageDto(role = "", content = ""),
    @SerializedName("finish_reason")
    val finishReason: String? = null
)

data class ChatUsage(
    @SerializedName("prompt_tokens")
    val promptTokens: Int = 0,
    @SerializedName("completion_tokens")
    val completionTokens: Int = 0,
    @SerializedName("total_tokens")
    val totalTokens: Int = 0
)
