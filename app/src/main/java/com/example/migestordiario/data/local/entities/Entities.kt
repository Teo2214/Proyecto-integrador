// =============================================================
//  Entidades Room — MiGestor Diario
//  Archivo: data/local/entities/Entities.kt
//
//  Cada data class marcada con @Entity se convierte en una tabla
//  SQLite. Room genera el esquema automáticamente en tiempo de
//  compilación mediante KSP (Kotlin Symbol Processing).
// =============================================================
package com.example.migestordiario.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

// ── Tarea ─────────────────────────────────────────────────────

/**
 * Representa una tarea del usuario.
 *
 * @property id           Clave primaria autogenerada por Room.
 * @property title        Título corto de la tarea (obligatorio).
 * @property description  Detalle opcional.
 * @property isCompleted  true cuando el usuario la marca como hecha.
 * @property priority     1 = Baja · 2 = Media · 3 = Alta.
 * @property createdAt    Fecha ISO (yyyy-MM-dd) de creación.
 * @property dueDate      Fecha límite opcional (mismo formato).
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val priority: Int = 2,           // 1=Baja, 2=Media, 3=Alta

    // Guardamos la fecha como String ISO para compatibilidad con Room sin TypeConverter
    val createdAt: String = LocalDate.now().toString(),
    val dueDate: String? = null
)

// ── Hábito ────────────────────────────────────────────────────

/**
 * Representa un hábito que el usuario quiere rastrear diariamente.
 *
 * @property id            Clave primaria autogenerada.
 * @property name          Nombre del hábito (p.ej. "Tomar agua").
 * @property emoji         Emoji representativo (p.ej. "💧").
 * @property targetPerDay  Cantidad objetivo por día (vasos, minutos, etc.).
 * @property unit          Unidad del objetivo (vasos, min, km...).
 * @property color         Color Material3 en hex para la tarjeta.
 * @property createdAt     Fecha de creación.
 */
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val emoji: String = "✅",
    val targetPerDay: Int = 1,
    val unit: String = "vez",
    val color: Long = 0xFF6650A4,     // Color por defecto: Purple Material3
    val createdAt: String = LocalDate.now().toString()
)

// ── Registro diario de hábito ─────────────────────────────────

/**
 * Tabla de intersección: guarda cuántas veces se cumplió un hábito
 * en una fecha específica. Permite calcular rachas y porcentajes.
 *
 * Clave compuesta: (habitId, date) — un registro único por día/hábito.
 *
 * @property id         Autoincremental para facilitar consultas Room.
 * @property habitId    FK → Habit.id
 * @property date       Fecha ISO (yyyy-MM-dd).
 * @property count      Veces cumplido ese día.
 */
@Entity(
    tableName = "habit_logs",
    indices = [androidx.room.Index(value = ["habitId", "date"], unique = true)]
)
data class HabitLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val habitId: Int,
    val date: String = LocalDate.now().toString(),
    val count: Int = 0
)
