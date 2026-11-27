package com.example.sherlock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sherlock.navigation.AppNavigation
import com.example.sherlock.ui.theme.SherlockTheme

class MainActivity : ComponentActivity() { // <-- Вернули ComponentActivity
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SherlockTheme {
                AppNavigation()
            }
        }
    }
}