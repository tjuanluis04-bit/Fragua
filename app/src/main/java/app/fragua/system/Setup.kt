package app.fragua.system

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

data class SetupState(
    val notifications: Boolean,
    val exactAlarms: Boolean,
    val overlay: Boolean,
    val battery: Boolean,
) {
    val allGood: Boolean get() = notifications && exactAlarms && overlay && battery
}

fun readSetup(ctx: Context): SetupState {
    val power = ctx.getSystemService(PowerManager::class.java)
    return SetupState(
        notifications = NotificationManagerCompat.from(ctx).areNotificationsEnabled(),
        exactAlarms = Scheduler.canScheduleExact(ctx),
        overlay = Settings.canDrawOverlays(ctx),
        battery = power.isIgnoringBatteryOptimizations(ctx.packageName),
    )
}
