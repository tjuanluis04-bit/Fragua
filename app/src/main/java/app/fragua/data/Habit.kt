package app.fragua.data

import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * Una "forja": un hábito ligado a una app que se abre a una hora fija.
 * Solo lógica pura (sin Android) para poder probarla en la JVM.
 */
data class Habit(
    val id: String,
    val name: String,
    val packageName: String,
    val appLabel: String,
    val hour: Int,
    val minute: Int,
    /** Días de la semana en formato ISO: 1 = lunes … 7 = domingo. */
    val days: Set<Int>,
    val enabled: Boolean = true,
    val note: String = "",
    val icon: String = "flame",
    /** Fechas ISO (yyyy-MM-dd) en las que se forjó. */
    val done: Set<String> = emptySet(),
) {
    val timeLabel: String
        get() = hour.toString().padStart(2, '0') + ":" + minute.toString().padStart(2, '0')

    fun isScheduledOn(date: LocalDate): Boolean = date.dayOfWeek.value in days

    fun isDoneOn(date: LocalDate): Boolean = date.toString() in done

    fun withDone(date: LocalDate, value: Boolean): Habit {
        val key = date.toString()
        val cutoff = date.minusDays(800).toString()
        val next = if (value) done + key else done - key
        return copy(done = next.filter { it >= cutoff }.toSet())
    }

    /** Próxima vez que toca, estrictamente después de [from]. */
    fun nextTrigger(from: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? {
        if (days.isEmpty()) return null
        for (offset in 0L..7L) {
            val date = from.toLocalDate().plusDays(offset)
            if (!isScheduledOn(date)) continue
            val candidate = date.atTime(hour, minute).atZone(from.zone)
            if (candidate.isAfter(from)) return candidate
        }
        return null
    }

    /** Como [nextTrigger], pero saltando los días que ya están forjados. */
    fun nextPending(from: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? {
        if (!enabled) return null
        var cursor = from
        repeat(8) {
            val t = nextTrigger(cursor) ?: return null
            if (!isDoneOn(t.toLocalDate())) return t
            cursor = t
        }
        return null
    }

    /**
     * Días programados seguidos en los que se forjó. Los días en que no toca no
     * rompen la racha. Si hoy toca y aún no está hecho, la racha de ayer sigue viva.
     */
    fun streak(today: LocalDate = LocalDate.now()): Int {
        if (days.isEmpty()) return 0
        var day = today
        if (isScheduledOn(day) && !isDoneOn(day)) day = day.minusDays(1)
        var count = 0
        var guard = 0
        while (guard++ < 800) {
            if (isScheduledOn(day)) {
                if (isDoneOn(day)) count++ else break
            }
            day = day.minusDays(1)
        }
        return count
    }
}

const val ALL_DAYS = 0b1111111
const val WEEKDAYS = 0b0011111
const val WEEKEND = 0b1100000

/** Días ISO (1..7) → máscara de bits (bit 0 = lunes). */
fun maskOf(days: Set<Int>): Int = days.fold(0) { m, d -> m or (1 shl (d - 1)) }

/** Máscara de bits → días ISO (1..7). */
fun daysOf(mask: Int): Set<Int> = (1..7).filter { (mask and (1 shl (it - 1))) != 0 }.toSet()
