package com.abdurrahman.arguardian

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abdurrahman.arguardian.ui.ARGuardianApp
import com.abdurrahman.arguardian.ui.theme.ARGuardianTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ARGuardianTheme {
                ARGuardianApp()
            }
        }
    }
}
