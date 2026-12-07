package com.example.chambasegura.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Carpenter
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.FormatPaint
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Plumbing
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Puente entre el modelo de dominio (que no depende de Compose) y los iconos
 * de Material. Se resuelve aqui, y no en la enumeracion, para que la capa de
 * dominio siga siendo testeable sin Android.
 */
val Categoria.icono: ImageVector
    get() = when (this) {
        Categoria.ELECTRICISTA -> Icons.Outlined.ElectricBolt
        Categoria.PLOMERO -> Icons.Outlined.Plumbing
        Categoria.CARPINTERO -> Icons.Outlined.Carpenter
        Categoria.PINTOR -> Icons.Outlined.FormatPaint
        Categoria.ALBANIL -> Icons.Outlined.Construction
        Categoria.GASFITERO -> Icons.Outlined.Build
        Categoria.CELULAR -> Icons.Outlined.Smartphone
        Categoria.COMPUTADORA -> Icons.Outlined.Computer
        Categoria.JARDINERO -> Icons.Outlined.Grass
        Categoria.LIMPIEZA -> Icons.Outlined.CleaningServices
        Categoria.MUDANZA -> Icons.Outlined.LocalShipping
        Categoria.SEGURIDAD -> Icons.Outlined.Lock
    }
