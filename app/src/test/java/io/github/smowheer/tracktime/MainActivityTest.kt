package io.github.smowheer.tracktime

import android.app.AlertDialog
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.NumberPicker
import android.widget.Spinner
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlertDialog
import java.time.LocalDateTime
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 33, 35])
class MainActivityTest {
    private val store = TimeStore(RuntimeEnvironment.getApplication())
    private fun at(h: Int, m: Int, s: Int) =
        LocalDateTime.of(2026, 12, 30, h, m, s).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun open() = Robolectric.buildActivity(MainActivity::class.java).setup().get()
    private fun rows(activity: MainActivity) = activity.findViewById<ViewGroup>(R.id.entries)
    private fun idle() = shadowOf(Looper.getMainLooper()).idle()
    private fun press(dialog: AlertDialog, button: Int) {
        dialog.getButton(button).performClick()
        idle()
    }

    private fun track(tracker: Int, start: Long, end: Long) {
        store.toggle(tracker, start)
        store.toggle(tracker, end)
    }

    /** Taps the row and returns the edit dialog. */
    private fun edit(activity: MainActivity, row: Int): AlertDialog {
        rows(activity).getChildAt(row).performClick()
        idle()
        return ShadowAlertDialog.getLatestDialog() as AlertDialog
    }

    @Test
    fun `entries show seconds, newest first`() {
        track(0, at(9, 0, 5), at(9, 1, 10))
        track(1, at(10, 0, 0), at(12, 0, 3))
        val list = rows(open())
        fun text(row: Int, id: Int) = list.getChildAt(row).findViewById<TextView>(id).text.toString()
        assertEquals("02:00:03", text(0, R.id.entry_duration))
        assertEquals("00:01:05", text(1, R.id.entry_duration))
        assertTrue(text(1, R.id.entry_times).endsWith("09:00:05 – 09:01:10"))
    }

    @Test
    fun `editing changes employer and times`() {
        track(0, at(9, 0, 5), at(9, 1, 10))
        val activity = open()
        val dialog = edit(activity, 0)
        dialog.findViewById<Spinner>(R.id.entry_tracker).setSelection(1)
        dialog.findViewById<NumberPicker>(R.id.end_hour).value = 11
        dialog.findViewById<NumberPicker>(R.id.end_second).value = 42
        idle()
        press(dialog, AlertDialog.BUTTON_POSITIVE)
        assertEquals(listOf(Session(1, at(9, 0, 5), at(11, 1, 42))), store.sessions())
        val duration = rows(activity).getChildAt(0).findViewById<TextView>(R.id.entry_duration)
        assertEquals("02:01:37", duration.text.toString())
    }

    @Test
    fun `end before start is refused`() {
        track(0, at(9, 0, 5), at(9, 1, 10))
        val dialog = edit(open(), 0)
        dialog.findViewById<NumberPicker>(R.id.end_hour).value = 8
        press(dialog, AlertDialog.BUTTON_POSITIVE)
        assertTrue(dialog.isShowing)
        assertEquals(View.VISIBLE, dialog.findViewById<View>(R.id.entry_error).visibility)
        assertEquals(listOf(Session(0, at(9, 0, 5), at(9, 1, 10))), store.sessions())
    }

    @Test
    fun `deleting asks first and removes only that entry`() {
        track(0, at(9, 0, 0), at(10, 0, 0))
        track(1, at(11, 0, 0), at(12, 0, 0))
        val activity = open()
        press(edit(activity, 0), AlertDialog.BUTTON_NEUTRAL)
        assertEquals(2, store.sessions().size)
        press(ShadowAlertDialog.getLatestDialog() as AlertDialog, AlertDialog.BUTTON_POSITIVE)
        assertEquals(listOf(0), store.sessions().map { it.tracker })
        assertEquals(1, rows(activity).childCount)
    }

    @Test
    fun `running timer can be discarded from the list`() {
        store.toggle(0)
        val dialog = edit(open(), 0)
        assertEquals(View.GONE, dialog.findViewById<View>(R.id.end_block).visibility)
        press(dialog, AlertDialog.BUTTON_NEUTRAL)
        press(ShadowAlertDialog.getLatestDialog() as AlertDialog, AlertDialog.BUTTON_POSITIVE)
        assertNull(store.running())
        assertEquals(emptyList<Session>(), store.sessions())
    }

    @Test
    fun `settings screen opens`() {
        Robolectric.buildActivity(SettingsActivity::class.java).setup().pause()
        assertEquals("Employer 1", store.name(0))
    }
}
