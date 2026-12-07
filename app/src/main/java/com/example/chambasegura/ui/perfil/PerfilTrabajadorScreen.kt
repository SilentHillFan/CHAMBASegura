package com.example.chambasegura.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chambasegura.domain.model.Resena
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.ui.componentes.AvatarTrabajador
import com.example.chambasegura.ui.componentes.CalificacionNumerica
import com.example.chambasegura.ui.componentes.ChipDisponibilidad
import com.example.chambasegura.ui.componentes.Estrellas
import com.example.chambasegura.ui.componentes.IconoCategoria

/**
 * Ficha completa del profesional: identidad, disponibilidad, colonias,
 * portafolio de trabajos, descripcion y resenas, con el boton "Solicitar"
 * fijo en la parte inferior (patrón de accion primaria persistente).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilTrabajadorScreen(
    onAtras: () -> Unit,
    onSolicitar: (Long) -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val trabajador by viewModel.trabajador.collectAsStateWithLifecycle()
    val resenas by viewModel.resenas.collectAsStateWithLifecycle()
    val perfil = trabajador

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil profesional", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        },
        bottomBar = {
            if (perfil != null) {
                BarraInferiorSolicitud(perfil) { onSolicitar(perfil.id) }
            }
        }
    ) { padding ->
        if (perfil == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("Cargando perfil…") }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { EncabezadoPerfil(perfil) }
            item { SeccionColonias(perfil) }
            item { SeccionPortafolio(perfil) }
            item { SeccionDescripcion(perfil) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Resenas (${resenas.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Estrellas(valor = perfil.calificacion, tamano = 18.dp)
                    Spacer(Modifier.width(6.dp))
                    CalificacionNumerica(valor = perfil.calificacion)
                }
            }
            if (resenas.isEmpty()) {
                item {
                    Text(
                        text = "Todavia no hay resenas para este perfil.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(resenas, key = { it.id }) { resena -> TarjetaResena(resena) }
            }
        }
    }
}

@Composable
private fun EncabezadoPerfil(t: Trabajador) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarTrabajador(trabajador = t, tamano = 72.dp)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = t.nombre,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (t.verificado) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = "Verificado",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = t.oficio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Estrellas(valor = t.calificacion, tamano = 16.dp)
                        Spacer(Modifier.width(6.dp))
                        CalificacionNumerica(valor = t.calificacion)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${t.totalResenas} resenas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DatoSecundario("Experiencia", "${t.experienciaAnios} anios", Modifier.weight(1f))
                DatoSecundario("Servicios", "${t.serviciosRealizados}", Modifier.weight(1f))
                DatoSecundario("Desde", "\$${t.precioDesde} MXN", Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))
            ChipDisponibilidad(trabajador = t)
        }
    }
}

@Composable
private fun DatoSecundario(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SeccionColonias(t: Trabajador) {
    Column {
        SeccionTitulo("Colonias que atiende")
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            t.colonias.take(3).forEach { colonia ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = colonia,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeccionPortafolio(t: Trabajador) {
    Column {
        SeccionTitulo("Trabajos realizados")
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(4) { indice ->
                // Portafolio representativo: la app no almacena imagenes remotas,
                // se usa un degradado con el icono del oficio.
                Box(
                    modifier = Modifier
                        .size(width = 140.dp, height = 96.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    IconoCategoria(
                        categoria = t.categoria,
                        tamano = 34.dp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SeccionDescripcion(t: Trabajador) {
    Column {
        SeccionTitulo("Descripcion")
        Spacer(Modifier.height(6.dp))
        Text(
            text = t.descripcion,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Badge,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Telefono de contacto: ${t.telefono}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SeccionTitulo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun TarjetaResena(resena: Resena) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = resena.clienteNombre,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = resena.fecha,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Estrellas(valor = resena.estrellas.toDouble(), tamano = 14.dp)
            if (resena.comentario.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = resena.comentario,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BarraInferiorSolicitud(t: Trabajador, onSolicitar: () -> Unit) {
    Surface(shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Precio desde",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "\$${t.precioDesde} MXN",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = onSolicitar,
                enabled = t.disponibleHoy,
                modifier = Modifier.height(48.dp)
            ) {
                Text(if (t.disponibleHoy) "Solicitar servicio" else "No disponible hoy")
            }
        }
    }
}
