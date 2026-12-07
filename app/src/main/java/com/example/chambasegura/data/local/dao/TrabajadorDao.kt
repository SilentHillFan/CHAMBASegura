package com.example.chambasegura.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.chambasegura.data.local.entity.TrabajadorEntity
import kotlinx.coroutines.flow.Flow

/**
 * Acceso a la tabla de profesionales.
 *
 * Todas las consultas de lectura devuelven [Flow]: Room emite un valor nuevo
 * cada vez que la tabla cambia, lo que permite que la pantalla de inicio se
 * actualice sola sin recargar nada de forma manual (flujos reactivos).
 */
@Dao
interface TrabajadorDao {

    @Query("SELECT * FROM trabajadores ORDER BY calificacion DESC")
    fun observarTodos(): Flow<List<TrabajadorEntity>>

    @Query("SELECT * FROM trabajadores WHERE id = :id")
    fun observarPorId(id: Long): Flow<TrabajadorEntity?>

    @Query("SELECT * FROM trabajadores WHERE id = :id")
    suspend fun porId(id: Long): TrabajadorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(trabajadores: List<TrabajadorEntity>)

    @Query("SELECT COUNT(*) FROM trabajadores")
    suspend fun contar(): Int

    /**
     * Filtrado combinado: texto libre sobre nombre/oficio/colonias **y la
     * categoria**, mas los filtros rapidos. Incluir la categoria permite que
     * escribir "plomero" encuentre tambien a quien se anuncia como "Plomera"
     * (el genero del oficio no deberia esconder resultados). Se resuelve en
     * SQLite para no traer registros que la UI descartaria inmediatamente.
     */
    @Query(
        """
        SELECT * FROM trabajadores
        WHERE (:texto = ''
            OR LOWER(nombre) LIKE '%' || LOWER(:texto) || '%'
            OR LOWER(oficio) LIKE '%' || LOWER(:texto) || '%'
            OR LOWER(categoria) LIKE '%' || LOWER(:texto) || '%'
            OR LOWER(colonias) LIKE '%' || LOWER(:texto) || '%')
          AND (:categoria IS NULL OR categoria = :categoria)
          AND (:soloDisponibles = 0 OR disponibleHoy = 1)
        ORDER BY calificacion DESC
        """
    )
    fun buscar(texto: String, categoria: String?, soloDisponibles: Int): Flow<List<TrabajadorEntity>>

    /**
     * Recalcula el promedio y el total de resenas de un trabajador.
     * Se hace en la propia consulta para que el listado nunca muestre un
     * valor desfasado respecto a la tabla de resenas.
     */
    @Query(
        """
        UPDATE trabajadores SET
            calificacion = COALESCE((SELECT AVG(estrellas) FROM resenas WHERE trabajadorId = :trabajadorId), 0),
            totalResenas = (SELECT COUNT(*) FROM resenas WHERE trabajadorId = :trabajadorId)
        WHERE id = :trabajadorId
        """
    )
    suspend fun recalcularCalificacion(trabajadorId: Long)
}
