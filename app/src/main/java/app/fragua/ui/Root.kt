package app.fragua.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import app.fragua.data.HabitStore
import app.fragua.system.Scheduler
import app.fragua.system.readSetup
import java.time.LocalDate
import java.util.UUID

private const val ROUTE_HOME = "home"
private const val ROUTE_NEW = "new"
private const val ROUTE_EDIT = "edit:"

@Composable
fun FraguaRoot(
    refresh: Int,
    onAskNotifications: () -> Unit,
    onAskOverlay: () -> Unit,
    onAskExact: () -> Unit,
    onAskBattery: () -> Unit,
) {
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val store = remember { HabitStore.get(ctx) }
    val habits by store.habits.collectAsState()
    val setup = remember(refresh) { readSetup(ctx) }

    var route by rememberSaveable { mutableStateOf(ROUTE_HOME) }
    // Id estable para una forja nueva mientras el editor está abierto.
    val draftId = rememberSaveable(route) { UUID.randomUUID().toString() }

    BackHandler(enabled = route != ROUTE_HOME) { route = ROUTE_HOME }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (route == ROUTE_HOME) {
            HomeScreen(
                habits = habits,
                setup = setup,
                onNew = { route = ROUTE_NEW },
                onEdit = { h -> route = ROUTE_EDIT + h.id },
                onToggleDone = { h ->
                    val today = LocalDate.now()
                    store.setDone(h.id, today, !h.isDoneOn(today))
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onAskNotifications = onAskNotifications,
                onAskExact = onAskExact,
                onAskOverlay = onAskOverlay,
                onAskBattery = onAskBattery,
            )
        } else {
            val editing = if (route.startsWith(ROUTE_EDIT)) {
                val id = route.removePrefix(ROUTE_EDIT)
                habits.firstOrNull { it.id == id }
            } else {
                null
            }
            EditorScreen(
                habit = editing,
                newId = draftId,
                onBack = { route = ROUTE_HOME },
                onSave = { h ->
                    store.upsert(h)
                    route = ROUTE_HOME
                },
                onTest = { h ->
                    store.upsert(h)
                    Scheduler.test(ctx, h)
                    Toast.makeText(ctx, "Prueba en 10 s. Bloquea el móvil o sal de Fragua.", Toast.LENGTH_LONG).show()
                    route = ROUTE_HOME
                },
                onDelete = {
                    editing?.let { store.delete(it.id) }
                    route = ROUTE_HOME
                },
            )
        }
    }
}
