// =============================================================
//  Repositories — MiGestor Diario
//  Archivo: data/repository/Repositories.kt
//
//  El Repository es la ÚNICA fuente de verdad para la UI.
//  Abstrae el origen de datos (Room, DataStore, API futura) y
//  expone solo lo que los ViewModels necesitan.
//
//  Patrón: ViewModel → Repository → DAO → SQLite
// =============================================================
package com.example.migestordiario.data.repository

import com.example.migestordiario.data.local.dao.HabitDao
import com.example.migestordiario.data.local.dao.TaskDao
import com.example.migestordiario.data.local.entities.Habit
import com.example.migestordiario.data.local.entities.HabitLog
import com.example.migestordiario.data.local.entities.Task
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

// ── TaskRepository ────────────────────────────────────────────

/**
 * Repositorio de tareas. Inyectado por Hilt como Singleton.
 *
 * @param taskDao DAO generado por Room, provisto por Hilt.
 */
@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {

    /** Stream de todas las tareas. La UI observa este Flow. */
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    /** Stream de tareas pendientes para el Dashboard. */
    val pendingTasks: Flow<List<Task>> = taskDao.getPendingTasks()

    /** Stream del contador de tareas completadas hoy. */
    fun completedTodayCount(): Flow<Int> =
        taskDao.getCompletedCountToday(LocalDate.now().toString())

    /** Crea una nueva tarea o actualiza una existente. */
    suspend fun saveTask(task: Task) = taskDao.upsertTask(task)

    /** Elimina una tarea definitivamente. */
    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    /** Alterna el estado completado/pendiente de una tarea. */
    suspend fun toggleCompletion(task: Task) {
        taskDao.updateCompletion(task.id, !task.isCompleted)
    }
}

// ── HabitRepository ───────────────────────────────────────────

/**
 * Repositorio de hábitos y sus registros diarios.
 *
 * @param habitDao DAO generado por Room, provisto por Hilt.
 */
@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao
) {

    /** Stream de todos los hábitos del usuario. */
    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()

    /** Stream de todos los logs de hoy — para el Dashboard. */
    fun todayLogs(): Flow<List<HabitLog>> =
        habitDao.getLogsForToday(LocalDate.now().toString())

    /** Guarda o actualiza un hábito. */
    suspend fun saveHabit(habit: Habit) = habitDao.upsertHabit(habit)

    /** Elimina un hábito (los logs quedan huérfanos; Room los borrará si
     *  configuras ForeignKey con onDelete = CASCADE en la entidad). */
    suspend fun deleteHabit(habit: Habit) = habitDao.deleteHabit(habit)

    /**
     * Registra o actualiza el progreso de un hábito para hoy.
     *
     * Si ya existe un log para (habitId, hoy), lo incrementa en 1.
     * Si no existe, crea uno nuevo con count = 1.
     *
     * @param habitId ID del hábito a registrar.
     */
    suspend fun logHabitToday(habitId: Int) {
        val today = LocalDate.now().toString()
        val existing = habitDao.getLogForDate(habitId, today)
        if (existing != null) {
            habitDao.upsertLog(existing.copy(count = existing.count + 1))
        } else {
            habitDao.upsertLog(HabitLog(habitId = habitId, date = today, count = 1))
        }
    }

    /**
     * Resetea el conteo de un hábito para hoy a 0.
     * Útil si el usuario marcó por error.
     */
    suspend fun resetHabitToday(habitId: Int) {
        val today = LocalDate.now().toString()
        val existing = habitDao.getLogForDate(habitId, today)
        if (existing != null) {
            habitDao.upsertLog(existing.copy(count = 0))
        }
    }

    /** Conteo total de un hábito desde una fecha (para estadísticas). */
    fun getTotalSince(habitId: Int, fromDate: String): Flow<Int?> =
        habitDao.getTotalCountSince(habitId, fromDate)

    /** Total de días en que el hábito fue cumplido al menos una vez. */
    fun getTotalDaysCompleted(habitId: Int): Flow<Int> =
        habitDao.getTotalDaysCompleted(habitId)
}
