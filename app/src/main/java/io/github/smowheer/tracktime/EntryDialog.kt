package io.github.smowheer.tracktime

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.NumberPicker
import android.widget.Spinner
import android.widget.TextView
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** What the user entered. [end] is null for the running timer. */
data class Entry(val tracker: Int, val start: Long, val end: Long?)

/**
 * Edits one entry. Calls [done] with the new values on Save, or with null on Delete. For the
 * running timer, [end] is null and only the start can be changed.
 */
class EntryDialog(
    private val activity: Activity,
    private val store: TimeStore,
    private val tracker: Int,
    private val start: Long,
    private val end: Long?,
    private val done: (Entry?) -> Unit,
) {
    fun show(): AlertDialog {
        val view = activity.layoutInflater.inflate(R.layout.dialog_entry, null)
        val employer = view.findViewById<Spinner>(R.id.entry_tracker)
        employer.adapter = ArrayAdapter(
            activity, android.R.layout.simple_spinner_dropdown_item,
            List(TimeStore.TRACKERS) { store.name(it) },
        )
        employer.setSelection(tracker)

        val startField = MomentField(
            activity, view, start, R.id.start_date, R.id.start_hour, R.id.start_minute, R.id.start_second,
        )
        val endField = end?.let {
            MomentField(activity, view, it, R.id.end_date, R.id.end_hour, R.id.end_minute, R.id.end_second)
        }
        if (endField == null) view.findViewById<View>(R.id.end_block).visibility = View.GONE

        val dialog = AlertDialog.Builder(activity)
            .setTitle(R.string.edit_entry)
            .setView(view)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(R.string.cancel, null)
            .setNeutralButton(R.string.delete, null)
            .create()
        dialog.show()

        // Set after show(), because buttons set in the builder always close the dialog.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val entry = Entry(employer.selectedItemPosition, startField.millis(), endField?.millis())
            val problem = when {
                entry.end != null && entry.end < entry.start -> R.string.end_before_start
                entry.end != null && entry.end > midnight(entry.start, daysAhead = 1) -> R.string.crosses_midnight
                entry.end == null && entry.start > System.currentTimeMillis() -> R.string.start_in_future
                else -> null
            }
            if (problem == null) {
                dialog.dismiss()
                done(entry)
            } else {
                view.findViewById<TextView>(R.id.entry_error).apply {
                    setText(problem)
                    visibility = View.VISIBLE
                    requestRectangleOnScreen(android.graphics.Rect(0, 0, width, lineHeight))
                }
            }
        }
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
            AlertDialog.Builder(activity)
                .setMessage(R.string.delete_entry_confirm)
                .setPositiveButton(R.string.delete) { _, _ ->
                    dialog.dismiss()
                    done(null)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
        return dialog
    }
}

/** A date button and three wheels for hour, minute and second. */
private class MomentField(
    activity: Activity,
    view: View,
    private val original: Long,
    dateId: Int,
    hourId: Int,
    minuteId: Int,
    secondId: Int,
) {
    private val zone = ZoneId.systemDefault()
    private val shown = Instant.ofEpochMilli(original).atZone(zone).toLocalDateTime().truncatedTo(ChronoUnit.SECONDS)
    private var date: LocalDate = shown.toLocalDate()
    private val hour = wheel(view.findViewById(hourId), 23, shown.hour)
    private val minute = wheel(view.findViewById(minuteId), 59, shown.minute)
    private val second = wheel(view.findViewById(secondId), 59, shown.second)

    init {
        val button = view.findViewById<Button>(dateId)
        val format = DateTimeFormatter.ofPattern("EEE d MMM yyyy")
        button.text = date.format(format)
        button.setOnClickListener {
            DatePickerDialog(
                activity,
                { _, year, month, day ->
                    date = LocalDate.of(year, month + 1, day)
                    button.text = date.format(format)
                },
                date.year, date.monthValue - 1, date.dayOfMonth,
            ).show()
        }
    }

    private fun wheel(picker: NumberPicker, max: Int, value: Int) = picker.apply {
        minValue = 0
        maxValue = max
        setFormatter { "%02d".format(it) }
        this.value = value
    }

    fun millis(): Long {
        // A number typed on the keyboard only counts once its wheel loses focus.
        for (wheel in listOf(hour, minute, second)) wheel.clearFocus()
        val entered = date.atTime(LocalTime.of(hour.value, minute.value, second.value))
        // Unchanged values keep their milliseconds.
        return if (entered == shown) original else entered.atZone(zone).toInstant().toEpochMilli()
    }
}
