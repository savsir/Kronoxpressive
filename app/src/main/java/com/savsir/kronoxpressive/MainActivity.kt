package com.savsir.kronoxpressive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.savsir.kronoxpressive.ui.StopwatchScreen
import com.savsir.kronoxpressive.ui.theme.KronoxpressiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            KronoxpressiveTheme {
                StopwatchScreen()
            }
        }
    }
}
