@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.articleone.app.ui.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.articleone.app.R
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.components.ArticleCard

@Composable
fun BookmarksScreen(
    viewModel: MainViewModel,
    onOpenArticle: (String) -> Unit
) {
    val prefsState by viewModel.prefsState.collectAsState()
    val bookmarkedArticles = viewModel.content.filter { prefsState.bookmarks.contains(it.id) }

    Scaffold { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Text(
                stringResource(R.string.bookmarks_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(20.dp, 20.dp, 20.dp, 8.dp)
            )
            if (bookmarkedArticles.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text(
                            stringResource(R.string.bookmarks_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            stringResource(R.string.bookmarks_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp).fillMaxWidth()
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bookmarkedArticles, key = { it.id }) { article ->
                        ArticleCard(
                            article = article,
                            lang = prefsState.language,
                            displayTitle = article.localizedTitle(prefsState.language),
                            isBookmarked = true,
                            isLearned = prefsState.learnedIds.contains(article.id),
                            onClick = { onOpenArticle(article.id) },
                            onToggleBookmark = { viewModel.toggleBookmark(article.id) }
                        )
                    }
                }
            }
        }
    }
}
