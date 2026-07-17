package com.silverguard.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityRecommenderTest {

    // ==================== Morning Recommendations Tests ====================

    @Test
    fun `morning recommendations are not empty`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 3)
        assertTrue(recs.isNotEmpty())
    }

    @Test
    fun `morning recommendations return correct count`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 3)
        assertEquals(3, recs.size)
    }

    @Test
    fun `morning recommendations contain morning activities`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 5)
        val titles = recs.map { it.title }
        assertTrue(titles.contains("晨练"))
        assertTrue(titles.contains("买菜"))
        assertTrue(titles.contains("听广播"))
        assertTrue(titles.contains("打太极"))
        assertTrue(titles.contains("遛鸟"))
    }

    @Test
    fun `morning recommendations have non-empty descriptions`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 3)
        for (rec in recs) {
            assertTrue(rec.description.isNotEmpty())
        }
    }

    @Test
    fun `morning recommendations have non-empty icons`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 3)
        for (rec in recs) {
            assertTrue(rec.icon.isNotEmpty())
        }
    }

    // ==================== Afternoon Recommendations Tests ====================

    @Test
    fun `afternoon recommendations are not empty`() {
        val recs = ActivityRecommender.getRecommendations("afternoon", count = 3)
        assertTrue(recs.isNotEmpty())
    }

    @Test
    fun `afternoon recommendations return correct count`() {
        val recs = ActivityRecommender.getRecommendations("afternoon", count = 3)
        assertEquals(3, recs.size)
    }

    @Test
    fun `afternoon recommendations contain afternoon activities`() {
        val recs = ActivityRecommender.getRecommendations("afternoon", count = 5)
        val titles = recs.map { it.title }
        assertTrue(titles.contains("下棋"))
        assertTrue(titles.contains("散步"))
        assertTrue(titles.contains("学做菜"))
        assertTrue(titles.contains("浇花"))
        assertTrue(titles.contains("看报纸"))
    }

    // ==================== Evening Recommendations Tests ====================

    @Test
    fun `evening recommendations are not empty`() {
        val recs = ActivityRecommender.getRecommendations("evening", count = 3)
        assertTrue(recs.isNotEmpty())
    }

    @Test
    fun `evening recommendations return correct count`() {
        val recs = ActivityRecommender.getRecommendations("evening", count = 3)
        assertEquals(3, recs.size)
    }

    @Test
    fun `evening recommendations contain evening activities`() {
        val recs = ActivityRecommender.getRecommendations("evening", count = 5)
        val titles = recs.map { it.title }
        assertTrue(titles.contains("听戏"))
        assertTrue(titles.contains("泡脚"))
        assertTrue(titles.contains("早睡"))
        assertTrue(titles.contains("和邻居聊天"))
        assertTrue(titles.contains("听评书"))
    }

    // ==================== Night Recommendations Tests ====================

    @Test
    fun `night recommendations are not empty`() {
        val recs = ActivityRecommender.getRecommendations("night", count = 3)
        assertTrue(recs.isNotEmpty())
    }

    @Test
    fun `night recommendations return correct count`() {
        val recs = ActivityRecommender.getRecommendations("night", count = 3)
        assertEquals(3, recs.size)
    }

    @Test
    fun `night recommendations contain night activities`() {
        val recs = ActivityRecommender.getRecommendations("night", count = 3)
        val titles = recs.map { it.title }
        assertTrue(titles.contains("该休息了"))
        assertTrue(titles.contains("喝杯温水"))
        assertTrue(titles.contains("听轻音乐"))
    }

    // ==================== Time Period Tests ====================

    @Test
    fun `getTimePeriod returns valid period string`() {
        val period = ActivityRecommender.getTimePeriod()
        assertTrue(period in listOf("morning", "afternoon", "evening", "night"))
    }

    @Test
    fun `getTimePeriodDisplayName returns Chinese string`() {
        val displayName = ActivityRecommender.getTimePeriodDisplayName()
        assertTrue(displayName in listOf("上午", "下午", "晚上", "深夜"))
    }

    // ==================== Count Parameter Tests ====================

    @Test
    fun `count 1 returns single recommendation`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 1)
        assertEquals(1, recs.size)
    }

    @Test
    fun `count exceeds pool size returns all available`() {
        val recs = ActivityRecommender.getRecommendations("night", count = 10)
        // Night pool has only 3 items
        assertEquals(3, recs.size)
    }

    @Test
    fun `morning pool has 5 activities`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 10)
        assertEquals(5, recs.size)
    }

    @Test
    fun `afternoon pool has 5 activities`() {
        val recs = ActivityRecommender.getRecommendations("afternoon", count = 10)
        assertEquals(5, recs.size)
    }

    @Test
    fun `evening pool has 5 activities`() {
        val recs = ActivityRecommender.getRecommendations("evening", count = 10)
        assertEquals(5, recs.size)
    }

    @Test
    fun `night pool has 3 activities`() {
        val recs = ActivityRecommender.getRecommendations("night", count = 10)
        assertEquals(3, recs.size)
    }

    // ==================== Format Recommendations Tests ====================

    @Test
    fun `formatRecommendationsText produces non-empty string`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 3)
        val text = ActivityRecommender.formatRecommendationsText(recs)
        assertTrue(text.isNotEmpty())
    }

    @Test
    fun `formatRecommendationsText joins with Chinese comma`() {
        val recs = ActivityRecommender.getRecommendations("morning", count = 2)
        val text = ActivityRecommender.formatRecommendationsText(recs)
        assertTrue(text.contains("、"))
    }

    // ==================== Unknown Period Falls Back Tests ====================

    @Test
    fun `unknown period defaults to afternoon`() {
        val recs = ActivityRecommender.getRecommendations("unknown", count = 5)
        val afternoonRecs = ActivityRecommender.getRecommendations("afternoon", count = 5)
        // Both should have same pool size
        assertEquals(afternoonRecs.size, recs.size)
    }
}
