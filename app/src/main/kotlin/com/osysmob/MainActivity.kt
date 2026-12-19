package com.osysmob

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.osysmob.core.design.OSysMobTheme
import com.osysmob.feature.home.HomeRoute

/** The single activity of the shell. Android opens it whenever the user presses Home. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            OSysMobTheme {
                HomeRoute()
            }
        }
    }
}
