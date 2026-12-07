package com.example.chambasegura.di

import android.content.Context
import androidx.room.Room
import com.example.chambasegura.data.local.ChambaDatabase
import com.example.chambasegura.data.local.SeedCallback
import com.example.chambasegura.data.local.dao.ResenaDao
import com.example.chambasegura.data.local.dao.SolicitudDao
import com.example.chambasegura.data.local.dao.TrabajadorDao
import com.example.chambasegura.data.local.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provee la base de datos y sus DAOs al grafo de Hilt.
 *
 * Todo es de alcance [SingletonComponent]: existe una sola instancia durante la
 * vida de la aplicacion, de modo que los flujos de Room son compartidos por
 * todos los ViewModels y se reflejan de inmediato en la UI.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun proporcionarBaseDatos(@ApplicationContext contexto: Context): ChambaDatabase =
        Room.databaseBuilder(contexto, ChambaDatabase::class.java, ChambaDatabase.NOMBRE)
            .addCallback(SeedCallback())
            .build()

    @Provides
    fun proporcionarTrabajadorDao(db: ChambaDatabase): TrabajadorDao = db.trabajadorDao()

    @Provides
    fun proporcionarUsuarioDao(db: ChambaDatabase): UsuarioDao = db.usuarioDao()

    @Provides
    fun proporcionarSolicitudDao(db: ChambaDatabase): SolicitudDao = db.solicitudDao()

    @Provides
    fun proporcionarResenaDao(db: ChambaDatabase): ResenaDao = db.resenaDao()
}
