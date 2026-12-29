package app.fragua.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.fragua.R
import app.fragua.data.Habit
import app.fragua.system.SetupState
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZonedDateTime

@Composable
fun HomeScreen(
    habits: List<Habit>,
    setup: SetupState,
    onNew: () -> Unit,
    onEdit: (Habit) -> Unit,
    onToggleDone: (Habit) -> Unit,
    onAskNotifications: () -> Unit,
    onAskExact: () -> Unit,
    onAskOverlay: () -> Unit,
    onAskBattery: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val t = MaterialTheme.typography

    // Reloj propio: la cuenta atrás y el día se mantienen al día con la app abierta.
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = ZonedDateTime.now()
        }
    }
    val today = now.toLocalDate()

    val sorted = remember(habits) {
        habits.sortedWith(compareBy<Habit>({ it.hour }, { it.minute }, { it.name.lowercase() }))
    }
    val dueToday = habits.filter { it.enabled && it.isScheduledOn(today) }
    val doneToday = dueToday.count { it.isDoneOn(today) }
    val next = habits
        .mapNotNull { h -> h.nextPending(now)?.let { at -> h to at } }
        .minByOrNull { it.second.toInstant() }

    Scaffold(
        containerColor = c.background,
        floatingActionButton = {
            if (habits.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onNew,
                    containerColor = c.primary,
                    contentColor = c.onPrimary,
                    shape = RoundedCornerShape(18.dp),
                    icon = { Icon(painterResource(R.drawable.ic_plus), contentDescription = null, modifier = Modifier.size(22.dp)) },
                    text = { Text("Nueva forja", style = t.labelLarge) },
                )
            }
        },
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = inner.calculateTopPadding() + 12.dp,
                bottom = inner.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "hero") {
                Hero(next = next, hasHabits = habits.isNotEmpty(), now = now)
            }

            if (habits.isEmpty()) {
                item(key = "first") {
                    Button(
                        onClick = onNew,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(painterResource(R.drawable.ic_plus), contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Crear la primera forja", style = t.labelLarge)
                    }
                }
            } else {
                item(key = "today") {
                    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        if (dueToday.isNotEmpty()) {
                            SegmentBar(total = dueToday.size, done = doneToday)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "$doneToday de ${dueToday.size} forjadas hoy",
                                style = t.bodyMedium,
                                color = c.onSurfaceVariant,
                            )
                        } else {
                            Text("Hoy no toca forjar.", style = t.bodyMedium, color = c.onSurfaceVariant)
                        }
                    }
                }
            }

            if (!setup.allGood) {
                item(key = "setup") {
                    SetupCard(
                        setup = setup,
                        onNotifications = onAskNotifications,
                        onExact = onAskExact,
                        onOverlay = onAskOverlay,
                        onBattery = onAskBattery,
                    )
                }
            }

            items(sorted, key = { it.id }) { habit ->
                HabitCard(
                    habit = habit,
                    today = today,
                    onClick = { onEdit(habit) },
                    onToggleDone = { onToggleDone(habit) },
                )
            }
        }
    }
}

/** Lo primero que se ve: a qué hora se abre la próxima app. */
@Composable
private fun Hero(next: Pair<Habit, ZonedDateTime>?, hasHabits: Boolean, now: ZonedDateTime) {
    val c = MaterialTheme.colorScheme
    val t = MaterialTheme.typography
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_anvil),
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Fragua", style = t.headlineSmall)
            Spacer(Modifier.weight(1f))
            Text(longDate(now.toLocalDate()), style = t.bodyMedium, color = c.onSurfaceVariant)
        }
        Spacer(Modifier.height(24.dp))

        if (next != null) {
            val (habit, at) = next
            Row(verticalAlignment = Alignment.Bottom) {
                Text(habit.timeLabel, style = t.displayLarge, color = c.primary)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.padding(bottom = 12.dp)) {
                    Text(dayWord(at.toLocalDate(), now.toLocalDate()), style = t.titleMedium)
                    val left = countdown(now, at)
                    if (left.isNotEmpty()) {
                        Text(left, style = t.bodyMedium, color = c.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(HabitIcons.res(habit.icon)),
                    contentDescription = null,
                    tint = c.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(habit.name, style = t.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(habit.packageName, 20.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Abre ${habit.appLabel.ifBlank { habit.packageName }}",
                    style = t.bodyMedium,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Text(if (hasHabits) "Todo en pausa" else "La fragua está apagada", style = t.headlineLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                if (hasHabits) {
                    "Activa una forja para que vuelva a abrirse a su hora."
                } else {
                    "Elige una app y una hora. Fragua la abrirá por ti cada día."
                },
                style = t.bodyLarge,
                color = c.onSurfaceVariant,
            )
        }
    }
}

private data class SetupRow(
    @DrawableRes val icon: Int,
    val title: String,
    val sub: String,
    val onClick: () -> Unit,
)

/** Solo muestra lo que falta; desaparece cuando todo está concedido. */
@Composable
private fun SetupCard(
    setup: SetupState,
    onNotifications: () -> Unit,
    onExact: () -> Unit,
    onOverlay: () -> Unit,
    onBattery: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val t = MaterialTheme.typography
    val shape = RoundedCornerShape(20.dp)
    val rows = buildList<SetupRow> {
        if (!setup.notifications) add(SetupRow(R.drawable.ic_bell, "Notificaciones", "El aviso de cada forja.", onNotifications))
        if (!setup.exactAlarms) add(SetupRow(R.drawable.ic_alarm, "Alarmas exactas", "Para que salten a la hora en punto.", onExact))
        if (!setup.overlay) add(SetupRow(R.drawable.ic_layers, "Mostrar sobre otras apps", "Abre la app sola, sin tocar el aviso.", onOverlay))
        if (!setup.battery) add(SetupRow(R.drawable.ic_battery, "Batería sin restricciones", "Evita que el sistema duerma a Fragua.", onBattery))
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surfaceVariant)
            .border(1.dp, c.primary.copy(alpha = 0.55f), shape)
            .padding(start = 18.dp, end = 10.dp, top = 18.dp, bottom = 10.dp),
    ) {
        Text("Prepara la fragua", style = t.titleMedium)
        Text(
            "Activa esto para que cada forja se abra a su hora.",
            style = t.bodyMedium,
            color = c.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
        )
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(row.icon), contentDescription = null, tint = c.primary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(row.title, style = t.titleSmall)
                    Text(row.sub, style = t.bodySmall, color = c.onSurfaceVariant)
                }
                TextButton(onClick = row.onClick) { Text("Activar") }
            }
        }
    }
}

@Composable
private fun HabitCard(habit: Habit, today: LocalDate, onClick: () -> Unit, onToggleDone: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val t = MaterialTheme.typography
    val shape = RoundedCornerShape(20.dp)
    val doneToday = habit.isDoneOn(today)
    val dueToday = habit.enabled && habit.isScheduledOn(today)

    Column(
        Modifier
            .fillMaxWidth()
            .alpha(if (habit.enabled) 1f else 0.6f)
            .clip(shape)
            .background(c.surfaceVariant)
            .border(if (doneToday) 1.5.dp else 1.dp, if (doneToday) c.primary else c.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        habit.timeLabel,
                        style = t.displaySmall,
                        color = if (habit.enabled) c.primary else c.onSurfaceVariant,
                    )
                    if (!habit.enabled) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "En pausa",
                            style = t.labelMedium,
                            color = c.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(HabitIcons.res(habit.icon)),
                        contentDescription = null,
                        tint = c.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(habit.name, style = t.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(habit.packageName, 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        habit.appLabel.ifBlank { habit.packageName },
                        style = t.bodySmall,
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            CheckButton(done = doneToday, enabled = dueToday, name = habit.name, onToggle = onToggleDone)
        }
        Spacer(Modifier.height(16.dp))
        TemperMeter(habit.streak(today))
        Spacer(Modifier.height(14.dp))
        WeekStrip(habit, today)
    }
}

/** Marcar la forja de hoy a mano. Hoy no toca → luna, sin acción. */
@Composable
private fun CheckButton(done: Boolean, enabled: Boolean, name: String, onToggle: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (done) c.primary else Color.Transparent, label = "check")
    val ring = when {
        done -> c.primary
        enabled -> c.outline
        else -> c.outlineVariant
    }
    Box(
        Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(fill)
            .border(1.5.dp, ring, CircleShape)
            .toggleable(value = done, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = if (enabled) "Marcar $name como forjado hoy" else "$name no toca hoy" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(if (enabled || done) R.drawable.ic_check else R.drawable.ic_moon),
            contentDescription = null,
            tint = when {
                done -> c.onPrimary
                enabled -> c.onSurfaceVariant
                else -> c.outline
            },
            modifier = Modifier.size(26.dp),
        )
    }
}

/** Lunes a domingo de esta semana: forjado, pendiente, fallado o descanso. */
@Composable
private fun WeekStrip(habit: Habit, today: LocalDate) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(7.dp)
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in 0..6) {
            val date = monday.plusDays(i.toLong())
            val scheduled = habit.isScheduledOn(date)
            val done = habit.isDoneOn(date)
            val missed = scheduled && !done && date.isBefore(today)
            val mark = when {
                done -> Modifier.background(c.primary)
                missed -> Modifier.background(c.outlineVariant)
                scheduled && date == today -> Modifier.border(1.5.dp, c.primary, shape)
                scheduled -> Modifier.border(1.dp, c.outline, shape)
                else -> Modifier
            }
            Box(
                Modifier.weight(1f).height(28.dp).clip(shape).then(mark),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    DAY_LETTERS[i],
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        done -> c.onPrimary
                        scheduled -> c.onSurface
                        else -> c.outline
                    },
                )
            }
        }
    }
}
