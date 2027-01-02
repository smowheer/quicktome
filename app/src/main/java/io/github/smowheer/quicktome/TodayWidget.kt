package io.github.smowheer.quicktome

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId

/** The home screen widget: today's to-dos, and a button for a new note. */
class TodayWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, NEW_DAY -> updateAll(context)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) =
        updateAll(context)

    companion object {
        private const val NEW_DAY = "io.github.smowheer.quicktome.NEW_DAY"

        /** Keeps the widget's data well below the size limit of a widget update. */
        private const val MAX_ROWS = 100
        private const val MAX_TEXT = 200

        private fun prefs(context: Context) =
            context.getSharedPreferences("widget", Context.MODE_PRIVATE)

        /** Shows the dates to choose from for this note, or hides them. */
        fun select(context: Context, noteId: Long?) =
            prefs(context).edit().putLong("selected", noteId ?: 0).apply()

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, TodayWidget::class.java))
            if (ids.isEmpty()) return
            manager.updateAppWidget(ids, build(context))
            updateAtMidnight(context)
        }

        internal fun build(context: Context): RemoteViews {
            val today = LocalDate.now()
            val due = NoteStore.get(context).dueNotes(today)
            val selected = due.find { it.id == prefs(context).getLong("selected", 0) }
            val views = RemoteViews(context.packageName, R.layout.widget_today)

            views.setViewVisibility(R.id.widget_header, visibleIf(selected == null))
            views.setViewVisibility(R.id.widget_panel, visibleIf(selected != null))
            views.setOnClickPendingIntent(
                R.id.widget_title,
                activity(context, Intent(context, MainActivity::class.java)),
            )
            views.setOnClickPendingIntent(
                R.id.widget_add,
                activity(
                    context,
                    // A fresh screen each time; unsaved text comes back from the draft.
                    Intent(context, CaptureActivity::class.java).addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    ),
                ),
            )
            if (selected != null) showPanel(context, views, selected)

            val rows = RemoteViews.RemoteCollectionItems.Builder()
                .setHasStableIds(true)
                .setViewTypeCount(1)
            due.take(MAX_ROWS).forEach { rows.addItem(it.id, row(context, it, today)) }
            views.setRemoteAdapter(R.id.widget_list, rows.build())
            views.setEmptyView(R.id.widget_list, R.id.widget_empty)
            views.setPendingIntentTemplate(
                R.id.widget_list,
                PendingIntent.getBroadcast(
                    context,
                    0,
                    Intent(context, WidgetActionReceiver::class.java),
                    // Mutable, because each row fills in its own action and note.
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
                ),
            )
            return views
        }

        private fun showPanel(context: Context, views: RemoteViews, note: Note) {
            views.setTextViewText(R.id.panel_title, note.text.take(MAX_TEXT))
            views.setOnClickPendingIntent(
                R.id.panel_open, activity(context, MainActivity.intent(context, note.id))
            )
            views.setOnClickPendingIntent(
                R.id.panel_pick, activity(context, PickDateActivity.intent(context, note.id))
            )
            mapOf(
                R.id.panel_cancel to WidgetActionReceiver.CANCEL,
                R.id.panel_tomorrow to WidgetActionReceiver.TOMORROW,
                R.id.panel_next_week to WidgetActionReceiver.NEXT_WEEK,
            ).forEach { (view, action) ->
                val intent = WidgetActionReceiver.fillIn(action, note.id)
                    .setClass(context, WidgetActionReceiver::class.java)
                views.setOnClickPendingIntent(
                    view, PendingIntent.getBroadcast(context, 0, intent, IMMUTABLE)
                )
            }
        }

        private fun row(context: Context, note: Note, today: LocalDate): RemoteViews {
            val row = RemoteViews(context.packageName, R.layout.widget_row)
            row.setTextViewText(R.id.row_text, note.text.take(MAX_TEXT))
            val overdue = note.scheduled != null && note.scheduled < today
            row.setViewVisibility(R.id.row_date, visibleIf(overdue))
            if (overdue) row.setTextViewText(R.id.row_date, note.scheduled.label(today))
            row.setOnClickFillInIntent(
                R.id.row_done, WidgetActionReceiver.fillIn(WidgetActionReceiver.DONE, note.id)
            )
            val select = WidgetActionReceiver.fillIn(WidgetActionReceiver.SELECT, note.id)
            row.setOnClickFillInIntent(R.id.row_body, select)
            row.setOnClickFillInIntent(R.id.row_reschedule, select)
            return row
        }

        private const val IMMUTABLE =
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        private fun activity(context: Context, intent: Intent) =
            PendingIntent.getActivity(context, 0, intent, IMMUTABLE)

        private fun visibleIf(condition: Boolean) = if (condition) View.VISIBLE else View.GONE

        /** Another day has other to-dos. Does not wake the phone up for it. */
        private fun updateAtMidnight(context: Context) {
            val midnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault())
            val intent = Intent(context, TodayWidget::class.java).setAction(NEW_DAY)
            context.getSystemService(AlarmManager::class.java).set(
                AlarmManager.RTC,
                midnight.toInstant().toEpochMilli(),
                PendingIntent.getBroadcast(context, 0, intent, IMMUTABLE),
            )
        }
    }
}

/** Carries out what was tapped in the widget, without opening the app. */
class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.noteId ?: return
        val store = NoteStore.get(context)
        TodayWidget.select(context, if (intent.action == SELECT) id else null)
        when (intent.action) {
            DONE -> store.complete(id)
            TOMORROW -> store.schedule(id, tomorrow())
            NEXT_WEEK -> store.schedule(id, nextWeek())
            else -> TodayWidget.updateAll(context)
        }
    }

    companion object {
        const val DONE = "done"
        const val SELECT = "select"
        const val CANCEL = "cancel"
        const val TOMORROW = "tomorrow"
        const val NEXT_WEEK = "next_week"

        fun fillIn(action: String, noteId: Long): Intent = Intent(action, noteUri(noteId))
    }
}
