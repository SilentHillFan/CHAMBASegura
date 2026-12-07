package com.example.chambasegura.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chambasegura.ui.auth.LoginScreen
import com.example.chambasegura.ui.auth.RegistroScreen
import com.example.chambasegura.ui.calificacion.CalificacionScreen
import com.example.chambasegura.ui.home.HomeScreen
import com.example.chambasegura.ui.perfil.PerfilTrabajadorScreen
import com.example.chambasegura.ui.solicitud.SolicitudScreen
import com.example.chambasegura.ui.solicitudes.SolicitudesScreen

/**
 * Rutas de la aplicacion.
 *
 * Los identificadores viajan como argumentos de navegacion, de modo que si la
 * pantalla se recrea (rotacion, cambio de configuracion) Hilt y Room recuperan
 * el mismo registro sin estado compartido estatico.
 */
object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val SOLICITUDES = "solicitudes"
    const val PERFIL = "perfil/{trabajadorId}"
    const val SOLICITUD = "solicitud/{trabajadorId}"
    const val CALIFICACION = "calificacion/{solicitudId}"

    fun perfil(id: Long) = "perfil/$id"
    fun solicitud(id: Long) = "solicitud/$id"
    fun calificacion(id: Long) = "calificacion/$id"
}

/**
 * Grafo de navegacion completo de CHAMBASegura.
 *
 * El flujo es: login -> registro (opcional) -> home -> perfil -> solicitud ->
 * calificacion -> home. `popUpTo` evita acumular pantallas atras para que el
 * boton del sistema salga del flujo de alta en lugar de recorrerlo.
 */
@Composable
fun GrafoNavegacion() {
    val controlador = rememberNavController()

    NavHost(navController = controlador, startDestination = Rutas.LOGIN) {

        composable(Rutas.LOGIN) {
            LoginScreen(
                onIniciarSesion = {
                    controlador.navigate(Rutas.HOME) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onIrRegistro = { controlador.navigate(Rutas.REGISTRO) }
            )
        }

        composable(Rutas.REGISTRO) {
            RegistroScreen(
                onAtras = { controlador.popBackStack() },
                onCreado = { controlador.popBackStack(Rutas.LOGIN, inclusive = false) }
            )
        }

        composable(Rutas.HOME) {
            HomeScreen(
                onAbrirPerfil = { id -> controlador.navigate(Rutas.perfil(id)) },
                onVerSolicitudes = { controlador.navigate(Rutas.SOLICITUDES) },
                onCerrarSesion = {
                    controlador.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.SOLICITUDES) {
            SolicitudesScreen(
                onAtras = { controlador.popBackStack() },
                onCalificar = { id -> controlador.navigate(Rutas.calificacion(id)) }
            )
        }

        composable(
            route = Rutas.PERFIL,
            arguments = listOf(navArgument("trabajadorId") { type = NavType.LongType })
        ) {
            PerfilTrabajadorScreen(
                onAtras = { controlador.popBackStack() },
                onSolicitar = { id -> controlador.navigate(Rutas.solicitud(id)) }
            )
        }

        composable(
            route = Rutas.SOLICITUD,
            arguments = listOf(navArgument("trabajadorId") { type = NavType.LongType })
        ) {
            SolicitudScreen(
                onAtras = { controlador.popBackStack() },
                onEnviado = { id ->
                    controlador.navigate(Rutas.calificacion(id)) {
                        popUpTo(Rutas.SOLICITUD) { inclusive = true }
                    }
                },
                onCancelar = { controlador.popBackStack() }
            )
        }

        composable(
            route = Rutas.CALIFICACION,
            arguments = listOf(navArgument("solicitudId") { type = NavType.LongType })
        ) {
            CalificacionScreen(
                onAtras = { controlador.popBackStack() },
                onTerminado = {
                    controlador.navigate(Rutas.HOME) {
                        popUpTo(Rutas.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}
