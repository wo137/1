package com.silverguard.app.core

import java.util.Calendar
import kotlin.random.Random

data class ActivityRecommendation(
    val title: String,
    val description: String,
    val icon: String
)

object ActivityRecommender {

    private val morningActivities = listOf(
        ActivityRecommendation("晨练", "出去走走，活动活动筋骨，对身体好", "🧘"),
        ActivityRecommendation("买菜", "去市场转转，挑点新鲜蔬菜", "🥬"),
        ActivityRecommendation("听广播", "听听新闻和戏曲，了解天下事", "📻"),
        ActivityRecommendation("打太极", "在公园里打打太极，修身养性", "🥋"),
        ActivityRecommendation("遛鸟", "带小鸟出去晒晒太阳", "🐦")
    )

    private val afternoonActivities = listOf(
        ActivityRecommendation("下棋", "找老朋友下盘棋，动动脑子", "♟️"),
        ActivityRecommendation("散步", "在小区里走走，晒晒太阳", "🚶"),
        ActivityRecommendation("学做菜", "试试新菜谱，给家人做顿好吃的", "🍳"),
        ActivityRecommendation("浇花", "给阳台上的花浇浇水，放松心情", "🌻"),
        ActivityRecommendation("看报纸", "坐下来看看今天的报纸", "📰")
    )

    private val eveningActivities = listOf(
        ActivityRecommendation("听戏", "听听京剧、黄梅戏，享受悠闲时光", "🎭"),
        ActivityRecommendation("泡脚", "用热水泡泡脚，舒缓一天的疲劳", "🦶"),
        ActivityRecommendation("早睡", "早点休息，明天精神好", "😴"),
        ActivityRecommendation("和邻居聊天", "和邻居坐坐聊聊家常", "💬"),
        ActivityRecommendation("听评书", "听听评书，有趣又长知识", "📖")
    )

    private val nightActivities = listOf(
        ActivityRecommendation("该休息了", "夜深了，早点睡觉吧，明天再玩", "🌙"),
        ActivityRecommendation("喝杯温水", "睡前喝杯温水，有助于睡眠", "💧"),
        ActivityRecommendation("听轻音乐", "听听轻柔的音乐，帮助入眠", "🎵")
    )

    fun getTimePeriod(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..11 -> "morning"
            in 12..17 -> "afternoon"
            in 18..21 -> "evening"
            else -> "night"
        }
    }

    fun getTimePeriodDisplayName(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..11 -> "上午"
            in 12..17 -> "下午"
            in 18..21 -> "晚上"
            else -> "深夜"
        }
    }

    fun getRecommendations(timePeriod: String? = null, count: Int = 3): List<ActivityRecommendation> {
        val period = timePeriod ?: getTimePeriod()
        val pool = when (period) {
            "morning" -> morningActivities
            "afternoon" -> afternoonActivities
            "evening" -> eveningActivities
            "night" -> nightActivities
            else -> afternoonActivities
        }
        return pool.shuffled(Random(System.currentTimeMillis())).take(count)
    }

    fun formatRecommendationsText(recommendations: List<ActivityRecommendation>): String {
        return recommendations.joinToString("、") { "${it.icon}${it.title}" }
    }
}
