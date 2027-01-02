package io.github.smowheer.tracktime

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.NumberPicker
import android.widget.Spinner
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 33, 35])
class MainActivityTest {
    private val store = TimeStore(RuntimeEnvironment.getApplication())
    private fun at(h: Int, m: Int, s: Int) =
        at(DAY, h, m, s)
    private fun at(date: LocalDate, h: Int, m: Int, s: Int) =
        date.atTime(h, m, s).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun open() = Robolectric.buildActivity(MainActivity::class.java).setup().get()
    private fun list(activity: MainActivity) = activity.findViewById<ViewGroup>(R.id.entries)
    private fun views(activity: MainActivity, id: Int): List<View> =
        list(activity).let { list -> List(list.childCount) { list.getChildAt(it) } }.filter { it.findViewById<View>(id) != null }

    private fun days(activity: MainActivity) = views(activity, R.id.day_date)
    private fun rows(activity: MainActivity) = views(activity, R.id.entry_name)
    private fun text(view: View, id: Int) =
        view.findViewById<TextView>(id).text.toString().replace(Regex("[\\s\u00a0]+"), " ")

    /** Opens the app and then the past day that the tests use. */
    private fun openDay() = open().also { days(it).last().performClick() }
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
        rows(activity)[row].performClick()
        idle()
        return ShadowAlertDialog.getLatestDialog() as AlertDialog
    }

    @Test
    fun `entries show seconds, newest first`() {
        track(0, at(9, 0, 5), at(9, 1, 10))
        track(1, at(10, 0, 0), at(12, 0, 3))
        val rows = rows(openDay())
        assertEquals("2:00:03", text(rows[0], R.id.entry_duration))
        assertEquals("01:05", text(rows[1], R.id.entry_duration))
        assertEquals("09:00:05 – 09:01:10", text(rows[1], R.id.entry_times))
    }

    @Test
    fun `editing changes employer and times`() {
        track(0, at(9, 0, 5), at(9, 1, 10))
        val activity = openDay()
        val dialog = edit(activity, 0)
        dialog.findViewById<Spinner>(R.id.entry_tracker).setSelection(1)
        dialog.findViewById<NumberPicker>(R.id.end_hour).value = 11
        dialog.findViewById<NumberPicker>(R.id.end_second).value = 42
        idle()
        press(dialog, AlertDialog.BUTTON_POSITIVE)
        assertEquals(listOf(Session(1, at(9, 0, 5), at(11, 1, 42))), store.sessions())
        val duration = rows(activity)[0].findViewById<TextView>(R.id.entry_duration)
        assertEquals("2:01:37", duration.text.toString())
    }

    @Test
    fun `end before start is refused`() {
        track(0, at(9, 0, 5), at(9, 1, 10))
        val dialog = edit(openDay(), 0)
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
        val activity = openDay()
        press(edit(activity, 0), AlertDialog.BUTTON_NEUTRAL)
        assertEquals(2, store.sessions().size)
        press(ShadowAlertDialog.getLatestDialog() as AlertDialog, AlertDialog.BUTTON_POSITIVE)
        assertEquals(listOf(0), store.sessions().map { it.tracker })
        assertEquals(1, rows(activity).size)
    }

    @Test
    fun `entry across midnight is refused`() {
        track(0, at(22, 0, 0), at(23, 0, 0))
        val dialog = edit(openDay(), 0)
        dialog.findViewById<Button>(R.id.end_date).performClick()
        idle()
        val picker = ShadowAlertDialog.getLatestDialog() as DatePickerDialog
        val next = DAY.plusDays(1)
        picker.updateDate(next.year, next.monthValue - 1, next.dayOfMonth)
        press(picker, AlertDialog.BUTTON_POSITIVE)
        dialog.findViewById<NumberPicker>(R.id.end_hour).value = 0
        dialog.findViewById<NumberPicker>(R.id.end_second).value = 1
        press(dialog, AlertDialog.BUTTON_POSITIVE)
        assertTrue(dialog.isShowing)
        assertEquals(View.VISIBLE, dialog.findViewById<View>(R.id.entry_error).visibility)
        assertEquals(listOf(Session(0, at(22, 0, 0), at(23, 0, 0))), store.sessions())

        dialog.findViewById<NumberPicker>(R.id.end_second).value = 0
        press(dialog, AlertDialog.BUTTON_POSITIVE)
        assertEquals(listOf(Session(0, at(22, 0, 0), at(next, 0, 0, 0))), store.sessions())
    }

    @Test
    fun `each day shows its totals and breaks`() {
        track(0, at(8, 0, 0), at(10, 0, 0))
        track(1, at(10, 30, 0), at(11, 30, 5))
        track(0, at(12, 0, 5), at(13, 0, 5))
        track(1, at(DAY.minusDays(1), 9, 0, 0), at(DAY.minusDays(1), 9, 0, 7))
        val (day, before) = days(open())
        assertEquals("4:00:05", text(day, R.id.day_total))
        assertEquals("Employer 1 3:00:00 · Employer 2 1:00:05", text(day, R.id.day_employers))
        assertEquals("Breaks 1:00:00", text(day, R.id.day_breaks))
        assertEquals("00:07", text(before, R.id.day_total))
        assertEquals("Breaks 00:00", text(before, R.id.day_breaks))
    }

    @Test
    fun `overlapping entries add no break and hide none`() {
        val day = Day(
            DAY,
            listOf(
                Session(0, at(8, 0, 0), at(12, 0, 0)),
                Session(1, at(9, 0, 0), at(10, 0, 0)),
                Session(1, at(12, 0, 30), at(13, 0, 0)),
            ),
            null,
        )
        assertEquals(30, day.breakSeconds(at(20, 0, 0)))
    }

    @Test
    fun `break ends when a timer starts and not before`() {
        val done = listOf(Session(0, at(8, 0, 0), at(9, 0, 0)))
        assertEquals(0, Day(DAY, done, null).breakSeconds(at(9, 45, 0)))
        val day = Day(DAY, done, Running(1, at(9, 30, 0)))
        assertEquals(1800, day.breakSeconds(at(9, 45, 0)))
        assertEquals(900, day.seconds(1, at(9, 45, 0)))
        assertEquals(960, day.seconds(1, at(9, 46, 0)))
    }

    @Test
    fun `only today is open at first and tapping a day opens or closes it`() {
        track(0, at(9, 0, 0), at(10, 0, 0))
        store.toggle(1)
        store.toggle(1)
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assertEquals(listOf("Employer 2"), rows(activity).map { text(it, R.id.entry_name) })
        assertTrue(text(days(activity)[0], R.id.day_date).startsWith("Today, "))
        days(activity)[1].performClick()
        assertEquals(2, rows(activity).size)
        days(activity)[0].performClick()
        assertEquals(listOf("Employer 1"), rows(activity).map { text(it, R.id.entry_name) })

        controller.pause().stop().restart().start().resume()
        assertEquals(listOf("Employer 2"), rows(activity).map { text(it, R.id.entry_name) })
    }

    @Test
    fun `today's summary counts the running timer up`() {
        val now = System.currentTimeMillis()
        store.toggle(0, maxOf(midnight(now), now - 60_000))
        val activity = open()
        val before = text(days(activity)[0], R.id.day_total)
        Thread.sleep(1100)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1100))
        val after = text(days(activity)[0], R.id.day_total)
        assertTrue("$before, then $after", after > before)
        assertTrue(text(days(activity)[0], R.id.day_employers).startsWith("Employer 1 $after"))
    }

    private fun trackThree() {
        track(0, at(8, 0, 0), at(9, 0, 0))
        track(1, at(10, 0, 0), at(11, 0, 0))
        track(0, at(12, 0, 0), at(13, 0, 0))
    }

    private fun visible(activity: MainActivity, id: Int) = activity.findViewById<View>(id).visibility == View.VISIBLE
    private fun title(activity: MainActivity) = activity.findViewById<TextView>(R.id.title).text.toString()

    @Test
    fun `selected entries are deleted together after one confirmation`() {
        trackThree()
        val activity = openDay()
        rows(activity)[0].performLongClick()
        assertEquals("1 selected", title(activity))
        rows(activity)[1].performClick()
        rows(activity)[2].performClick()
        rows(activity)[1].performClick()
        assertEquals("2 selected", title(activity))
        assertEquals(listOf(true, false, true), rows(activity).map { it.isSelected })

        activity.findViewById<View>(R.id.delete_selection).performClick()
        idle()
        val confirm = ShadowAlertDialog.getLatestDialog() as AlertDialog
        assertTrue(shadowOf(confirm).message.startsWith("Delete 2 entries?"))
        assertEquals(3, store.sessions().size)
        press(confirm, AlertDialog.BUTTON_POSITIVE)
        assertEquals(listOf(Session(1, at(10, 0, 0), at(11, 0, 0))), store.sessions())
        assertFalse(visible(activity, R.id.delete_selection))
    }

    @Test
    fun `selecting can be cancelled`() {
        trackThree()
        val activity = openDay()
        for (cancel in listOf({ activity.findViewById<View>(R.id.cancel_selection).performClick() }, { activity.onBackPressed() })) {
            rows(activity)[0].performLongClick()
            assertTrue(visible(activity, R.id.delete_selection))
            cancel()
            assertFalse(visible(activity, R.id.delete_selection))
            assertTrue(rows(activity).none { it.isSelected })
        }
        assertFalse(activity.isFinishing)
        assertEquals(3, store.sessions().size)
    }

    @Test
    fun `holding a day selects all its entries but not the running timer`() {
        trackThree()
        store.toggle(0)
        store.toggle(1) // Today has one entry and a running timer.
        val activity = open()
        val today = store.sessions().last()
        days(activity)[1].performLongClick()
        assertEquals("3 selected", title(activity))
        assertEquals(listOf(false, false, true, true, true), rows(activity).map { it.isSelected })
        activity.findViewById<View>(R.id.delete_selection).performClick()
        idle()
        press(ShadowAlertDialog.getLatestDialog() as AlertDialog, AlertDialog.BUTTON_POSITIVE)
        assertEquals(listOf(today), store.sessions())

        days(activity)[0].performLongClick()
        assertEquals("1 selected", title(activity))
        assertEquals(listOf(false, true), rows(activity).map { it.isSelected })
        assertEquals(1, store.running()?.tracker)
    }

    @Test
    fun `closing a day unselects its entries`() {
        trackThree()
        val activity = openDay()
        rows(activity)[0].performLongClick()
        days(activity)[0].performClick()
        assertEquals("Tracked times", title(activity))
        days(activity)[0].performClick()
        assertTrue(rows(activity).none { it.isSelected })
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
    fun `settings show the installed version`() {
        val app = RuntimeEnvironment.getApplication()
        shadowOf(app.packageManager).getInternalMutablePackageInfo(app.packageName).versionName = "9.87"
        val settings = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        assertEquals("Version 9.87", settings.findViewById<TextView>(R.id.version).text.toString())
    }

    @Test
    fun `settings screen opens`() {
        Robolectric.buildActivity(SettingsActivity::class.java).setup().pause()
        assertEquals("Employer 1", store.name(0))
    }

    private companion object {
        /** A past day, so its entries are hidden until the day is tapped. */
        val DAY: LocalDate = LocalDate.of(2026, 12, 30)
    }
}
