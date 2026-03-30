// =============================================================
//  DAOs (Data Access Objects) — MiGestor Diario
//  Archivo: data/local/dao/Daos.kt
//
//  Los DAOs son interfaces que Room convierte en implementaciones
//  concretas en tiempo de compilación. Usamos Flow<> para que
//  los ViewModels reciban actualizaciones automáticas cuando
//  cambian los datos en la BD (patrón reactivo).
// =============================================================
package com.example.migestordiario.data.local.dao

import androidx.room.*
import com.example.migestordiario.data.local.entities.Habit
import com.example.migestordiario.data.local.entities.HabitLog
import com.example.migestordiario.data.local.entities.Task
import kotlinx.coroutines.flow.Flow

// ── TaskDao ───────────────────────────────────────────────────

/**
 * DAO para operaciones CRUD sobre la tabla `tasks`.
 *
 * Todas las funciones suspend o Flow deben ejecutarse en una
 * corrutina (el ViewModel se encarga de eso).
 */
@Dao
interface TaskDao {

    /** Devuelve todas las tareas ordenadas por prioridad descendente.
     *  Flow<> garantiza que la UI se recompone si cambia la BD. */
    @Query("SELECT * FROM tasks ORDER BY priority DESC, createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    /** Solo las tareas pendientes del día actual — para el Dashboard. */
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC LIMIT 10")
    fun getPendingTasks(): Flow<List<Task>>

    /** Cantidad de tareas completadas hoy — para el indicador Dashboard. */
    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1 AND createdAt = :today")
    fun getCompletedCountToday(today: String): Flow<Int>

    /** Inserta o reemplaza si ya existe un id igual (útil para edición). */
    @Upsert
    suspend fun upsertTask(task: Task)

    /** Elimina una tarea por su objeto completo. */
    @Delete
    suspend fun deleteTask(task: Task)

    /** Actualiza el campo isCompleted sin reescribir todo el objeto. */
    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :taskId")
    suspend fun updateCompletion(taskId: Int, completed: Boolean)
}

// ── HabitDao ──────────────────────────────────────────────────

/**
 * DAO para hábitos y sus registros diarios.
 */
@Dao
interface HabitDao {

    /** Stream de todos los hábitos, ordenados por creación. */
    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun getAllHabits(): Flow<List<Habit>>

    /** Inserta o actualiza un hábito. */
    @Upsert
    suspend fun upsertHabit(habit: Habit)

    /** Elimina un hábito y sus logs en cascada (ver FK en AppDatabase). */
    @Delete
    suspend fun deleteHabit(habit: Habit)

    // ── HabitLog ─────────────────────────────────────────────

    /** Log de un hábito en una fecha específica (puede ser null si no existe). */
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getLogForDate(habitId: Int, date: String): HabitLog?

    /** Todos los logs de hoy — para calcular el porcentaje en el Dashboard. */
    @Query("SELECT * FROM habit_logs WHERE date = :today")
    fun getLogsForToday(today: String): Flow<List<HabitLog>>

    /** Inserta o actualiza un log (si ya existe el mismo habitId+date). */
    @Upsert
    suspend fun upsertLog(log: HabitLog)

    /**
     * Suma de conteos de un hábito en los últimos N días —
     * usado para la visualización de progreso semanal.
     */
    @Query("""
        SELECT SUM(count) FROM habit_logs
        WHERE habitId = :habitId AND date >= :fromDate
    """)
    fun getTotalCountSince(habitId: Int, fromDate: String): Flow<Int?>

    /** Cantidad de días distintos en que se cumplió al menos 1 vez (racha base). */
    @Query("""
        SELECT COUNT(DISTINCT date) FROM habit_logs
        WHERE habitId = :habitId AND count > 0
    """)
    fun getTotalDaysCompleted(habitId: Int): Flow<Int>
}
