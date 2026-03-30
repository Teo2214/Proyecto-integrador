## Estructura del proyecto

```
MiGestorDiario/
├── app/
│   └── src/main/java/com/example/migestordiario/
│       ├── data/          ← Room, DAOs, Repositorios
│       ├── di/            ← Módulos Hilt
│       ├── ui/            ← Pantallas Compose
│       ├── viewmodel/     ← ViewModels
│       └── MainActivity.kt
├── gradle/
│   └── libs.versions.toml ← Version Catalog (centraliza versiones)
└── ARQUITECTURA.md        ← Documento de arquitectura
```

## Funcionalidades

### Dashboard

- Resumen del día con tarjetas de estadísticas
- Lista de tareas pendientes (top 5 por prioridad)
- Progreso de hábitos del día con barra animada

### Tareas

- Crear, editar y eliminar tareas con diálogo modal
- Marcar como completadas (con tachado animado)
- Filtrar por: Todas / Pendientes / Completadas
- Indicador de prioridad (Baja / Media / Alta)

### Hábitos

- Crear hábitos con emoji personalizado y meta diaria
- Registrar cumplimientos con botón `+`
- Barra de progreso individual animada
- Resumen de progreso global del día

## Stack tecnológico

| Tecnología            | Uso                             |
| --------------------- | ------------------------------- |
| Kotlin 2.1            | Lenguaje principal              |
| Jetpack Compose       | UI declarativa                  |
| Material3             | Sistema de diseño               |
| Navigation Compose    | Navegación entre pantallas      |
| Room                  | Persistencia SQLite             |
| Hilt                  | Inyección de dependencias       |
| Coroutines + Flow     | Programación asíncrona reactiva |
| ViewModel + StateFlow | Manejo de estado UI             |

## Arquitectura

MVVM con Repository Pattern. Ver `ARQUITECTURA.md` para detalle completo.

```
UI → ViewModel → Repository → Room (SQLite)
```
