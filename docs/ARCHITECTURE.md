# Arquitectura

Android nativo con Kotlin, Jetpack Compose, arquitectura por capas, Room, DataStore, Coroutines y Flow.

## Paquetes previstos
- core/model
- core/designsystem
- data/local
- domain
- feature/profile
- feature/equipment
- feature/exercises
- feature/planning
- feature/workout
- feature/progress

La primera iteración puede mantenerse en un único módulo Gradle con paquetes separados. La interfaz consume casos de uso; dominio define interfaces de repositorio; datos implementa esas interfaces. La lógica de entrenamiento no residirá en pantallas.

## Privacidad
Offline-first, base local, sin cuenta obligatoria ni envío de datos de salud a terceros en el MVP. Diseñar exportación y borrado antes de añadir sincronización.

## Pruebas
Unitarias para dominio y progresión; DAO y migraciones; UI de flujos críticos; escenarios de dolor, fatiga y falta de datos.

## Pendiente
Versión mínima Android, backup/exportación, navegación, ilustraciones y sincronización futura.
