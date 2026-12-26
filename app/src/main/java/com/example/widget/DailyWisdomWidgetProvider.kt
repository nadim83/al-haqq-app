package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.daily.DailyWisdomRepository

class DailyWisdomWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        when (intent.action) {
            ACTION_SWITCH_TYPE -> {
                val showHadith = prefs.getBoolean(KEY_SHOW_HADITH, false)
                prefs.edit().putBoolean(KEY_SHOW_HADITH, !showHadith).apply()
                refreshAllWidgets(context)
            }
            ACTION_NEXT_ITEM -> {
                val key = if (prefs.getBoolean(KEY_SHOW_HADITH, false)) KEY_HADITH_OFFSET else KEY_AYAH_OFFSET
                val nextOffset = prefs.getInt(key, 0) + 1
                prefs.edit().putInt(key, nextOffset).apply()
                refreshAllWidgets(context)
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "al_haqq_widget_prefs"
        private const val KEY_SHOW_HADITH = "show_hadith"
        private const val KEY_AYAH_OFFSET = "ayah_offset"
        private const val KEY_HADITH_OFFSET = "hadith_offset"

        const val ACTION_SWITCH_TYPE = "com.example.widget.ACTION_SWITCH_TYPE"
        const val ACTION_NEXT_ITEM = "com.example.widget.ACTION_NEXT_ITEM"

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, DailyWisdomWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val showHadith = prefs.getBoolean(KEY_SHOW_HADITH, false)
            val item = if (showHadith) {
                DailyWisdomRepository.getDailyHadith(prefs.getInt(KEY_HADITH_OFFSET, 0))
            } else {
                DailyWisdomRepository.getDailyAyah(prefs.getInt(KEY_AYAH_OFFSET, 0))
            }

            val views = RemoteViews(context.packageName, R.layout.widget_daily_wisdom)
            views.setTextViewText(
                R.id.widget_brand,
                if (showHadith) "আল-হাক্ক • আজকের হাদীস" else "আল-হাক্ক • আজকের আয়াত"
            )
            views.setTextViewText(
                R.id.widget_btn_switch,
                if (showHadith) context.getString(R.string.widget_switch_to_ayah)
                else context.getString(R.string.widget_switch_to_hadith)
            )
            views.setTextViewText(R.id.widget_arabic, item.arabicText)
            views.setTextViewText(R.id.widget_translation, "“${item.banglaText}”")
            views.setTextViewText(R.id.widget_reflection, "ব্যাখ্যা: ${item.reflectionBn}")
            views.setTextViewText(R.id.widget_reference, item.reference)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context, 0, launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            val switchIntent = Intent(context, DailyWisdomWidgetProvider::class.java).apply {
                action = ACTION_SWITCH_TYPE
            }
            val switchPending = PendingIntent.getBroadcast(
                context, 1, switchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_switch, switchPending)

            val nextIntent = Intent(context, DailyWisdomWidgetProvider::class.java).apply {
                action = ACTION_NEXT_ITEM
            }
            val nextPending = PendingIntent.getBroadcast(
                context, 2, nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_next, nextPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
