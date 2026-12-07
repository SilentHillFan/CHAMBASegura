package com.example.chambasegura.ui.home

import com.example.chambasegura.domain.model.Categoria
import com.example.chambasegura.domain.model.Trabajador

/** Estado de la pantalla de inicio: filtros + resultado reactivos. */
data class EstadoHome(
    val textoBusqueda: String = "",
    val categoria: Categoria? = null,
    val soloDisponibles: Boolean = false,
    val trabajadores: List<Trabajador> = emptyList(),
    val cargando: Boolean = true,
    val nombreUsuario: String = "",
    val solicitudesActivas: Int = 0
) {
    /** Titulo dinamico del listado, igual que en el wireframe de la 6.1. */
    val tituloListado: String
        get() = if (categoria != null) categoria.titulo
        else "$CANTIDAD_PROFESIONALES profesionales cerca de ti"

    val hayFiltrosActivos: Boolean
        get() = textoBusqueda.isNotBlank() || categoria != null || soloDisponibles

    companion object {
        const val CANTIDAD_PROFESIONALES = 12
    }
}

/** Chip de categoria seleccionable en el listado rapido. */
data class FiltroCategoria(val categoria: Categoria, val seleccionado: Boolean)
