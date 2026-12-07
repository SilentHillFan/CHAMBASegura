package com.example.chambasegura.di

import com.example.chambasegura.data.repository.AuthRepositoryImpl
import com.example.chambasegura.data.repository.ResenaRepositoryImpl
import com.example.chambasegura.data.repository.SolicitudRepositoryImpl
import com.example.chambasegura.data.repository.TrabajadorRepositoryImpl
import com.example.chambasegura.domain.repository.AuthRepository
import com.example.chambasegura.domain.repository.ResenaRepository
import com.example.chambasegura.domain.repository.SolicitudRepository
import com.example.chambasegura.domain.repository.TrabajadorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Enlaza cada contrato de dominio con su implementacion de datos.
 *
 * Los ViewModels dependen solo de las interfaces: si manana se cambia Room por
 * una API remota, unico archivo que cambia es la clase implementadora.
 * Este es el patron de repositorio combinado con inyeccion de dependencias.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun ligarTrabajadorRepository(impl: TrabajadorRepositoryImpl): TrabajadorRepository

    @Binds
    @Singleton
    abstract fun ligarAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun ligarSolicitudRepository(impl: SolicitudRepositoryImpl): SolicitudRepository

    @Binds
    @Singleton
    abstract fun ligarResenaRepository(impl: ResenaRepositoryImpl): ResenaRepository
}
