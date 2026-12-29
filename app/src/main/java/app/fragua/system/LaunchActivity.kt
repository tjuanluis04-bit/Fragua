package app.fragua.system

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import app.fragua.data.HabitStore
import java.time.LocalDate

/** Sin interfaz: se abre desde el aviso (o directo), abre la app destino y se cierra. */
class LaunchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val store = HabitStore.get(this)
        val test = intent.getBooleanExtra(Scheduler.EXTRA_TEST, false)
        val habit = intent.getStringExtra(Scheduler.EXTRA_ID)
            ?.let { id -> store.habits.value.firstOrNull { it.id == id } }

        if (habit != null) {
            Launcher.dismiss(this, habit)
            if (Launcher.openTarget(this, habit)) {
                // Una prueba no cuenta: si no, hoy ya no sonaría a su hora.
                if (!test) store.setDone(habit.id, LocalDate.now(), true)
            } else {
                Toast.makeText(
                    this,
                    "No encuentro ${habit.appLabel}. Elige otra app en Fragua.",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
        finish()
    }
}
