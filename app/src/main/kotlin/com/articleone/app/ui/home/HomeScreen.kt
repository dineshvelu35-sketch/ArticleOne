package com.articleone.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.articleone.app.R
import com.articleone.app.data.model.AppLanguage
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.components.Badge
import com.articleone.app.ui.components.StatPill

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onOpenArticle: (String) -> Unit,
    onOpenQuiz: (String) -> Unit
) {
    val prefsState by viewModel.prefsState.collectAsState()
    val lang = prefsState.language
    val article = viewModel.todaysArticle()
    val slot = viewModel.todaysSlot()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (article != null && slot != null) {
                val isLearned = prefsState.learnedIds.contains(article.id)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.home_todays_article),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                            Badge(
                                text = stringResource(
                                    if (slot.isReview) R.string.home_review_badge else R.string.home_new_badge
                                )
                            )
                        }
                        Text(
                            "Article ${article.number}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            article.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            article.explanation.resolve(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            maxLines = 3,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Button(
                            onClick = { onOpenArticle(article.id) },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Text(
                                stringResource(
                                    when {
                                        slot.isReview -> R.string.home_review_again
                                        isLearned -> R.string.home_continue
                                        else -> R.string.home_start_learning
                                    }
                                )
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill(
                    icon = Icons.Filled.LocalFireDepartment,
                    value = "${viewModel.displayStreak()} ${stringResource(R.string.home_days_suffix)}",
                    label = stringResource(R.string.home_learning_streak),
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    icon = Icons.Filled.EmojiEvents,
                    value = "${prefsState.learnedIds.size}",
                    label = stringResource(R.string.home_articles_learned),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill(
                    icon = Icons.Filled.DonutLarge,
                    value = "${viewModel.completionPercent()}%",
                    label = stringResource(R.string.home_completion_label),
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    icon = Icons.Filled.Quiz,
                    value = "${prefsState.quizTotalCorrect}/${prefsState.quizTotalAttempted}",
                    label = stringResource(R.string.home_quiz_score_label),
                    modifier = Modifier.weight(1f)
                )
            }

            if (article != null) {
                val quizDone = viewModel.isQuizDoneToday()
                Card(
                    onClick = { onOpenQuiz(article.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.home_daily_quiz),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                stringResource(
                                    if (quizDone) R.string.home_daily_quiz_done_subtitle
                                    else R.string.home_daily_quiz_subtitle
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}
