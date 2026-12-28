# Registro de ejecución de pruebas

Este documento es el registro de evidencias reales. El plan de pruebas define qué ejecutar; este registro indica qué se ejecutó y qué resultado obtuvo. No convertir automáticamente los casos pendientes en aprobados.

## Estado inicial del proyecto
- Fecha de creación: 28-12-2026.
- Versión de app: no asignada para esta campaña.
- Dispositivo/emulador: pendiente.
- Build/commit de código bajo prueba: rama `feature/compose-onboarding-home-shell`.
- Estado: **primera ejecución CI fallida; corrección de configuración aplicada y nueva ejecución en cola**.
- Motivo observado: faltaba `android.useAndroidX=true` en la raíz del proyecto Gradle Android (`android/gradle.properties`). El fallo ocurrió en `:app:checkDebugAarMetadata`, antes de compilar el código Kotlin o ejecutar tests.
- Corrección aplicada en `android/gradle.properties`: AndroidX habilitado y opciones Gradle básicas.

## Campaña UI-01 — Onboarding, navegación y temporizador
- Fecha: 28-12-2026.
- Alcance: primera iteración Compose y motor de temporizador.
- PR: https://github.com/YttemLoop/Gym-House-Training/pull/1
- Workflow observado: run `52306595681`.
- Build and unit tests: **Fail** por ausencia de `android.useAndroidX=true`.
- Android instrumented tests: **Skipped**, porque el job de compilación falló.
- Causa raíz: configuración Gradle del proyecto, no un fallo de test funcional.
- Corrección: archivo `android/gradle.properties` añadido en commit `2b41672d2a3a54a780bfdeef600f341db72f5186`; archivo raíz mal ubicado eliminado en `42b523e29110b556a0fd41751bc3b7ccbaacb87a`.
- Revalidación posterior: run `52307473762` reportado en cola/ejecución en el seguimiento anterior; resultado final no confirmado en este registro.

## Campaña ROUT-01 — Dominio y reglas de rutinas
- Fecha: 28-12-2026.
- Commit con tests: `a6a00a85148a171656bb5f24d534b1cc4bf0200d`.
- Workflow asociado: run `52308618277`.
- Estado observado: **Queued**; job `Build and unit tests` también en cola.
- Código añadido: `RoutineDomain.kt` y `RoutinePolicyTest.kt`.
- Pruebas previstas: fidelidad de rutina profesional, alternativas explícitamente autorizadas, alternativas en rutina personal, conflicto con restricciones y parámetros omitidos.
- Resultado de tests: **Not run / Pending CI**. No hay Pass declarado.
- Instrumented tests: pendientes.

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
| 28-12-2026 | UI-01: onboarding y navegación Compose | CI ejecutada; build bloqueada por configuración AndroidX; instrumented tests omitidas; revalidación pendiente | Workflow 52306595681; commits 2b41672 y 42b523e |
| 28-12-2026 | ROUT-01: dominio y política de rutinas | Código y tests añadidos; CI en cola; sin resultados | Workflow 52308618277 |

## Reglas
1. Cada ejecución debe usar un commit identificable.
2. Adjuntar logs, capturas, vídeos o reportes de test cuando sea posible.
3. Registrar fallos y bloqueos sin ocultarlos.
4. Tras corregir un defecto, repetir el caso original y la regresión relacionada.
5. No marcar Pass si solo se ha revisado código o documentación.
6. No marcar una versión como lista si queda un P0 abierto.
