package com.articleone.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import com.articleone.app.R

/**
 * "Add to home screen" for the Today's Article widget. Most launchers
 * (Android 8+) show their own confirm dialog; where a launcher can't pin,
 * we explain how to add the widget by hand instead.
 */
object WidgetPinning {

    /** Show the offer only when pinning works and no widget is placed yet. */
    fun canOffer(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context) ?: return false
        return manager.isRequestPinAppWidgetSupported && !TodayArticleWidget.isPlaced(context)
    }

    fun isSupported(context: Context): Boolean =
        AppWidgetManager.getInstance(context)?.isRequestPinAppWidgetSupported == true

    fun request(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val asked = manager != null && manager.isRequestPinAppWidgetSupported &&
            manager.requestPinAppWidget(ComponentName(context, TodayArticleWidget::class.java), null, null)
        if (!asked) {
            Toast.makeText(context, R.string.widget_manual_hint, Toast.LENGTH_LONG).show()
        }
    }
}
