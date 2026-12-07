package com.example.chambasegura.di

import android.content.Context
import androidx.work.WorkManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Expone [WorkManager] al grafo de Hilt para que [background.GestorTrabajos]
 * pueda encolar trabajos sin llamar a `WorkManager.getInstance()` desde
 * cualquier punto de la app (que seria una dependencia oculta).
 */
@Module
@InstallIn(SingletonComponent::class)
object WorkModule {

    @Provides
    @Singleton
    fun proporcionarWorkManager(@ApplicationContext contexto: Context): WorkManager =
        WorkManager.getInstance(contexto)
}
