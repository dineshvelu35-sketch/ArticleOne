package com.articleone.app.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.articleone.app.R
import com.articleone.app.data.model.AppLanguage
import com.articleone.app.data.model.Article

/** Links used by sharing, Refer a Friend and Explore More Apps. */
object AppLinks {
    /** Set this once ArticleOne is live on Google Play; shares then point there. */
    val PLAY_STORE_URL: String? = null

    /** Latest CI build. The workflow publishes it under this fixed name. */
    const val APK_DOWNLOAD_URL =
        "https://github.com/dineshvelu35-sketch/ArticleOne/releases/latest/download/ArticleOne.apk"

    /** Where a friend gets the app, tagged with where the share came from. */
    fun getAppUrl(medium: String): String =
        PLAY_STORE_URL?.let { "$it&referrer=utm_source%3Dshare%26utm_medium%3D$medium" } ?: APK_DOWNLOAD_URL

    private const val DEVELOPER = "Super Apps for India"
    private const val DEVELOPER_PAGE_URL = "https://play.google.com/store/apps/developer?id=Super+Apps+for+India"

    /** Our apps on Google Play: the Play Store app if installed, else the browser. */
    fun openDeveloperPage(context: Context) {
        val attempts = listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=pub:\"$DEVELOPER\"")),
            Intent(Intent.ACTION_VIEW, Uri.parse(DEVELOPER_PAGE_URL))
        )
        for (intent in attempts) {
            try {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (e: ActivityNotFoundException) {
                // No Play Store; try the browser.
            }
        }
        Toast.makeText(context, R.string.common_no_app_to_open, Toast.LENGTH_LONG).show()
    }
}

/**
 * Builds and sends the share intents. [context] must carry the app's chosen
 * language (the Activity does), so the text and the card match the screen.
 */
object Sharing {

    private const val WHATSAPP = "com.whatsapp"
    private const val WHATSAPP_BUSINESS = "com.whatsapp.w4b"

    enum class Target { WHATSAPP, ANY_APP }

    fun shareArticleAsText(context: Context, article: Article, lang: AppLanguage, target: Target = Target.ANY_APP) {
        val text = context.getString(
            R.string.share_template,
            article.label(lang),
            article.localizedTitle(lang),
            article.explanation.resolve(lang),
            AppLinks.getAppUrl(if (target == Target.WHATSAPP) "whatsapp_text" else "text")
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        send(context, intent, target)
    }

    /** Returns false if the card couldn't be drawn; the caller then offers text. */
    fun shareArticleAsCard(context: Context, article: Article, lang: AppLanguage, target: Target = Target.ANY_APP): Boolean {
        val uri = ShareCardRenderer.renderToUri(
            context,
            ShareCardRenderer.CardContent(
                kicker = context.getString(R.string.home_todays_article),
                label = article.label(lang),
                title = article.localizedTitle(lang),
                body = article.explanation.resolve(lang),
                appName = context.getString(R.string.app_name),
                footerLine = context.getString(R.string.share_card_footer)
            )
        ) ?: return false

        val caption = context.getString(
            R.string.share_card_caption,
            article.label(lang),
            article.localizedTitle(lang),
            AppLinks.getAppUrl(if (target == Target.WHATSAPP) "whatsapp_card" else "card")
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        send(context, intent, target)
        return true
    }

    fun referAFriend(context: Context) {
        val text = context.getString(R.string.refer_a_friend_message, AppLinks.getAppUrl("refer"))
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        send(context, intent, Target.ANY_APP, context.getString(R.string.settings_refer_a_friend))
    }

    private fun send(context: Context, intent: Intent, target: Target, chooserTitle: String? = null) {
        if (target == Target.WHATSAPP) {
            for (pkg in listOf(WHATSAPP, WHATSAPP_BUSINESS)) {
                try {
                    context.startActivity(Intent(intent).setPackage(pkg))
                    return
                } catch (e: ActivityNotFoundException) {
                    // Not installed; try the next one, then the normal share sheet.
                }
            }
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
