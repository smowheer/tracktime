package io.github.smowheer.tracktime

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 35])
class TrackWidgetTest {
    private lateinit var context: Context
    private lateinit var store: TimeStore

    private val noon = Instant.parse("2026-12-30T12:00:00Z").toEpochMilli()
    private val hour = 3_600_000L

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        store = TimeStore(context)
    }

    /** Draws the widget the way a launcher does. */
    private fun widget(): View = TrackWidget.render(context).apply(context, FrameLayout(context))

    /**
     * Clicks a button in the drawn widget, then delivers the broadcast it sent to the receiver that
     * the manifest declares for it. Robolectric does not do that last step for manifest receivers.
     */
    private fun press(button: Int, drawn: View = widget()) {
        val app = shadowOf(RuntimeEnvironment.getApplication())
        app.clearBroadcastIntents()
        drawn.findViewById<View>(button).performClick()
        shadowOf(Looper.getMainLooper()).idle()
        val sent = app.broadcastIntents.single()
        val receiver = context.packageManager.queryBroadcastReceivers(sent, 0).single().activityInfo.name
        (Class.forName(receiver).getDeclaredConstructor().newInstance() as BroadcastReceiver)
            .onReceive(context, sent)
    }

    @Test
    fun `same button starts and stops`() {
        press(R.id.button_0)
        assertEquals(0, store.running()?.tracker)
        press(R.id.button_0)
        assertNull(store.running())
        assertEquals(listOf(0), store.sessions().map { it.tracker })
    }

    @Test
    fun `second button works on its own and switches from the first`() {
        press(R.id.button_0)
        press(R.id.button_1)
        assertEquals(1, store.running()?.tracker)
        assertEquals(listOf(0), store.sessions().map { it.tracker })
        press(R.id.button_1)
        assertNull(store.running())
        assertEquals(listOf(0, 1), store.sessions().map { it.tracker })
    }

    @Test
    fun `running button shows the elapsed time and the other does not`() {
        val now = System.currentTimeMillis()
        val elapsed = minOf(hour, now - midnight(now)) // A timer never reaches into the day before.
        store.toggle(1, now - elapsed)
        val view = widget()
        val timer = view.findViewById<Chronometer>(R.id.timer_1)
        assertEquals(View.VISIBLE, timer.visibility)
        assertTrue(SystemClock.elapsedRealtime() - timer.base in elapsed..elapsed + 5_000)
        assertEquals(View.GONE, view.findViewById<View>(R.id.timer_0).visibility)
        assertEquals("00:00", view.findViewById<TextView>(R.id.total_0).text.toString())
    }

    @Test
    fun `names appear on the buttons and blank falls back to the default`() {
        store.setNames(listOf("Bakery", "  "))
        val view = widget()
        assertEquals("Bakery", view.findViewById<TextView>(R.id.name_0).text.toString())
        assertEquals("Employer 2", view.findViewById<TextView>(R.id.name_1).text.toString())
    }

    @Test
    fun `switching leaves no gap between sessions`() {
        store.toggle(0, noon)
        store.toggle(1, noon + hour)
        assertEquals(listOf(Session(0, noon, noon + hour)), store.sessions())
        assertEquals(Running(1, noon + hour), store.running())
    }

    @Test
    fun `today counts only time after midnight`() {
        val day = midnight(noon)
        store.toggle(0, day)
        store.toggle(0, day + 2 * hour)
        store.change(store.sessions().single(), Session(0, day - hour, day + 2 * hour)) // Edited by hand.
        store.toggle(0, day + 3 * hour)
        store.toggle(0, day + 4 * hour)
        assertEquals(3 * 3600L, store.todaySeconds(0, day + 5 * hour))
        assertEquals(0L, store.todaySeconds(1, day + 5 * hour))
    }

    @Test
    fun `clock set back never gives a negative session`() {
        store.toggle(0, noon)
        store.toggle(0, noon - hour)
        assertEquals(0, store.sessions().single().let { it.end - it.start })
    }

    @Test
    fun `totals show even if an older version had hidden them`() {
        RuntimeEnvironment.getApplication().getSharedPreferences("tracktime", 0)
            .edit().putBoolean("show_today", false).commit()
        store.toggle(0, System.currentTimeMillis() - 1_000)
        assertTrue(counted(widget(), R.id.total_running_0) in 1..5)
        assertTrue(counted(widget(), R.id.sum_running) in 1..5)
        assertEquals(View.VISIBLE, widget().findViewById<View>(R.id.timer_0).visibility)
        assertEquals(View.VISIBLE, widget().findViewById<View>(R.id.sum_row).visibility)
    }

    @Test
    fun `buttons start with different colors and keep a chosen one`() {
        assertEquals(listOf(ButtonColor.GREEN, ButtonColor.BLUE), listOf(store.color(0), store.color(1)))
        store.setColor(1, ButtonColor.RED)
        assertEquals(listOf(ButtonColor.GREEN, ButtonColor.RED), listOf(store.color(0), store.color(1)))
    }

    @Test
    fun `deleting times stops the timer and keeps the names`() {
        store.setNames(listOf("Bakery", "Shop"))
        store.toggle(0, noon)
        store.toggle(1, noon + hour)
        store.deleteTimes()
        assertNull(store.running())
        assertEquals(emptyList<Session>(), store.sessions())
        assertEquals("Shop", store.name(1))
    }

    @Test
    fun `times saved by version 0_1 still load after the app restarts`() {
        // What Android reads back when the saved text ended with a line break.
        val saved = "0,$noon,${noon + hour}\n    1,$noon,${noon + hour}\n    "
        context.getSharedPreferences("tracktime", Context.MODE_PRIVATE).edit().putString("sessions", saved).commit()
        val old = listOf(Session(0, noon, noon + hour), Session(1, noon, noon + hour))
        assertEquals(old, store.sessions())
        widget()
        store.toggle(0, noon + 2 * hour)
        store.toggle(0, noon + 3 * hour)
        assertEquals(old + Session(0, noon + 2 * hour, noon + 3 * hour), store.sessions())
    }

    @Test
    fun `saved times never end with a line break`() {
        store.toggle(0, noon)
        store.toggle(0, noon + hour)
        val prefs = context.getSharedPreferences("tracktime", Context.MODE_PRIVATE)
        assertEquals("0,$noon,${noon + hour}", prefs.getString("sessions", null))
    }

    @Test
    fun `edit button on the widget opens the app`() {
        widget().findViewById<View>(R.id.open_app).performClick()
        shadowOf(Looper.getMainLooper()).idle()
        val started = shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity
        assertEquals(MainActivity::class.java.name, started.component?.className)
    }

    @Test
    fun `one entry can be changed or deleted without touching the others`() {
        val a = Session(0, noon, noon + hour)
        val b = Session(1, noon + 2 * hour, noon + 3 * hour)
        for (s in listOf(a, b)) {
            store.toggle(s.tracker, s.start)
            store.toggle(s.tracker, s.end)
        }
        val fixed = Session(1, noon, noon + 5_000)
        store.change(a, fixed)
        assertEquals(listOf(fixed, b), store.sessions())
        store.change(b, null)
        assertEquals(listOf(fixed), store.sessions())
        store.change(b, a) // Already gone, so nothing happens.
        assertEquals(listOf(fixed), store.sessions())
    }

    @Test
    fun `running timer can be corrected or discarded`() {
        store.toggle(0, noon)
        store.changeRunning(Running(0, noon), Running(1, noon - hour))
        assertEquals(Running(1, noon - hour), store.running())
        store.changeRunning(Running(0, noon), null) // Out of date, so nothing happens.
        assertEquals(Running(1, noon - hour), store.running())
        store.changeRunning(Running(1, noon - hour), null)
        assertNull(store.running())
        assertEquals(emptyList<Session>(), store.sessions())
    }

    @Test
    fun `duration matches the seconds shown for start and end`() {
        assertEquals(2L, Session(0, 1_900, 3_100).seconds)
    }

    private fun counted(view: View, id: Int): Long {
        val chronometer = view.findViewById<Chronometer>(id)
        assertEquals(View.VISIBLE, chronometer.visibility)
        return (SystemClock.elapsedRealtime() - chronometer.base) / 1000
    }

    @Test
    fun `stopped widget shows a total per employer and the sum`() {
        val day = midnight(System.currentTimeMillis())
        for ((tracker, seconds) in listOf(0 to 40L, 1 to 5L, 0 to 20L)) {
            store.toggle(tracker, day)
            store.toggle(tracker, day + seconds * 1000)
        }
        val view = widget()
        fun text(id: Int) = view.findViewById<TextView>(id).text.toString()
        assertEquals(listOf("01:00", "00:05", "01:05"), listOf(R.id.total_0, R.id.total_1, R.id.sum).map(::text))
        assertEquals("Stopped", text(R.id.stopped_0))
        assertEquals(View.GONE, view.findViewById<View>(R.id.timer_0).visibility)
    }

    @Test
    fun `running widget counts the timer in the totals`() {
        val now = System.currentTimeMillis()
        val day = midnight(now)
        store.toggle(0, day)
        store.toggle(0, day + 60_000)
        store.toggle(1, day)
        store.toggle(1, day + 5_000)
        store.toggle(0, day)
        val sinceMidnight = (now - day) / 1000
        val view = widget()
        assertTrue(counted(view, R.id.timer_0) - sinceMidnight in 0..5)
        assertTrue(counted(view, R.id.total_running_0) - (sinceMidnight + 60) in 0..5)
        assertTrue(counted(view, R.id.sum_running) - (sinceMidnight + 65) in 0..5)
        assertEquals("Now %s", view.findViewById<Chronometer>(R.id.timer_0).format)
        assertEquals("00:05", view.findViewById<TextView>(R.id.total_1).text.toString())
    }

    /** Lays the widget out in a 3x1 cell and returns the box of each view inside it. */
    private fun boxes(vararg ids: Int): List<Rect> {
        val view = widget() as ViewGroup
        fun exactly(size: Int) = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY)
        view.measure(exactly(246), exactly(84))
        view.layout(0, 0, 246, 84)
        return ids.map { id ->
            val child = view.findViewById<View>(id)
            assertEquals(View.VISIBLE, child.visibility)
            Rect(0, 0, child.width, child.height).also { view.offsetDescendantRectToMyCoords(child, it) }
        }
    }

    @Test
    fun `totals and sum are on one line, running or not`() {
        val stopped = boxes(R.id.total_0, R.id.total_1, R.id.sum)
        assertEquals(1, stopped.map { it.top to it.bottom }.toSet().size)
        store.toggle(0)
        val running = boxes(R.id.total_running_0, R.id.total_1, R.id.sum_running)
        assertEquals(stopped.map { it.top to it.bottom }, running.map { it.top to it.bottom })
    }

    @Test
    fun `starting or stopping a timer moves no name, total or sum`() {
        val stopped = boxes(R.id.name_0, R.id.name_1, R.id.total_0, R.id.total_1, R.id.sum)
        store.toggle(0)
        val first = boxes(R.id.name_0, R.id.name_1, R.id.total_running_0, R.id.total_1, R.id.sum_running)
        assertEquals(stopped, first)
        store.toggle(1)
        val second = boxes(R.id.name_0, R.id.name_1, R.id.total_0, R.id.total_running_1, R.id.sum_running)
        assertEquals(stopped, second)
    }

    @Test
    fun `names, times, totals and the sum are always centered`() {
        val columns = listOf(
            R.id.button_0 to listOf(R.id.name_0, R.id.total_0, R.id.total_running_0, R.id.timer_0, R.id.stopped_0),
            R.id.button_1 to listOf(R.id.name_1, R.id.total_1, R.id.total_running_1, R.id.timer_1, R.id.stopped_1),
            R.id.open_app to listOf(R.id.sum, R.id.sum_running, R.id.sum_label),
        )
        fun check() {
            val view = widget()
            for ((column, ids) in columns) for (id in ids) {
                val text = view.findViewById<TextView>(id)
                if (text.visibility != View.VISIBLE) continue
                assertEquals(Gravity.CENTER, text.gravity)
                val (outer, inner) = boxes(column, id)
                assertEquals(outer.exactCenterX(), inner.exactCenterX())
                // Blanks around a time would push it aside, above all when it reaches one hour.
                assertEquals(text.text.trim().toString(), text.text.toString())
                if (text is Chronometer) assertTrue(text.format in listOf(null, "Now %s"))
            }
        }
        check()
        store.toggle(0)
        check()
        store.toggle(1)
        check()
    }

    @Test
    fun `widget follows the light and the dark theme`() {
        val (light, dark) = listOf(Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES).map { night ->
            val config = Configuration(context.resources.configuration)
            config.uiMode = config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or night
            context.createConfigurationContext(config)
        }
        /** The brightness of the card and of its text. */
        fun brightness(drawn: Context, shown: Context): Pair<Float, Float> {
            val view = TrackWidget.render(drawn).apply(shown, FrameLayout(shown))
            val card = (view.background as GradientDrawable).color!!.defaultColor
            return Color.luminance(card) to Color.luminance(view.findViewById<TextView>(R.id.total_0).currentTextColor)
        }
        // From Android 12 on, the theme can also change while the widget is not drawn again.
        val drawnInEither = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        for (drawn in if (drawnInEither) listOf(light, dark) else listOf(light)) {
            val (card, text) = brightness(drawn, light)
            assertTrue(card > 0.5 && text < 0.05)
        }
        for (drawn in if (drawnInEither) listOf(light, dark) else listOf(dark)) {
            val (card, text) = brightness(drawn, dark)
            assertTrue(card < 0.05 && text > 0.5)
        }
    }

    @Test
    fun `a total is written the same way stopped and running`() {
        for (seconds in listOf(0L, 59L, 2_710L, 3_599L, 3_600L, 11_560L)) {
            val chronometer = Chronometer(context)
            chronometer.base = SystemClock.elapsedRealtime() - seconds * 1000
            assertEquals(chronometer.text.toString(), formatDuration(seconds))
        }
    }

    private val lastNight = midnight(System.currentTimeMillis())
    private val overnight = Session(0, lastNight - hour, lastNight)

    @Test
    fun `timer left running stops at midnight when the widget refreshes`() {
        store.toggle(0, lastNight - hour)
        TrackWidget.refresh(context)
        assertNull(store.running())
        assertEquals(listOf(overnight), store.sessions())
        assertEquals("00:00", widget().findViewById<TextView>(R.id.total_0).text.toString())
    }

    @Test
    fun `timer left running for days still stops at its first midnight`() {
        store.toggle(0, midnight(noon) - hour)
        assertEquals(0, store.stopAtMidnight(noon + 72 * hour))
        assertEquals(listOf(Session(0, midnight(noon) - hour, midnight(noon))), store.sessions())
    }

    @Test
    fun `timer keeps running until midnight`() {
        val nextMidnight = midnight(noon, daysAhead = 1)
        store.toggle(0, noon)
        assertNull(store.stopAtMidnight(nextMidnight - 1))
        assertEquals(Running(0, noon), store.running())
        assertEquals(0, store.stopAtMidnight(nextMidnight))
        assertNull(store.running())
    }

    @Test
    fun `pressing the button of an overnight timer only stops it`() {
        val stale = widget() // Drawn before midnight.
        store.toggle(0, lastNight - hour)
        press(R.id.button_0, stale)
        assertNull(store.running())
        assertEquals(listOf(overnight), store.sessions())
    }

    @Test
    fun `pressing the other button after midnight starts it`() {
        store.toggle(0, lastNight - hour)
        store.toggle(1, lastNight + 1_000)
        assertEquals(Running(1, lastNight + 1_000), store.running())
        assertEquals(listOf(overnight), store.sessions())
    }

    @Test
    fun `pressing the same button after a midnight stop starts a new timer`() {
        store.toggle(0, lastNight - hour)
        press(R.id.button_0, widget().also { TrackWidget.refresh(context) })
        assertEquals(0, store.running()?.tracker)
        assertTrue(store.running()!!.start > lastNight)
        assertEquals(listOf(overnight), store.sessions())
    }

    @Test
    fun `widget refreshes at the next midnight`() {
        TrackWidget.refresh(context)
        val alarm = shadowOf(context.getSystemService(AlarmManager::class.java)).peekNextScheduledAlarm()!!
        assertEquals(midnight(System.currentTimeMillis(), daysAhead = 1), alarm.triggerAtMs)
    }

    @Test
    fun `durations show seconds`() {
        assertEquals("3:05:09", formatDuration(3 * 3600 + 5 * 60 + 9))
        assertEquals("00:07", formatDuration(7))
    }
}
