# Registro de ejecución de pruebas

Este documento es el registro de evidencias reales. El plan de pruebas define qué ejecutar; este registro indica qué se ejecutó y qué resultado obtuvo. No convertir automáticamente los casos pendientes en aprobados.

## Estado inicial del proyecto
- Fecha de creación: 28-12-2026.
- Versión de app: no asignada para esta campaña.
- Dispositivo/emulador: pendiente.
- Build/commit de código bajo prueba: pendiente.
- Estado de ejecución: **pruebas UI instrumentadas añadidas, aún no ejecutadas**.
- Motivo: se ha implementado una primera carcasa Compose; no se ha ejecutado todavía Gradle ni un emulador Android. El temporizador, persistencia y lógica de entrenamiento siguen sin implementarse.

## Campaña UI-01 — Onboarding y navegación Compose
- Fecha: 28-12-2026.
- Alcance: primera iteración de onboarding y shell principal.
- Commit de implementación: ver PR de la rama `feature/compose-onboarding-home-shell`.
- Estado: **Pending**; CI añadida, ejecución pendiente.
- Pruebas añadidas: completar onboarding, navegar por Entrenar/Progreso/Perfil, seleccionar ubicación, iniciar y ampliar temporizador; unit tests de política y transiciones del temporizador.
- Estado CI observado: workflow Android CI en cola para el último commit; ejecuciones previas canceladas por commits posteriores (concurrency cancel-in-progress).
- No se declara ninguna prueba como Pass hasta recibir el resultado del workflow.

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
| 28-12-2026 | Especificación UX, temporizador y plan de pruebas | Documentación creada y verificada; sin ejecución de pruebas de app | Historial GitHub |
| 28-12-2026 | UI-01: onboarding y navegación Compose | Implementación y pruebas instrumentadas añadidas; ejecución pendiente | PR feature/compose-onboarding-home-shell |

## Reglas
1. Cada ejecución debe usar un commit identificable.
2. Adjuntar logs, capturas, vídeos o reportes de test cuando sea posible.
3. Registrar fallos y bloqueos sin ocultarlos.
4. Tras corregir un defecto, repetir el caso original y la regresión relacionada.
5. No marcar Pass si solo se ha revisado código o documentación.
6. No marcar una versión como lista si queda un P0 abierto.
