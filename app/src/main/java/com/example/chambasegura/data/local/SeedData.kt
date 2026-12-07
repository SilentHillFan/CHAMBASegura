package com.example.chambasegura.data.local

import com.example.chambasegura.data.local.entity.TrabajadorEntity

/**
 * Catalogo inicial de profesionales de Los Mochis, Sinaloa.
 *
 * Se inserta una sola vez (Room ejecuta [Callback.onCreate] la primera vez que
 * se crea el archivo .db). Los nombres, oficios y colonias son de muestra y
 * representan los 12 perfiles que se describen en la Actividad 6.1.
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
}
