package com.articleone.app.data

/**
 * Pure, Android-free scheduling logic so it's cheap to unit test.
 *
 * One new article unlocks per local calendar day. The app counts days from a
 * fixed date ([ANCHOR_EPOCH_DAY]), not from each user's first launch, so
 * everyone sees the same "today's article" on the same date and friends can
 * talk about it or share it. Once every bundled article has been shown once, the
 * schedule cycles back to the start in "review" mode rather than stopping,
 * so the streak mechanic keeps working. Missed days are not "caught up" —
 * the user simply sees whatever slot today's calendar day maps to.
 */
object DailyArticleScheduler {

    data class DailySlot(val articleIndex: Int, val isReview: Boolean, val dayNumber: Int)

    /** 21 Dec 2026: the Preamble is article 0 on this date for every user. */
    val ANCHOR_EPOCH_DAY: Long = java.time.LocalDate.of(2026, 12, 21).toEpochDay()

    /** Today's slot for everyone, counted from [ANCHOR_EPOCH_DAY]. */
    fun slotForDate(todayEpochDay: Long, totalArticles: Int): DailySlot =
        slotFor(firstLaunchEpochDay = ANCHOR_EPOCH_DAY, todayEpochDay = todayEpochDay, totalArticles = totalArticles)

    fun slotFor(firstLaunchEpochDay: Long, todayEpochDay: Long, totalArticles: Int): DailySlot {
        require(totalArticles > 0) { "totalArticles must be > 0" }
        val rawDayNumber = (todayEpochDay - firstLaunchEpochDay).coerceAtLeast(0L)
        val dayNumber = rawDayNumber.toInt()
        val articleIndex = dayNumber % totalArticles
        val isReview = dayNumber >= totalArticles
        return DailySlot(articleIndex = articleIndex, isReview = isReview, dayNumber = dayNumber)
    }

    /**
     * Streak bookkeeping for "mark learned" / "complete quiz" actions.
     * Returns the updated (streakCount, lastCompletionEpochDay) pair.
     * Calling this more than once on the same [todayEpochDay] is a no-op
     * after the first call that day (duplicate-completion prevention).
     */
    fun applyCompletion(
        todayEpochDay: Long,
        previousStreak: Int,
        previousLastCompletionEpochDay: Long?
    ): Pair<Int, Long> {
        return when (previousLastCompletionEpochDay) {
            todayEpochDay -> previousStreak to todayEpochDay // already counted today
            todayEpochDay - 1 -> (previousStreak + 1) to todayEpochDay // consecutive day
            else -> 1 to todayEpochDay // first ever, or a gap -> restart streak at 1
        }
    }

    /**
     * A streak "survives" showing a value only if the last completion was
     * today or yesterday; otherwise it should display as broken (0) even
     * though the stored number isn't rewritten until the next completion.
     */
    fun currentDisplayStreak(
        todayEpochDay: Long,
        storedStreak: Int,
        lastCompletionEpochDay: Long?
    ): Int {
        if (lastCompletionEpochDay == null) return 0
        val gap = todayEpochDay - lastCompletionEpochDay
        return if (gap <= 1) storedStreak else 0
    }
}
