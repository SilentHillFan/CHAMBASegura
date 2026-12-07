package com.example.chambasegura.ui.home

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chambasegura.domain.model.Categoria
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.ui.componentes.AvatarTrabajador
import com.example.chambasegura.ui.componentes.CalificacionNumerica
import com.example.chambasegura.ui.componentes.ChipDisponibilidad
import com.example.chambasegura.ui.componentes.Estrellas
import com.example.chambasegura.ui.componentes.IconoCategoria

/**
 * Pantalla de inicio: saludo, busqueda, filtros rapidos y listado reactivo.
 *
 * La lista se actualiza sola porque [HomeViewModel] expone un [StateFlow]
 * derivado de Room; no hay metodo `recargar()` en toda la pantalla.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAbrirPerfil: (Long) -> Unit,
    onVerSolicitudes: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refrescarEncabezado() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (estado.nombreUsuario.isBlank()) "Hola"
                        else "Hola, ${estado.nombreUsuario}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "¿Que trabajo necesitas hoy?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onVerSolicitudes) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = "Mis solicitudes",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                TextButtonCerrarSesion(onCerrarSesion)
            }
        }

        item {
            OutlinedTextField(
                value = estado.textoBusqueda,
                onValueChange = viewModel::cambiarTexto,
                placeholder = { Text("Busca electricista, plomero, colonia...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (estado.textoBusqueda.isNotBlank()) {
                        IconButton(onClick = { viewModel.cambiarTexto("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Limpiar busqueda")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Categoria.entries.toList()) { categoria ->
                    val activa = estado.categoria == categoria
                    FilterChip(
                        selected = activa,
                        onClick = { viewModel.seleccionarCategoria(categoria) },
                        label = { Text(categoria.titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = {
                            IconoCategoria(
                                categoria = categoria,
                                tamano = 16.dp,
                                color = if (activa) MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Solo disponibles hoy",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = estado.soloDisponibles,
                    onCheckedChange = { viewModel.alternarSoloDisponibles() }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = estado.tituloListado,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (estado.hayFiltrosActivos) {
                    Text(
                        text = "Limpiar",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { viewModel.limpiarFiltros() }
                            .padding(4.dp)
                    )
                }
            }
        }

        if (estado.cargando) {
            item { Text("Cargando profesionales…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else if (estado.trabajadores.isEmpty()) {
            item { EstadoVacio(textoBusqueda = estado.textoBusqueda) }
        } else {
            items(estado.trabajadores, key = { it.id }) { trabajador ->
                TarjetaTrabajador(trabajador = trabajador, onClick = { onAbrirPerfil(trabajador.id) })
            }
        }
    }
}

@Composable
private fun TextButtonCerrarSesion(onCerrarSesion: () -> Unit) {
    Text(
        text = "Salir",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clickable { onCerrarSesion() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    )
}

/** Tarjeta individual del profesional (wireframe: lista "12 profesionales cerca de ti"). */
@Composable
fun TarjetaTrabajador(trabajador: Trabajador, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarTrabajador(trabajador = trabajador, tamano = 56.dp)

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = trabajador.nombre,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (trabajador.verificado) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = "Perfil verificado",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    text = trabajador.oficio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Estrellas(valor = trabajador.calificacion, tamano = 14.dp)
                    Spacer(Modifier.width(4.dp))
                    CalificacionNumerica(valor = trabajador.calificacion)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "(${trabajador.totalResenas})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "\$${trabajador.precioDesde} MXN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChipDisponibilidad(trabajador = trabajador)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = trabajador.colonias.firstOrNull() ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoVacio(textoBusqueda: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (textoBusqueda.isBlank()) "No hay profesionales con esos filtros"
            else "Sin resultados para \"$textoBusqueda\"",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
