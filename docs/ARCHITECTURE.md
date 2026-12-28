# Arquitectura

## Estado
Arquitectura objetivo para Android nativo: Kotlin, Jetpack Compose, Material 3, ViewModel, Coroutines/Flow, repositorios, Room y DataStore. La implementación actual sigue siendo un prototipo concentrado en MainActivity y estado Compose en memoria. No confundir objetivo con código ya implementado.

## Capas
- **UI:** pantallas y componentes Compose, navegación y semántica accesible. No accede directamente a fuentes de datos.
- **Presentation:** ViewModels con estado inmutable expuesto por StateFlow y acciones de usuario; UDF.
- **Domain:** casos de uso y reglas puras de entrenamiento, progresión, seguridad y temporizador.
- **Data:** repositorios, fuentes locales Room/DataStore y, en el futuro, fuentes remotas opt-in.
- **Core:** modelos, diseño visual, utilidades de unidades/tiempo y políticas transversales.

La primera migración puede permanecer en un único módulo Gradle con paquetes por capa/función. No dividir en múltiples módulos hasta que tamaño, build o límites de equipo lo justifiquen.

## Arquitectura Android

### Estado implementado (primera porción vertical)
- Room 2.8.5 + KSP con schema v1 para rutinas, versiones, sesiones de rutina y ejercicios.
- RoomRoutineRepository transaccional; cada guardado crea una nueva versión.
- RoutineViewModel expone StateFlow y la pantalla Compose consume el estado; no hay acceso DAO desde UI.
- Persistencia aún limitada al constructor de rutinas. Perfil, onboarding, ubicaciones, inventario, sesiones de entrenamiento y preferencias siguen pendientes.
- Pruebas instrumentadas de reapertura de base de datos y preservación de versiones añadidas; resultado CI pendiente.

- Repositorios como frontera entre UI y fuentes de datos.
- Coroutines y Flow para operaciones asíncronas; ningún trabajo de disco/red en el hilo principal.
- Room será fuente local de verdad para perfiles, ubicaciones, inventario, rutinas, sesiones y series.
- DataStore se reservará para preferencias pequeñas (tema, unidades, presets, avisos); no para registros relacionales.
- Transacciones para guardar una sesión, finalizar una sesión o crear una nueva versión de rutina.
- Migraciones Room explícitas, probadas desde cada esquema soportado. Prohibido fallback destructivo en producción.
- IDs estables, unidades explícitas y timestamps con zona/semántica definida.
- Exportación versionada y validada; restauración con vista previa y política de conflictos.
- La red no es requisito para crear o ejecutar una sesión.

## Paquetes objetivo
- core/model
- core/designsystem
- data/local
- data/repository
- domain
- feature/profile
- feature/equipment
- feature/exercises
- feature/routines
- feature/planning
- feature/workout
- feature/progress
- feature/recovery
- feature/timer
- feature/settings

## Dominio de entrenamiento
- ProfileAssessment: normaliza variables declaradas y distingue fuente/confianza.
- PlanTemplateSelector: propone plantillas según objetivo, experiencia, disponibilidad y equipo.
- SessionAdapter: ajusta la sesión a tiempo, energía, recuperación y ubicación.
- ProgressionEngine: reglas conservadoras y bloqueos de seguridad.
- ExplanationBuilder: explica por qué se propone una decisión.
- ExerciseEquivalencePolicy: valida equivalencia por patrón, estabilidad, rango, material y tolerancia.

MVP determinista, local, explicable, versionado y testeable. IA generativa no decide cargas, diagnósticos ni excepciones de seguridad.

## Modelo de rutina y sesión
- Routine representa identidad y estado actual.
- RoutineVersion es inmutable; cada cambio crea una versión nueva.
- WorkoutSession conserva snapshot de rutina, perfil, ubicación y equipo utilizados.
- PlannedSet y PerformedSet son entidades distintas.
- Editar una rutina no modifica sesiones ya realizadas.
- Bloques de ejercicio representan superseries/circuitos sin forzar una lista plana.
- Trabajo unilateral registra lado/repeticiones por lado; mancuernas registran carga por unidad y convención de volumen.

## Temporizador
- RestTimerPolicy resuelve precedencia puntual > ejercicio > plan > global.
- RestTimerEngine contiene transiciones idle/running/paused/completed/overtime/interrupted.
- RestTimerClock usa reloj monotónico inyectable.
- RestTimerRepository persiste preferencias y estado mínimo, nunca ticks por segundo.
- RestTimerNotifier emite avisos según preferencias/permisos.
- Tras reinicio de dispositivo, una referencia monotónica inválida produce estado interrumpido, no tiempo inventado.
- Llegar a cero no inicia automáticamente la serie siguiente.

## Diseño y accesibilidad
Compose + Material 3, tokens centralizados de color/tipografía/espaciado/forma, componentes reutilizables y layouts compactos/expandidos. Pantalla de sesión optimizada para una mano y atención breve. Cada pantalla define estados inicial, vacío, carga, error, offline, éxito y permiso denegado cuando aplique.
TalkBack, etiquetas y roles, contraste, objetivos táctiles de al menos 48dp, escalado al 200%, movimiento reducido y navegación predecible.

## Privacidad
Offline-first; sin cuenta obligatoria ni transferencia de datos de entrenamiento/salud a terceros. Backup automático desactivado. Exportación, restauración y borrado serán acciones explícitas. La sincronización futura requiere consentimiento opt-in, cifrado, modelo de amenazas y resolución de conflictos.

## Pruebas
Unitarias de dominio; tests de ViewModel/Flow; DAO, transacciones y migraciones; UI de journeys críticos; temporizador con reloj falso; dolor/fatiga, falta de datos, equipo incompatible, proceso destruido, segundo plano, reinicio, permisos y accesibilidad. Aplicar los [Quality Gates](QUALITY_GATES.md).

## Fuentes de arquitectura
- Android Developers, Guide to app architecture: https://developer.android.com/topic/architecture
- Android Developers, Recommendations for Android architecture: https://developer.android.com/topic/architecture/recommendations
- Android Developers, Build an offline-first app: https://developer.android.com/topic/architecture/data-layer/offline-first
