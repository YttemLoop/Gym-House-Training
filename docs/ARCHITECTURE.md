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
- feature/recovery

La primera iteración puede mantenerse en un único módulo Gradle con paquetes separados. La interfaz consume casos de uso; dominio define interfaces de repositorio; datos implementa esas interfaces. La lógica de entrenamiento y las reglas de personalización no residirán en pantallas.

## Motor de personalización
Implementar como dominio puro y testeable:
- ProfileAssessment: normaliza variables declaradas y marca su procedencia/confianza.
- PlanTemplateSelector: propone plantillas según objetivos, experiencia, disponibilidad y equipamiento.
- SessionAdapter: ajusta sesión a tiempo, energía, recuperación y ubicación.
- ProgressionEngine: aplica reglas conservadoras y bloqueos de seguridad.
- ExplanationBuilder: comunica en lenguaje sencillo por qué se propone una decisión.

MVP con reglas deterministas, versionadas y transparentes. La IA generativa puede ayudar a explicar o explorar alternativas en el futuro, pero no decide autónomamente cargas, diagnósticos ni excepciones de seguridad.

## Diseño de interfaz
Jetpack Compose con Material 3, componentes reutilizables y tokens centralizados de color, tipografía, espaciado, forma y elevación. Diseñar mobile-first, con layouts adaptativos para tamaños compactos y expandidos. Separar tema visual de lógica.

Cada pantalla debe cubrir estados inicial, vacío, carga, error, offline, éxito y permiso denegado cuando aplique. Añadir accesibilidad: TalkBack, etiquetas, contraste, objetivos táctiles, escalado de texto, navegación predecible y respeto a reducir movimiento.

## Privacidad
Offline-first, base local, sin cuenta obligatoria ni envío de datos de salud a terceros en el MVP. Diseñar exportación y borrado antes de añadir sincronización. No recopilar datos sensibles innecesarios.

## Pruebas
Unitarias para dominio, selección de planes, adaptación, progresión y reglas de seguridad; DAO y migraciones; UI de flujos críticos; escenarios de dolor, fatiga, falta de datos, inventario incompleto, baja conectividad y accesibilidad.

## Pendiente
Versión mínima Android, backup/exportación, navegación, ilustraciones y sincronización futura.
