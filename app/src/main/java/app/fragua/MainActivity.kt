package app.fragua

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import app.fragua.system.Launcher
import app.fragua.ui.FraguaRoot
import app.fragua.ui.FraguaTheme

class MainActivity : ComponentActivity() {

    /** Sube cada vez que volvemos de Ajustes, para releer los permisos. */
    private var resumeTick by mutableIntStateOf(0)

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { resumeTick++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Launcher.ensureChannel(this)
        setContent {
            FraguaTheme {
                FraguaRoot(
                    refresh = resumeTick,
                    onAskNotifications = { askNotifications() },
                    onAskOverlay = { openSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION) },
                    onAskExact = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            openSettings(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        }
                    },
                    onAskBattery = { openSettings(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
    }

    private fun askNotifications() {
        val prefs = getSharedPreferences("fragua_ui", MODE_PRIVATE)
        val alreadyAsked = prefs.getBoolean("asked_notifications", false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !alreadyAsked) {
            prefs.edit().putBoolean("asked_notifications", true).apply()
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // Ya se pidió una vez (o Android < 13): solo queda Ajustes.
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            startActivity(intent)
        }
    }

    private fun openSettings(action: String) {
        try {
            startActivity(Intent(action, Uri.parse("package:$packageName")))
        } catch (e: Exception) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")),
            )
        }
    }
}
