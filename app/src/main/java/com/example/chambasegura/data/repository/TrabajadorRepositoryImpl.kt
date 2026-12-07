package com.example.chambasegura.data.repository

import com.example.chambasegura.data.local.dao.ResenaDao
import com.example.chambasegura.data.local.dao.TrabajadorDao
import com.example.chambasegura.data.local.entity.ResenaEntity
import com.example.chambasegura.data.local.entity.TrabajadorEntity
import com.example.chambasegura.domain.model.Categoria
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.domain.repository.TrabajadorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion local de [TrabajadorRepository] sobre Room.
 *
 * Su unica responsabilidad es traduccer entidades a modelos de dominio y
 * coordinar las dos tablas implicadas (resenas + trabajadores). No conoce la
 * UI ni los ViewModels: ese es el desacoplamiento de capas que sostiene la
 * arquitectura MVVM.
 */
@Singleton
class TrabajadorRepositoryImpl @Inject constructor(
    private val trabajadorDao: TrabajadorDao,
    private val resenaDao: ResenaDao
) : TrabajadorRepository {

    override fun observarTrabajadores(): Flow<List<Trabajador>> =
        trabajadorDao.observarTodos().map { lista -> lista.map { it.aModelo() } }

    override fun observarTrabajador(id: Long): Flow<Trabajador?> =
        trabajadorDao.observarPorId(id).map { it?.aModelo() }

    override fun buscar(
        texto: String,
        categoria: String?,
        soloDisponibles: Boolean
    ): Flow<List<Trabajador>> =
        trabajadorDao
            .buscar(texto.trim(), categoria, if (soloDisponibles) 1 else 0)
            .map { lista -> lista.map { it.aModelo() } }

    override suspend fun obtener(id: Long): Trabajador? = trabajadorDao.porId(id)?.aModelo()

    override suspend fun calificar(
        trabajadorId: Long,
        estrellas: Int,
        comentario: String,
        cliente: String
    ) {
        require(estrellas in 1..5) { "La calificacion debe estar entre 1 y 5 estrellas" }
        resenaDao.insertar(
            ResenaEntity(
                trabajadorId = trabajadorId,
                clienteNombre = cliente,
                estrellas = estrellas,
                comentario = comentario.trim(),
                fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            )
        )
        // El promedio se recalcula en SQL para que el listado refleje la nueva
        // resena sin necesidad de un refresh manual.
        trabajadorDao.recalcularCalificacion(trabajadorId)
    }

    override suspend fun contarTrabajadores(): Int = trabajadorDao.contar()
}

/** Mapper entidad -> dominio: unico punto donde se conoce la forma de Room. */
fun TrabajadorEntity.aModelo(): Trabajador = Trabajador(
    id = id,
    nombre = nombre,
    oficio = oficio,
    categoria = runCatching { Categoria.valueOf(categoria) }.getOrDefault(Categoria.ALBANIL),
    calificacion = calificacion,
    totalResenas = totalResenas,
    precioDesde = precioDesde,
    colonias = colonias.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    disponibleHoy = disponibleHoy,
    verificado = verificado,
    experienciaAnios = experienciaAnios,
    descripcion = descripcion,
    telefono = telefono,
    serviciosRealizados = serviciosRealizados
)
