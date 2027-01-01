# Gym House Training

Aplicación Android nativa de entrenamiento personal adaptable a objetivos, experiencia, preferencias, disponibilidad, recuperación declarada y equipamiento real.

## Principio de producto
**La aplicación se adapta al usuario, no al contrario.** El usuario controla duración, frecuencia, ubicación, ejercicios, guía y descansos. Puede reducir, sustituir, aplazar, omitir o descansar sin penalización. Las recomendaciones deben ser explicables y editables.

## Estado actual
Prototipo Compose 0.1.0. Incluye onboarding básico, navegación Inicio/Entrenar/Progreso/Perfil, selector demostrativo de ubicación, temporizador, constructor de rutinas y persistencia local de rutinas guardadas mediante Room con versionado inmutable. El borrador que aún no se ha guardado, el onboarding, perfil y ubicaciones siguen en memoria. No hay catálogo validado, inventarios persistidos, sesión guiada, historial de entrenamientos ni motor adaptativo. La nueva capa Room y sus pruebas están pendientes de validación CI. Consulta [roadmap](docs/ROADMAP.md), [registro de implementación](docs/UI_IMPLEMENTATION_LOG.md) y [registro de pruebas](docs/TEST_EXECUTION_LOG.md). No presentar esta versión como producto terminado.

## Producto y calidad
- [Product Blueprint](docs/PRODUCT_BLUEPRINT.md): alcance P0/P1/P2 y viajes principales.
- [Quality Gates](docs/QUALITY_GATES.md): definición verificable de calidad profesional.
- [User Research](docs/USER_RESEARCH.md): feedback público, señales y límites de evidencia.
- [Agent Team](docs/AGENT_TEAM.md): roles y protocolo de trabajo.
- [Arquitectura](docs/ARCHITECTURE.md)
- [Modelo de datos](docs/DATA_MODEL.md)
- [Especificación funcional](docs/FUNCTIONAL_SPEC.md)
- [Seguridad y salud](docs/SAFETY_AND_HEALTH.md)
- [Metodología](docs/TRAINING_METHODOLOGY.md)
- [Gimnasios y equipamiento](docs/GYMS_AND_EQUIPMENT.md)
- [Creador de rutinas](docs/ROUTINE_BUILDER_SPEC.md)
- [Temporizador y descansos](docs/REST_TIMER_SPEC.md)
- [Flujos UX y pantallas](docs/UX_FLOWS_AND_SCREEN_SPEC.md)
- [Plan de pruebas](docs/FUNCTIONAL_TEST_PLAN.md)
- [Registro de ejecución](docs/TEST_EXECUTION_LOG.md)

## Skills y agentes
- Skills compatibles con el formato abierto [Agent Skills](https://agentskills.io/specification) en .agents/skills/.
- Definiciones de agentes reutilizables en .github/agents/.
- Roles y handoffs: docs/AGENT_TEAM.md.
- Estas definiciones son instrucciones reutilizables; no implican que agentes autónomos estén ejecutándose.

## Privacidad
MVP offline-first, sin cuenta obligatoria ni envío de datos de entrenamiento/salud a terceros. La copia de seguridad automática está desactivada; la exportación y restauración serán explícitas y controladas por el usuario.

## APK de desarrollo
[Descargar última APK de desarrollo](https://github.com/YttemLoop/Gym-House-Training/releases/download/latest-dev/app-debug.apk) · [Android CI](https://github.com/YttemLoop/Gym-House-Training/actions/workflows/android-ci.yml).

La APK es de depuración. El enlace se reemplaza en cada build de desarrollo correcto. La compilación no equivale a aprobación de pruebas instrumentadas ni a versión de producción.

Tecnología actual: Kotlin, Jetpack Compose, Room 2.8.5, KSP y ViewModel para el flujo de rutinas. DataStore y persistencia de perfil/equipamiento están pendientes.
