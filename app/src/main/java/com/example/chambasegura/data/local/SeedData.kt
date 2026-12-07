package com.example.chambasegura.data.local

import com.example.chambasegura.data.local.entity.ResenaEntity
import com.example.chambasegura.data.local.entity.TrabajadorEntity

/**
 * Catalogo inicial de profesionales de Los Mochis, Sinaloa.
 *
 * Se inserta una sola vez (Room ejecuta [Callback.onCreate] la primera vez que
 * se crea el archivo .db). Los nombres, oficios y colonias son de muestra y
 * representan los 12 perfiles que se describen en la Actividad 6.1.
 *
 * Junto con cada perfil se siembran tambien sus resenas: de esa forma el
 * promedio y el total que muestra el listado **coinciden** con el contenido de
 * la tabla `resenas` (si solo existieran los contadores, el perfil diria
 * "87 resenas" con la lista vacia, lo cual es una contradiccion visible).
 */
object SeedData {

    val trabajadores: List<TrabajadorEntity> = listOf(
        TrabajadorEntity(
            nombre = "Luis Angel Cruz", oficio = "Electricista", categoria = "ELECTRICISTA",
            calificacion = 4.9, totalResenas = 87, precioDesde = 250,
            colonias = "Centro, Tres Rios, Guadalupe", disponibleHoy = true, verificado = true,
            experienciaAnios = 12, descripcion = "Instalaciones, cortocircuitos y tableros. Atencion el mismo dia.",
            telefono = "6671234501", serviciosRealizados = 340
        ),
        TrabajadorEntity(
            nombre = "Maria Leticia Muñoz", oficio = "Plomera", categoria = "PLOMERO",
            calificacion = 4.8, totalResenas = 64, precioDesde = 200,
            colonias = "Villas del Rey, Centro, Altamira", disponibleHoy = true, verificado = true,
            experienciaAnios = 9, descripcion = "Fugas, destapaciones y cambio de tuberia en general.",
            telefono = "6671234502", serviciosRealizados = 289
        ),
        TrabajadorEntity(
            nombre = "Angel Uriel Verdugo", oficio = "Carpintero", categoria = "CARPINTERO",
            calificacion = 4.7, totalResenas = 52, precioDesde = 300,
            colonias = "Centro, Reforma, Sinaloa", disponibleHoy = false, verificado = true,
            experienciaAnios = 15, descripcion = "Muebles a medida, puertas y cocinas integrales.",
            telefono = "6671234503", serviciosRealizados = 210
        ),
        TrabajadorEntity(
            nombre = "Humberto Ayala", oficio = "Pintor", categoria = "PINTOR",
            calificacion = 4.9, totalResenas = 71, precioDesde = 180,
            colonias = "Tres Rios, Universitarios, Centro", disponibleHoy = true, verificado = true,
            experienciaAnios = 7, descripcion = "Interior y exterior, acabados con textura y vinil.",
            telefono = "6671234504", serviciosRealizados = 198
        ),
        TrabajadorEntity(
            nombre = "Jose Guadalupe Gutierrez", oficio = "Albañil", categoria = "ALBANIL",
            calificacion = 4.6, totalResenas = 45, precioDesde = 350,
            colonias = "Guadalupe, Anahuac, Nuevo Mexico", disponibleHoy = true, verificado = false,
            experienciaAnios = 20, descripcion = "Obra civil, cimentacion, block y concreto.",
            telefono = "6671234505", serviciosRealizados = 415
        ),
        TrabajadorEntity(
            nombre = "Carlos Eduardo Salas", oficio = "Gasfitero", categoria = "GASFITERO",
            calificacion = 4.8, totalResenas = 38, precioDesde = 220,
            colonias = "Centro, Las Quintas, Reforma", disponibleHoy = false, verificado = true,
            experienciaAnios = 6, descripcion = "Calentadores, estufas y lineas de gas LP.",
            telefono = "6671234506", serviciosRealizados = 156
        ),
        TrabajadorEntity(
            nombre = "Ana Sofía Rentería", oficio = "Reparación de celulares", categoria = "CELULAR",
            calificacion = 4.9, totalResenas = 120, precioDesde = 150,
            colonias = "Centro, Tres Rios", disponibleHoy = true, verificado = true,
            experienciaAnios = 8, descripcion = "Pantallas, baterias y microsoldadura. Garantia 30 dias.",
            telefono = "6671234507", serviciosRealizados = 980
        ),
        TrabajadorEntity(
            nombre = "Roberto Valdez", oficio = "Reparación de computadoras", categoria = "COMPUTADORA",
            calificacion = 4.7, totalResenas = 66, precioDesde = 200,
            colonias = "Universitarios, Centro, Altamira", disponibleHoy = true, verificado = false,
            experienciaAnios = 11, descripcion = "Mantenimiento, formateo, recuperacion de datos y redes.",
            telefono = "6671234508", serviciosRealizados = 430
        ),
        TrabajadorEntity(
            nombre = "Miguel Angel Fonseca", oficio = "Jardinero", categoria = "JARDINERO",
            calificacion = 4.5, totalResenas = 29, precioDesde = 250,
            colonias = "Villas del Rey, Sinaloa, Nuevo Mexico", disponibleHoy = true, verificado = false,
            experienciaAnios = 5, descripcion = "Poda, jardines y mantenimiento de areas verdes.",
            telefono = "6671234509", serviciosRealizados = 122
        ),
        TrabajadorEntity(
            nombre = "Claudia Herrera", oficio = "Limpieza", categoria = "LIMPIEZA",
            calificacion = 4.8, totalResenas = 58, precioDesde = 160,
            colonias = "Centro, Tres Rios, Guadalupe", disponibleHoy = true, verificado = true,
            experienciaAnios = 6, descripcion = "Limpieza profunda, postobra y de oficinas.",
            telefono = "6671234510", serviciosRealizados = 275
        ),
        TrabajadorEntity(
            nombre = "Francisco Javier Ochoa", oficio = "Mudanzas", categoria = "MUDANZA",
            calificacion = 4.6, totalResenas = 33, precioDesde = 400,
            colonias = "Tres Rios, Altamira, Anahuac", disponibleHoy = false, verificado = true,
            experienciaAnios = 10, descripcion = "Personal, camion y embalaje incluido.",
            telefono = "6671234511", serviciosRealizados = 198
        ),
        TrabajadorEntity(
            nombre = "Ignacio Zamora", oficio = "Cerrajero", categoria = "SEGURIDAD",
            calificacion = 4.9, totalResenas = 47, precioDesde = 280,
            colonias = "Centro, Reforma, Las Quintas", disponibleHoy = true, verificado = true,
            experienciaAnios = 13, descripcion = "Apertura de puertas, cerraduras y casetes.",
            telefono = "6671234512", serviciosRealizados = 305
        )
    )

    /** Clientes de muestra que aparecen en las reseñas sembradas. */
    private val clientes = listOf(
        "Ana Belen Rodriguez", "Carlos Mendoza", "Fernanda Lopez", "Ricardo Palma",
        "Sofia Estrada", "Jorge Villalobos", "Paola Rios", "Mateo Sandoval",
        "Gabriela Torres", "Hector Zamudio", "Valeria Ochoa", "Ignacio Rubio"
    )

    /** Comentarios breves y neutros, en espanol. */
    private val comentarios = listOf(
        "Trabajo rapido y limpio, recomendado.",
        "Llego a la hora acordada y resolvio el problema.",
        "Buen trato y precio justo.",
        "Explico bien que iba a hacer antes de empezar.",
        "Quedo todo funcionando a la primera.",
        "Muy profesional, volvere a llamarlo.",
        "Puntual y con las herramientas necesarias.",
        "Cumplio con lo prometido."
    )

    /** Fechas en formato dd/MM/yyyy, de la mas reciente a la mas antigua. */
    private val fechas = listOf(
        "28/11/2026", "21/11/2026", "14/11/2026", "07/11/2026",
        "31/10/2026", "24/10/2026", "17/10/2026", "10/10/2026"
    )

    /**
     * Resenas consistentes con `calificacion` y `totalResenas` de cada perfil.
     *
     * El promedio objetivo tiene un decimal, asi que se parte de 4 estrellas y
     * se sube a 5 la cantidad de reseñas necesaria para alcanzar la suma
     * `round(promedio * total)`. Con eso `AVG(estrellas)` devuelve el mismo
     * valor que anuncia el listado y `COUNT(*)` coincide con el total.
     *
     * @param idTrabajador id con el que quedo registrado el perfil (1..12).
     */
    fun resenasDe(idTrabajador: Long): List<ResenaEntity> {
        val indice = (idTrabajador - 1).toInt().coerceIn(0, trabajadores.size - 1)
        val perfil = trabajadores[indice]
        val total = perfil.totalResenas
        val suma = Math.round(perfil.calificacion * total).toInt()
        // Sobre una base de 4 estrellas, cuantas deben subir a 5.
        val deCinco = (suma - 4 * total).coerceIn(0, total)
        val unDia = 24L * 60 * 60 * 1000
        val ahora = System.currentTimeMillis()

        return (0 until total).map { i ->
            ResenaEntity(
                trabajadorId = idTrabajador,
                clienteNombre = clientes[(indice + i) % clientes.size],
                estrellas = if (i < deCinco) 5 else 4,
                comentario = comentarios[(indice * 3 + i) % comentarios.size],
                fecha = fechas[(indice + i) % fechas.size],
                creadoEn = ahora - i * unDia
            )
        }
    }

    /** Todas las reseñas del catalogo, listas para una unica insercion. */
    fun resenas(): List<ResenaEntity> =
        trabajadores.flatMapIndexed { indice, _ -> resenasDe((indice + 1).toLong()) }
}
