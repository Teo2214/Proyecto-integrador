// =============================================================
//  Tasks Screen — MiGestor Diario
//  Archivo: ui/tasks/TasksScreen.kt
//
//  Pantalla de gestión de tareas con:
//  - LazyColumn de todas las tareas
//  - FAB para crear nueva tarea
//  - Diálogo modal para crear/editar
//  - Swipe to delete (opcional, via IconButton)
//  - Animaciones de entrada para items
// =============================================================
package com.example.migestordiario.ui.tasks

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.migestordiario.ui.components.EmptyState
import com.example.migestordiario.ui.components.TaskCard
import com.example.migestordiario.viewmodel.TaskViewModel

/**
 * Pantalla de Tareas.
 *
 * @param onNavigateBack  Función para volver a la pantalla anterior.
 * @param viewModel       Inyectado por Hilt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    onNavigateBack: () -> Unit,
    viewModel: TaskViewModel = hiltViewModel()
) {
    val tasks       by viewModel.tasks.collectAsStateWithLifecycle()
    val showDialog  by viewModel.showDialog.collectAsStateWithLifecycle()
    val formState   by viewModel.formState.collectAsStateWithLifecycle()

    // Tab de filtrado local (All / Pending / Completed)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Todas", "Pendientes", "Completadas")

    val filteredTasks = remember(tasks, selectedTab) {
        when (selectedTab) {
            1 -> tasks.filter { !it.isCompleted }
            2 -> tasks.filter { it.isCompleted }
            else -> tasks
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Tareas") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openNewTaskDialog() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva tarea") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ── Tabs de filtro ────────────────────────────────
            TabRow(selectedTabIndex = selectedTab) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            // ── Lista de tareas ───────────────────────────────
            if (filteredTasks.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Assignment,
                    title = when (selectedTab) {
                        1 -> "No hay tareas pendientes"
                        2 -> "No hay tareas completadas"
                        else -> "No tienes tareas"
                    },
                    subtitle = "Pulsa el botón + para agregar una nueva"
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = filteredTasks,
                        key = { it.id }    // Clave estable para animaciones de reordenamiento
                    ) { task ->
                        // AnimatedVisibility con clave garantiza animación correcta al eliminar
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            TaskCard(
                                task = task,
                                onToggle = { viewModel.toggleTask(task) },
                                onEdit   = { viewModel.openEditTaskDialog(task) },
                                onDelete = { viewModel.deleteTask(task) }
                            )
                        }
                    }
                    // Espacio para el FAB
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // ── Diálogo de creación/edición ───────────────────────────
    if (showDialog) {
        TaskFormDialog(
            formState = formState,
            onTitleChange       = viewModel::onTitleChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onPriorityChange    = viewModel::onPriorityChange,
            onSave              = viewModel::saveTask,
            onDismiss           = viewModel::dismissDialog
        )
    }
}

// ── Diálogo de formulario de tarea ───────────────────────────

/**
 * Diálogo modal para crear o editar una tarea.
 * Sigue el patrón de State Hoisting: todo el estado viene de arriba.
 */
@Composable
private fun TaskFormDialog(
    formState: com.example.migestordiario.viewmodel.TaskFormState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPriorityChange: (Int) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (formState.isEditing) "Editar tarea" else "Nueva tarea"
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Campo título
                OutlinedTextField(
                    value = formState.title,
                    onValueChange = onTitleChange,
                    label = { Text("Título *") },
                    placeholder = { Text("Ej: Estudiar para el examen") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = formState.title.isBlank()
                )

                // Campo descripción
                OutlinedTextField(
                    value = formState.description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Descripción (opcional)") },
                    placeholder = { Text("Detalles adicionales...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Selector de prioridad
                Text(
                    text = "Prioridad",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "Baja", 2 to "Media", 3 to "Alta").forEach { (level, label) ->
                        FilterChip(
                            selected = formState.priority == level,
                            onClick = { onPriorityChange(level) },
                            label = { Text(label) },
                            leadingIcon = if (formState.priority == level) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = formState.title.isNotBlank()
            ) {
                Text(if (formState.isEditing) "Actualizar" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
