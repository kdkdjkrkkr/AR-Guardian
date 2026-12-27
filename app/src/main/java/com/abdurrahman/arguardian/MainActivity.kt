package com.abdurrahman.arguardian

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.abdurrahman.arguardian.data.*
import com.abdurrahman.arguardian.ui.ARGuardianApp
import com.abdurrahman.arguardian.ui.theme.ARGuardianTheme
import com.abdurrahman.arguardian.util.AlarmHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmHelper.ensureChannel(this)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { GuardianPreferences(applicationContext) }
            val db = remember { GuardianDatabase(applicationContext) }
            val vaultDb = remember { VaultDatabase(applicationContext) }
            val settings by prefs.settingsFlow.collectAsState(initial = GuardianSettings())
            ARGuardianTheme(fontScale = settings.fontScale) {
                ARGuardianApp(settings, prefs, db, vaultDb)
            }
        }
    }
}
