package app.fragua.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.fragua.data.HabitStore
import java.time.LocalDate
import java.time.ZonedDateTime

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(Scheduler.EXTRA_ID) ?: return
        val habit = HabitStore.get(context).habits.value.firstOrNull { it.id == id } ?: return

        if (intent.action == Scheduler.ACTION_TEST) {
            Launcher.fire(context, habit, test = true)
            return
        }

        // Las alarmas exactas son de un solo disparo: deja ya programada la siguiente.
        Scheduler.schedule(context, habit, ZonedDateTime.now().plusMinutes(1))

        val today = LocalDate.now()
        if (habit.enabled && habit.isScheduledOn(today) && !habit.isDoneOn(today)) {
            Launcher.fire(context, habit, test = false)
        }
    }
}
