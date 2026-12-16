package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.theme.QuickKartTheme

/**
 * Dedicated launcher activity for the QuickKart Admin Panel.
 * Uses its own Android taskAffinity so both QuickKart 24 (User Panel)
 * and QuickKart Admin can run simultaneously as separate app windows
 * on the same mobile device while sharing Firebase Auth & Firestore.
 */
class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickKartTheme {
                QuickKartRoot(launchAdminDirectly = true)
            }
        }
    }
}
