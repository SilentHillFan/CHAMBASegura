package com.example.chambasegura.data.repository

import com.example.chambasegura.data.local.Seguridad
import com.example.chambasegura.data.local.dao.UsuarioDao
import com.example.chambasegura.data.local.entity.UsuarioEntity
import com.example.chambasegura.domain.model.Usuario
import com.example.chambasegura.domain.repository.AuthRepository
import com.example.chambasegura.domain.repository.NuevoUsuario
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion local de [AuthRepository].
 *
 * Los mensajes de error se devuelven en espanol neutro desde aqui y no desde
 * la UI, para que cualquier pantalla (o test) los valide igual.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val usuarioDao: UsuarioDao
) : AuthRepository {

    override suspend fun registrar(usuario: NuevoUsuario): Result<Long> {
        val error = ValidacionCuenta.validar(usuario)
        if (error != null) return Result.failure(ExcepcionCuenta(error))

        if (usuarioDao.porCorreo(usuario.correo.trim().lowercase(Locale.ROOT)) != null) {
            return Result.failure(ExcepcionCuenta("Ese correo ya esta registrado"))
        }

        val id = usuarioDao.insertar(
            UsuarioEntity(
                nombre = usuario.nombre.trim(),
                correo = usuario.correo.trim().lowercase(Locale.ROOT),
                contrasenaHash = Seguridad.hash(usuario.contrasena),
                telefono = usuario.telefono.trim(),
                colonia = usuario.colonia.trim(),
                ineFrenteUri = usuario.ineFrenteUri,
                ineReversoUri = usuario.ineReversoUri,
                selfieUri = usuario.selfieUri,
                // La cuenta queda verificada solo si se adjunto la INE completa.
                esVerificado = usuario.ineFrenteUri != null &&
                    usuario.ineReversoUri != null &&
                    usuario.selfieUri != null
            )
        )
        return Result.success(id)
    }

    override suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): Result<Usuario> {
        if (correo.isBlank() || contrasena.isBlank()) {
            return Result.failure(ExcepcionCuenta("Captura correo y contrasena"))
        }
        val entidad = usuarioDao.porCorreo(correo.trim().lowercase(Locale.ROOT))
            ?: return Result.failure(ExcepcionCuenta("Correo o contrasena incorrectos"))

        if (!Seguridad.coincide(contrasena, entidad.contrasenaHash)) {
            return Result.failure(ExcepcionCuenta("Correo o contrasena incorrectos"))
        }
        return Result.success(entidad.aModelo())
    }

    override suspend fun obtenerPorCorreo(correo: String): Usuario? =
        usuarioDao.porCorreo(correo.trim().lowercase(Locale.ROOT))?.aModelo()

    override suspend fun actualizarVerificacion(usuarioId: Long) =
        usuarioDao.marcarVerificado(usuarioId)
}

/** Error de cuenta con mensaje listo para mostrar en la UI. */
class ExcepcionCuenta(mensaje: String) : Exception(mensaje)

fun UsuarioEntity.aModelo(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    correo = correo,
    telefono = telefono,
    colonia = colonia,
    ineFrenteUri = ineFrenteUri,
    ineReversoUri = ineReversoUri,
    selfieUri = selfieUri,
    esVerificado = esVerificado
)
