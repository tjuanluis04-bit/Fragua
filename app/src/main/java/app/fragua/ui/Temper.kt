package app.fragua.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * La idea de la app: forjar es calentar y golpear; templar es lo que vuelve duro al acero.
 * El acero que se templa pasa por colores reales (paja → bronce → púrpura → azul).
 * Cada hábito sube por esa escala con su racha; a los 21 días está templado.
 */
data class TemperStage(val name: String, val color: Color, val fromDays: Int)

object Temper {
    const val FULL_DAYS = 21

    val stages: List<TemperStage> = listOf(
        TemperStage("Hierro frío", Color(0xFF8A93A0), 0),
        TemperStage("Al rojo", Color(0xFFE4572E), 1),
        TemperStage("Paja", Color(0xFFE9C46A), 3),
        TemperStage("Bronce", Color(0xFFC98B4A), 7),
        TemperStage("Púrpura", Color(0xFF9B6BC9), 14),
        TemperStage("Azul templado", Color(0xFF4C8DF0), 21),
    )

    fun stageFor(streak: Int): TemperStage = stages.last { streak >= it.fromDays }
}

/** Barra con la escala completa de colores; solo se ve la parte ya alcanzada. */
@Composable
fun TemperBar(streak: Int, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.outlineVariant
    val target = streak.coerceIn(0, Temper.FULL_DAYS).toFloat() / Temper.FULL_DAYS
    val fraction by animateFloatAsState(targetValue = target, animationSpec = tween(700), label = "temple")
    val colors = remember { Temper.stages.map { it.color } }

    Canvas(modifier.fillMaxWidth().height(8.dp)) {
        val radius = CornerRadius(size.height / 2f)
        drawRoundRect(color = track, cornerRadius = radius)
        val filled = size.width * fraction
        if (filled > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(colors = colors, startX = 0f, endX = size.width),
                size = Size(maxOf(filled, size.height), size.height),
                cornerRadius = radius,
            )
        }
    }
}

@Composable
fun TemperMeter(streak: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val t = MaterialTheme.typography
    val stage = Temper.stageFor(streak)
    val days = if (streak == 0) "sin racha" else daysLabel(streak)

    Column(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "Temple: ${stage.name}, $days" },
    ) {
        TemperBar(streak)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // El color solo marca la etapa; el nombre y los días llevan el texto (contraste).
            Box(Modifier.size(9.dp).clip(RoundedCornerShape(2.dp)).background(stage.color))
            Spacer(Modifier.width(8.dp))
            Text(stage.name, style = t.labelMedium, color = c.onSurface)
            Spacer(Modifier.weight(1f))
            Text(days, style = t.labelMedium, color = c.onSurfaceVariant)
        }
    }
}
