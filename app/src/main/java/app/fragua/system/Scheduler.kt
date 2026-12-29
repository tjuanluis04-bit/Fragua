package app.fragua.system

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import app.fragua.data.Habit
import app.fragua.data.HabitStore
import java.time.ZonedDateTime

object Scheduler {
    const val ACTION_FIRE = "app.fragua.action.FIRE"
    const val ACTION_TEST = "app.fragua.action.TEST"
    const val EXTRA_ID = "habit_id"
    const val EXTRA_TEST = "is_test"

    private fun alarmManager(ctx: Context): AlarmManager = ctx.getSystemService(AlarmManager::class.java)

    /** En Android 12/12L hay que pedirlo en Ajustes; en 13+ lo concede USE_EXACT_ALARM. */
    fun canScheduleExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager(ctx).canScheduleExactAlarms()

    // Cada forja tiene su propio PendingIntent: la identidad la da el campo "data".
    private fun pending(ctx: Context, id: String, test: Boolean, flags: Int): PendingIntent? {
        val intent = Intent(ctx, AlarmReceiver::class.java)
            .setAction(if (test) ACTION_TEST else ACTION_FIRE)
            .setData(Uri.parse("fragua://${if (test) "test" else "fire"}/$id"))
            .putExtra(EXTRA_ID, id)
        return PendingIntent.getBroadcast(ctx, 0, intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun setAlarm(ctx: Context, atMillis: Long, pi: PendingIntent) {
        val am = alarmManager(ctx)
        try {
            if (canScheduleExact(ctx)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    /** Programa la próxima ocurrencia de la forja (las alarmas exactas son de un solo disparo). */
    fun schedule(ctx: Context, habit: Habit, from: ZonedDateTime = ZonedDateTime.now()) {
        cancel(ctx, habit.id)
        if (!habit.enabled) return
        val at = habit.nextTrigger(from) ?: return
        val pi = pending(ctx, habit.id, false, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        setAlarm(ctx, at.toInstant().toEpochMilli(), pi)
    }

    fun cancel(ctx: Context, id: String) {
        val pi = pending(ctx, id, false, PendingIntent.FLAG_NO_CREATE) ?: return
        alarmManager(ctx).cancel(pi)
        pi.cancel()
    }

    /** Dispara la forja dentro de [seconds] s por el mismo camino que una alarma real. */
    fun test(ctx: Context, habit: Habit, seconds: Long = 10) {
        val pi = pending(ctx, habit.id, true, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        setAlarm(ctx, System.currentTimeMillis() + seconds * 1000, pi)
    }

    fun rescheduleAll(ctx: Context) {
        HabitStore.get(ctx).habits.value.forEach { schedule(ctx, it) }
    }
}
