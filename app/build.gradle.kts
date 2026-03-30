// ============================================================
//  MiGestor Diario — build.gradle.kts (módulo :app)
//  Kotlin DSL · Android Gradle Plugin 8.x · SDK 35
// ============================================================
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // KSP para Room (reemplaza kapt en proyectos nuevos)
    alias(libs.plugins.ksp)
    // Hilt para inyección de dependencias
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.example.migestordiario"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.migestordiario"
        minSdk = 26          // API 26 = Android 8.0, cubre ~95% de dispositivos activos
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Configuración de compatibilidad Java 17 requerida por Compose y KSP
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true   // Activa el compilador de Compose
    }
}

// ── Dependencias ──────────────────────────────────────────────
dependencies {

    // ── Core Android ────────────────────────────────────────
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // ── Jetpack Compose BOM (maneja versiones coherentes) ───
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)  // íconos extra (CheckCircle, etc.)

    // ── Navigation Compose ──────────────────────────────────
    implementation(libs.androidx.navigation.compose)

    // ── Lifecycle + ViewModel ───────────────────────────────
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)  // collectAsStateWithLifecycle

    // ── Room (persistencia local SQLite) ────────────────────
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)          // extensiones coroutines
    ksp(libs.androidx.room.compiler)                // KSP genera el código DAO

    // ── DataStore (preferencias clave-valor) ────────────────
    implementation(libs.androidx.datastore.preferences)

    // ── Hilt (inyección de dependencias) ────────────────────
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)   // hiltViewModel()

    // ── Coroutines ──────────────────────────────────────────
    implementation(libs.kotlinx.coroutines.android)

    // ── Testing ─────────────────────────────────────────────
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
