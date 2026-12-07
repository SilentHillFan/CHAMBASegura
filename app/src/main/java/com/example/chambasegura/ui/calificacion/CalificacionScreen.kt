package com.example.chambasegura.ui.calificacion

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chambasegura.ui.componentes.AvatarTrabajador
import com.example.chambasegura.ui.componentes.Estrellas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Pantalla final del flujo: calificacion del servicio y descarga del
 * comprobante PDF.
 *
 * El PDF se genera en un hilo de E/S ([Dispatchers.IO]) para no bloquear el
 * hilo de UI durante la escritura del archivo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalificacionScreen(
    onAtras: () -> Unit,
    onTerminado: () -> Unit,
    viewModel: CalificacionViewModel = hiltViewModel()
) {
    val solicitud by viewModel.solicitud.collectAsStateWithLifecycle()
    val trabajador by viewModel.trabajador.collectAsStateWithLifecycle()
    val estrellas by viewModel.estrellas.collectAsStateWithLifecycle()
    val comentario by viewModel.comentario.collectAsStateWithLifecycle()
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    var rutaPdf by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calificar servicio", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.TaskAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "¿Como fue el servicio?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tu calificacion ayuda a otros clientes a elegir mejor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            trabajador?.let { t ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarTrabajador(trabajador = t, tamano = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(t.nombre, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = t.oficio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            Estrellas(
                valor = estrellas.toDouble(),
                tamano = 40.dp,
                onSeleccion = viewModel::calificar
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = when (estrellas) {
                    0 -> "Toca las estrellas para calificar"
                    1 -> "Muy malo"
                    2 -> "Malo"
                    3 -> "Regular"
                    4 -> "Bueno"
                    else -> "Excelente"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = comentario,
                onValueChange = viewModel::comentar,
                label = { Text("Comentario (opcional)") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            (estado as? EstadoCalificacion.Error)?.let { error ->
                Spacer(Modifier.height(12.dp))
                Text(error.mensaje, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = viewModel::guardar,
                enabled = estrellas in 1..5 && estado !is EstadoCalificacion.Guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (estado is EstadoCalificacion.Guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar calificacion", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (estado is EstadoCalificacion.Guardada) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Calificacion registrada",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        val s = solicitud ?: return@OutlinedButton
                        alcance.launch {
                            val resultado = withContext(Dispatchers.IO) {
                                ComprobantePdf.generar(contexto, s, trabajador)
                            }
                            resultado.onSuccess {
                                rutaPdf = it.ruta
                                Toast.makeText(
                                    contexto,
                                    "Comprobante guardado en Descargas",
                                    Toast.LENGTH_LONG
                                ).show()
                            }.onFailure { e ->
                                Toast.makeText(
                                    contexto,
                                    e.message ?: "No se pudo generar el PDF",
                                    Toast.LENGTH_LONG
                                ).show()
                            }                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null,
                        modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Descargar comprobante PDF")
                }

                rutaPdf?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Guardado: ${obtenerNombreArchivo(it)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onTerminado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) { Text("Volver al inicio", fontSize = 16.sp) }
            }
        }
    }
}

private fun obtenerNombreArchivo(ruta: String): String = ruta.substringAfterLast('/')
