package com.opensource.devsurf

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.opensource.devsurf.settings.AppSettings
import com.opensource.devsurf.ui.ComposeApp
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : AppCompatActivity() {
    private val intents = MutableStateFlow<Intent?>(null)
    override fun attachBaseContext(newBase: Context) { super.attachBaseContext(AppSettings.wrapLocale(newBase)) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intents.value = intent
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { val current by intents.collectAsState(); ComposeApp(current) }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); intents.value = intent }
}
