// =============================================================
//  ViewModels — MiGestor Diario
//  Archivo: viewmodel/ViewModels.kt
//
//  Los ViewModels son la capa intermedia entre UI y datos.
//  Sobreviven rotaciones de pantalla, manejan el estado UI y
//  lanzan operaciones en background usando viewModelScope.
//
//  Patrón de estado: StateFlow + UiState sellada (no var mutable en UI)
// =============================================================
package com.example.migestordiario.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.migestordiario.data.local.entities.Habit
import com.example.migestordiario.data.local.entities.Task
import com.example.migestordiario.data.repository.HabitRepository
import com.example.migestordiario.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// ── Estado UI sellado para diálogos/formularios ───────────────

/** Estado del formulario para crear/editar tarea. */
data class TaskFormState(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val priority: Int = 2,
    val dueDate: String? = null,
    val isEditing: Boolean = false
)

/** Estado del formulario para crear/editar hábito. */
data class HabitFormState(
    val id: Int = 0,
    val name: String = "",
    val emoji: String = "✅",
    val targetPerDay: Int = 1,
    val unit: String = "vez",
    val color: Long = 0xFF6650A4,
    val isEditing: Boolean = false
)

// ── TaskViewModel ─────────────────────────────────────────────

/**
 * ViewModel para la pantalla de Tareas.
 * Inyectado por Hilt con @HiltViewModel.
 */
@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    // StateFlow con lista de tareas — la UI observa con collectAsStateWithLifecycle
    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),  // 5s de gracia al salir
            initialValue = emptyList()
        )

    // Estado del formulario de creación/edición (visible cuando showDialog = true)
    private val _formState = MutableStateFlow(TaskFormState())
    val formState: StateFlow<TaskFormState> = _formState.asStateFlow()

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    // ── Acciones del usuario ──────────────────────────────────

    /** Abre el diálogo de nueva tarea con formulario vacío. */
    fun openNewTaskDialog() {
        _formState.value = TaskFormState()
        _showDialog.value = true
    }

    /** Abre el diálogo de edición con los datos de la tarea existente. */
    fun openEditTaskDialog(task: Task) {
        _formState.value = TaskFormState(
            id = task.id,
            title = task.title,
            description = task.description,
            priority = task.priority,
            dueDate = task.dueDate,
            isEditing = true
        )
        _showDialog.value = true
    }

    fun dismissDialog() { _showDialog.value = false }

    /** Actualiza el título en el formulario (state hoisting). */
    fun onTitleChange(value: String) { _formState.update { it.copy(title = value) } }
    fun onDescriptionChange(value: String) { _formState.update { it.copy(description = value) } }
    fun onPriorityChange(value: Int) { _formState.update { it.copy(priority = value) } }

    /**
     * Guarda la tarea (nueva o editada) si el título no está vacío.
     * La operación se lanza en viewModelScope → hilo IO gestionado por Room.
     */
    fun saveTask() {
        val form = _formState.value
        if (form.title.isBlank()) return

        viewModelScope.launch {
            val task = Task(
                id = form.id,
                title = form.title.trim(),
                description = form.description.trim(),
                priority = form.priority,
                dueDate = form.dueDate,
                createdAt = if (form.isEditing) form.dueDate ?: LocalDate.now().toString()
                            else LocalDate.now().toString()
            )
            repository.saveTask(task)
            _showDialog.value = false
        }
    }

    /** Alterna completado/pendiente de una tarea. */
    fun toggleTask(task: Task) {
        viewModelScope.launch { repository.toggleCompletion(task) }
    }

    /** Elimina una tarea de la base de datos. */
    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.deleteTask(task) }
    }
}

// ── HabitViewModel ────────────────────────────────────────────

/**
 * ViewModel para la pantalla de Hábitos.
 */
@HiltViewModel
class HabitViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    val habits: StateFlow<List<Habit>> = repository.allHabits
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Logs de hoy — para mostrar progreso de cada hábito
    val todayLogs = repository.todayLogs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _formState = MutableStateFlow(HabitFormState())
    val formState: StateFlow<HabitFormState> = _formState.asStateFlow()

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    fun openNewHabitDialog() {
        _formState.value = HabitFormState()
        _showDialog.value = true
    }

    fun openEditHabitDialog(habit: Habit) {
        _formState.value = HabitFormState(
            id = habit.id, name = habit.name, emoji = habit.emoji,
            targetPerDay = habit.targetPerDay, unit = habit.unit,
            color = habit.color, isEditing = true
        )
        _showDialog.value = true
    }

    fun dismissDialog() { _showDialog.value = false }
    fun onNameChange(v: String) { _formState.update { it.copy(name = v) } }
    fun onEmojiChange(v: String) { _formState.update { it.copy(emoji = v) } }
    fun onTargetChange(v: Int) { _formState.update { it.copy(targetPerDay = v) } }
    fun onUnitChange(v: String) { _formState.update { it.copy(unit = v) } }
    fun onColorChange(v: Long) { _formState.update { it.copy(color = v) } }

    fun saveHabit() {
        val form = _formState.value
        if (form.name.isBlank()) return
        viewModelScope.launch {
            repository.saveHabit(
                Habit(
                    id = form.id, name = form.name.trim(), emoji = form.emoji,
                    targetPerDay = form.targetPerDay, unit = form.unit, color = form.color
                )
            )
            _showDialog.value = false
        }
    }

    /** Registra un cumplimiento del hábito para hoy. */
    fun logHabit(habitId: Int) {
        viewModelScope.launch { repository.logHabitToday(habitId) }
    }

    /** Resetea el hábito para hoy (si el usuario tocó por error). */
    fun resetHabit(habitId: Int) {
        viewModelScope.launch { repository.resetHabitToday(habitId) }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    /**
     * Helper: dada la lista de logs de hoy, devuelve cuántas veces
     * se cumplió un hábito específico hoy.
     */
    fun countToday(habitId: Int): Int =
        todayLogs.value.find { it.habitId == habitId }?.count ?: 0
}

// ── DashboardViewModel ────────────────────────────────────────

/**
 * ViewModel del Dashboard. Combina datos de ambos repositorios
 * para mostrar el resumen del día.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    taskRepository: TaskRepository,
    habitRepository: HabitRepository
) : ViewModel() {

    // Tareas pendientes (máx. 5 para el resumen)
    val pendingTasks: StateFlow<List<Task>> = taskRepository.pendingTasks
        .map { it.take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Contador de tareas completadas hoy
    val completedToday: StateFlow<Int> = taskRepository.completedTodayCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // Hábitos del día con sus logs
    val habits: StateFlow<List<Habit>> = habitRepository.allHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayLogs = habitRepository.todayLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Fecha de hoy formateada para mostrar en el Dashboard. */
    val todayFormatted: String = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM"))
        .replaceFirstChar { it.uppercase() }

    /**
     * Porcentaje de hábitos cumplidos hoy (0f..1f).
     * Expuesto como StateFlow derivado.
     */
    val habitProgressToday: StateFlow<Float> = combine(habits, todayLogs) { hList, logs ->
        if (hList.isEmpty()) return@combine 0f
        val completed = hList.count { habit ->
            val log = logs.find { it.habitId == habit.id }
            (log?.count ?: 0) >= habit.targetPerDay
        }
        completed.toFloat() / hList.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0f)
}
