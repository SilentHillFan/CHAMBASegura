# CHAMBASegura - reglas de R8/ProGuard para el APK de produccion.
# Room genera la implementacion de los DAOs; Hilt genera el grafo de DI.
# Se conservan las anotaciones para que los generadores sigan funcionando.
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn org.slf4j.**
