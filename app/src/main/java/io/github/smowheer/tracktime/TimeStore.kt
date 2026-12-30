package io.github.smowheer.tracktime

import android.content.Context
import java.time.Instant
import java.time.ZoneId

/** One finished block of work. Times are epoch milliseconds. */
data class Session(val tracker: Int, val start: Long, val end: Long)

/** The tracker that is running now, and since when. */
data class Running(val tracker: Int, val start: Long)

/** Keeps the two names, the running timer and all finished sessions on the device. */
class TimeStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("tracktime", Context.MODE_PRIVATE)

    fun name(tracker: Int): String =
        prefs.getString("name_$tracker", null)?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.default_name, tracker + 1)

    fun setNames(names: List<String>) {
        val edit = prefs.edit()
        names.forEachIndexed { i, name -> edit.putString("name_$i", name.trim()) }
        edit.commit()
    }

    fun running(): Running? {
        val tracker = prefs.getInt(RUNNING, -1)
        return if (tracker < 0) null else Running(tracker, prefs.getLong(STARTED, 0))
    }

    fun sessions(): List<Session> =
        prefs.getString(SESSIONS, "").orEmpty().lines().filter { it.isNotEmpty() }.map {
            val (tracker, start, end) = it.split(',')
            Session(tracker.toInt(), start.toLong(), end.toLong())
        }

    /**
     * Stops [tracker] if it is running, otherwise starts it. Only one tracker runs at a time, so
     * starting one also stops the other. Everything is written in one commit, so no time is lost.
     */
    @Synchronized
    fun toggle(tracker: Int, now: Long = System.currentTimeMillis()) {
        val running = running()
        val edit = prefs.edit()
        if (running != null) {
            val end = maxOf(now, running.start)
            val line = "${running.tracker},${running.start},$end\n"
            edit.putString(SESSIONS, prefs.getString(SESSIONS, "") + line)
        }
        if (running?.tracker == tracker) {
            edit.remove(RUNNING).remove(STARTED)
        } else {
            edit.putInt(RUNNING, tracker).putLong(STARTED, now)
        }
        edit.commit()
    }

    /** Finished time of [tracker] since midnight. A session across midnight counts in part. */
    fun todayMillis(
        tracker: Int,
        now: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val midnight = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
            .atStartOfDay(zone).toInstant().toEpochMilli()
        return sessions().filter { it.tracker == tracker && it.end > midnight }
            .sumOf { it.end - maxOf(it.start, midnight) }
    }

    companion object {
        const val TRACKERS = 2
        private const val RUNNING = "running_tracker"
        private const val STARTED = "running_since"
        private const val SESSIONS = "sessions"
    }
}

/** 3 h 5 min becomes "3:05". */
fun formatHours(millis: Long): String {
    val minutes = millis / 60_000
    return "%d:%02d".format(minutes / 60, minutes % 60)
}
