package app.fragua.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.fragua.R
import app.fragua.data.ALL_DAYS
import app.fragua.data.Habit
import app.fragua.data.WEEKDAYS
import app.fragua.data.WEEKEND
import app.fragua.data.daysOf
import app.fragua.data.maskOf

/** Ideas de partida: rellenan el nombre y el icono. */
private val Ideas = listOf(
    "Leer 10 minutos" to "book",
    "Practicar idiomas" to "globe",
    "Meditar" to "lotus",
    "Entrenar" to "dumbbell",
    "Escribir" to "pen",
    "Programar" to "code",
    "Tocar música" to "music",
    "Beber agua" to "drop",
    "Dormir a tiempo" to "moon",
)

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
    )
}

/**
 * [habit] == null → forja nueva (se guarda con [newId]).
 * "Probar en 10 s" guarda y dispara la forja por el mismo camino que una alarma real.
 */
@Composable
fun EditorScreen(
    habit: Habit?,
    newId: String,
    onBack: () -> Unit,
    onSave: (Habit) -> Unit,
    onTest: (Habit) -> Unit,
    onDelete: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val t = MaterialTheme.typography

    var name by rememberSaveable { mutableStateOf(habit?.name ?: "") }
    var pkg by rememberSaveable { mutableStateOf(habit?.packageName ?: "") }
    var appLabel by rememberSaveable { mutableStateOf(habit?.appLabel ?: "") }
    var hour by rememberSaveable { mutableIntStateOf(habit?.hour ?: 7) }
    var minute by rememberSaveable { mutableIntStateOf(habit?.minute ?: 0) }
    var mask by rememberSaveable { mutableIntStateOf(habit?.let { maskOf(it.days) } ?: ALL_DAYS) }
    var note by rememberSaveable { mutableStateOf(habit?.note ?: "") }
    var icon by rememberSaveable { mutableStateOf(habit?.icon ?: "flame") }
    var active by rememberSaveable { mutableStateOf(habit?.enabled ?: true) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var timeOpen by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    val missing = buildList<String> {
        if (name.isBlank()) add("el nombre")
        if (pkg.isEmpty()) add("la app")
        if (mask == 0) add("algún día")
    }
    val valid = missing.isEmpty()

    val build: () -> Habit = {
        Habit(
            id = habit?.id ?: newId,
            name = name.trim(),
            packageName = pkg,
            appLabel = appLabel,
            hour = hour,
            minute = minute,
            days = daysOf(mask),
            enabled = active,
            note = note.trim(),
            icon = icon,
            done = habit?.done ?: emptySet(),
        )
    }

    BackHandler(enabled = picking) { picking = false }

    if (picking) {
        AppPickerScreen(
            onBack = { picking = false },
            onPick = { app ->
                pkg = app.packageName
                appLabel = app.label
                picking = false
            },
        )
    } else {
        Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_back), contentDescription = "Volver", tint = c.onSurface)
                }
                Text(
                    if (habit == null) "Nueva forja" else "Editar forja",
                    style = t.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                if (habit != null) {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(painterResource(R.drawable.ic_trash), contentDescription = "Borrar forja", tint = c.onSurfaceVariant)
                    }
                }
            }

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("¿Qué quieres forjar?") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Ideas.forEach { (label, key) ->
                        Pill(label, selected = name == label, onClick = {
                            name = label
                            icon = key
                        })
                    }
                }

                FieldLabel("Icono")
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HabitIcons.all.forEach { hi ->
                        IconTile(hi.res, hi.label, selected = hi.key == icon, onClick = { icon = hi.key })
                    }
                }

                FieldLabel("App que se abre")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.surfaceVariant)
                        .clickable { picking = true }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (pkg.isNotEmpty()) {
                        AppIcon(pkg, 40.dp)
                    } else {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(c.outlineVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_plus),
                                contentDescription = null,
                                tint = c.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (pkg.isEmpty()) "Elegir app" else appLabel, style = t.titleMedium)
                        Text(
                            if (pkg.isEmpty()) "La que se abrirá a tu hora" else "Toca para cambiarla",
                            style = t.bodySmall,
                            color = c.onSurfaceVariant,
                        )
                    }
                    Icon(
                        painterResource(R.drawable.ic_chevron),
                        contentDescription = null,
                        tint = c.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }

                FieldLabel("Hora")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.surfaceVariant)
                        .clickable { timeOpen = true }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_clock),
                        contentDescription = null,
                        tint = c.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(timeText(hour, minute), style = t.displaySmall, color = c.primary)
                    Spacer(Modifier.weight(1f))
                    Text("Cambiar", style = t.labelLarge, color = c.onSurfaceVariant)
                }

                FieldLabel("Días")
                DayChips(mask = mask, onChange = { mask = it })
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("Todos", selected = mask == ALL_DAYS, onClick = { mask = ALL_DAYS })
                    Pill("Entre semana", selected = mask == WEEKDAYS, onClick = { mask = WEEKDAYS })
                    Pill("Fin de semana", selected = mask == WEEKEND, onClick = { mask = WEEKEND })
                }

                FieldLabel("Tu motivo (opcional)")
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Lo que verás en el aviso") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )

                if (habit != null) {
                    Row(Modifier.fillMaxWidth().padding(top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Forja activa", style = t.titleSmall)
                            Text(
                                "En pausa no se abre ni te avisa.",
                                style = t.bodySmall,
                                color = c.onSurfaceVariant,
                            )
                        }
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                if (!valid) {
                    Text(
                        "Falta ${missing.joinToString(", ")}.",
                        style = t.bodySmall,
                        color = c.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                Button(
                    onClick = { onSave(build()) },
                    enabled = valid,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Guardar forja", style = t.labelLarge)
                }
                if (valid) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onTest(build()) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(painterResource(R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Probar en 10 s", style = t.labelLarge)
                    }
                }
            }
        }

        if (timeOpen) {
            TimeDialog(
                hour = hour,
                minute = minute,
                onDismiss = { timeOpen = false },
                onConfirm = { h, m ->
                    hour = h
                    minute = m
                    timeOpen = false
                },
            )
        }

        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { confirmDelete = false },
                title = { Text("¿Borrar esta forja?") },
                text = { Text("Se pierde también su racha.") },
                confirmButton = {
                    TextButton(onClick = {
                        confirmDelete = false
                        onDelete()
                    }) { Text("Borrar", color = c.error) }
                },
                dismissButton = {
                    TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
                },
            )
        }
    }
}
