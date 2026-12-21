package com.articleone.app.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.articleone.app.R
import java.io.File
import java.io.FileOutputStream

/**
 * Draws the "Share as card" image with a plain Canvas, so it works offline
 * and needs no screenshot of the screen. The card is a page: paper ground,
 * a saffron rule, the article number large in serif, the title, the simple
 * explanation, and a navy footer with the app name.
 *
 * Text is laid out with StaticLayout, which shapes Hindi and Tamil
 * correctly and wraps on real widths. The bitmap height follows the
 * content (never shorter than square), so nothing is cut off.
 */
object ShareCardRenderer {

    data class CardContent(
        val kicker: String,
        val label: String,
        val title: String,
        val body: String,
        val appName: String,
        val footerLine: String
    )

    private const val WIDTH = 1080
    private const val SIDE = 88
    private const val MAX_BODY_CHARS = 700

    /** Returns a content:// Uri for the PNG, or null if drawing or saving failed. */
    fun renderToUri(context: Context, content: CardContent): Uri? {
        val bitmap = runCatching { draw(context, content) }.getOrNull() ?: return null
        return runCatching { save(context, bitmap) }.getOrNull()
    }

    private fun draw(context: Context, c: CardContent): Bitmap {
        fun color(id: Int) = ContextCompat.getColor(context, id)
        val inner = WIDTH - 2 * SIDE

        val kickerPaint = textPaint(color(R.color.saffron_ink), 30f, Typeface.create(Typeface.DEFAULT, Typeface.BOLD)).apply {
            letterSpacing = 0.12f
        }
        val labelPaint = textPaint(color(R.color.navy_900), 92f, Typeface.create(Typeface.SERIF, Typeface.BOLD))
        val titlePaint = textPaint(color(R.color.navy_900), 46f, Typeface.create(Typeface.DEFAULT, Typeface.BOLD))
        val bodyPaint = textPaint(color(R.color.ink_muted), 38f, Typeface.DEFAULT)
        val appPaint = textPaint(color(R.color.white_text), 44f, Typeface.create(Typeface.SERIF, Typeface.BOLD))
        val footerPaint = textPaint(color(R.color.saffron_500), 30f, Typeface.DEFAULT)

        val body = if (c.body.length > MAX_BODY_CHARS) c.body.take(MAX_BODY_CHARS).trimEnd() + "…" else c.body

        val kicker = layout(c.kicker.uppercase(), kickerPaint, inner)
        val label = layout(c.label, labelPaint, inner, spacing = 1.0f)
        val title = layout(c.title, titlePaint, inner, spacing = 1.15f)
        val bodyLayout = layout(body, bodyPaint, inner, spacing = 1.4f)
        val app = layout(c.appName, appPaint, inner)
        val footer = layout(c.footerLine, footerPaint, inner, spacing = 1.2f)

        val top = 110
        val ruleGap = 44
        val footerHeight = 64 + app.height + 10 + footer.height + 64
        val contentHeight = top + kicker.height + 18 + label.height + 22 + title.height +
            ruleGap + 8 + ruleGap + bodyLayout.height + 96
        val height = maxOf(WIDTH, contentHeight + footerHeight)

        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(color(R.color.paper))

        // A thin saffron edge down the left, like the spine of a booklet.
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        fill.color = color(R.color.saffron_500)
        canvas.drawRect(0f, 0f, 14f, (height - footerHeight).toFloat(), fill)

        var y = top.toFloat()
        y = drawAt(canvas, kicker, y) + 18
        y = drawAt(canvas, label, y) + 22
        y = drawAt(canvas, title, y) + ruleGap
        canvas.drawRoundRect(RectF(SIDE.toFloat(), y, SIDE + 120f, y + 8f), 4f, 4f, fill)
        y += 8 + ruleGap
        drawAt(canvas, bodyLayout, y)

        // Footer band.
        val footerTop = (height - footerHeight).toFloat()
        fill.color = color(R.color.navy_900)
        canvas.drawRect(0f, footerTop, WIDTH.toFloat(), height.toFloat(), fill)
        var fy = footerTop + 64
        fy = drawAt(canvas, app, fy) + 10
        drawAt(canvas, footer, fy)

        return bitmap
    }

    private fun textPaint(color: Int, size: Float, typeface: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        this.typeface = typeface
    }

    private fun layout(text: String, paint: TextPaint, width: Int, spacing: Float = 1.0f): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, spacing)
            .setIncludePad(true)
            .build()

    /** Draws [layout] with its top at [top]; returns the y just below it. */
    private fun drawAt(canvas: Canvas, layout: StaticLayout, top: Float): Float {
        canvas.save()
        canvas.translate(SIDE.toFloat(), top)
        layout.draw(canvas)
        canvas.restore()
        return top + layout.height
    }

    private fun save(context: Context, bitmap: Bitmap): Uri {
        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        // Keep the folder small: only the last few cards.
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(4)?.forEach { it.delete() }
        val file = File(dir, "articleone_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        bitmap.recycle()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
