package com.example.chambasegura.ui.solicitud

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chambasegura.domain.model.Trabajador
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pantalla de tramite (solicitud de servicio).
 *
 * Usa los selectores nativos de Material 3 para fecha y hora en lugar de
 * campos de texto libre: eliminan el error de formato y hacen la validacion
 * implicita. El boton de enviar solo se habilita cuando el formulario es
 * valido, lo que evita envios incompletos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudScreen(
    onAtras: () -> Unit,
    onEnviado: (Long) -> Unit,
    onCancelar: () -> Unit,
    viewModel: SolicitudViewModel = hiltViewModel()
) {
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val trabajador by viewModel.trabajador.collectAsStateWithLifecycle()
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    var mostrarFecha by remember { mutableStateOf(false) }
    var mostrarHora by remember { mutableStateOf(false) }

    val pickFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) viewModel.actualizar { it.copy(fotoUri = uri.toString()) } }

    androidx.compose.runtime.LaunchedEffect(estado) {
        if (estado is EstadoEnvio.Enviado) onEnviado((estado as EstadoEnvio.Enviado).solicitudId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onAtras) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
            Text(
                text = "Solicitud de servicio",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(16.dp))

        trabajador?.let { t ->
            ResumenTrabajador(t)
            Spacer(Modifier.height(20.dp))
        }

        OutlinedTextField(
            value = formulario.descripcion,
            onValueChange = { v -> viewModel.actualizar { it.copy(descripcion = v) } },
            label = { Text("Describe el trabajo (minimo 10 caracteres)") },
            leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
            minLines = 4,
            maxLines = 6,
            isError = formulario.errorDescripcion != null,
            supportingText = formulario.errorDescripcion?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { mostrarFecha = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(formulario.fecha.ifBlank { "Fecha" }, maxLines = 1)
            }
            OutlinedButton(
                onClick = { mostrarHora = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(formulario.hora.ifBlank { "Hora" }, maxLines = 1)
            }
        }
        formulario.errorFecha?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = formulario.direccion,
            onValueChange = { v -> viewModel.actualizar { it.copy(direccion = v) } },
            label = { Text("Direccion del trabajo") },
            leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
            singleLine = true,
            isError = formulario.errorDireccion != null,
            supportingText = formulario.errorDireccion?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = formulario.colonia,
            onValueChange = { v -> viewModel.actualizar { it.copy(colonia = v) } },
            label = { Text("Colonia") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        OutlinedButton(
            onClick = {
                pickFoto.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = if (formulario.fotoUri != null) Icons.Outlined.CheckCircle
                else Icons.Outlined.CameraAlt,
                contentDescription = null,
                tint = if (formulario.fotoUri != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
            Text(if (formulario.fotoUri != null) "Foto adjunta" else "Adjuntar foto del area")
        }

        Spacer(Modifier.height(20.dp))

        ResumenSolicitud(formulario, trabajador)

        (estado as? EstadoEnvio.Error)?.let { error ->
            Spacer(Modifier.height(12.dp))
            Text(
                text = error.mensaje,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = viewModel::enviar,
            enabled = formulario.valido && estado !is EstadoEnvio.Enviando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (estado is EstadoEnvio.Enviando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Enviar solicitud", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
            Text("Cancelar")
        }
    }

    if (mostrarFecha) {
        val estadoFecha = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { mostrarFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoFecha.selectedDateMillis?.let { millis ->
                        val texto = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            .format(Date(millis))
                        viewModel.actualizar { it.copy(fecha = texto) }
                    }
                    mostrarFecha = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarFecha = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = estadoFecha) }
    }

    if (mostrarHora) {
        val estadoHora = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { mostrarHora = false },
            confirmButton = {
                TextButton(onClick = {
                    val h = estadoHora.hour.toString().padStart(2, '0')
                    val m = estadoHora.minute.toString().padStart(2, '0')
                    viewModel.actualizar { it.copy(hora = "$h:$m") }
                    mostrarHora = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarHora = false }) { Text("Cancelar") }
            },
            text = { Box(contentAlignment = Alignment.Center) { TimePicker(state = estadoHora) } }
        )
    }
}

@Composable
private fun ResumenTrabajador(t: Trabajador) {
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Vas a solicitar a",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
            )
            Text(
                text = t.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "${t.oficio}  ·  ${t.colonias.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ResumenSolicitud(f: EstadoFormulario, t: Trabajador?) {
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Resumen",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            LineaResumen("Fecha", f.fecha.ifBlank { "—" })
            LineaResumen("Hora", f.hora.ifBlank { "—" })
            LineaResumen("Direccion", listOf(f.direccion, f.colonia)
                .filter { it.isNotBlank() }.joinToString(", ").ifBlank { "—" })
            LineaResumen(
                "Monto estimado",
                t?.let { "\$${it.precioDesde} MXN" } ?: "—"
            )
        }
    }
}

@Composable
private fun LineaResumen(etiqueta: String, valor: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            "$etiqueta: ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            valor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}
