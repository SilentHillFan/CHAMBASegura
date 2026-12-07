package com.example.chambasegura.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.House
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chambasegura.ui.theme.TealPrimary

/**
 * Etiquetas de prueba de la pantalla de login.
 *
 * Se exponen como constantes para que la prueba instrumentada y la UI
 * compartan el mismo identificador y un cambio de texto en la pantalla no
 * rompa la prueba.
 */
object LoginTestTags {
    const val CORREO = "login_campo_correo"
    const val CONTRASENA = "login_campo_contrasena"
    const val BOTON_ACCESO = "login_boton_acceso"
}

private const val ETIQUETA_CORREO = LoginTestTags.CORREO
private const val ETIQUETA_CONTRASENA = LoginTestTags.CONTRASENA
private const val ETIQUETA_BOTON_ACCESO = LoginTestTags.BOTON_ACCESO

/**
 * Pantalla de inicio de sesion.
 *
 * Sigue el wireframe de la Actividad 6.1: logo circular arriba al centro,
 * campos de correo y contrasena con icono y toggle de visibilidad, y tres
 * acciones de distinto peso visual (principal, secundaria y de texto).
 */
@Composable
fun LoginScreen(
    onIniciarSesion: () -> Unit,
    onIrRegistro: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val login by viewModel.login.collectAsStateWithLifecycle()
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // La navegacion se dispara desde el estado, no desde el evento del boton,
    // para que sobreviva a una recomposicion o a un cambio de configuracion.
    LaunchedEffect(estado) {
        if (estado is EstadoAuth.Autenticado) onIniciarSesion()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        // Logotipo circular: ShapeableImageView en el wireframe, aqui un Box
        // con degradado de marca y el icono de la app.
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(TealPrimary, Color(0xFF14B8A6)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.House,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "CHAMBASegura",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Trabajando local, con vision global",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(36.dp))

        OutlinedTextField(
            value = login.correo,
            onValueChange = viewModel::cambiarCorreo,
            label = { Text("Correo electronico") },
            leadingIcon = { Icon(Icons.Outlined.MailOutline, contentDescription = null) },
            singleLine = true,
            isError = login.errorCorreo != null,
            supportingText = login.errorCorreo?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(ETIQUETA_CORREO)
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = login.contrasena,
            onValueChange = viewModel::cambiarContrasena,
            label = { Text("Contrasena") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = viewModel::alternarVisibilidadContrasena) {
                    Icon(
                        imageVector = if (login.contrasenaVisible) Icons.Filled.VisibilityOff
                        else Icons.Filled.Visibility,
                        contentDescription = if (login.contrasenaVisible)
                            "Ocultar contrasena" else "Mostrar contrasena"
                    )
                }
            },
            visualTransformation = if (login.contrasenaVisible) VisualTransformation.None
            else PasswordVisualTransformation(),
            singleLine = true,
            isError = login.errorContrasena != null,
            supportingText = login.errorContrasena?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { viewModel.iniciarSesion() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(ETIQUETA_CONTRASENA)
        )

        Spacer(Modifier.height(8.dp))

        (estado as? EstadoAuth.Error)?.let { error ->
            Text(
                text = error.mensaje,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = viewModel::iniciarSesion,
            enabled = login.puedeEnviar && estado !is EstadoAuth.Cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag(ETIQUETA_BOTON_ACCESO)
        ) {
            if (estado is EstadoAuth.Cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Iniciar sesion", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onIrRegistro,
            enabled = estado !is EstadoAuth.Cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Crear cuenta nueva", fontSize = 15.sp)
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = { /* Recuperacion de contrasena: fuera de alcance del MVP */ }) {
            Text("¿Olvidaste tu contrasena?")
        }
    }
}
