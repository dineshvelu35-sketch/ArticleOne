package com.articleone.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.articleone.app.R
import com.articleone.app.ads.NativeAdCard
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.components.Badge
import com.articleone.app.ui.components.ShareSheet
import com.articleone.app.ui.components.StatPill
import com.articleone.app.widget.WidgetPinning

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onOpenArticle: (String) -> Unit,
    onOpenQuiz: (String) -> Unit
) {
    val context = LocalContext.current
    val prefsState by viewModel.prefsState.collectAsState()
    // Reading `today` as state makes Home switch to the new article at midnight
    // and when the app is reopened on a later day.
    val today by viewModel.today.collectAsState()
    val resumeCount by viewModel.resumeCount.collectAsState()
    val lang = prefsState.language
    val slot = remember(today) { viewModel.todaysSlot() }
    val article = remember(today) { viewModel.todaysArticle() }

    var showShareSheet by remember { mutableStateOf(false) }
    var widgetCardDismissed by rememberSaveable { mutableStateOf(false) }
    val canOfferWidget = remember(resumeCount) { WidgetPinning.canOffer(context) }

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
                                    if (isLearned) R.string.home_review_badge else R.string.home_new_badge
                                )
                            )
                        }
                        Text(
                            article.label(lang),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            article.localizedTitle(lang),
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenArticle(article.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    stringResource(
                                        when {
                                            isLearned -> R.string.home_review_again
                                            else -> R.string.home_start_learning
                                        }
                                    )
                                )
                            }
                            OutlinedButton(
                                onClick = { showShareSheet = true },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    Icons.Filled.Share,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(18.dp)
                                )
                                Text(stringResource(R.string.action_share))
                            }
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
                val quizDone = prefsState.lastQuizEpochDay == today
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

            if (canOfferWidget && !widgetCardDismissed) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(stringResource(R.string.widget_offer_title), style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            stringResource(R.string.widget_offer_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { widgetCardDismissed = true }) {
                                Text(stringResource(R.string.common_not_now))
                            }
                            Button(onClick = { WidgetPinning.request(context) }) {
                                Text(stringResource(R.string.widget_offer_add))
                            }
                        }
                    }
                }
            }

            // One ad, last on the page, after everything the user came for.
            if (remember(today, prefsState.adFreeUntilEpochDay) { viewModel.shouldShowAds() }) {
                NativeAdCard(modifier = Modifier.fillMaxWidth())
            }
        }
    }

    if (showShareSheet && article != null) {
        ShareSheet(article = article, viewModel = viewModel, onDismiss = { showShareSheet = false })
    }
}
