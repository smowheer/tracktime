package io.github.smowheer.tracktime

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The tracked times, grouped by day. Tapping a day shows or hides its entries. Tapping an entry edits
 * or deletes it, and holding one starts selecting several to delete. Holding a day selects all of its.
 */
class MainActivity : Activity() {
    private lateinit var store: TimeStore
    private var listed = PAGE

    /** Days that the user opened or closed. Otherwise only today is open. */
    private val opened = mutableMapOf<LocalDate, Boolean>()
    private val selected = mutableSetOf<Session>()

    private val clock = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = TimeStore(this)
        findViewById<Button>(R.id.open_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<Button>(R.id.show_older).setOnClickListener {
            listed += PAGE
            showDays()
        }
        findViewById<Button>(R.id.cancel_selection).setOnClickListener { cancelSelection() }
        findViewById<Button>(R.id.delete_selection).setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage(resources.getQuantityString(R.plurals.delete_selected_confirm, selected.size, selected.size))
                .setPositiveButton(R.string.delete) { _, _ ->
                    store.delete(selected)
                    selected.clear()
                    changed()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        changed() // A force stop cancels the widget's button presses. Opening the app sets them up again.
    }

    override fun onPause() {
        clock.removeCallbacksAndMessages(null)
        super.onPause()
    }

    override fun onStop() {
        // The next time the app opens, it starts with only today open again.
        opened.clear()
        selected.clear()
        super.onStop()
    }

    @Deprecated("Replaced in newer Android versions, but simpler, and the manifest keeps it working.")
    override fun onBackPressed() {
        @Suppress("DEPRECATION")
        if (selected.isEmpty()) super.onBackPressed() else cancelSelection()
    }

    private fun cancelSelection() {
        selected.clear()
        showDays()
    }

    private fun changed() {
        TrackWidget.refresh(this)
        showDays()
    }

    private fun showDays() {
        val list = findViewById<ViewGroup>(R.id.entries)
        list.removeAllViews()
        clock.removeCallbacksAndMessages(null)

        store.stopAtMidnight()
        val days = days(store.sessions(), store.running())
        for (day in days.take(listed)) addDay(list, day)

        val selecting = selected.isNotEmpty()
        fun show(id: Int, visible: Boolean) {
            findViewById<View>(id).visibility = if (visible) View.VISIBLE else View.GONE
        }
        show(R.id.show_older, days.size > listed)
        show(R.id.open_settings, !selecting)
        show(R.id.cancel_selection, selecting)
        show(R.id.delete_selection, selecting)
        findViewById<TextView>(R.id.title).text =
            if (selecting) getString(R.string.selected, selected.size) else getString(R.string.sessions_title)
        findViewById<TextView>(R.id.hint).setText(
            when {
                selecting -> R.string.select_hint
                days.isEmpty() -> R.string.no_sessions
                else -> R.string.edit_hint
            },
        )
    }

    private fun addDay(list: ViewGroup, day: Day) {
        val today = day.date == LocalDate.now()
        val open = opened[day.date] ?: today
        val row = layoutInflater.inflate(R.layout.day_row, list, false)
        val date = day.date.format(DAY)
        row.findViewById<TextView>(R.id.day_date).text = if (today) getString(R.string.today_date, date) else date
        row.findViewById<ImageView>(R.id.day_arrow).apply {
            rotation = if (open) 90f else 0f
            contentDescription = getString(if (open) R.string.day_open else R.string.day_closed)
        }
        row.setOnClickListener {
            opened[day.date] = !open
            // Nothing out of sight stays selected.
            if (open) selected.removeAll(day.sessions.toSet())
            showDays()
        }
        row.setOnLongClickListener {
            opened[day.date] = true
            selected.addAll(day.sessions)
            showDays()
            true
        }
        list.addView(row)
        showSummary(row, day)
        if (day.running != null) countUp(row, day)
        if (!open) return

        if (day.running != null) addRunning(list, day.running)
        for (session in day.sessions) addSession(list, session)
    }

    private fun showSummary(row: View, day: Day) {
        val now = System.currentTimeMillis()
        val totals = List(TimeStore.TRACKERS) { day.seconds(it, now) }
        row.findViewById<TextView>(R.id.day_total).text = formatDuration(totals.sum())
        row.findViewById<TextView>(R.id.day_employers).text = totals.withIndex().joinToString(" \u00b7 ") { (i, total) ->
            "${store.name(i)}\u00a0 ${formatDuration(total)}".replace(' ', '\u00a0') // Break lines only between employers.
        }
        row.findViewById<TextView>(R.id.day_breaks).text =
            getString(R.string.breaks, formatDuration(day.breakSeconds(now)))
    }

    /** Updates the summary at every full second, until the list is drawn again. */
    private fun countUp(row: View, day: Day) {
        clock.postDelayed({
            if (midnight(System.currentTimeMillis()) > day.running!!.start) {
                changed()
            } else {
                showSummary(row, day)
                countUp(row, day)
            }
        }, 1000 - System.currentTimeMillis() % 1000)
    }

    private fun addRunning(list: ViewGroup, running: Running) {
        val row = addRow(
            list, running.tracker, getString(R.string.running), getString(R.string.running_since, time(running.start)),
        )
        if (selected.isNotEmpty()) return
        row.setOnClickListener {
            EntryDialog(this, store, running.tracker, running.start, null) { new ->
                store.changeRunning(running, new?.let { Running(it.tracker, it.start) })
                changed()
            }.show()
        }
    }

    private fun addSession(list: ViewGroup, session: Session) {
        val row = addRow(
            list, session.tracker, formatDuration(session.seconds), "${time(session.start)} – ${time(session.end)}",
        )
        if (session in selected) {
            row.isSelected = true
            row.setBackgroundResource(R.drawable.selected_row)
            row.findViewById<TextView>(R.id.entry_name).apply {
                setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check, 0, 0, 0)
                compoundDrawableTintList = ColorStateList.valueOf(currentTextColor)
            }
        }
        fun select() {
            if (!selected.remove(session)) selected.add(session)
            showDays()
        }
        row.setOnLongClickListener {
            select()
            true
        }
        row.setOnClickListener {
            if (selected.isNotEmpty()) {
                select()
            } else {
                EntryDialog(this, store, session.tracker, session.start, session.end) { new ->
                    store.change(session, new?.let { Session(it.tracker, it.start, it.end!!) })
                    changed()
                }.show()
            }
        }
    }

    private fun addRow(list: ViewGroup, tracker: Int, duration: String, times: String): View {
        val row = layoutInflater.inflate(R.layout.entry_row, list, false)
        row.findViewById<TextView>(R.id.entry_name).text = store.name(tracker)
        row.findViewById<TextView>(R.id.entry_duration).text = duration
        row.findViewById<TextView>(R.id.entry_times).text = times
        list.addView(row)
        return row
    }

    private fun time(millis: Long): String = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(TIME)

    private companion object {
        /** Days shown at first, and added by each press of the button for older ones. */
        const val PAGE = 31
        val DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM")
        val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
