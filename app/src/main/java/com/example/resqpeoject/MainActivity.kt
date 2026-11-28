package com.example.resqpeoject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.resqpeoject.ui.theme.CreateAccountScreen
import com.example.resqpeoject.ui.theme.ResQPeojectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQPeojectTheme {
                CreateAccountScreen()
            }
        }
    }
}
