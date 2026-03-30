# Documento de Arquitectura — MiGestor Diario

## 1. Resumen del proyecto

**MiGestor Diario** es una aplicación Android desarrollada en Kotlin con Jetpack Compose que permite gestionar tareas diarias y hábitos personales con persistencia local. La app integra los conocimientos de las unidades 3-6 del curso: estado, navegación, listas dinámicas, persistencia y arquitectura MVVM.

---

## 2. Arquitectura: MVVM + Repository Pattern

Se adoptó el patrón **MVVM (Model-View-ViewModel)** recomendado por Google para aplicaciones Android modernas, complementado con el **Repository Pattern** para abstraer el origen de datos.

```
UI (Compose) → ViewModel → Repository → Room / DataStore
```

### Capas

| Capa | Responsabilidad | Clases clave |
|---|---|---|
| **UI** | Renderizar estado, capturar eventos del usuario | `DashboardScreen`, `TasksScreen`, `HabitsScreen` |
| **ViewModel** | Mantener estado UI, lanzar operaciones async | `TaskViewModel`, `HabitViewModel`, `DashboardViewModel` |
| **Repository** | Única fuente de verdad, abstrae el origen de datos | `TaskRepository`, `HabitRepository` |
| **Data** | Persistencia local SQLite via Room | `AppDatabase`, `TaskDao`, `HabitDao` |

---

## 3. Decisiones técnicas principales

### 3.1 Jetpack Compose sobre Views XML
Se eligió Compose por ser el toolkit UI moderno de Android. Permite declarar la UI como función del estado, elimina el boilerplate de XML/binding y facilita la animación y el theming con Material3.

### 3.2 Room sobre DataStore para tareas/hábitos
Room (SQLite) se usa para las entidades complejas (tareas y hábitos) porque permite consultas relacionales, ordenamiento y filtrado eficiente. DataStore se reserva para preferencias simples (configuración de usuario).

### 3.3 Hilt para inyección de dependencias
Hilt (sobre Dagger) gestiona el ciclo de vida de `AppDatabase`, `TaskDao`, `HabitDao` y los Repositories como Singletons. Esto evita instancias duplicadas y facilita el testing.

### 3.4 StateFlow + collectAsStateWithLifecycle
Los ViewModels exponen `StateFlow<T>` en lugar de `LiveData` para mejor compatibilidad con Kotlin coroutines y Compose. `collectAsStateWithLifecycle` detiene la colección cuando el composable no está visible, ahorrando batería.

### 3.5 State Hoisting en formularios
Los diálogos de creación/edición siguen el patrón de *state hoisting*: el estado vive en el ViewModel, los composables reciben lambdas. Esto hace los composables stateless y más fáciles de testear.

---

## 4. Estructura de paquetes

```
com.example.migestordiario/
├── data/
│   ├── local/
│   │   ├── entities/     # Task, Habit, HabitLog (@Entity)
│   │   ├── dao/          # TaskDao, HabitDao (@Dao)
│   │   └── AppDatabase   # RoomDatabase singleton
│   └── repository/       # TaskRepository, HabitRepository
├── di/
│   └── AppModule.kt      # Módulo Hilt: provee BD y DAOs
├── ui/
│   ├── components/       # TaskCard, StatCard, LabeledProgressBar...
│   ├── dashboard/        # DashboardScreen
│   ├── tasks/            # TasksScreen + TaskFormDialog
│   ├── habits/           # HabitsScreen + HabitFormDialog + HabitCard
│   ├── navigation/       # AppNavGraph, Destinations, BottomNavItem
│   └── theme/            # MiGestorDiarioTheme, Typography
├── viewmodel/            # TaskViewModel, HabitViewModel, DashboardViewModel
└── MainActivity.kt       # Entry point + MiGestorApp (@HiltAndroidApp)
```

---

## 5. Esquema de base de datos

**Tabla `tasks`**: `id (PK)`, `title`, `description`, `isCompleted`, `priority`, `createdAt`, `dueDate`

**Tabla `habits`**: `id (PK)`, `name`, `emoji`, `targetPerDay`, `unit`, `color`, `createdAt`

**Tabla `habit_logs`**: `id (PK)`, `habitId (FK→habits)`, `date`, `count` — índice único en `(habitId, date)` para evitar duplicados por día.

---

## 6. Navegación

Navigation Compose con `NavHost` y 3 destinos: `dashboard`, `tasks`, `habits`. La `BottomNavigationBar` en `MainActivity` permite navegar con `launchSingleTop = true` y `restoreState = true` para preservar el estado de cada pantalla al volver.

---

## 7. Criterios de evaluación cubiertos

| Criterio | Implementación |
|---|---|
| Funcionalidad (30%) | CRUD completo de tareas y hábitos, dashboard con resumen real |
| Uso de Compose (20%) | LazyColumn, Card, TextField, Scaffold, AlertDialog, FilterChip, AnimatedVisibility |
| Navegación y arquitectura (20%) | NavHost 3 pantallas, MVVM con Hilt, Repository Pattern |
| Persistencia (15%) | Room con 3 tablas, DAOs con Flow reactivo |
| Diseño UX (10%) | Material3 dinámico, dark mode, animaciones spring/tween |
| Extras (5%) | Animaciones de entrada en listas, barras de progreso animadas, tabs de filtrado |
