@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.articleone.app.ui.articledetail

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.articleone.app.R
import com.articleone.app.ui.MainViewModel

@Composable
fun ArticleDetailScreen(
    articleId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onTakeQuiz: () -> Unit
) {
    val article = viewModel.articleById(articleId) ?: run {
        onBack()
        return
    }
    val prefsState by viewModel.prefsState.collectAsState()
    val lang = prefsState.language
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    val isBookmarked = prefsState.bookmarks.contains(article.id)
    val isLearned = prefsState.learnedIds.contains(article.id)

    val tabTitles = listOf(
        stringResource(R.string.tab_official_text),
        stringResource(R.string.tab_explanation),
        stringResource(R.string.tab_example)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${stringResource(R.string.common_part_label)} · Art. ${article.number}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleBookmark(article.id) }) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = stringResource(R.string.action_bookmark_add)
                        )
                    }
                    IconButton(onClick = {
                        val shareText = context.getString(
                            R.string.share_template,
                            article.number,
                            article.title,
                            article.explanation.resolve(lang)
                        )
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.action_share))
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 8.dp)) {
                Text(article.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${article.partTitle.ifBlank { article.part }} · ${article.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TabRow(selectedTabIndex = selectedTab) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (!article.textAvailable.isAvailable(lang) && lang != com.articleone.app.data.model.AppLanguage.ENGLISH) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    stringResource(R.string.translation_unavailable_notice, lang.displayNative),
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Text(
                            article.officialText.resolve(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                        val source = article.sourceNote.forLanguage(lang) ?: article.sourceNote.en
                        Text(
                            "${stringResource(R.string.source_label)}: $source",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                    1 -> Text(article.explanation.resolve(lang), style = MaterialTheme.typography.bodyLarge)
                    2 -> Text(article.example.resolve(lang), style = MaterialTheme.typography.bodyLarge)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onTakeQuiz,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.action_take_quiz))
                }
                Button(
                    onClick = { viewModel.markLearned(article.id) },
                    enabled = !isLearned,
                    colors = ButtonDefaults.buttonColors(),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isLearned) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                    Text(stringResource(if (isLearned) R.string.action_learned_done else R.string.action_mark_learned))
                }
            }
        }
    }
}
