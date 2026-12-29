package com.ruangkerja.companion.util

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

object DateUtils {
    val userZoneId: ZoneId = ZoneId.of("Asia/Jakarta")

    var clock: Clock = Clock.systemUTC()

    private val ID_LOCALE = Locale("id", "ID")
    private val DISPLAY_SHORT = DateTimeFormatter.ofPattern("d MMM yyyy", ID_LOCALE)
    private val DISPLAY_LONG = DateTimeFormatter.ofPattern("d MMMM yyyy", ID_LOCALE)
    private val DISPLAY_WITH_DAY = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", ID_LOCALE)

    fun currentInstant(): Instant = Instant.now(clock)
    fun currentZoned(): ZonedDateTime = ZonedDateTime.now(clock.withZone(userZoneId))
    fun currentDate(): LocalDate = currentZoned().toLocalDate()

    fun parseDeadline(deadline: String): LocalDate? =
        if (deadline.isBlank()) null else try { LocalDate.parse(deadline) } catch (_: DateTimeParseException) { null }

    fun formatDeadlineDisplay(deadline: String): String = parseDeadline(deadline)?.format(DISPLAY_SHORT) ?: deadline

    fun deadlineToUtcMillis(deadline: String): Long? =
        parseDeadline(deadline)?.atStartOfDay(ZoneId.of("UTC"))?.toInstant()?.toEpochMilli()

    fun utcMillisToDeadline(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate().toString()

    fun deadlineZoned(deadline: String, hour: Int = 9, minute: Int = 0): ZonedDateTime? =
        parseDeadline(deadline)?.atTime(hour, minute)?.atZone(userZoneId)

    fun deadlineMomentMillis(deadline: String, hour: Int = 9, minute: Int = 0): Long? =
        deadlineZoned(deadline, hour, minute)?.toInstant()?.toEpochMilli()

    fun parseTime(time: String): Pair<Int, Int> {
        val h = time.substringBefore(':', "").toIntOrNull()
        val m = time.substringAfter(':', "").toIntOrNull()
        return if (h != null && m != null && h in 0..23 && m in 0..59) h to m else 9 to 0
    }

    fun taskDue(deadline: String, time: String): ZonedDateTime? {
        val (h, m) = parseTime(time)
        return deadlineZoned(deadline, h, m)
    }

    fun formatDateWithDay(deadline: String): String = parseDeadline(deadline)?.format(DISPLAY_WITH_DAY) ?: deadline

    fun formatTaskDeadline(deadline: String, time: String): String =
        formatDeadlineDisplay(deadline) + if (time.isBlank()) "" else " · $time"

    fun isDeadlineOverdue(deadline: String, time: String = ""): Boolean {
        val due = taskDue(deadline, time)?.toInstant() ?: return false
        return due.isBefore(currentInstant())
    }

    fun todayDateString(): String = currentDate().toString()

    fun nextOccurrenceMillis(hour: Int, minute: Int): Long {
        var target = currentZoned().withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!target.toInstant().isAfter(currentInstant())) target = target.plusDays(1)
        return target.toInstant().toEpochMilli()
    }

    fun formatDisplayDate(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().format(DISPLAY_SHORT)

    fun formatDisplayDateLong(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().format(DISPLAY_LONG)

    fun relativeTime(millis: Long): String {
        val diffMin = (currentInstant().toEpochMilli() - millis) / 60000
        return when {
            diffMin < 1 -> "barusan"
            diffMin < 60 -> "$diffMin menit lalu"
            diffMin < 1440 -> "${diffMin / 60} jam lalu"
            else -> "${diffMin / 1440} hari lalu"
        }
    }
}
