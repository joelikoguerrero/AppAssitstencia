package com.joel.dilo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.joel.dilo.ui.theme.DiloTheme
import com.joel.dilo.ui.writer.WriterRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiloTheme {
                WriterRoute()
            }
        }
    }
}
