package com.example.chambasegura

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.chambasegura.background.GestorTrabajos
import com.example.chambasegura.background.NotificacionHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Punto de entrada de la inyeccion de dependencias y de WorkManager.
 *
 * Al marcar esta clase con @HiltAndroidApp, Hilt genera en tiempo de compilacion
 * el grafo completo de la aplicacion (base de datos, repositorios y view models)
 * a partir de los modulos declarados en [di]. Esto desacopla la capa de datos de
 * la de presentacion: los ViewModels no saben si los datos vienen de Room, de una
 * API o de un doble en memoria.
 *
 * Tambien implementa [Configuration.Provider] para que los workers usen el
 * [HiltWorkerFactory]: asi pueden recibir repositorios inyectados en lugar de
 * construirlos a mano.
 */
@HiltAndroidApp
class ChambaApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var notificacionHelper: NotificacionHelper

    @Inject
    lateinit var gestorTrabajos: GestorTrabajos

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        notificacionHelper.crearCanales()
        // Se encolan aqui (y no en un ViewModel) para que el refresco periodico
        // exista aunque el usuario nunca llegue a la pantalla de inicio.
        alcance.launch { gestorTrabajos.programarRefresco() }
    }
}
