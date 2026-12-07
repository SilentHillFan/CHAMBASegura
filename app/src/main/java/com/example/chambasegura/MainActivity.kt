package com.example.chambasegura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.chambasegura.ui.GrafoNavegacion
import com.example.chambasegura.ui.theme.CHAMBASeguraTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Actividad unica de la aplicacion.
 *
 * Toda la navegacion vive en [GrafoNavegacion]; esta actividad solo monta el
 * tema y el NavHost. `@AndroidEntryPoint` le pide a Hilt que inyecte las
 * dependencias de cualquier ViewModel creado desde aqui.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CHAMBASeguraTheme {
                GrafoNavegacion()
            }
        }
    }
}
