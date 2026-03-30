// =============================================================
//  Tema Material3 — MiGestor Diario
//  Archivo: ui/theme/Theme.kt
//
//  Material3 usa un sistema de colores dinámico (Dynamic Color)
//  en Android 12+, y colores personalizados en versiones anteriores.
// =============================================================
package com.example.migestordiario.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ── Paleta clara ─────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary          = Color(0xFF6650A4),   // Violeta Material3
    onPrimary        = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    secondary        = Color(0xFF625B71),
    secondaryContainer = Color(0xFFE8DEF8),
    tertiary         = Color(0xFF7D5260),
    background       = Color(0xFFFFFBFE),
    surface          = Color(0xFFFFFBFE),
    error            = Color(0xFFB3261E)
)

// ── Paleta oscura ─────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary          = Color(0xFFD0BCFF),
    onPrimary        = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    secondary        = Color(0xFFCCC2DC),
    secondaryContainer = Color(0xFF4A4458),
    background       = Color(0xFF1C1B1F),
    surface          = Color(0xFF1C1B1F),
    error            = Color(0xFFF2B8B5)
)

/**
 * Tema principal de la aplicación.
 *
 * - En Android 12+ usa Dynamic Color (colores del fondo de pantalla).
 * - En versiones anteriores usa la paleta definida arriba.
 * - Respeta la preferencia de modo oscuro del sistema.
 */
@Composable
fun MiGestorDiarioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,      // Solo funciona en Android 12+
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = AppTypography,
        content     = content
    )
}
