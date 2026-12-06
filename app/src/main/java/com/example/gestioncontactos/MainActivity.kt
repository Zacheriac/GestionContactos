package com.example.gestioncontactos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.gestioncontactos.ui.ContactosScreen
import com.example.gestioncontactos.ui.theme.GestionContactosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GestionContactosTheme {
                ContactosScreen()
            }
        }
    }
}