package com.articleone.app.data

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Validates the actually-bundled content JSON, not a fixture — if this
 * passes, the real asset that ships in the APK is well-formed and
 * internally consistent.
 */
@RunWith(RobolectricTestRunner::class)
class ContentRepositoryTest {

    private val repository = ContentRepository(ApplicationProvider.getApplicationContext())

    @Test
    fun `bundled content loads and is not empty`() {
        assertTrue(repository.articles.isNotEmpty())
    }

    @Test
    fun `every article id is unique`() {
        val ids = repository.articles.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `every article number is unique`() {
        val numbers = repository.articles.map { it.number }
        assertEquals(numbers.size, numbers.toSet().size)
    }

    @Test
    fun `every article has non-blank english official text`() {
        repository.articles.forEach { article ->
            assertTrue("Article ${article.number} missing English official text", article.officialText.en.isNotBlank())
        }
    }

    @Test
    fun `every article has an explanation and example in all three languages`() {
        repository.articles.forEach { article ->
            assertTrue("Article ${article.number} explanation.en blank", article.explanation.en.isNotBlank())
            assertTrue("Article ${article.number} explanation.hi blank", article.explanation.hi.isNotBlank())
            assertTrue("Article ${article.number} explanation.ta blank", article.explanation.ta.isNotBlank())
            assertTrue("Article ${article.number} example.en blank", article.example.en.isNotBlank())
            assertTrue("Article ${article.number} example.hi blank", article.example.hi.isNotBlank())
            assertTrue("Article ${article.number} example.ta blank", article.example.ta.isNotBlank())
        }
    }

    @Test
    fun `every quiz has four options and a valid correct index`() {
        repository.articles.forEach { article ->
            val quiz = article.quiz
            assertEquals("Article ${article.number} quiz.options.en size", 4, quiz.options.en.size)
            assertEquals("Article ${article.number} quiz.options.hi size", 4, quiz.options.hi.size)
            assertEquals("Article ${article.number} quiz.options.ta size", 4, quiz.options.ta.size)
            assertTrue(
                "Article ${article.number} correctIndex out of range",
                quiz.correctIndex in 0..3
            )
        }
    }

    @Test
    fun `textAvailable flags agree with the presence of officialText per language`() {
        repository.articles.forEach { article ->
            assertEquals(
                "Article ${article.number} hi flag mismatch",
                article.officialText.hi != null,
                article.textAvailable.hi
            )
            assertEquals(
                "Article ${article.number} ta flag mismatch",
                article.officialText.ta != null,
                article.textAvailable.ta
            )
        }
    }

    @Test
    fun `no stub or placeholder titles`() {
        repository.articles.forEach { article ->
            assertFalse(
                "Article ${article.number} has a placeholder-looking title",
                article.title.isBlank() || article.title.equals("TODO", ignoreCase = true)
            )
        }
    }

    @Test
    fun `app metadata loads with a non-blank disclaimer in all three languages`() {
        val meta = repository.meta
        assertTrue(meta.disclaimer.en.isNotBlank())
        assertTrue(meta.disclaimer.hi.isNotBlank())
        assertTrue(meta.disclaimer.ta.isNotBlank())
    }

    @Test
    fun `every article has a title in hindi and tamil`() {
        repository.articles.forEach { article ->
            val t = article.titleI18n
            assertTrue("${article.id} has no titleI18n", t != null)
            assertTrue("${article.id} hindi title blank", !t!!.hi.isNullOrBlank())
            assertTrue("${article.id} tamil title blank", !t.ta.isNullOrBlank())
        }
    }

    @Test
    fun `search finds articles by hindi and tamil title`() {
        assertTrue(repository.search("विधि के समक्ष समता", null).any { it.id == "art_14" })
        assertTrue(repository.search("சட்டத்தின் முன் சமத்துவம்", null).any { it.id == "art_14" })
    }

    @Test
    fun `search finds an article by number with or without the word article`() {
        assertTrue(repository.search("21A", null).any { it.id == "art_21a" })
        assertTrue(repository.search("Article 370", null).any { it.id == "art_370" })
        assertTrue(repository.search("अनुच्छेद 370", null).any { it.id == "art_370" })
    }

    @Test
    fun `article labels read naturally in every language`() {
        val preamble = repository.articleById("preamble")!!
        assertEquals("Preamble", preamble.label(com.articleone.app.data.model.AppLanguage.ENGLISH))
        assertEquals("उद्देशिका", preamble.label(com.articleone.app.data.model.AppLanguage.HINDI))
        val art21 = repository.articleById("art_21")!!
        assertEquals("Article 21", art21.label(com.articleone.app.data.model.AppLanguage.ENGLISH))
        assertEquals("अनुच्छेद 21", art21.label(com.articleone.app.data.model.AppLanguage.HINDI))
        assertEquals("பிரிவு 21", art21.label(com.articleone.app.data.model.AppLanguage.TAMIL))
    }
}
