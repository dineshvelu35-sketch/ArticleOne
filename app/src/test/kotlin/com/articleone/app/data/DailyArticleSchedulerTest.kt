package com.articleone.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyArticleSchedulerTest {

    @Test
    fun `day zero shows first article as new`() {
        val slot = DailyArticleScheduler.slotFor(firstLaunchEpochDay = 100L, todayEpochDay = 100L, totalArticles = 10)
        assertEquals(0, slot.articleIndex)
        assertFalse(slot.isReview)
        assertEquals(0, slot.dayNumber)
    }

    @Test
    fun `each subsequent day advances by one article`() {
        val slot = DailyArticleScheduler.slotFor(firstLaunchEpochDay = 100L, todayEpochDay = 105L, totalArticles = 10)
        assertEquals(5, slot.articleIndex)
        assertFalse(slot.isReview)
    }

    @Test
    fun `cycles back to the start in review mode after exhausting the list`() {
        val slot = DailyArticleScheduler.slotFor(firstLaunchEpochDay = 100L, todayEpochDay = 110L, totalArticles = 10)
        assertEquals(0, slot.articleIndex)
        assertTrue(slot.isReview)
        assertEquals(10, slot.dayNumber)
    }

    @Test
    fun `a clock that is somehow before first launch clamps to day zero`() {
        val slot = DailyArticleScheduler.slotFor(firstLaunchEpochDay = 100L, todayEpochDay = 50L, totalArticles = 10)
        assertEquals(0, slot.articleIndex)
        assertEquals(0, slot.dayNumber)
    }

    @Test
    fun `missed days are not backfilled, today simply maps to its own slot`() {
        // User last opened on day 100 (article 0), skips to day 115 (no catch-up attempted).
        val slot = DailyArticleScheduler.slotFor(firstLaunchEpochDay = 100L, todayEpochDay = 115L, totalArticles = 10)
        assertEquals(5, slot.articleIndex) // 115-100=15, 15 % 10 = 5
        assertTrue(slot.isReview)
    }

    @Test
    fun `first completion ever starts the streak at one`() {
        val (streak, lastDay) = DailyArticleScheduler.applyCompletion(
            todayEpochDay = 200L,
            previousStreak = 0,
            previousLastCompletionEpochDay = null
        )
        assertEquals(1, streak)
        assertEquals(200L, lastDay)
    }

    @Test
    fun `consecutive day completion increments the streak`() {
        val (streak, lastDay) = DailyArticleScheduler.applyCompletion(
            todayEpochDay = 201L,
            previousStreak = 1,
            previousLastCompletionEpochDay = 200L
        )
        assertEquals(2, streak)
        assertEquals(201L, lastDay)
    }

    @Test
    fun `completing again the same day does not double count`() {
        val (streak, lastDay) = DailyArticleScheduler.applyCompletion(
            todayEpochDay = 201L,
            previousStreak = 2,
            previousLastCompletionEpochDay = 201L
        )
        assertEquals(2, streak)
        assertEquals(201L, lastDay)
    }

    @Test
    fun `a gap of more than one day resets the streak to one`() {
        val (streak, lastDay) = DailyArticleScheduler.applyCompletion(
            todayEpochDay = 210L,
            previousStreak = 5,
            previousLastCompletionEpochDay = 200L
        )
        assertEquals(1, streak)
        assertEquals(210L, lastDay)
    }

    @Test
    fun `display streak shows zero once a day has been missed`() {
        val displayed = DailyArticleScheduler.currentDisplayStreak(
            todayEpochDay = 210L,
            storedStreak = 7,
            lastCompletionEpochDay = 200L
        )
        assertEquals(0, displayed)
    }

    @Test
    fun `display streak still counts yesterday as alive`() {
        val displayed = DailyArticleScheduler.currentDisplayStreak(
            todayEpochDay = 210L,
            storedStreak = 7,
            lastCompletionEpochDay = 209L
        )
        assertEquals(7, displayed)
    }

    @Test
    fun `display streak is zero before any completion`() {
        val displayed = DailyArticleScheduler.currentDisplayStreak(
            todayEpochDay = 210L,
            storedStreak = 0,
            lastCompletionEpochDay = null
        )
        assertEquals(0, displayed)
    }

    @Test
    fun `everyone gets the same article on the same date`() {
        val anchor = DailyArticleScheduler.ANCHOR_EPOCH_DAY
        val first = DailyArticleScheduler.slotForDate(todayEpochDay = anchor, totalArticles = 119)
        assertEquals(0, first.articleIndex)
        val tenDaysOn = DailyArticleScheduler.slotForDate(todayEpochDay = anchor + 10, totalArticles = 119)
        assertEquals(10, tenDaysOn.articleIndex)
    }

    @Test
    fun `the article changes when the date changes`() {
        val anchor = DailyArticleScheduler.ANCHOR_EPOCH_DAY
        val today = DailyArticleScheduler.slotForDate(anchor + 40, 119)
        val tomorrow = DailyArticleScheduler.slotForDate(anchor + 41, 119)
        assertEquals(today.articleIndex + 1, tomorrow.articleIndex)
    }

    @Test
    fun `after the last article the cycle starts again`() {
        val anchor = DailyArticleScheduler.ANCHOR_EPOCH_DAY
        val slot = DailyArticleScheduler.slotForDate(anchor + 119, 119)
        assertEquals(0, slot.articleIndex)
        assertTrue(slot.isReview)
    }
}
