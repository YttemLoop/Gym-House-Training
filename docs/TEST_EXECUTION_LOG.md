# Registro de ejecución de pruebas

Este documento es el registro de evidencias reales. El plan de pruebas define qué ejecutar; este registro indica qué se ejecutó y qué resultado obtuvo. No convertir automáticamente los casos pendientes en aprobados.

## Estado inicial del proyecto
- Fecha de creación: 28-12-2026.
- Versión de app: no asignada para esta campaña.
- Dispositivo/emulador: pendiente.
- Build/commit de código bajo prueba: rama `feature/compose-onboarding-home-shell`.
- Estado: **CI ejecutada; build bloqueada por configuración AndroidX**.
- Motivo: faltaba `android.useAndroidX=true` en `gradle.properties`. El fallo ocurre en `:app:checkDebugAarMetadata`, antes de compilar el código Kotlin o ejecutar tests.
- Corrección aplicada: añadido `gradle.properties` con AndroidX habilitado y opciones Gradle básicas. Pendiente nueva ejecución CI para verificar la corrección.

## Campaña UI-01 — Onboarding, navegación y temporizador
- Fecha: 28-12-2026.
- Alcance: primera iteración Compose y motor de temporizador.
- PR: https://github.com/YttemLoop/Gym-House-Training/pull/1
- Workflow observado: run `52306595681`.
- Build and unit tests: **Fail** por ausencia de `android.useAndroidX=true`.
- Android instrumented tests: **Skipped**, porque el job de compilación falló.
- Causa raíz: configuración Gradle del proyecto, no un fallo de test funcional.
- Corrección: commit `5ca1a00e05593ce179067cd3d6541d89d323e34b`, añade `gradle.properties`.
- Resultado tras corrección: pendiente de nueva ejecución CI.
- Pruebas añadidas, aún no ejecutadas: completar onboarding, navegar por Entrenar/Progreso/Perfil, seleccionar ubicación, iniciar y ampliar temporizador; unit tests de política y transiciones del temporizador.

## Plantilla por campaña

### Campaña: [ID y objetivo]
- Fecha/hora:
- Versión de app:
- Commit:
- Dispositivo y versión Android:
- Build type:
- Responsable:
- Resultado global: Pending / Pass / Fail / Blocked

| Caso | Resultado | Evidencia | Defecto / incidencia | Notas |
|---|---|---|---|---|
| TMR-01 | Pendiente | — | — | — |

## Registro histórico
| Fecha | Alcance | Resultado | Evidencia |
|---|---|---|---|
| 28-12-2026 | Especificación UX, temporizador y plan de pruebas | Documentación creada; sin ejecución de pruebas de app | Historial GitHub |
| 28-12-2026 | UI-01: onboarding y navegación Compose | CI ejecutada; build bloqueada por configuración AndroidX; instrumented tests omitidas | Workflow 52306595681; commit correctivo 5ca1a00 |

## Reglas
1. Cada ejecución debe usar un commit identificable.
2. Adjuntar logs, capturas, vídeos o reportes de test cuando sea posible.
3. Registrar fallos y bloqueos sin ocultarlos.
4. Tras corregir un defecto, repetir el caso original y la regresión relacionada.
5. No marcar Pass si solo se ha revisado código o documentación.
6. No marcar una versión como lista si queda un P0 abierto.
