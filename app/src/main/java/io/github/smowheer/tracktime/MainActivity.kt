package io.github.smowheer.tracktime

import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Settings for the two buttons, and the list of what was tracked. */
class MainActivity : Activity() {
    private lateinit var store: TimeStore
    private lateinit var nameFields: List<EditText>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = TimeStore(this)
        nameFields = listOf(findViewById(R.id.edit_name_0), findViewById(R.id.edit_name_1))
        nameFields.forEachIndexed { i, field -> field.setText(store.name(i)) }
        showColors()

        findViewById<Switch>(R.id.show_today).apply {
            isChecked = store.showToday
            setOnCheckedChangeListener { _, checked ->
                store.showToday = checked
                TrackWidget.refresh(this@MainActivity)
            }
        }

        val manager = AppWidgetManager.getInstance(this)
        findViewById<Button>(R.id.add_widget).apply {
            visibility = if (manager.isRequestPinAppWidgetSupported) View.VISIBLE else View.GONE
            setOnClickListener {
                saveNames()
                manager.requestPinAppWidget(
                    ComponentName(this@MainActivity, TrackWidget::class.java), null, null,
                )
            }
        }

        findViewById<Button>(R.id.delete_times).setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirm)
                .setPositiveButton(R.string.delete) { _, _ ->
                    store.deleteTimes()
                    TrackWidget.refresh(this)
                    showSessions()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        // A force stop cancels the widget's button presses. Opening the app sets them up again.
        TrackWidget.refresh(this)
        showSessions()
    }

    override fun onPause() {
        saveNames()
        super.onPause()
    }

    private fun saveNames() {
        store.setNames(nameFields.map { it.text.toString() })
        TrackWidget.refresh(this)
    }

    /** One row of color circles per button, with a check mark on the chosen one. */
    private fun showColors() {
        listOf(R.id.colors_0, R.id.colors_1).forEachIndexed { tracker, rowId ->
            val row = findViewById<LinearLayout>(rowId)
            row.removeAllViews()
            val density = resources.displayMetrics.density
            val circle = (36 * density).toInt()
            val inset = (6 * density).toInt()
            for (choice in ButtonColor.entries) {
                val chosen = store.color(tracker) == choice
                val button = ImageButton(this).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setSize(circle, circle)
                        setColor(getColor(choice.color))
                    }
                    if (chosen) setImageResource(R.drawable.ic_check)
                    scaleType = ImageView.ScaleType.CENTER
                    isSelected = chosen
                    contentDescription =
                        getString(R.string.color_of, store.name(tracker), choice.ordinal + 1)
                    setOnClickListener {
                        store.setColor(tracker, choice)
                        TrackWidget.refresh(this@MainActivity)
                        showColors()
                    }
                }
                val cell = FrameLayout(this)
                cell.addView(button, FrameLayout.LayoutParams(circle, circle).apply { topMargin = inset })
                row.addView(cell, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
            }
        }
    }

    private fun showSessions() {
        val zone = ZoneId.systemDefault()
        val day = DateTimeFormatter.ofPattern("EEE d MMM")
        val time = DateTimeFormatter.ofPattern("HH:mm")
        val running = store.running()?.let {
            val start = Instant.ofEpochMilli(it.start).atZone(zone)
            getString(R.string.running_since, store.name(it.tracker), start.format(time))
        }
        val finished = store.sessions().takeLast(MAX_LISTED).reversed().map {
            val start = Instant.ofEpochMilli(it.start).atZone(zone)
            val end = Instant.ofEpochMilli(it.end).atZone(zone)
            "${store.name(it.tracker)}: ${formatHours(it.end - it.start)}\n" +
                "${start.format(day)}, ${start.format(time)} – ${end.format(time)}"
        }
        findViewById<TextView>(R.id.sessions).text = (listOfNotNull(running) + finished)
            .joinToString("\n\n").ifEmpty { getString(R.string.no_sessions) }
    }

    private companion object {
        const val MAX_LISTED = 100
    }
}
