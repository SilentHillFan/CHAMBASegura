package com.example.chambasegura.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Inserta el catalogo inicial la primera vez que Room crea el archivo.
 *
 * Room solo invoca [onCreate] cuando el archivo .db no existia, asi que el
 * seed ocurre exactamente una vez y no se duplica en cada arranque. La
 * insercion es sincrona dentro del propio callback: asi la primera consulta
 * que llegue despues ya ve el catalogo completo, sin condiciones de carrera.
 */
class SeedCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        // Se asignan los ids 1..12 de forma explicita: la tabla esta vacia en
        // este punto y de esa manera las reseñas pueden referenciarlos sin
        // tener que consultarlos de vuelta.
        val valores = SeedData.trabajadores.mapIndexed { indice, t ->
            "(" +
                "${indice + 1}, ${q(t.nombre)}, ${q(t.oficio)}, ${q(t.categoria)}, " +
                "${t.calificacion}, ${t.totalResenas}, ${t.precioDesde}, " +
                "${q(t.colonias)}, ${if (t.disponibleHoy) 1 else 0}, " +
                "${if (t.verificado) 1 else 0}, ${t.experienciaAnios}, " +
                "${q(t.descripcion)}, ${q(t.telefono)}, ${t.serviciosRealizados}" +
                ")"
        }.joinToString(",")
        db.execSQL(
            "INSERT INTO trabajadores " +
                "(id, nombre, oficio, categoria, calificacion, totalResenas, precioDesde, " +
                "colonias, disponibleHoy, verificado, experienciaAnios, descripcion, " +
                "telefono, serviciosRealizados) VALUES $valores"
        )

        // Resenas del catalogo: mantienen el promedio y el total anunciados
        // en el listado en sincronia con la tabla (ver SeedData.resenasDe).
        val resenas = SeedData.resenas().joinToString(",") { r ->
            "(" +
                "${r.trabajadorId}, ${q(r.clienteNombre)}, ${r.estrellas}, " +
                "${q(r.comentario)}, ${q(r.fecha)}, ${r.creadoEn}" +
                ")"
        }
        db.execSQL(
            "INSERT INTO resenas (trabajadorId, clienteNombre, estrellas, comentario, fecha, creadoEn) " +
                "VALUES $resenas"
        )
    }

    /** Escapa comillas simples para construir el literal SQL de forma segura. */
    private fun q(texto: String): String = "'" + texto.replace("'", "''") + "'"
}
