package com.osysmob

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.osysmob.core.design.OSysMobTheme
import dagger.hilt.android.AndroidEntryPoint

/** The single activity of the shell. Android opens it whenever the user presses Home. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            OSysMobTheme {
                Shell()
            }
        }
    }
}
