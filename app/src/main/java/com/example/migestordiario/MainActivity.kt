// =============================================================
//  Punto de entrada — MiGestor Diario
//  Archivo: MainActivity.kt + MiGestorApp.kt
// =============================================================
package com.example.migestordiario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.migestordiario.ui.navigation.AppNavGraph
import com.example.migestordiario.ui.navigation.BottomNavItem
import com.example.migestordiario.ui.navigation.Destinations
import com.example.migestordiario.ui.theme.MiGestorDiarioTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp

// ── Application class ─────────────────────────────────────────

/**
 * Clase Application anotada con @HiltAndroidApp.
 * Esta anotación genera el componente Hilt de nivel aplicación
 * que actúa como padre de todos los demás contenedores Hilt.
 *
 * IMPORTANTE: registrar en AndroidManifest.xml:
 *   android:name=".MiGestorApp"
 */
@HiltAndroidApp
class MiGestorApp : android.app.Application()

// ── MainActivity ──────────────────────────────────────────────

/**
 * Actividad principal. @AndroidEntryPoint permite a Hilt inyectar
 * dependencias en esta actividad y en los ViewModels asociados.
 *
 * enableEdgeToEdge() activa el diseño de borde a borde (Android 15+).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiGestorDiarioTheme {
                AppContent()
            }
        }
    }
}

// ── Composable raíz de la aplicación ─────────────────────────

/**
 * Composable raíz que configura:
 * - NavController para toda la app
 * - Scaffold con BottomNavigationBar
 * - AppNavGraph con las 3 pantallas
 *
 * Nota: renombrado a AppContent para evitar colisión con
 * la clase Application MiGestorApp del mismo archivo.
 */
@Composable
private fun AppContent() {
    val navController = rememberNavController()

    // Observamos el destino actual para resaltar el ítem correcto en la BottomBar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Definición de los ítems de la barra inferior
    val bottomNavItems = listOf(
        BottomNavItem(
            label = "Inicio",
            route = Destinations.DASHBOARD,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Filled.Home
        ),
        BottomNavItem(
            label = "Tareas",
            route = Destinations.TASKS,
            selectedIcon = Icons.Filled.Assignment,
            unselectedIcon = Icons.Filled.Assignment
        ),
        BottomNavItem(
            label = "Hábitos",
            route = Destinations.HABITS,
            selectedIcon = Icons.Filled.AutoAwesome,
            unselectedIcon = Icons.Filled.AutoAwesome
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == item.route)
                                    item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) },
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                // Evita crear múltiples instancias del mismo destino
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            navController = navController
        )
        // Nota: el padding del Scaffold lo maneja cada pantalla
        // individualmente a través de Scaffold's paddingValues
    }
}
