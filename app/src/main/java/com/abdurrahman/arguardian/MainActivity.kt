package com.abdurrahman.arguardian

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.ARGuardianApp
import com.abdurrahman.arguardian.ui.theme.ARGuardianTheme
import com.abdurrahman.arguardian.util.AlarmHelper

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* Permissions handled gracefully inside Settings diagnostics card */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmHelper.ensureChannel(this)
        requestStartupPermissions()
        enableEdgeToEdge()
        setContent {
            val prefs = remember { GuardianPreferences(applicationContext) }
            val db = remember { GuardianDatabase(applicationContext) }
            val vaultDb = remember { VaultDatabase(applicationContext) }
            val settings by prefs.settingsFlow.collectAsState(initial = GuardianSettings())
            ARGuardianTheme(
                fontScale = settings.fontScale,
                themeMode = settings.themeMode,
                themePalette = settings.themePalette,
                sepiaLegacy = settings.sepiaTheme
            ) {
                ARGuardianApp(settings, prefs, db, vaultDb)
            }
        }
    }

    private fun requestStartupPermissions() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}
