@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.articleone.app.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.articleone.app.R
import com.articleone.app.ui.MainViewModel

@Composable
fun QuizScreen(
    articleId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val article = viewModel.articleById(articleId)
    if (article == null) {
        LaunchedEffect(articleId) { onBack() }
        return
    }
    val prefsState by viewModel.prefsState.collectAsState()
    val today by viewModel.today.collectAsState()
    val lang = prefsState.language
    val quiz = article.quiz
    // Only today's article is the Daily Quiz; any other article's quiz is practice.
    val isDaily = remember(today, articleId) { viewModel.isTodaysArticle(articleId) }
    val dailyAlreadyDone = isDaily && prefsState.lastQuizEpochDay == today

    var selectedOption by remember { mutableIntStateOf(-1) }
    var submitted by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (isDaily) R.string.quiz_title else R.string.quiz_practice_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "${article.label(lang)}: ${article.localizedTitle(lang)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            if (dailyAlreadyDone && !submitted) {
                Text(
                    stringResource(R.string.quiz_already_done_practice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (!isDaily && !submitted) {
                Text(
                    stringResource(R.string.quiz_practice_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(quiz.question.resolve(lang), style = MaterialTheme.typography.titleLarge)

            quiz.options.resolve(lang).forEachIndexed { index, optionText ->
                val isSelected = selectedOption == index
                val isCorrectOption = index == quiz.correctIndex
                val containerColor = when {
                    !submitted && isSelected -> MaterialTheme.colorScheme.secondaryContainer
                    submitted && isCorrectOption -> MaterialTheme.colorScheme.secondaryContainer
                    submitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                Card(
                    onClick = { if (!submitted) selectedOption = index },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isSelected, onClick = { if (!submitted) selectedOption = index })
                        Text(optionText, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }

            if (!submitted) {
                Button(
                    onClick = {
                        submitted = true
                        if (!dailyAlreadyDone) {
                            viewModel.recordQuizResult(articleId, selectedOption == quiz.correctIndex)
                        }
                    },
                    enabled = selectedOption >= 0,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.quiz_submit))
                }
            } else {
                val correct = selectedOption == quiz.correctIndex
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (correct) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(if (correct) R.string.quiz_correct_feedback else R.string.quiz_incorrect_feedback),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "${stringResource(R.string.quiz_explanation_label)}: ${quiz.explanation.resolve(lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.quiz_finish))
                }
            }
        }
    }
}
