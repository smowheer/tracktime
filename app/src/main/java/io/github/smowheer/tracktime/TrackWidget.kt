package io.github.smowheer.tracktime

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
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
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> refresh(context)
            else -> super.onReceive(context, intent)
        }
    }

    // Android also calls this after a reboot, which is when the timer needs a new base.
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        manager.updateAppWidget(ids, render(context))
    }

    companion object {
        const val ACTION_TOGGLE = "io.github.smowheer.tracktime.TOGGLE"
        const val EXTRA_TRACKER = "tracker"

        private class Ids(val button: Int, val icon: Int, val name: Int, val timer: Int, val today: Int)

        private val buttons = listOf(
            Ids(R.id.button_0, R.id.icon_0, R.id.name_0, R.id.timer_0, R.id.today_0),
            Ids(R.id.button_1, R.id.icon_1, R.id.name_1, R.id.timer_1, R.id.today_1),
        )

        fun refresh(context: Context) {
            AppWidgetManager.getInstance(context)
                .updateAppWidget(ComponentName(context, TrackWidget::class.java), render(context))
        }

        fun render(context: Context): RemoteViews {
            val store = TimeStore(context)
            val running = store.running()
            val views = RemoteViews(context.packageName, R.layout.track_widget)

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
                for (id in listOf(ids.name, ids.timer, ids.today)) views.setTextColor(id, color)
                views.setInt(ids.icon, "setColorFilter", color)
                views.setContentDescription(
                    ids.button,
                    context.getString(if (active) R.string.stop_name else R.string.start_name, name),
                )

                views.setViewVisibility(ids.timer, if (active) View.VISIBLE else View.GONE)
                views.setViewVisibility(ids.today, if (active || !store.showToday) View.GONE else View.VISIBLE)
                views.setTextViewText(
                    ids.today, context.getString(R.string.today, formatDuration(store.todaySeconds(i))),
                )
                // The launcher counts up by itself from this base, so the app need not keep running.
                val elapsed = if (active) maxOf(0, System.currentTimeMillis() - running!!.start) else 0
                views.setChronometer(ids.timer, SystemClock.elapsedRealtime() - elapsed, null, active)

                views.setOnClickPendingIntent(ids.button, togglePendingIntent(context, i))
            }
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
