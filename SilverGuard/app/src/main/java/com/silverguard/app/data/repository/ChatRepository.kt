package com.silverguard.app.data.repository

import com.silverguard.app.core.ActivityRecommender
import com.silverguard.app.core.AiRolePrompt
import com.silverguard.app.data.local.ChatMessageDao
import com.silverguard.app.data.local.ChatMessageEntity
import com.silverguard.app.data.remote.ChatApiClient
import com.silverguard.app.data.remote.ChatMessageDto
import com.silverguard.app.data.remote.ChatRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ChatRepository(private val dao: ChatMessageDao) {

    private var currentSessionId: String = java.util.UUID.randomUUID().toString()

    fun getMessagesForSession(sessionId: String): Flow<List<ChatMessageEntity>> {
        return dao.getMessagesBySession(sessionId)
    }

    fun getCurrentSessionId(): String = currentSessionId

    suspend fun sendMessage(userMessage: String): Result<String> {
        return try {
            dao.insert(
                ChatMessageEntity(
                    sessionId = currentSessionId,
                    role = "user",
                    content = userMessage
                )
            )

            val reply = callLlmApi(userMessage)
            dao.insert(
                ChatMessageEntity(
                    sessionId = currentSessionId,
                    role = "assistant",
                    content = reply
                )
            )
            Result.success(reply)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun initiateInterventionChat(appName: String, usageMinutes: Int): String {
        currentSessionId = java.util.UUID.randomUUID().toString()

        val recommendations = ActivityRecommender.getRecommendations(count = 2)
        val recText = ActivityRecommender.formatRecommendationsText(recommendations)

        val openingMessage = when {
            usageMinutes >= 120 -> "爷爷/奶奶，今天看${appName}已经${usageMinutes}分钟了，眼睛该累了。要不要休息一下？我给您讲个故事吧？也可以试试${recText}。"
            usageMinutes >= 60 -> "爷爷/奶奶，${appName}看了${usageMinutes}分钟啦，休息一会儿好不好？您可以试试${recText}。"
            else -> "爷爷/奶奶，${appName}已经看了${usageMinutes}分钟了，注意休息眼睛哦。要不要试试${recText}？"
        }

        dao.insert(
            ChatMessageEntity(
                sessionId = currentSessionId,
                role = "assistant",
                content = openingMessage
            )
        )
        return openingMessage
    }

    fun getActivityRecommendation(timePeriod: String): String {
        val recommendations = ActivityRecommender.getRecommendations(timePeriod, count = 3)
        return ActivityRecommender.formatRecommendationsText(recommendations)
    }

    suspend fun clearChat() {
        dao.deleteBySession(currentSessionId)
        currentSessionId = java.util.UUID.randomUUID().toString()
    }

    suspend fun startNewSession() {
        currentSessionId = java.util.UUID.randomUUID().toString()
    }

    private suspend fun callLlmApi(userMessage: String): String {
        if (!ChatApiClient.isConfigured()) {
            return generateFallbackResponse(userMessage)
        }

        val history = getHistoryForApi()
        val systemPrompt = AiRolePrompt.buildSystemPrompt()

        val messages = mutableListOf(ChatMessageDto(role = "system", content = systemPrompt))
        messages.addAll(history)
        messages.add(ChatMessageDto(role = "user", content = userMessage))

        val request = ChatRequest(
            model = "qwen-plus",
            messages = messages,
            temperature = 0.7,
            maxTokens = 512
        )

        val authHeader = "Bearer ${ChatApiClient.apiKey}"
        val response = ChatApiClient.apiService.chatCompletions(authHeader, request)

        return response.choices.firstOrNull()?.message?.content?.trim()
            ?: generateFallbackResponse(userMessage)
    }

    private suspend fun getHistoryForApi(): List<ChatMessageDto> {
        return dao.getMessagesBySession(currentSessionId).first()
            .map { ChatMessageDto(role = it.role, content = it.content) }
    }

    private fun generateFallbackResponse(userMessage: String): String {
        val recommendations = ActivityRecommender.getRecommendations(count = 2)
        val recText = ActivityRecommender.formatRecommendationsText(recommendations)
        val period = ActivityRecommender.getTimePeriodDisplayName()

        return when {
            userMessage.contains("继续玩") || userMessage.contains("还想看") || userMessage.contains("不想休息") -> {
                "好的好的，那您再玩一小会儿，不过要注意休息眼睛哦。等下可以试试${recText}，也很有意思呢。"
            }
            userMessage.contains("无聊") || userMessage.contains("没事做") -> {
                "${period}好时光别浪费在手机上呀，您可以试试${recText}，保准有意思！"
            }
            userMessage.contains("你好") || userMessage.contains("在吗") -> {
                "您好呀！我在呢，随时陪您聊天。${period}了，有没有想出去转转呀？"
            }
            userMessage.contains("谢谢") || userMessage.contains("感谢") -> {
                "不客气不客气，能陪您聊天我也很高兴！有什么想说的尽管跟我说。"
            }
            userMessage.contains("故事") || userMessage.contains("讲讲") -> {
                "从前有座山，山里有座庙，庙里有个老和尚和一个小和尚…哈哈，您要是想听真正的故事，我慢慢给您讲。不过${period}了，也可以试试${recText}呀。"
            }
            else -> {
                "您说得对呢！${period}了，除了看手机，还可以试试${recText}，活动活动对身体好。您觉得呢？"
            }
        }
    }
}
