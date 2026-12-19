package com.example.recallapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.recallapp.ui.theme.RecallAppTheme
import com.example.recallapp.navigation.RecallAppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecallAppTheme {
                RecallAppNavGraph()
            }
        }
    }
}