package com.arrihla.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repo = StorageRepo(this)

        setContent {
            var snapshot by remember { mutableStateOf(repo.loadAll()) }
            var showSplash by remember { mutableStateOf(true) }
            var unlocked by remember { mutableStateOf(snapshot.pinCode.isEmpty()) }
            var lastBackPressTime by remember { mutableLongStateOf(0L) }

            val isDark = when (snapshot.theme) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            BackHandler(enabled = true) {
                val now = System.currentTimeMillis()
                if (now - lastBackPressTime < 2000L) {
                    finish()
                } else {
                    lastBackPressTime = now
                    Toast.makeText(this@MainActivity, "অ্যাপ বন্ধ করতে আবার ব্যাক চাপুন", Toast.LENGTH_SHORT).show()
                }
            }

            ArRihlaTheme(themeMode = snapshot.theme, accentIndex = snapshot.accent) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!unlocked && snapshot.pinCode.isNotEmpty()) {
                        PinUnlockScreen(
                            expectedPin = snapshot.pinCode,
                            onUnlocked = { unlocked = true },
                            onWrongPin = {
                                Toast.makeText(this@MainActivity, "ভুল পিন কোড!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        ArRihlaMainApp(
                            snapshot = snapshot,
                            onUpdateSnapshot = { updated ->
                                snapshot = updated
                                repo.saveAll(updated)
                            },
                            isDark = isDark,
                            showToast = { msg ->
                                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    if (showSplash) {
                        SplashOverlay(onDismiss = { showSplash = false })
                    }
                }
            }
        }
    }
}
