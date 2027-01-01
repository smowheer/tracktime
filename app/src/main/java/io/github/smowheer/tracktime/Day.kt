package io.github.smowheer.tracktime

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Everything tracked on one day, newest first, and never nothing. [running] is the timer if it was started that day. */
class Day(val date: LocalDate, val sessions: List<Session>, val running: Running?) {
    /** Worked seconds of [tracker], up to [now] if its timer runs. */
    fun seconds(tracker: Int, now: Long): Long =
        blocks(now).filter { it.tracker == tracker }.sumOf { it.seconds }

    /** Seconds between the first start and the last stop in which no timer ran. */
    fun breakSeconds(now: Long): Long {
        val blocks = blocks(now).sortedBy { it.start }
        var breaks = 0L
        var workedUntil = blocks.first().start / 1000
        for (block in blocks) {
            breaks += maxOf(0, block.start / 1000 - workedUntil)
            // Edited entries can overlap, so a block may end before an earlier one does.
            workedUntil = maxOf(workedUntil, block.end / 1000)
        }
        return breaks
    }

    private fun blocks(now: Long): List<Session> =
        if (running == null) sessions
        else sessions + Session(running.tracker, running.start, maxOf(now, running.start))
}

/** Groups the tracked times by the day they started, newest first. */
fun days(sessions: List<Session>, running: Running?, zone: ZoneId = ZoneId.systemDefault()): List<Day> {
    fun date(millis: Long) = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val byDate = sessions.sortedByDescending { it.start }.groupBy { date(it.start) }
    val runningDate = running?.let { date(it.start) }
    return (byDate.keys + listOfNotNull(runningDate)).sortedDescending().map {
        Day(it, byDate[it].orEmpty(), running.takeIf { _ -> it == runningDate })
    }
}
