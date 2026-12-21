@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.articleone.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.articleone.app.R
import com.articleone.app.data.model.AppLanguage
import com.articleone.app.data.model.AppThemeMode
import com.articleone.app.data.model.FontScaleOption
import com.articleone.app.notifications.ReminderScheduler
import com.articleone.app.share.AppLinks
import com.articleone.app.share.Sharing
import com.articleone.app.widget.WidgetPinning
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.components.SelectableRow
import com.articleone.app.util.rememberNotificationPermissionGranted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onLanguageChanged: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val prefsState by viewModel.prefsState.collectAsState()
    val context = LocalContext.current
    val lang = prefsState.language

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(20.dp, 20.dp, 20.dp, 8.dp)
            )

            SelectableRow(onClick = { showLanguageDialog = true }) {
                Text(stringResource(R.string.settings_language))
                Text(lang.displayNative, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SelectableRow(onClick = { showThemeDialog = true }) {
                Text(stringResource(R.string.settings_theme))
                Text(themeLabel(prefsState.theme), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SelectableRow(onClick = { showFontDialog = true }) {
                Text(stringResource(R.string.settings_font_size))
                Text(fontLabel(prefsState.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            SelectableRow(onClick = {
                val newEnabled = !prefsState.reminderEnabled
                viewModel.setReminder(newEnabled, prefsState.reminderHour, prefsState.reminderMinute)
                if (newEnabled) {
                    onRequestNotificationPermission()
                    ReminderScheduler.schedule(context, prefsState.reminderHour, prefsState.reminderMinute)
                } else {
                    ReminderScheduler.cancel(context)
                }
            }) {
                Text(stringResource(R.string.settings_reminder_enable))
                Switch(checked = prefsState.reminderEnabled, onCheckedChange = null)
            }

            if (prefsState.reminderEnabled) {
                SelectableRow(onClick = { showTimeDialog = true }) {
                    Text(stringResource(R.string.settings_reminder_time))
                    Text(
                        formatTime12h(prefsState.reminderHour, prefsState.reminderMinute),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val notificationsGranted = rememberNotificationPermissionGranted()
                if (!notificationsGranted) {
                    Text(
                        stringResource(R.string.settings_reminder_permission_denied),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))

            if (WidgetPinning.isSupported(context)) {
                LinkRow(
                    icon = Icons.Filled.Widgets,
                    title = stringResource(R.string.settings_add_widget),
                    subtitle = stringResource(R.string.settings_add_widget_desc),
                    onClick = { WidgetPinning.request(context) }
                )
            }
            LinkRow(
                icon = Icons.Filled.GroupAdd,
                title = stringResource(R.string.settings_refer_a_friend),
                subtitle = stringResource(R.string.settings_refer_a_friend_desc),
                onClick = {
                    Sharing.referAFriend(context)
                    viewModel.recordShare()
                }
            )
            LinkRow(
                icon = Icons.AutoMirrored.Filled.OpenInNew,
                title = stringResource(R.string.settings_explore_more_apps),
                subtitle = stringResource(R.string.settings_explore_more_apps_desc),
                onClick = { AppLinks.openDeveloperPage(context) }
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.settings_about), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.settings_about_body),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        stringResource(R.string.settings_disclaimer_title),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                    Text(
                        viewModel.meta.disclaimer.let {
                            when (lang) {
                                AppLanguage.ENGLISH -> it.en
                                AppLanguage.HINDI -> it.hi
                                AppLanguage.TAMIL -> it.ta
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        "${stringResource(R.string.settings_source_edition_label)}: ${viewModel.meta.sourceEdition}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Text(
                        "${stringResource(R.string.settings_version)}: ${appVersionName(context)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }

    if (showLanguageDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = AppLanguage.entries.map { it.displayNative to it },
            selected = lang,
            onDismiss = { showLanguageDialog = false },
            onSelect = {
                viewModel.setLanguage(it)
                showLanguageDialog = false
                onLanguageChanged()
            }
        )
    }

    if (showThemeDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.settings_theme),
            options = listOf(
                stringResource(R.string.settings_theme_light) to AppThemeMode.LIGHT,
                stringResource(R.string.settings_theme_dark) to AppThemeMode.DARK,
                stringResource(R.string.settings_theme_system) to AppThemeMode.SYSTEM
            ),
            selected = prefsState.theme,
            onDismiss = { showThemeDialog = false },
            onSelect = {
                viewModel.setTheme(it)
                showThemeDialog = false
            }
        )
    }

    if (showFontDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.settings_font_size),
            options = listOf(
                stringResource(R.string.settings_font_size_small) to FontScaleOption.SMALL,
                stringResource(R.string.settings_font_size_medium) to FontScaleOption.MEDIUM,
                stringResource(R.string.settings_font_size_large) to FontScaleOption.LARGE,
                stringResource(R.string.settings_font_size_xlarge) to FontScaleOption.EXTRA_LARGE,
                stringResource(R.string.settings_font_size_huge) to FontScaleOption.HUGE
            ),
            selected = prefsState.fontScale,
            onDismiss = { showFontDialog = false },
            onSelect = {
                viewModel.setFontScale(it)
                showFontDialog = false
            }
        )
    }

    if (showTimeDialog) {
        val timeState = rememberTimePickerState(
            initialHour = prefsState.reminderHour,
            initialMinute = prefsState.reminderMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReminder(true, timeState.hour, timeState.minute)
                    ReminderScheduler.schedule(context, timeState.hour, timeState.minute)
                    showTimeDialog = false
                }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimeDialog = false }) { Text(stringResource(R.string.common_cancel)) }
            },
            text = { TimePicker(state = timeState) }
        )
    }
}

@Composable
private fun LinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    SelectableRow(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun <T> SingleChoiceDialog(
    title: String,
    options: List<Pair<String, T>>,
    selected: T,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) }
        },
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(selected = value == selected, onClick = { onSelect(value) })
                        Text(label)
                    }
                }
            }
        }
    )
}

@Composable
private fun themeLabel(mode: AppThemeMode): String = when (mode) {
    AppThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
    AppThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
    AppThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
}

@Composable
private fun fontLabel(option: FontScaleOption): String = when (option) {
    FontScaleOption.SMALL -> stringResource(R.string.settings_font_size_small)
    FontScaleOption.MEDIUM -> stringResource(R.string.settings_font_size_medium)
    FontScaleOption.LARGE -> stringResource(R.string.settings_font_size_large)
    FontScaleOption.EXTRA_LARGE -> stringResource(R.string.settings_font_size_xlarge)
    FontScaleOption.HUGE -> stringResource(R.string.settings_font_size_huge)
}

/** "7:00 PM": the reminder time is always shown on a 12-hour AM/PM clock. */
internal fun formatTime12h(hour: Int, minute: Int): String {
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val amPm = if (hour < 12) "AM" else "PM"
    return "%d:%02d %s".format(java.util.Locale.ENGLISH, h12, minute, amPm)
}

private fun appVersionName(context: android.content.Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
} catch (e: Exception) {
    "1.0.0"
}
