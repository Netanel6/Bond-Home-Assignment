package com.netanel.bond

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.netanel.bond.logging.AppLogger
import com.netanel.bond.ui.theme.BondTheme

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLogger.d(TAG) { "Created, restored=${savedInstanceState != null}" }
        enableEdgeToEdge()
        setContent {
            BondTheme {
                Surface(modifier = Modifier.fillMaxSize()) {}
            }
        }
    }
}
