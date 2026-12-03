package com.latsudev.gearlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.latsudev.gearlog.navigation.GearLogNavHost
import com.latsudev.gearlog.ui.theme.GearLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GearLogTheme {
                GearLogNavHost()
            }
        }
    }
}
