package com.example.chambasegura.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.chambasegura.data.local.dao.ResenaDao
import com.example.chambasegura.data.local.dao.SolicitudDao
import com.example.chambasegura.data.local.dao.TrabajadorDao
import com.example.chambasegura.data.local.dao.UsuarioDao
import com.example.chambasegura.data.local.entity.ResenaEntity
import com.example.chambasegura.data.local.entity.SolicitudEntity
import com.example.chambasegura.data.local.entity.TrabajadorEntity
import com.example.chambasegura.data.local.entity.UsuarioEntity

/**
 * Base de datos de la aplicacion.
 *
 * La app funciona 100% local: no hay backend, por lo que [SeedData] puebla el
 * catalogo la primera vez que se abre (Room solo ejecuta `onCreate` una vez).
 * Ese es el punto de integracion futuro con una API: sustituir el seed y los
 * DAO por llamadas de red sin cambiar la interfaz de los repositorios.
 */
@Database(
    entities = [
        TrabajadorEntity::class,
        UsuarioEntity::class,
        SolicitudEntity::class,
        ResenaEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ChambaDatabase : RoomDatabase() {

    abstract fun trabajadorDao(): TrabajadorDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun solicitudDao(): SolicitudDao
    abstract fun resenaDao(): ResenaDao

    companion object {
        const val NOMBRE = "chambasegura.db"
    }
}
