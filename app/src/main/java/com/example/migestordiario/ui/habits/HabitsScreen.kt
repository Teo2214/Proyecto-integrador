// =============================================================
//  Habits Screen — MiGestor Diario
//  Archivo: ui/habits/HabitsScreen.kt
//
//  Pantalla de gestión de hábitos con:
//  - Tarjetas con progreso diario por hábito
//  - Botón de registrar cumplimiento (+ / reset)
//  - Barra de progreso individual
//  - Diálogo de creación/edición de hábitos
//  - FAB para agregar nuevos hábitos
// =============================================================
package com.example.migestordiario.ui.habits

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.migestordiario.data.local.entities.Habit
import com.example.migestordiario.ui.components.EmptyState
import com.example.migestordiario.ui.components.LabeledProgressBar
import com.example.migestordiario.viewmodel.HabitViewModel

/**
 * Pantalla de Hábitos.
 *
 * @param onNavigateBack  Función para volver.
 * @param viewModel       Inyectado por Hilt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onNavigateBack: () -> Unit,
    viewModel: HabitViewModel = hiltViewModel()
) {
    val habits     by viewModel.habits.collectAsStateWithLifecycle()
    val showDialog by viewModel.showDialog.collectAsStateWithLifecycle()
    val formState  by viewModel.formState.collectAsStateWithLifecycle()
    val todayLogs  by viewModel.todayLogs.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Hábitos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openNewHabitDialog() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo hábito") }
            )
        }
    ) { paddingValues ->

        if (habits.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Default.AutoAwesome,
                    title = "¡Sin hábitos todavía!",
                    subtitle = "Crea tu primer hábito con el botón +"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header con progreso global del día
                item {
                    val completedCount = habits.count { habit ->
                        val log = todayLogs.find { it.habitId == habit.id }
                        (log?.count ?: 0) >= habit.targetPerDay
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Progreso de hoy",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$completedCount de ${habits.size} hábitos completados",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            LabeledProgressBar(
                                progress = if (habits.isEmpty()) 0f
                                           else completedCount.toFloat() / habits.size,
                                label = ""
                            )
                        }
                    }
                }

                // Lista de hábitos
                items(habits, key = { it.id }) { habit ->
                    val log = todayLogs.find { it.habitId == habit.id }
                    val count = log?.count ?: 0

                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically()
                    ) {
                        HabitCard(
                            habit = habit,
                            countToday = count,
                            onLog    = { viewModel.logHabit(habit.id) },
                            onReset  = { viewModel.resetHabit(habit.id) },
                            onEdit   = { viewModel.openEditHabitDialog(habit) },
                            onDelete = { viewModel.deleteHabit(habit) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    // Diálogo de creación/edición
    if (showDialog) {
        HabitFormDialog(
            formState = formState,
            onNameChange   = viewModel::onNameChange,
            onEmojiChange  = viewModel::onEmojiChange,
            onTargetChange = viewModel::onTargetChange,
            onUnitChange   = viewModel::onUnitChange,
            onSave         = viewModel::saveHabit,
            onDismiss      = viewModel::dismissDialog
        )
    }
}

// ── Tarjeta de hábito individual ──────────────────────────────

@Composable
private fun HabitCard(
    habit: Habit,
    countToday: Int,
    onLog: () -> Unit,
    onReset: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isCompleted = countToday >= habit.targetPerDay
    val progress = (countToday.toFloat() / habit.targetPerDay).coerceIn(0f, 1f)

    // Animación del ícono de check al completar
    val checkScale by animateFloatAsState(
        targetValue = if (isCompleted) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "checkScale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Emoji + nombre
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Círculo de color con emoji
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = Color(habit.color).copy(alpha = 0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = habit.emoji,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }

                    Column {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$countToday / ${habit.targetPerDay} ${habit.unit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Botones de acción
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Check animado si completado
                    if (isCompleted) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Completado",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size((24 * checkScale).dp)
                                .padding(end = 4.dp)
                        )
                    }

                    IconButton(onClick = onLog, enabled = !isCompleted) {
                        Icon(
                            Icons.Default.AddCircle,
                            contentDescription = "Registrar cumplimiento",
                            tint = if (!isCompleted) MaterialTheme.colorScheme.primary
                                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                    IconButton(onClick = onReset) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Resetear hoy",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Barra de progreso del hábito
            Spacer(modifier = Modifier.height(12.dp))
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(600),
                label = "habitProgress"
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.small),
                color = Color(habit.color),
                trackColor = Color(habit.color).copy(alpha = 0.2f)
            )
        }
    }
}

// ── Diálogo de formulario de hábito ──────────────────────────

@Composable
private fun HabitFormDialog(
    formState: com.example.migestordiario.viewmodel.HabitFormState,
    onNameChange: (String) -> Unit,
    onEmojiChange: (String) -> Unit,
    onTargetChange: (Int) -> Unit,
    onUnitChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    // Lista de emojis sugeridos para hábitos comunes
    val suggestedEmojis = listOf("💧", "🏃", "📚", "🧘", "💊", "🥗", "😴", "✅", "🎯", "💪")
    val suggestedColors = listOf(
        0xFF6650A4L, 0xFF00897BL, 0xFF1E88E5L, 0xFFE53935L,
        0xFF43A047L, 0xFFF4511EL, 0xFF8E24AAL, 0xFF00ACC1L
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (formState.isEditing) "Editar hábito" else "Nuevo hábito")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Campo nombre
                OutlinedTextField(
                    value = formState.name,
                    onValueChange = onNameChange,
                    label = { Text("Nombre del hábito *") },
                    placeholder = { Text("Ej: Tomar agua") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = formState.name.isBlank()
                )

                // Selector de emoji
                Text("Elige un emoji", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestedEmojis.take(8).forEach { emoji ->
                        FilterChip(
                            selected = formState.emoji == emoji,
                            onClick = { onEmojiChange(emoji) },
                            label = { Text(emoji) }
                        )
                    }
                }

                // Objetivo diario
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Meta diaria:", style = MaterialTheme.typography.labelLarge)
                    IconButton(
                        onClick = { if (formState.targetPerDay > 1) onTargetChange(formState.targetPerDay - 1) }
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Menos")
                    }
                    Text(
                        text = formState.targetPerDay.toString(),
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(
                        onClick = { onTargetChange(formState.targetPerDay + 1) }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Más")
                    }
                }

                // Campo unidad
                OutlinedTextField(
                    value = formState.unit,
                    onValueChange = onUnitChange,
                    label = { Text("Unidad") },
                    placeholder = { Text("vez, vasos, km, min...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = formState.name.isNotBlank()
            ) {
                Text(if (formState.isEditing) "Actualizar" else "Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
