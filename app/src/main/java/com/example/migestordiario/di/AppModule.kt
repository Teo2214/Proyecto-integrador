// =============================================================
//  Módulo de Inyección de Dependencias — MiGestor Diario
//  Archivo: di/AppModule.kt
//
//  Hilt necesita saber CÓMO crear cada dependencia. Este módulo
//  le indica cómo construir AppDatabase, TaskDao y HabitDao.
//  Los Repositories usan @Inject constructor, así que Hilt
//  los construye automáticamente sin @Provides.
// =============================================================
package com.example.migestordiario.di

import android.content.Context
import androidx.room.Room
import com.example.migestordiario.data.local.AppDatabase
import com.example.migestordiario.data.local.dao.HabitDao
import com.example.migestordiario.data.local.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt instalado en SingletonComponent: las instancias
 * viven mientras la aplicación está viva (misma vida que un Singleton).
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provee la instancia única de la base de datos Room.
     *
     * @ApplicationContext inyecta automáticamente el contexto
     * de aplicación sin riesgo de memory leaks.
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "migestor_database"
    )
        .fallbackToDestructiveMigration()   // Solo para desarrollo
        .build()

    /**
     * Provee el DAO de tareas a partir de la BD ya inyectada.
     * Hilt resuelve AppDatabase automáticamente (ya tiene @Provides).
     */
    @Provides
    @Singleton
    fun provideTaskDao(db: AppDatabase): TaskDao = db.taskDao()

    /**
     * Provee el DAO de hábitos de igual forma.
     */
    @Provides
    @Singleton
    fun provideHabitDao(db: AppDatabase): HabitDao = db.habitDao()
}
