@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.articleone.app.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.articleone.app.R
import com.articleone.app.data.ContentRepository
import com.articleone.app.data.model.Labels
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.components.ArticleCard
import com.articleone.app.ui.components.CategoryFilterChip

@Composable
fun LibraryScreen(
    viewModel: MainViewModel,
    onOpenArticle: (String) -> Unit
) {
    val prefsState by viewModel.prefsState.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(ContentRepository.ALL_CATEGORY) }

    val categories = remember { listOf(ContentRepository.ALL_CATEGORY) + viewModel.categories }
    val results = remember(query, selectedCategory) {
        viewModel.search(query, selectedCategory.takeIf { it != ContentRepository.ALL_CATEGORY })
    }

    Scaffold { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(20.dp, 20.dp, 20.dp, 8.dp)) {
                Text(stringResource(R.string.library_title), style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text(stringResource(R.string.library_search_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val label = if (category == ContentRepository.ALL_CATEGORY) {
                        stringResource(R.string.library_filter_all)
                    } else Labels.category(category, prefsState.language)
                    CategoryFilterChip(
                        label = label,
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.library_empty_results), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(results, key = { it.id }) { article ->
                        ArticleCard(
                            article = article,
                            lang = prefsState.language,
                            displayTitle = article.localizedTitle(prefsState.language),
                            isBookmarked = prefsState.bookmarks.contains(article.id),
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
