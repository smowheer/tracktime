package io.github.smowheer.tracktime

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Names the two buttons, adds the widget, and lists what was tracked. */
class MainActivity : Activity() {
    private lateinit var store: TimeStore
    private lateinit var nameFields: List<EditText>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = TimeStore(this)
        nameFields = listOf(findViewById(R.id.edit_name_0), findViewById(R.id.edit_name_1))
        nameFields.forEachIndexed { i, field -> field.setText(store.name(i)) }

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
    }

    override fun onResume() {
        super.onResume()
        findViewById<TextView>(R.id.sessions).text = sessionList()
    }

    override fun onPause() {
        saveNames()
        super.onPause()
    }

    private fun saveNames() {
        store.setNames(nameFields.map { it.text.toString() })
        TrackWidget.refresh(this)
    }

    private fun sessionList(): String {
        val zone = ZoneId.systemDefault()
        val day = DateTimeFormatter.ofPattern("EEE d MMM")
        val time = DateTimeFormatter.ofPattern("HH:mm")
        return store.sessions().takeLast(MAX_LISTED).reversed().joinToString("\n\n") {
            val start = Instant.ofEpochMilli(it.start).atZone(zone)
            val end = Instant.ofEpochMilli(it.end).atZone(zone)
            "${store.name(it.tracker)}: ${formatHours(it.end - it.start)}\n" +
                "${start.format(day)}, ${start.format(time)} – ${end.format(time)}"
        }.ifEmpty { getString(R.string.no_sessions) }
    }

    private companion object {
        const val MAX_LISTED = 100
    }
}
