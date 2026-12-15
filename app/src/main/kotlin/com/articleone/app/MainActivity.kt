package com.articleone.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.articleone.app.navigation.AppNavGraph
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.theme.ArticleOneTheme
import com.articleone.app.util.LocaleHelper

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val viewModel: MainViewModel by viewModels {
        val app = application as ArticleOneApplication
        MainViewModel.Factory(app.contentRepository, app.userPrefsRepository)
    }

    override fun attachBaseContext(newBase: Context) {
        val app = newBase.applicationContext as? ArticleOneApplication
        val languageTag = app?.userPrefsRepository?.state?.value?.language?.tag ?: "en"
        super.attachBaseContext(LocaleHelper.wrap(newBase, languageTag))
    }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val deepLinkArticleId = intent?.getStringExtra(EXTRA_ARTICLE_ID)

        setContent {
            val prefsState by viewModel.prefsState.collectAsState()
            ArticleOneTheme(
                themeMode = prefsState.theme,
                fontScale = prefsState.fontScale.scale
            ) {
                AppNavGraph(
                    viewModel = viewModel,
                    activity = this,
                    deepLinkArticleId = deepLinkArticleId
                )
            }
        }
    }

    companion object {
        private const val EXTRA_ARTICLE_ID = "extra_article_id"

        fun newIntent(context: Context, articleId: String): Intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_ARTICLE_ID, articleId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
    }
}
