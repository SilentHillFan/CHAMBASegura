package com.example.chambasegura.ui.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Registro en 3 pasos con indicador de progreso.
 *
 * Para la INE y la selfie se usa el Photo Picker del sistema: no pide permiso
 * de camara ni de almacenamiento (acceso unico al archivo elegido), decision
 * justificada en la Actividad 6.1 como alternativa segura a CameraX.
 */
@Composable
fun RegistroScreen(
    onAtras: () -> Unit,
    onCreado: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val registro by viewModel.registro.collectAsStateWithLifecycle()
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val pickFrente = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) viewModel.cambiarDatoRegistro { it.copy(ineFrenteUri = uri.toString()) } }

    val pickReverso = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) viewModel.cambiarDatoRegistro { it.copy(ineReversoUri = uri.toString()) } }

    val pickSelfie = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) viewModel.cambiarDatoRegistro { it.copy(selfieUri = uri.toString()) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = {
                if (registro.paso == 1) onAtras() else viewModel.retrocederPaso()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
            Text(
                text = "Crear cuenta",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(20.dp))

        LinearProgressIndicator(
            progress = { registro.progreso },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Paso ${registro.paso} de 3  ·  " +
                when (registro.paso) {
                    1 -> "Datos de cuenta"
                    2 -> "Documentos de identidad"
                    else -> "Confirmacion"
                },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        when (registro.paso) {
            1 -> PasoDatosCuenta(registro, viewModel)
            2 -> PasoDocumentos(
                registro = registro,
                viewModel = viewModel,
                onFrente = { pickFrente.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onReverso = { pickReverso.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onSelfie = { pickSelfie.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
            )
            else -> PasoConfirmacion(
                registro = registro,
                estado = estado,
                onCrear = viewModel::registrar,
                onCreado = onCreado
            )
        }
    }
}

@Composable
private fun PasoDatosCuenta(registro: EstadoRegistro, viewModel: AuthViewModel) {
    OutlinedTextField(
        value = registro.nombre,
        onValueChange = { v -> viewModel.cambiarDatoRegistro { it.copy(nombre = v) } },
        label = { Text("Nombre completo") },
        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))

    OutlinedTextField(
        value = registro.correo,
        onValueChange = { v -> viewModel.cambiarDatoRegistro { it.copy(correo = v) } },
        label = { Text("Correo electronico") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))

    OutlinedTextField(
        value = registro.contrasena,
        onValueChange = { v -> viewModel.cambiarDatoRegistro { it.copy(contrasena = v) } },
        label = { Text("Contrasena (minimo 6 caracteres)") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))

    OutlinedTextField(
        value = registro.telefono,
        onValueChange = { v -> viewModel.cambiarDatoRegistro { it.copy(telefono = v) } },
        label = { Text("Telefono (10 digitos)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))

    OutlinedTextField(
        value = registro.colonia,
        onValueChange = { v -> viewModel.cambiarDatoRegistro { it.copy(colonia = v) } },
        label = { Text("Colonia") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    registro.errorPaso1?.let {
        Spacer(Modifier.height(12.dp))
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }

    Spacer(Modifier.height(24.dp))
    Button(
        onClick = viewModel::avanzarPaso,
        enabled = registro.puedeAvanzar,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) { Text("Continuar", fontSize = 16.sp) }
}

@Composable
private fun PasoDocumentos(
    registro: EstadoRegistro,
    viewModel: AuthViewModel,
    onFrente: () -> Unit,
    onReverso: () -> Unit,
    onSelfie: () -> Unit
) {
    Text(
        text = "Adjunta tu INE por ambos lados y una foto tuya. " +
            "Se usara unicamente para verificar tu identidad.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(20.dp))

    TarjetaDocumento(
        titulo = "INE - Frente",
        uri = registro.ineFrenteUri,
        onClick = onFrente
    )
    Spacer(Modifier.height(12.dp))
    TarjetaDocumento(
        titulo = "INE - Reverso",
        uri = registro.ineReversoUri,
        onClick = onReverso
    )
    Spacer(Modifier.height(12.dp))
    TarjetaDocumento(
        titulo = "Foto selfie",
        uri = registro.selfieUri,
        onClick = onSelfie
    )

    registro.errorDocumentos?.let {
        Spacer(Modifier.height(12.dp))
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }

    Spacer(Modifier.height(24.dp))
    Button(
        onClick = viewModel::avanzarPaso,
        enabled = registro.puedeAvanzar,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) { Text("Continuar", fontSize = 16.sp) }
}

@Composable
private fun TarjetaDocumento(titulo: String, uri: String?, onClick: () -> Unit) {
    val adjunto = uri != null
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (adjunto) Icons.Outlined.CheckCircle else Icons.Outlined.CameraAlt,
                contentDescription = null,
                tint = if (adjunto) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.Medium)
                Text(
                    text = if (adjunto) "Documento adjunto" else "Toca para seleccionar",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (adjunto) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PasoConfirmacion(
    registro: EstadoRegistro,
    estado: EstadoAuth,
    onCrear: () -> Unit,
    onCreado: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(20.dp)
    ) {
        Column {
            Text(
                "Revisa tus datos",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(12.dp))
            DatoResumen("Nombre", registro.nombre)
            DatoResumen("Correo", registro.correo)
            DatoResumen("Telefono", registro.telefono)
            DatoResumen("Colonia", registro.colonia)
            DatoResumen(
                "Identidad",
                if (registro.documentosCompletos) "INE y selfie adjuntos" else "Pendiente"
            )
        }
    }

    if (estado is EstadoAuth.Registrado) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Cuenta creada correctamente. Ya puedes iniciar sesion.",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onCreado,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) { Text("Ir a iniciar sesion", fontSize = 16.sp) }
        return
    }

    Spacer(Modifier.height(24.dp))
    Button(
        onClick = onCrear,
        enabled = estado !is EstadoAuth.Cargando,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (estado is EstadoAuth.Cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text("Crear cuenta", fontSize = 16.sp)
        }
    }
}

@Composable
private fun DatoResumen(etiqueta: String, valor: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            "$etiqueta: ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
        Text(
            valor.ifBlank { "—" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
