# Gym House Training

Proyecto Android de entrenamiento personal configurable para personas con distintas edades, experiencias, condiciones físicas, objetivos, disponibilidad y equipamiento. Se adapta al equipamiento disponible, con progresión responsable y especial atención a la seguridad cervical y lumbar.

## Principio de producto
**La aplicación se adapta al usuario, no al contrario.** El usuario controla duración, frecuencia, ubicación, ejercicios, guía y descansos. Puede reducir, sustituir, aplazar, omitir o descansar sin penalización. Las recomendaciones son explicables y editables.

## Personalización
El perfil combina edad opcional, experiencia, condición física percibida y observada, objetivos, disponibilidad, preferencias, recuperación y limitaciones declaradas. La edad es contexto, no un predictor automático de capacidad. Los planes se explican, se pueden editar y se adaptan gradualmente.

## Entrena en distintos lugares
La aplicación permitirá configurar varios gimnasios o ubicaciones (casa, gimnasio comunitario, hotel o espacio temporal de vacaciones), cada uno con inventario independiente. Antes de iniciar una sesión se seleccionará la ubicación y el plan se adaptará al material disponible.

- [Gimnasios y equipamiento](docs/GYMS_AND_EQUIPMENT.md)

## Rutinas personales y profesionales
El usuario podrá crear rutinas propias, revisar propuestas adaptadas o registrar programas indicados por profesionales. Las indicaciones profesionales conservarán sus parámetros y no se modificarán silenciosamente.
- [Creador y gestión de rutinas](docs/ROUTINE_BUILDER_SPEC.md)

## Plan y sesión
Rutinas flexibles, descanso y recuperación, sesiones cortas, progresión responsable, registro de series y adaptación tras ausencias.
- [Metodología](docs/TRAINING_METHODOLOGY.md)
- [Diseño de ejercicios, rutinas y progresión](docs/PROGRAMMING_AND_EXERCISE_LIBRARY.md)
- [Temporizador y descansos](docs/REST_TIMER_SPEC.md)

## UX y verificación
- [Flujos UX y especificación de pantallas](docs/UX_FLOWS_AND_SCREEN_SPEC.md)
- [Registro de implementación UI](docs/UI_IMPLEMENTATION_LOG.md)
- [Plan de pruebas funcionales y criterios de aceptación](docs/FUNCTIONAL_TEST_PLAN.md)
- [Diseño de interfaz y skills de UX/UI](docs/UI_UX_DESIGN_AND_SKILLS.md)

## APK de desarrollo
La última APK de depuración se publica en un enlace estable cuando el build y las pruebas unitarias terminan correctamente: [Descargar última APK de desarrollo](https://github.com/YttemLoop/Gym-House-Training/releases/download/latest-dev/app-debug.apk). El workflow reemplaza el mismo archivo en cada build correcto, sin conservar versiones APK antiguas en el release. Como respaldo de CI, los artefactos temporales duran 1 día y se eliminan antes de subir el siguiente. [Consultar ejecuciones de Android CI](https://github.com/YttemLoop/Gym-House-Training/actions/workflows/android-ci.yml).

## Documentación
- [Visión](docs/VISION.md)
- [Especificación funcional](docs/FUNCTIONAL_SPEC.md)
- [Arquitectura](docs/ARCHITECTURE.md)
- [Seguridad y salud](docs/SAFETY_AND_HEALTH.md)
- [Modelo de datos](docs/DATA_MODEL.md)
- [Roadmap](docs/ROADMAP.md)
- [Contribución](CONTRIBUTING.md)

Tecnología prevista: Kotlin, Jetpack Compose, Room y DataStore. Primera versión local (offline-first), sin cuenta obligatoria. Los documentos especifican el comportamiento deseado; no implican que las funciones estén ya implementadas o probadas.
