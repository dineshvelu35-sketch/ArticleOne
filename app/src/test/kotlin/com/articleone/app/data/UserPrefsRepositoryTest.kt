package com.articleone.app.data

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UserPrefsRepositoryTest {

    private fun newRepo() = UserPrefsRepository(ApplicationProvider.getApplicationContext())

    @Test
    fun `bookmark toggles on and off`() {
        val repo = newRepo()
        assertFalse(repo.state.value.bookmarks.contains("art_14"))
        repo.toggleBookmark("art_14")
        assertTrue(repo.state.value.bookmarks.contains("art_14"))
        repo.toggleBookmark("art_14")
        assertFalse(repo.state.value.bookmarks.contains("art_14"))
    }

    @Test
    fun `marking the same article learned twice on the same day does not double count the streak`() {
        val repo = newRepo()
        val today = 19000L
        repo.markLearned("art_14", today)
        assertEquals(1, repo.state.value.streakCount)
        repo.markLearned("art_14", today)
        assertEquals(1, repo.state.value.streakCount)
        // Learned set itself stays a set of one, regardless of repeat calls.
        assertEquals(1, repo.state.value.learnedIds.size)
    }

    @Test
    fun `quiz result only counts once per day even if called again`() {
        val repo = newRepo()
        val today = 19000L
        repo.recordQuizResult(today, true)
        assertEquals(1, repo.state.value.quizTotalAttempted)
        repo.recordQuizResult(today, false) // same day again, should be ignored
        assertEquals(1, repo.state.value.quizTotalAttempted)
        assertEquals(1, repo.state.value.quizTotalCorrect)
    }

    @Test
    fun `settings persist across a new repository instance (simulating restart)`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repo1 = UserPrefsRepository(context)
        repo1.toggleBookmark("art_21a")
        repo1.markLearned("art_21a", 19000L)

        val repo2 = UserPrefsRepository(context)
        assertTrue(repo2.state.value.bookmarks.contains("art_21a"))
        assertTrue(repo2.state.value.learnedIds.contains("art_21a"))
        assertEquals(1, repo2.state.value.streakCount)
    }

    @Test
    fun `ten shares earn thirty ad-free days`() {
        val repo = newRepo()
        val today = 20000L
        repeat(9) { assertFalse(repo.recordShare(today)) }
        assertTrue(repo.recordShare(today))
        assertEquals(10, repo.state.value.shareCount)
        assertEquals(today + 30, repo.state.value.adFreeUntilEpochDay)
    }

    @Test
    fun `a second reward adds to ad-free time still left`() {
        val repo = newRepo()
        val today = 20000L
        repeat(20) { repo.recordShare(today) }
        assertEquals(today + 60, repo.state.value.adFreeUntilEpochDay)
    }
}
