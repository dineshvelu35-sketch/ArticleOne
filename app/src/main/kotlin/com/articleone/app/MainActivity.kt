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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.articleone.app.navigation.AppNavGraph
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.theme.ArticleOneTheme
import com.articleone.app.util.LocaleHelper
import com.articleone.app.widget.TodayArticleWidget

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val viewModel: MainViewModel by viewModels {
        val app = application as ArticleOneApplication
        MainViewModel.Factory(app.contentRepository, app.userPrefsRepository)
    }

    /**
     * Article to open from a notification or the widget. Set from onCreate
     * (cold start) and onNewIntent (app already open), cleared once the
     * screen has opened it, so a language switch or rotation never reopens it.
     */
    private val pendingArticleId = mutableStateOf<String?>(null)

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

        if (savedInstanceState == null) takeArticleFrom(intent)

        setContent {
            val prefsState by viewModel.prefsState.collectAsState()
            val deepLinkArticleId by pendingArticleId
            ArticleOneTheme(
                themeMode = prefsState.theme,
                fontScale = prefsState.fontScale.scale
            ) {
                AppNavGraph(
                    viewModel = viewModel,
                    activity = this,
                    deepLinkArticleId = deepLinkArticleId,
                    onDeepLinkHandled = { pendingArticleId.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        takeArticleFrom(intent)
    }

    override fun onResume() {
        super.onResume()
        // A new day may have started while the app was in the background.
        viewModel.onAppResumed()
        TodayArticleWidget.updateAll(this)
    }

    private fun takeArticleFrom(intent: Intent?) {
        val id = intent?.getStringExtra(EXTRA_ARTICLE_ID) ?: return
        intent.removeExtra(EXTRA_ARTICLE_ID)
        pendingArticleId.value = id
    }

    companion object {
        private const val EXTRA_ARTICLE_ID = "extra_article_id"

        fun newIntent(context: Context, articleId: String): Intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_ARTICLE_ID, articleId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
    }
}
