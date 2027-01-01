package com.example.a206690_subozihao_rimaniza_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.a206690_subozihao_rimaniza_project1.ui.navigation.AppNavHost
import com.example.a206690_subozihao_rimaniza_project1.ui.theme.AppTheme

/**
 * LAB 4 - Navigation and ViewModel
 *
 * The activity does one thing now: host the navigation graph inside the theme
 * carried over from Lab 3. Screens live in their own files, state lives in
 * TrackerViewModel, and the routes live in Routes.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost()
                }
            }
        }
    }
}
