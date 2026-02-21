package com.duuberian.elspeedreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.duuberian.elspeedreader.ui.SpeedReaderApp
import com.duuberian.elspeedreader.ui.theme.ELSpeedReaderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ELSpeedReaderTheme {
                SpeedReaderApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
