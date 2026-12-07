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
        val valores = SeedData.trabajadores.joinToString(",") { t ->
            "(" +
                "${q(t.nombre)}, ${q(t.oficio)}, ${q(t.categoria)}, " +
                "${t.calificacion}, ${t.totalResenas}, ${t.precioDesde}, " +
                "${q(t.colonias)}, ${if (t.disponibleHoy) 1 else 0}, " +
                "${if (t.verificado) 1 else 0}, ${t.experienciaAnios}, " +
                "${q(t.descripcion)}, ${q(t.telefono)}, ${t.serviciosRealizados}" +
                ")"
        }
        db.execSQL(
            "INSERT INTO trabajadores " +
                "(nombre, oficio, categoria, calificacion, totalResenas, precioDesde, " +
                "colonias, disponibleHoy, verificado, experienciaAnios, descripcion, " +
                "telefono, serviciosRealizados) VALUES $valores"
        )
    }

    /** Escapa comillas simples para construir el literal SQL de forma segura. */
    private fun q(texto: String): String = "'" + texto.replace("'", "''") + "'"
}
