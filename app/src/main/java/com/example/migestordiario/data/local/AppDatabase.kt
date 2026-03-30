// =============================================================
//  AppDatabase — MiGestor Diario
//  Archivo: data/local/AppDatabase.kt
//
//  Clase singleton que representa la base de datos SQLite de la
//  aplicación. Room genera la implementación concreta en tiempo
//  de compilación a partir de las @Entity y @Dao anotadas.
// =============================================================
package com.example.migestordiario.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.migestordiario.data.local.dao.HabitDao
import com.example.migestordiario.data.local.dao.TaskDao
import com.example.migestordiario.data.local.entities.Habit
import com.example.migestordiario.data.local.entities.HabitLog
import com.example.migestordiario.data.local.entities.Task

/**
 * Base de datos principal de la app.
 *
 * - [version] debe incrementarse cuando se cambie el esquema (y proveer
 *   una Migration o usar fallbackToDestructiveMigration durante desarrollo).
 * - [exportSchema] = true en producción para mantener historial de migraciones;
 *   false aquí por simplicidad del proyecto integrador.
 */
@Database(
    entities = [Task::class, Habit::class, HabitLog::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Room genera las implementaciones concretas de estos DAOs
    abstract fun taskDao(): TaskDao
    abstract fun habitDao(): HabitDao

    companion object {
        // Volatile asegura visibilidad entre hilos (patrón singleton thread-safe)
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Retorna la instancia única de la BD, creándola si no existe.
         * Se usa solo como fallback; Hilt provee la instancia vía DI.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "migestor_database"       // nombre del archivo .db en /data/data/...
                )
                    // En producción real, reemplazar por addMigrations(MIGRATION_1_2, ...)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
