// =============================================================
//  Navegación — MiGestor Diario
//  Archivo: ui/navigation/Navigation.kt
//
//  Navigation Compose usa un NavHost con rutas tipadas.
//  Cada pantalla es un composable registrado en el grafo.
//
//  Estructura: NavHost → NavGraph → Destinations
// =============================================================
package com.example.migestordiario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.migestordiario.ui.dashboard.DashboardScreen
import com.example.migestordiario.ui.habits.HabitsScreen
import com.example.migestordiario.ui.tasks.TasksScreen

// ── Destinos de navegación ────────────────────────────────────

/**
 * Objeto que centraliza todas las rutas de la app.
 * Usar constantes evita errores de typo en los strings de navegación.
 */
object Destinations {
    const val DASHBOARD = "dashboard"
    const val TASKS     = "tasks"
    const val HABITS    = "habits"
}

// ── NavHost principal ─────────────────────────────────────────

/**
 * Define el grafo de navegación completo.
 * Se llama desde MainScreen dentro del Scaffold.
 *
 * @param navController  Controlador de navegación (creado con rememberNavController()).
 */
@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Destinations.DASHBOARD   // Pantalla inicial
    ) {
        // ── Dashboard ─────────────────────────────────────────
        composable(route = Destinations.DASHBOARD) {
            DashboardScreen(
                // Pasamos lambdas de navegación para no acoplar las pantallas al NavController
                onNavigateToTasks  = { navController.navigate(Destinations.TASKS) },
                onNavigateToHabits = { navController.navigate(Destinations.HABITS) }
            )
        }

        // ── Tareas ────────────────────────────────────────────
        composable(route = Destinations.TASKS) {
            TasksScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Hábitos ───────────────────────────────────────────
        composable(route = Destinations.HABITS) {
            HabitsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

// ── Bottom Navigation Items ───────────────────────────────────

/**
 * Modelo de datos para cada ítem de la barra de navegación inferior.
 */
data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
