// =============================================================
//  build.gradle.kts (raíz del proyecto)
//  Solo declara plugins — NO los aplica (apply false).
//  Cada módulo aplica los suyos en su propio build.gradle.kts
// =============================================================
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android)      apply false
    alias(libs.plugins.kotlin.compose)      apply false
    alias(libs.plugins.ksp)                 apply false
    alias(libs.plugins.hilt)                apply false
}
