package io.github.smowheer.tracktime

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews

/** The home screen widget: one start/stop button per tracker. */
class TrackWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TOGGLE -> {
                val tracker = intent.getIntExtra(EXTRA_TRACKER, -1)
                if (tracker in 0 until TimeStore.TRACKERS) TimeStore(context).toggle(tracker)
                refresh(context)
            }
            ACTION_REFRESH, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> refresh(context)
            else -> super.onReceive(context, intent)
        }
    }

    // Android also calls this after a reboot, which is when the timer needs a new base.
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        manager.updateAppWidget(ids, render(context))
        scheduleRefresh(context)
    }

    companion object {
        const val ACTION_TOGGLE = "io.github.smowheer.tracktime.TOGGLE"
        const val ACTION_REFRESH = "io.github.smowheer.tracktime.REFRESH"
        const val EXTRA_TRACKER = "tracker"

        private class Ids(
            val button: Int, val icon: Int, val name: Int,
            val total: Int, val totalRunning: Int, val timer: Int, val stopped: Int,
        )

        private val buttons = listOf(
            Ids(
                R.id.button_0, R.id.icon_0, R.id.name_0,
                R.id.total_0, R.id.total_running_0, R.id.timer_0, R.id.stopped_0,
            ),
            Ids(
                R.id.button_1, R.id.icon_1, R.id.name_1,
                R.id.total_1, R.id.total_running_1, R.id.timer_1, R.id.stopped_1,
            ),
        )

        private const val HOUR = 3_600_000L

        /**
         * Android's running timer writes 45:10, 1:45:10 or 10:45:10. This puts the missing zeros in
         * front, so that a time always reads hh:mm:ss.
         */
        fun runningFormat(millis: Long): String = when {
            millis < HOUR -> "00:%s"
            millis < 10 * HOUR -> "0%s"
            else -> "%s"
        }

        fun refresh(context: Context) {
            AppWidgetManager.getInstance(context)
                .updateAppWidget(ComponentName(context, TrackWidget::class.java), render(context))
            scheduleRefresh(context)
        }

        /**
         * The next moment the widget has to be redrawn: midnight, when a running timer stops and
         * today's totals start again, or earlier when a counting time needs another [runningFormat].
         */
        fun nextRefresh(store: TimeStore, now: Long): Long {
            val midnight = midnight(now, daysAhead = 1)
            val running = store.running() ?: return midnight
            val elapsed = maxOf(0, now - running.start)
            val finished = List(TimeStore.TRACKERS) { store.todaySeconds(it, now) * 1000 }
            val counting = listOf(elapsed, finished[running.tracker] + elapsed, finished.sum() + elapsed)
            return counting
                .flatMap { millis -> listOf(HOUR, 10 * HOUR).filter { it > millis }.map { now + it - millis } }
                .plus(midnight).min()
        }

        /** If the phone sleeps at that moment, this waits until it wakes. */
        private fun scheduleRefresh(context: Context) {
            val intent = PendingIntent.getBroadcast(
                context, 0, Intent(context, TrackWidget::class.java).setAction(ACTION_REFRESH),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val alarms = context.getSystemService(AlarmManager::class.java)
            val time = nextRefresh(TimeStore(context), System.currentTimeMillis())
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
                alarms.setExact(AlarmManager.RTC, time, intent)
            } else {
                // Android 12 lets the user take the permission away. This is the shortest window without it.
                alarms.setWindow(AlarmManager.RTC, time, 10 * 60_000L, intent)
            }
        }

        fun render(context: Context): RemoteViews {
            val store = TimeStore(context)
            store.stopAtMidnight()
            val running = store.running()
            val views = RemoteViews(context.packageName, R.layout.track_widget)
            val now = System.currentTimeMillis()
            val finished = List(TimeStore.TRACKERS) { store.todaySeconds(it, now) * 1000 }
            val elapsed = running?.let { maxOf(0, now - it.start) } ?: 0

            fun show(id: Int, visible: Boolean) =
                views.setViewVisibility(id, if (visible) View.VISIBLE else View.GONE)

            // The launcher counts up by itself from this base, so the app need not keep running.
            fun count(id: Int, millis: Long, format: String) {
                // Only a new base redraws the text at once, so the format has to be there before it.
                views.setString(id, "setFormat", format)
                views.setChronometer(id, SystemClock.elapsedRealtime() - millis, format, true)
            }

            /** Fills a pair of views in the same place: one that counts and one that stands still. */
            fun total(counting: Int, still: Int, active: Boolean, millis: Long) {
                show(counting, active)
                show(still, !active)
                views.setTextViewText(still, formatDuration(millis / 1000))
                if (active) count(counting, millis, runningFormat(millis))
                else views.setChronometer(counting, 0, null, false)
            }

            buttons.forEachIndexed { i, ids ->
                val active = running?.tracker == i
                val name = store.name(i)

                views.setTextViewText(ids.name, name)
                views.setInt(
                    ids.button, "setBackgroundResource",
                    if (active) store.color(i).background else R.drawable.button_idle,
                )
                views.setImageViewResource(ids.icon, if (active) R.drawable.ic_stop else R.drawable.ic_play)
                val color = context.getColor(if (active) R.color.on_running else R.color.on_idle)
                for (id in listOf(ids.name, ids.total, ids.totalRunning, ids.timer, ids.stopped)) views.setTextColor(id, color)
                views.setInt(ids.icon, "setColorFilter", color)
                views.setContentDescription(
                    ids.button,
                    context.getString(if (active) R.string.stop_name else R.string.start_name, name),
                )

                val today = finished[i] + if (active) elapsed else 0
                if (store.showToday) {
                    // Today's total, and below it the current timer.
                    total(ids.totalRunning, ids.total, active, today)
                    show(ids.timer, active)
                    show(ids.stopped, !active)
                    if (active) count(ids.timer, elapsed, context.getString(R.string.now_running, runningFormat(elapsed)))
                    else views.setChronometer(ids.timer, 0, null, false)
                } else {
                    // Only the current timer, in the place of the total.
                    total(ids.totalRunning, ids.total, active, elapsed)
                    if (!active) views.setTextViewText(ids.total, context.getString(R.string.start_short))
                    show(ids.timer, false)
                    show(ids.stopped, false)
                }

                views.setOnClickPendingIntent(ids.button, togglePendingIntent(context, i))
            }

            // The sum of both employers, under the pencil.
            total(R.id.sum_running, R.id.sum, running != null, finished.sum() + elapsed)
            show(R.id.sum_row, store.showToday)
            show(R.id.sum_label, store.showToday)
            views.setOnClickPendingIntent(R.id.open_app, openAppPendingIntent(context))
            return views
        }

        private fun openAppPendingIntent(context: Context): PendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        private fun togglePendingIntent(context: Context, tracker: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                tracker, // The request code keeps the two buttons' intents apart.
                Intent(context, TrackWidget::class.java)
                    .setAction(ACTION_TOGGLE)
                    // The second flag lets a press reach a force-stopped app. From Android 15 on, the
                    // system disables the widget in that case until the app is opened again.
                    .addFlags(Intent.FLAG_RECEIVER_FOREGROUND or Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
                    .putExtra(EXTRA_TRACKER, tracker),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
    }
}
