// =============================================================
//  Dashboard Screen — MiGestor Diario
//  Archivo: ui/dashboard/DashboardScreen.kt
//
//  Pantalla principal que muestra el resumen del día:
//  - Saludo con fecha
//  - Tarjetas de estadísticas (tareas completadas, hábitos)
//  - Lista de tareas pendientes (máx 5)
//  - Barra de progreso de hábitos
// =============================================================
package com.example.migestordiario.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.migestordiario.ui.components.*
import com.example.migestordiario.viewmodel.DashboardViewModel

/**
 * Pantalla principal / Dashboard.
 *
 * Recibe lambdas de navegación para no acoplarse al NavController
 * (principio de inversión de dependencias en UI).
 *
 * @param onNavigateToTasks  Navega a la pantalla de Tareas.
 * @param onNavigateToHabits Navega a la pantalla de Hábitos.
 * @param viewModel          Inyectado automáticamente por Hilt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToTasks: () -> Unit,
    onNavigateToHabits: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    // ── Recolección de estado ─────────────────────────────────
    // collectAsStateWithLifecycle detiene la colección del Flow cuando
    // el composable no está visible, ahorrando recursos.
    val pendingTasks    by viewModel.pendingTasks.collectAsStateWithLifecycle()
    val completedToday  by viewModel.completedToday.collectAsStateWithLifecycle()
    val habitProgress   by viewModel.habitProgressToday.collectAsStateWithLifecycle()
    val habits          by viewModel.habits.collectAsStateWithLifecycle()
    val todayLogs       by viewModel.todayLogs.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "¡Hola! 👋",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = viewModel.todayFormatted,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Tarjetas de estadísticas ───────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        value = completedToday.toString(),
                        label = "Tareas hoy",
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = "${(habitProgress * 100).toInt()}%",
                        label = "Hábitos",
                        icon = Icons.Default.Star,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = pendingTasks.size.toString(),
                        label = "Pendientes",
                        icon = Icons.Default.List,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Sección: Tareas pendientes ─────────────────────
            item {
                SectionHeader(
                    title = "Tareas pendientes",
                    actionLabel = "Ver todas",
                    onAction = onNavigateToTasks
                )
            }

            if (pendingTasks.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.CheckCircle,
                        title = "¡Sin tareas pendientes!",
                        subtitle = "Toca 'Ver todas' para agregar nuevas tareas"
                    )
                }
            } else {
                items(pendingTasks, key = { it.id }) { task ->
                    // Animación de entrada para cada elemento de la lista
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        // En el Dashboard solo mostramos la info, sin editar/eliminar
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (task.description.isNotBlank()) {
                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                PriorityChip(
                                    priority = task.priority,
                                    color = when (task.priority) {
                                        3 -> MaterialTheme.colorScheme.error
                                        2 -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.secondary
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ── Sección: Progreso de hábitos ──────────────────
            item {
                SectionHeader(
                    title = "Hábitos de hoy",
                    actionLabel = "Gestionar",
                    onAction = onNavigateToHabits
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        LabeledProgressBar(
                            progress = habitProgress,
                            label = "Progreso general"
                        )

                        if (habits.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            // Mini lista de hábitos con indicador individual
                            habits.take(4).forEach { habit ->
                                val log = todayLogs.find { it.habitId == habit.id }
                                val count = log?.count ?: 0
                                val done = count >= habit.targetPerDay

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(text = habit.emoji)
                                        Text(
                                            text = habit.name,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "$count/${habit.targetPerDay} ${habit.unit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (done) {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = "Cumplido",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (habits.size > 4) {
                                Text(
                                    text = "+${habits.size - 4} hábitos más",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No tienes hábitos todavía. ¡Crea uno!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Espacio al final para el FAB
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

// ── Componente auxiliar: encabezado de sección ────────────────

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        TextButton(onClick = onAction) {
            Text(text = actionLabel)
        }
    }
}
