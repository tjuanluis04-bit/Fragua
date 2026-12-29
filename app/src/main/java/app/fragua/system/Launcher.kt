package app.fragua.system

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.fragua.R
import app.fragua.data.Habit

/**
 * Cómo llega el usuario a la app destino:
 *  1. Siempre: aviso de alta prioridad (con pantalla completa si el móvil está bloqueado).
 *     Tocarlo abre la app; Android lo permite siempre porque lo envía el sistema.
 *  2. Si el usuario concedió "Mostrar sobre otras apps": además se abre sola, sin tocar nada.
 */
object Launcher {
    private const val CHANNEL_ID = "forja"

    fun ensureChannel(ctx: Context) {
        val channel = NotificationChannel(CHANNEL_ID, "Hora de forjar", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Te avisa cuando toca abrir la app de tu hábito"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
        }
        ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun launchIntent(ctx: Context, id: String, test: Boolean): Intent =
        Intent(ctx, LaunchActivity::class.java)
            .setData(Uri.parse("fragua://launch/${if (test) "test" else "real"}/$id"))
            .putExtra(Scheduler.EXTRA_ID, id)
            .putExtra(Scheduler.EXTRA_TEST, test)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

    private fun notificationId(habit: Habit, test: Boolean): Int = habit.id.hashCode() + if (test) 1 else 0

    @SuppressLint("MissingPermission")
    fun fire(ctx: Context, habit: Habit, test: Boolean) {
        ensureChannel(ctx)
        val open = PendingIntent.getActivity(
            ctx,
            0,
            launchIntent(ctx, habit.id, test),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val text = habit.note.ifBlank { "Toca para abrir ${habit.appLabel}" }
        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_flame)
            .setColor(0xFFFF6B2C.toInt())
            .setContentTitle("Hora de forjar: ${habit.name}")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(open)
            .setFullScreenIntent(open, true)
            .addAction(0, "Abrir ${habit.appLabel}", open)
            .build()

        val manager = NotificationManagerCompat.from(ctx)
        if (manager.areNotificationsEnabled()) {
            try {
                manager.notify(notificationId(habit, test), notification)
            } catch (e: SecurityException) {
                // sin permiso de notificaciones: queda la apertura directa, si está concedida
            }
        }

        if (Settings.canDrawOverlays(ctx)) {
            try {
                ctx.startActivity(launchIntent(ctx, habit.id, test))
            } catch (e: Exception) {
                // el sistema o el fabricante lo bloqueó: el aviso sigue ahí como alternativa
            }
        }
    }

    /** Abre la app destino. Devuelve false si ya no está instalada. */
    fun openTarget(ctx: Context, habit: Habit): Boolean {
        val intent = ctx.packageManager.getLaunchIntentForPackage(habit.packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        return true
    }

    fun dismiss(ctx: Context, habit: Habit) {
        val manager = NotificationManagerCompat.from(ctx)
        manager.cancel(notificationId(habit, false))
        manager.cancel(notificationId(habit, true))
    }
}
