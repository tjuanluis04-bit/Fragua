package app.fragua.ui

import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val ES: Locale = Locale.forLanguageTag("es")

val DAY_LETTERS: List<String> = listOf("L", "M", "X", "J", "V", "S", "D")
val DAY_NAMES: List<String> =
    listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")

fun pad2(n: Int): String = n.toString().padStart(2, '0')

fun timeText(hour: Int, minute: Int): String = pad2(hour) + ":" + pad2(minute)

fun daysLabel(n: Int): String = if (n == 1) "1 día" else "$n días"

fun longDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES)).replaceFirstChar { it.uppercase() }

/** "hoy", "mañana" o el nombre del día. */
fun dayWord(at: LocalDate, today: LocalDate): String = when (at) {
    today -> "hoy"
    today.plusDays(1) -> "mañana"
    else -> at.dayOfWeek.getDisplayName(TextStyle.FULL, ES)
}

/** "en 25 min", "en 3 h 20 min"; vacío si falta más de un día. */
fun countdown(from: ZonedDateTime, to: ZonedDateTime): String {
    val mins = Duration.between(from, to).toMinutes()
    return when {
        mins < 1 -> "ahora"
        mins < 60 -> "en $mins min"
        mins < 24 * 60 -> "en ${mins / 60} h ${mins % 60} min"
        else -> ""
    }
}
