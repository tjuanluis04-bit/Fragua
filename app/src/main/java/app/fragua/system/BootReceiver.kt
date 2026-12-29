package app.fragua.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Reinicio, actualización de la app o cambio de hora/zona: las alarmas se pierden, se vuelven a crear. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Scheduler.rescheduleAll(context)
    }
}
