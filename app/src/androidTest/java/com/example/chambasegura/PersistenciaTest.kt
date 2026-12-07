package com.example.chambasegura

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.chambasegura.data.local.ChambaDatabase
import com.example.chambasegura.data.local.SeedCallback
import com.example.chambasegura.data.local.dao.ResenaDao
import com.example.chambasegura.data.local.dao.TrabajadorDao
import com.example.chambasegura.data.local.dao.UsuarioDao
import com.example.chambasegura.data.local.entity.ResenaEntity
import com.example.chambasegura.data.local.entity.TrabajadorEntity
import com.example.chambasegura.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integracion de la capa de persistencia sobre una base de datos
 * en memoria: verifican el seed, el indice unico de correo, el filtrado
 * combinado y el recalculo del promedio de calificaciones.
 */
@RunWith(AndroidJUnit4::class)
class PersistenciaTest {

    private lateinit var db: ChambaDatabase
    private lateinit var trabajadorDao: TrabajadorDao
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var resenaDao: ResenaDao

    @Before
    fun crearBase() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ChambaDatabase::class.java
        ).allowMainThreadQueries().build()

        trabajadorDao = db.trabajadorDao()
        usuarioDao = db.usuarioDao()
        resenaDao = db.resenaDao()
    }

    @After
    fun cerrarBase() {
        db.close()
    }

    private fun trabajador(
        id: Long,
        nombre: String = "Profesional $id",
        oficio: String = "Electricista",
        categoria: String = "ELECTRICISTA",
        colonias: String = "Centro",
        disponible: Boolean = true
    ) = TrabajadorEntity(
        id = id,
        nombre = nombre,
        oficio = oficio,
        categoria = categoria,
        calificacion = 0.0,
        totalResenas = 0,
        precioDesde = 200,
        colonias = colonias,
        disponibleHoy = disponible,
        verificado = true,
        experienciaAnios = 5,
        descripcion = "Descripcion $id",
        telefono = "667000000$id",
        serviciosRealizados = 10
    )

    // ------------------------------------------------------------ trabajadores

    @Test
    fun `insertar_y_consultar_trabajadores_devuelve_todo_el_catalogo`() = runBlocking {
        trabajadorDao.insertarTodos(listOf(trabajador(1), trabajador(2), trabajador(3)))

        val lista = trabajadorDao.observarTodos().first()
        assertEquals(3, lista.size)
        assertEquals(3, trabajadorDao.contar())
    }

    @Test
    fun `el_listado_sale_ordenado_por_calificacion_descendente`() = runBlocking {
        trabajadorDao.insertarTodos(
            listOf(
                trabajador(1).copy(calificacion = 3.5),
                trabajador(2).copy(calificacion = 4.9),
                trabajador(3).copy(calificacion = 4.1)
            )
        )

        val lista = trabajadorDao.observarTodos().first()
        assertEquals(listOf(2L, 3L, 1L), lista.map { it.id })
    }

    @Test
    fun `la_busqueda_combina_texto_categoria_y_disponibilidad`() = runBlocking {
        trabajadorDao.insertarTodos(
            listOf(
                trabajador(1, nombre = "Luis Cruz", categoria = "ELECTRICISTA", disponible = true),
                trabajador(2, nombre = "Maria MuÃ±oz", categoria = "PLOMERO", disponible = false),
                trabajador(3, nombre = "Ana Lopez", categoria = "ELECTRICISTA", disponible = true)
            )
        )

        // Texto libre sobre el nombre
        assertEquals(1, trabajadorDao.buscar("luis", null, 0).first().size)

        // Solo categoria
        assertEquals(2, trabajadorDao.buscar("", "ELECTRICISTA", 0).first().size)

        // Categoria + disponibilidad
        val filtrado = trabajadorDao.buscar("", "ELECTRICISTA", 1).first()
        assertEquals(listOf(1L, 3L), filtrado.map { it.id })

        // Sin coincidencias
        assertTrue(trabajadorDao.buscar("no-existe", null, 0).first().isEmpty())
    }

    @Test
    fun `la_colonia_tambien_se_busca_en_el_texto_libre`() = runBlocking {
        trabajadorDao.insertarTodos(listOf(trabajador(1, colonias = "Tres Rios, Altamira")))
        assertEquals(1, trabajadorDao.buscar("tres", null, 0).first().size)
    }

    @Test
    fun `el_texto_libre_tambien_busca_por_categoria`() = runBlocking {
        // Quien se anuncia como "Plomera" debe aparecer al buscar "plomero":
        // el genero del oficio no debe esconder resultados.
        trabajadorDao.insertarTodos(
            listOf(
                trabajador(1, nombre = "Maria Munoz", oficio = "Plomera", categoria = "PLOMERO"),
                trabajador(2, nombre = "Luis Cruz", oficio = "Tecnico", categoria = "ELECTRICISTA")
            )
        )

        // En ambos casos la coincidencia viene de la categoria: el oficio no
        // contiene el texto escrito ("Plomera" ni "Tecnico" incluyen "plomero"
        // ni "electricista").
        assertEquals(listOf(1L), trabajadorDao.buscar("plomero", null, 0).first().map { it.id })
        assertEquals(listOf(2L), trabajadorDao.buscar("electricista", null, 0).first().map { it.id })
    }

    @Test
    fun `recalcular_calificacion_promedia_y_cuenta_las_resenas`() = runBlocking {
        trabajadorDao.insertarTodos(listOf(trabajador(1).copy(calificacion = 0.0)))
        resenaDao.insertar(ResenaEntity(trabajadorId = 1, clienteNombre = "Ana", estrellas = 5, comentario = "Bien", fecha = "01/12/2026"))
        resenaDao.insertar(ResenaEntity(trabajadorId = 1, clienteNombre = "Luis", estrellas = 4, comentario = "Ok", fecha = "02/12/2026"))
        resenaDao.insertar(ResenaEntity(trabajadorId = 1, clienteNombre = "Maria", estrellas = 3, comentario = "Regular", fecha = "03/12/2026"))

        trabajadorDao.recalcularCalificacion(1)

        val actualizado = trabajadorDao.porId(1)!!
        assertEquals(4.0, actualizado.calificacion, 0.0001)
        assertEquals(3, actualizado.totalResenas)
        assertEquals(3, resenaDao.contar(1))
    }

    @Test
    fun `un_trabajador_sin_resenas_queda_en_cero`() = runBlocking {
        trabajadorDao.insertarTodos(listOf(trabajador(1).copy(calificacion = 4.5)))
        trabajadorDao.recalcularCalificacion(1)

        val actualizado = trabajadorDao.porId(1)!!
        assertEquals(0.0, actualizado.calificacion, 0.0001)
        assertEquals(0, actualizado.totalResenas)
    }

    // ------------------------------------------------------------------ seed

    @Test
    fun `el_seed_crea_doce_perfiles_con_resenas_coherentes`() = runBlocking {
        // Se replica el mismo callback que usa la app al crear la base: si el
        // SQL del seed estuviera mal, esta prueba fallaria en el dispositivo.
        val dbConSeed = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ChambaDatabase::class.java
        ).addCallback(SeedCallback()).allowMainThreadQueries().build()

        try {
            val dao = dbConSeed.trabajadorDao()
            val resenas = dbConSeed.resenaDao()

            assertEquals(12, dao.contar())

            // Lo que anuncia el listado debe coincidir con la tabla de resenas.
            dao.observarTodos().first().forEach { perfil ->
                assertEquals(
                    "total de ${perfil.nombre}",
                    perfil.totalResenas,
                    resenas.contar(perfil.id)
                )
                val promedio = resenas.observarPorTrabajador(perfil.id).first()
                    .map { it.estrellas }.average()
                assertEquals(
                    "promedio de ${perfil.nombre}",
                    perfil.calificacion,
                    promedio,
                    0.05
                )
            }
        } finally {
            dbConSeed.close()
        }
    }

    // ----------------------------------------------------------------- usuarios

    @Test
    fun `guardar_y_recuperar_usuario_por_correo`() = runBlocking {
        usuarioDao.insertar(
            UsuarioEntity(nombre = "Humberto", correo = "ayala@mail.com", contrasenaHash = "abc", telefono = "6671234567", colonia = "Centro")
        )

        val encontrado = usuarioDao.porCorreo("ayala@mail.com")
        assertNotNull(encontrado)
        assertEquals("Humberto", encontrado!!.nombre)
        assertNull(usuarioDao.porCorreo("otro@mail.com"))
    }

    @Test
    fun `el_correo_es_unico_y_el_segundo_registro_se_rechaza`() = runBlocking {
        usuarioDao.insertar(
            UsuarioEntity(nombre = "Uno", correo = "dup@mail.com", contrasenaHash = "a", telefono = "6671111111", colonia = "Centro")
        )

        val resultado = runCatching {
            usuarioDao.insertar(
                UsuarioEntity(nombre = "Dos", correo = "dup@mail.com", contrasenaHash = "b", telefono = "6672222222", colonia = "Centro")
            )
        }
        assertTrue(resultado.isFailure)
        assertEquals(1, usuarioDao.contar())
    }

    @Test
    fun `marcar_verificacion_actualiza_el_flag`() = runBlocking {
        val id = usuarioDao.insertar(
            UsuarioEntity(nombre = "Humberto", correo = "v@mail.com", contrasenaHash = "abc", telefono = "6671234567", colonia = "Centro")
        )
        assertEquals(false, usuarioDao.porCorreo("v@mail.com")!!.esVerificado)

        usuarioDao.marcarVerificado(id)
        assertEquals(true, usuarioDao.porCorreo("v@mail.com")!!.esVerificado)
    }

    // -------------------------------------------------------------- solicitudes

    @Test
    fun `la_clave_foranea_rechaza_resenas_de_trabajadores_inexistentes`() = runBlocking {
        trabajadorDao.insertarTodos(listOf(trabajador(1)))
        resenaDao.insertar(ResenaEntity(trabajadorId = 1, clienteNombre = "Ana", estrellas = 5, comentario = "", fecha = "01/12/2026"))
        assertEquals(1, resenaDao.contar(1))

        // No hay metodo de borrado en el DAO de proposito; se verifica la
        // restriccion de clave foranea insertando contra un id inexistente.
        val resultado = runCatching {
            resenaDao.insertar(ResenaEntity(trabajadorId = 999, clienteNombre = "Ana", estrellas = 5, comentario = "", fecha = "01/12/2026"))
        }
        assertTrue(resultado.isFailure)
        assertEquals(1, resenaDao.contar(1))
    }
}
