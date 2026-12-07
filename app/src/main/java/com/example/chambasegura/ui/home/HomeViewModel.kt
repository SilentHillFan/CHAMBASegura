package com.example.chambasegura.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chambasegura.di.SesionManager
import com.example.chambasegura.domain.model.Categoria
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.domain.repository.SolicitudRepository
import com.example.chambasegura.domain.repository.TrabajadorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel del listado de profesionales.
 *
 * Los tres filtros (texto, categoria, disponibilidad) son [MutableStateFlow]
 * independientes que se combinan con la consulta de Room mediante `flatMapLatest`:
 * cada cambio de filtro cancela la consulta anterior y emite el resultado nuevo
 * sin recargar la pantalla ni usar hilos propios.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val trabajadorRepository: TrabajadorRepository,
    private val solicitudRepository: SolicitudRepository,
    private val sesion: SesionManager
) : ViewModel() {

    private val texto = MutableStateFlow("")
    private val categoria = MutableStateFlow<Categoria?>(null)
    private val soloDisponibles = MutableStateFlow(false)
    private val solicitudEstado = MutableStateFlow(EstadoHome())

    /** Los tres filtros tal cual estan ahora mismo. */
    private val filtros: Flow<Triple<String, Categoria?, Boolean>> =
        combine(texto, categoria, soloDisponibles) { t, c, s -> Triple(t, c, s) }

    /**
     * Resultado de la consulta, etiquetado con los filtros con los que se
     * calculo. Se separa del estado para que el texto capturado se refleje en
     * la pantalla **en el mismo instante** en que se teclea: si el campo
     * esperara a que Room respondiera, cada tecla posterior se sumaria al
     * valor anterior y se perderian caracteres al escribir rapido.
     */
    private data class Resultado(
        val filtros: Triple<String, Categoria?, Boolean>,
        val trabajadores: List<Trabajador>
    )

    private val resultados: Flow<Resultado> = filtros.flatMapLatest { f ->
        trabajadorRepository.buscar(
            texto = f.first,
            categoria = f.second?.name,
            soloDisponibles = f.third
        ).map { lista -> Resultado(f, lista) }
    }

    val uiState: StateFlow<EstadoHome> = combine(
        filtros,
        resultados,
        solicitudEstado
    ) { actuales, ultimoResultado, base ->
        val coinciden = ultimoResultado.filtros == actuales
        base.copy(
            textoBusqueda = actuales.first,
            categoria = actuales.second,
            soloDisponibles = actuales.third,
            // Solo se sustituye la lista cuando ya corresponde a los filtros
            // visibles; mientras llega, se conserva la anterior y se avisa.
            trabajadores = if (coinciden) ultimoResultado.trabajadores else base.trabajadores,
            cargando = !coinciden
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EstadoHome()
    )

    init {
        refrescarEncabezado()
    }

    /** Carga nombre del usuario y solicitudes pendientes (reaccion a sesion). */
    fun refrescarEncabezado() {
        viewModelScope.launch {
            val usuario = sesion.actual
            val activas = usuario?.let { solicitudRepository.contarSolicitudes(it.id) } ?: 0
            solicitudEstado.update {
                it.copy(
                    nombreUsuario = usuario?.nombre?.substringBefore(' ') ?: "",
                    solicitudesActivas = activas
                )
            }
        }
    }

    fun cambiarTexto(valor: String) {
        texto.value = valor
    }

    fun seleccionarCategoria(categoria: Categoria?) {
        this.categoria.value = if (this.categoria.value == categoria) null else categoria
    }

    fun alternarSoloDisponibles() {
        soloDisponibles.value = !soloDisponibles.value
    }

    fun limpiarFiltros() {
        texto.value = ""
        categoria.value = null
        soloDisponibles.value = false
    }
}
