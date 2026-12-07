package com.example.chambasegura.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chambasegura.domain.model.Categoria
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.domain.model.icono
import com.example.chambasegura.ui.theme.RatingGold

/**
 * Fila de estrellas.
 *
 * Se usa en tres contextos: solo lectura en el perfil, editable en la
 * pantalla de calificacion (con [onSeleccion]) y en el resumen de la solicitud.
 * Un unico componente evita duplicar la logica de pintado en tres pantallas.
 */
@Composable
fun Estrellas(
    valor: Double,
    modifier: Modifier = Modifier,
    tamano: Dp = 16.dp,
    maximo: Int = 5,
    onSeleccion: ((Int) -> Unit)? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (i in 1..maximo) {
            val llena = i <= valor
            val icono: ImageVector = if (llena) Icons.Filled.Star else Icons.Outlined.StarOutline
            val tono = if (llena) RatingGold
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

            Box(
                modifier = Modifier
                    .size(tamano + if (onSeleccion != null) 10.dp else 0.dp)
                    .let { m -> if (onSeleccion != null) m.clickable { onSeleccion(i) } else m },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = "Estrella $i",
                    tint = tono,
                    modifier = Modifier.size(tamano)
                )
            }
        }
    }
}

/** Valor numerico junto a las estrellas (ej. "4.9"). */
@Composable
fun CalificacionNumerica(valor: Double, modifier: Modifier = Modifier) {
    Text(
        text = "%.1f".format(valor),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/**
 * Avatar deterministico del trabajador.
 *
 * Como la app no tiene backend ni imagenes remotas, cada perfil recibe un
 * degradado derivado de su identificador y el icono de su oficio. Es
 * estable entre sesiones (mismo id, mismo color) y no requiere permisos.
 */
@Composable
fun AvatarTrabajador(
    trabajador: Trabajador,
    tamano: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val tonos = degradadoPara(trabajador.id)
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(Brush.linearGradient(tonos)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = trabajador.categoria.icono,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(tamano * 0.5f)
        )
    }
}

/** Avatar de categoria para los chips del listado. */
@Composable
fun IconoCategoria(categoria: Categoria, tamano: Dp = 20.dp, color: Color = MaterialTheme.colorScheme.primary) {
    Icon(
        imageVector = categoria.icono,
        contentDescription = categoria.titulo,
        tint = color,
        modifier = Modifier.size(tamano)
    )
}

/** Paleta de degradados; el indice se deriva del id para que sea reproducible. */
private fun degradadoPara(id: Long): List<Color> {
    val pares = listOf(
        listOf(Color(0xFF0F766E), Color(0xFF14B8A6)),
        listOf(Color(0xFFB45309), Color(0xFFF59E0B)),
        listOf(Color(0xFF3D6382), Color(0xFF60A5FA)),
        listOf(Color(0xFF6D28D9), Color(0xFFA78BFA)),
        listOf(Color(0xFF9F1239), Color(0xFFFB7185)),
        listOf(Color(0xFF15803D), Color(0xFF4ADE80))
    )
    return pares[(id % pares.size).toInt()]
}

/** Etiqueta de estado "Disponible hoy" / "No disponible". */
@Composable
fun ChipDisponibilidad(trabajador: Trabajador, modifier: Modifier = Modifier) {
    val disponible = trabajador.disponibleHoy
    val fondo = if (disponible) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
    val texto = if (disponible) Color(0xFF15803D) else Color(0xFF64748B)
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(texto)
        )
        Text(
            text = if (disponible) "Disponible hoy" else "Sin disponibilidad",
            style = MaterialTheme.typography.labelSmall,
            color = texto,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp
        )
    }
}
