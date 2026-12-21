@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.articleone.app.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ShortText
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.articleone.app.BuildConfig
import com.articleone.app.R
import com.articleone.app.data.model.Article
import com.articleone.app.share.Sharing
import com.articleone.app.ui.MainViewModel

/**
 * Bottom sheet with the three ways to share an article: straight to
 * WhatsApp as a card, as a card to any app, or as plain text.
 */
@Composable
fun ShareSheet(
    article: Article,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefsState by viewModel.prefsState.collectAsState()
    val lang = prefsState.language
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun afterShare() {
        val rewarded = viewModel.recordShare()
        if (rewarded && BuildConfig.ADS_ENABLED) {
            Toast.makeText(context, R.string.share_reward_earned, Toast.LENGTH_LONG).show()
        }
        onDismiss()
    }

    fun shareCard(target: Sharing.Target) {
        val ok = Sharing.shareArticleAsCard(context, article, lang, target)
        if (!ok) Sharing.shareArticleAsText(context, article, lang, target)
        afterShare()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Text(
                stringResource(R.string.share_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            Text(
                "${article.label(lang)}: ${article.localizedTitle(lang)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp)
            )
            ShareOption(
                icon = Icons.AutoMirrored.Filled.Chat,
                title = stringResource(R.string.share_whatsapp),
                subtitle = stringResource(R.string.share_whatsapp_desc),
                onClick = { shareCard(Sharing.Target.WHATSAPP) }
            )
            ShareOption(
                icon = Icons.Filled.Image,
                title = stringResource(R.string.share_as_card),
                subtitle = stringResource(R.string.share_as_card_desc),
                onClick = { shareCard(Sharing.Target.ANY_APP) }
            )
            ShareOption(
                icon = Icons.AutoMirrored.Filled.ShortText,
                title = stringResource(R.string.share_as_text),
                subtitle = stringResource(R.string.share_as_text_desc),
                onClick = {
                    Sharing.shareArticleAsText(context, article, lang)
                    afterShare()
                }
            )
        }
    }
}

@Composable
private fun ShareOption(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
