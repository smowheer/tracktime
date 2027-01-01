package io.github.smowheer.tracktime

import android.content.Context
import android.text.format.DateUtils
import java.time.Instant
import java.time.ZoneId

/** One finished block of work. Times are epoch milliseconds. */
data class Session(val tracker: Int, val start: Long, val end: Long) {
    /** Counted between the seconds shown for start and end, so the shown numbers always add up. */
    val seconds: Long get() = end / 1000 - start / 1000
}

/** The tracker that is running now, and since when. */
data class Running(val tracker: Int, val start: Long)

/** Colors for a running button. The position is saved, so only add new ones at the end. */
enum class ButtonColor(val color: Int, val background: Int) {
    GREEN(R.color.green, R.drawable.button_green),
    BLUE(R.color.blue, R.drawable.button_blue),
    PURPLE(R.color.purple, R.drawable.button_purple),
    RED(R.color.red, R.drawable.button_red),
    TEAL(R.color.teal, R.drawable.button_teal),
    ORANGE(R.color.orange, R.drawable.button_orange),
}

/** Keeps the settings, the two names, the running timer and all finished sessions on the device. */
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

    /** Position of the tracker's color in [ButtonColor]. The two buttons start out different. */
    fun color(tracker: Int): ButtonColor =
        ButtonColor.entries.getOrElse(prefs.getInt("color_$tracker", tracker)) { ButtonColor.entries[tracker] }

    fun setColor(tracker: Int, color: ButtonColor) {
        prefs.edit().putInt("color_$tracker", color.ordinal).commit()
    }

    var showToday: Boolean
        get() = prefs.getBoolean(SHOW_TODAY, true)
        set(value) {
            prefs.edit().putBoolean(SHOW_TODAY, value).commit()
        }

    /** Deletes every tracked time, the running one included. Names and settings stay. */
    @Synchronized
    fun deleteTimes() {
        prefs.edit().remove(SESSIONS).remove(RUNNING).remove(STARTED).commit()
    }

    fun running(): Running? {
        val tracker = prefs.getInt(RUNNING, -1)
        return if (tracker < 0) null else Running(tracker, prefs.getLong(STARTED, 0))
    }

    fun sessions(): List<Session> =
        // Version 0.1 ended the text with a line break. Android adds spaces after such a line break
        // when it reads the file back, so blank lines and spaces around a line are ignored here.
        prefs.getString(SESSIONS, "").orEmpty().lines().filter { it.isNotBlank() }.map {
            val (tracker, start, end) = it.trim().split(',')
            Session(tracker.toInt(), start.toLong(), end.toLong())
        }

    /**
     * Stops [tracker] if it is running, otherwise starts it. Only one tracker runs at a time, so
     * starting one also stops the other. Everything is written in one commit, so no time is lost.
     *
     * A timer from an earlier day has already ended at midnight, even if the widget has not shown that
     * yet. Pressing its button then only stops it, as the user meant, and does not start a new one.
     */
    @Synchronized
    fun toggle(tracker: Int, now: Long = System.currentTimeMillis()) {
        val stopped = stopAtMidnight(now)
        if (stopped == tracker) return
        val running = running()
        val edit = prefs.edit()
        if (running != null) {
            val end = maxOf(now, running.start)
            edit.putString(SESSIONS, format(sessions() + Session(running.tracker, running.start, end)))
        }
        if (running?.tracker == tracker) {
            edit.remove(RUNNING).remove(STARTED)
        } else {
            edit.putInt(RUNNING, tracker).putLong(STARTED, now)
        }
        edit.commit()
    }

    /**
     * Ends a timer that was started on an earlier day at the midnight after its start, however late
     * this is called. Returns the tracker that it stopped, or null.
     */
    @Synchronized
    fun stopAtMidnight(now: Long = System.currentTimeMillis(), zone: ZoneId = ZoneId.systemDefault()): Int? {
        val running = running() ?: return null
        val end = midnight(running.start, zone, daysAhead = 1)
        if (now < end) return null
        prefs.edit()
            .putString(SESSIONS, format(sessions() + Session(running.tracker, running.start, end)))
            .remove(RUNNING).remove(STARTED)
            .commit()
        return running.tracker
    }

    /** Replaces [old] with [new], or deletes it if [new] is null. */
    @Synchronized
    fun change(old: Session, new: Session?) {
        val all = sessions().toMutableList()
        val at = all.indexOf(old)
        if (at < 0) return
        if (new == null) all.removeAt(at) else all[at] = new
        prefs.edit().putString(SESSIONS, format(all)).commit()
    }

    /** Deletes the given entries in one go. */
    @Synchronized
    fun delete(entries: Collection<Session>) {
        val left = sessions().toMutableList()
        for (entry in entries) left.remove(entry)
        prefs.edit().putString(SESSIONS, format(left)).commit()
    }

    /** Corrects the running timer, or discards it if [new] is null. Does nothing if it has stopped. */
    @Synchronized
    fun changeRunning(old: Running, new: Running?) {
        if (running() != old) return
        val edit = prefs.edit()
        if (new == null) edit.remove(RUNNING).remove(STARTED)
        else edit.putInt(RUNNING, new.tracker).putLong(STARTED, new.start)
        edit.commit()
    }

    private fun format(sessions: List<Session>) =
        sessions.joinToString("\n") { "${it.tracker},${it.start},${it.end}" }

    /** Finished seconds of [tracker] since midnight. A session across midnight counts in part. */
    fun todaySeconds(
        tracker: Int,
        now: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val midnight = midnight(now, zone)
        return sessions().filter { it.tracker == tracker && it.end > midnight }
            .sumOf { it.copy(start = maxOf(it.start, midnight)).seconds }
    }

    companion object {
        const val TRACKERS = 2
        private const val RUNNING = "running_tracker"
        private const val STARTED = "running_since"
        private const val SHOW_TODAY = "show_today"
        private const val SESSIONS = "sessions"
    }
}

/** The start of the day of [now], or of a day after it. */
fun midnight(now: Long, zone: ZoneId = ZoneId.systemDefault(), daysAhead: Long = 0): Long =
    Instant.ofEpochMilli(now).atZone(zone).toLocalDate().plusDays(daysAhead)
        .atStartOfDay(zone).toInstant().toEpochMilli()

/** Android's own format, the same as a running timer's: 45:10, and from one hour on 1:45:10. */
fun formatDuration(seconds: Long): String = DateUtils.formatElapsedTime(seconds)
