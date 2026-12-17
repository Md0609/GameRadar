package com.pmdm.gameradar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pmdm.gameradar.ui.JuegosScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(darkColorScheme(
                background = Color(0xFF0C111B),
                surfaceVariant = Color(0xFF192333),
                primary = Color(0xFF67E7BC),
                onPrimary = Color(0xFF00382A),
                secondaryContainer = Color(0xFF164C40),
                onSecondaryContainer = Color(0xFF99F6D6)
            )) {
                Scaffold { padding -> JuegosScreen(Modifier.padding(padding)) }
            }
        }
    }
}
