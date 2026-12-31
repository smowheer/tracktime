package io.github.smowheer.tracktime

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** The list of tracked times. Tapping an entry edits or deletes it. */
class MainActivity : Activity() {
    private lateinit var store: TimeStore
    private var listed = PAGE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = TimeStore(this)
        findViewById<Button>(R.id.open_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<Button>(R.id.show_older).setOnClickListener {
            listed += PAGE
            showEntries()
        }
    }

    override fun onResume() {
        super.onResume()
        // A force stop cancels the widget's button presses. Opening the app sets them up again.
        TrackWidget.refresh(this)
        showEntries()
    }

    private fun changed() {
        TrackWidget.refresh(this)
        showEntries()
    }

    private fun showEntries() {
        val list = findViewById<ViewGroup>(R.id.entries)
        list.removeAllViews()

        store.stopAtMidnight()
        val running = store.running()
        if (running != null) {
            val since = local(running.start)
            addRow(
                list, running.tracker, getString(R.string.running),
                getString(R.string.running_since, "${since.format(DAY)}, ${since.format(TIME)}"),
            ) {
                EntryDialog(this, store, running.tracker, running.start, null) { new ->
                    store.changeRunning(running, new?.let { Running(it.tracker, it.start) })
                    changed()
                }.show()
            }
        }

        val sessions = store.sessions().sortedByDescending { it.start }
        for (session in sessions.take(listed)) {
            val start = local(session.start)
            val end = local(session.end)
            val endDay = if (end.toLocalDate() == start.toLocalDate()) "" else "${end.format(DAY)}, "
            addRow(
                list, session.tracker, formatDuration(session.seconds),
                "${start.format(DAY)}, ${start.format(TIME)} – $endDay${end.format(TIME)}",
            ) {
                EntryDialog(this, store, session.tracker, session.start, session.end) { new ->
                    store.change(session, new?.let { Session(it.tracker, it.start, it.end!!) })
                    changed()
                }.show()
            }
        }

        findViewById<View>(R.id.show_older).visibility =
            if (sessions.size > listed) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.hint).setText(
            if (running == null && sessions.isEmpty()) R.string.no_sessions else R.string.edit_hint,
        )
    }

    private fun addRow(list: ViewGroup, tracker: Int, duration: String, times: String, edit: () -> Unit) {
        val row = layoutInflater.inflate(R.layout.entry_row, list, false)
        row.findViewById<TextView>(R.id.entry_name).text = store.name(tracker)
        row.findViewById<TextView>(R.id.entry_duration).text = duration
        row.findViewById<TextView>(R.id.entry_times).text = times
        row.setOnClickListener { edit() }
        list.addView(row)
    }

    private fun local(millis: Long): ZonedDateTime =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())

    private companion object {
        const val PAGE = 100
        val DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM")
        val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
