package com.articleone.app.data

import android.content.Context
import com.articleone.app.data.model.AppMeta
import com.articleone.app.data.model.Article
import kotlinx.serialization.json.Json
import java.io.IOException

/**
 * Loads the bundled, offline constitutional content once and serves it in
 * memory. All content ships in app/src/main/assets/content — there is no
 * network path here at all.
 */
class ContentRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val articles: List<Article> by lazy { loadArticles() }
    val meta: AppMeta by lazy { loadMeta() }

    val categories: List<String> by lazy {
        articles.map { it.category }.distinct()
    }

    fun articleById(id: String): Article? = articles.firstOrNull { it.id == id }

    fun search(query: String, category: String?): List<Article> {
        val q = query.trim().lowercase()
        return articles.filter { article ->
            val matchesCategory = category == null || category == ALL_CATEGORY || article.category == category
            val matchesQuery = q.isEmpty() ||
                article.number.lowercase().contains(q) ||
                article.title.lowercase().contains(q) ||
                article.explanation.en.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    private fun loadArticles(): List<Article> {
        val text = readAsset("content/articles.json")
            ?: throw IOException("Missing bundled content: content/articles.json")
        return json.decodeFromString(text)
    }

    private fun loadMeta(): AppMeta {
        val text = readAsset("content/meta.json") ?: return AppMeta(
            sourceEdition = "Constitution of India, Government of India",
            revisionDate = "",
            disclaimer = com.articleone.app.data.model.AppMetaDisclaimer(
                en = "Educational use only.",
                hi = "केवल शैक्षणिक उपयोग के लिए।",
                ta = "கல்வி நோக்கத்திற்காக மட்டுமே."
            )
        )
        return json.decodeFromString(text)
    }

    private fun readAsset(path: String): String? = try {
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (e: IOException) {
        null
    }

    companion object {
        const val ALL_CATEGORY = "All"
    }
}
