# Registro de decisiones de producto y arquitectura

Añadir cada decisión con fecha, contexto, alternativas y consecuencias. No borrar decisiones anteriores; una revocación se registra como una decisión posterior.

## D-001 — Aplicación configurable
- Fecha: 28-12-2026 · Estado: Aprobada.
- Adaptar planes a objetivos, experiencia, condición percibida/observada, disponibilidad, preferencias, recuperación, restricciones declaradas y equipo real.
- Motivo: la capacidad no se deduce de edad o etiqueta general.

## D-002 — Edad opcional y no determinante
- Fecha: 28-12-2026 · Estado: Aprobada.
- No exigir fecha de nacimiento; edad/franja opcional. Reglas basadas en variables individuales.

## D-003 — Adaptación a tiempo y energía
- Fecha: 28-12-2026 · Estado: Aprobada.
- Permitir sesión completa, corta, reprogramar, recuperación activa o descanso; no acumular sesiones perdidas.

## D-004 — Varias ubicaciones
- Fecha: 28-12-2026 · Estado: Aprobada.
- Casa, urbanización, gimnasio comercial y ubicación temporal; inventario aislado y snapshot histórico.

## D-005 — Temporizador flexible
- Fecha: 28-12-2026 · Estado: Aprobada.
- Descansos globales/plan/ejercicio/puntual; pausar, reanudar, extender, retrasar y finalizar. No iniciar automáticamente la siguiente serie.

## D-006 — Valor inicial de descanso
- Fecha: 28-12-2026 · Estado: Provisional y editable.
- 90 s iniciales, presets editables 30/45/60/90/120/180 s y rango 0–600 s. No es recomendación universal.

## D-007 — Motor determinista
- Fecha: 28-12-2026 · Estado: Aprobada.
- Reglas locales, explicables, versionadas y testeables; IA no decide cargas, diagnósticos ni excepciones de seguridad.

## D-008 — Privacidad offline-first
- Fecha: 28-12-2026 · Estado: Aprobada.
- MVP sin cuenta obligatoria ni envío de datos de salud/entrenamiento a terceros.

## D-009 — Estados de calidad separados
- Fecha: 28-12-2026 · Estado: Aprobada.
- Distinguir Diseñado, Implementado, Compilado, Probado, Verificado manualmente y Publicado.

## D-010 — Atención prudente a molestias cervicales/lumbares
- Fecha: 28-12-2026 · Estado: Aprobada.
- Sin diagnóstico; registro opcional y bloqueo de progresión. Síntomas nuevos/progresivos o neurológicos activan detención y orientación sanitaria.

## D-011 — Especificar antes de ampliar lógica
- Fecha: 28-12-2026 · Estado: Aprobada.
- Documentar UX, estados y pruebas antes de implementar cada flujo.

## D-012 — Producto profesional orientado a journeys completos
- Fecha: 28-12-2026 · Estado: Aprobada por solicitud explícita del propietario.
- Adoptar Product Blueprint P0/P1/P2 y Quality Gates como criterio rector. Priorizar sesión guiada, registro rápido, historial, persistencia, fiabilidad, accesibilidad y privacidad frente a funcionalidades accesorias.
- Motivo: una app profesional debe resolver el ciclo completo de preparar, ejecutar, registrar, revisar y adaptar entrenamiento.
- Consecuencia: roadmap reorganizado por journeys y calidad; no se declara MVP profesional hasta completar todos los P0.

## D-013 — Copias de seguridad explícitas
- Fecha: 28-12-2026 · Estado: Aprobada.
- Desactivar backup automático Android mientras el producto prometa almacenamiento local sin transferencia implícita. Diseñar exportación/restauración manual y controlada por el usuario.
- Motivo: evitar contradicción entre offline-first y respaldo cloud del sistema.
- Consecuencia: android:allowBackup=false en el manifiesto; revisar también data extraction rules al implementar persistencia.

## D-014 — Skills y roles de agentes versionados
- Fecha: 28-12-2026 · Estado: Aprobada.
- Mantener skills en formato abierto Agent Skills bajo .agents/skills y roles reutilizables bajo .github/agents. Los roles no implican ejecución autónoma.
- Motivo: trabajo repetible, auditable y especializado.
- Consecuencia: cada rol tiene alcance, handoffs y criterios; el responsable del producto conserva la decisión final.


## D-015 — Persistencia local de rutinas con versiones inmutables
- Fecha: 28-12-2026 · Estado: Aprobada.
- Room es fuente local de verdad para rutinas guardadas. Cada guardado crea una nueva RoutineVersion dentro de una transacción; las versiones anteriores no se modifican. UI consume el repositorio mediante ViewModel/StateFlow.
- Motivo: evitar pérdida de rutinas y preservar fidelidad histórica desde el primer dato persistente.
- Consecuencia: Room schema v1 contiene routines, routine_versions, routine_days y routine_exercises; migraciones futuras deben ser explícitas y probadas. El backup automático permanece desactivado; exportación/restauración manual queda pendiente.


## D-016 — Registro de series FORJA por serie
- Fecha: 28-12-2026 · Estado: Aprobada la interacción; implementación inicial en validación.
- Peso y repeticiones son propiedades individuales de cada serie. Se editan inline mediante −/+ y toque en la cifra para teclado numérico. Registrar crea un snapshot; cualquier serie registrada puede editarse mediante acción explícita y se reemplaza sin duplicación; deshacer revierte el último registro. Cambiar una serie no debe modificar las demás.
- Motivo: rapidez con una mano y precisión de entrada, sin imponer diales ni gestos mantenidos.
- Consecuencia: incremento de peso inicial de 0,5 kg como control provisional configurable más adelante; la unidad y el paso deberán proceder de equipo/preferencias reales antes de integrarse con inventario. La sesión libre actual no persiste; Room para sesiones/series es requisito antes de declarar el flujo completo.


## D-017 — Sesiones y series persistidas localmente
- Fecha: 28-12-2026 · Estado: Aprobada para primera implementación; validación CI pendiente.
- Room schema v2 añade `workout_sessions`, `workout_session_exercises` y `workout_sets`. Una sesión conserva estado, fechas, ubicación declarada y referencias opcionales a la rutina/version de origen. Cada ejercicio de sesión conserva un snapshot de nombre y parámetros; cada serie tiene ID estable, posición, carga/unidad, repeticiones, RPE/RIR opcionales, estado y timestamp.
- El guardado de una serie es transaccional. Editar usa el ID de la serie existente; si el ID ya no existe, la operación falla en lugar de insertar una serie nueva. El ViewModel impide dobles envíos mientras una escritura está en curso. Deshacer elimina solo la última serie.
- Motivo: evitar pérdida de entrenamiento y preservar el contexto exacto de lo realizado aunque cambien rutinas o catálogo.
- Consecuencia: migración explícita `MIGRATION_1_2`, sin borrado destructivo. FORJA abre/recupera sesión activa, registra/edita/deshace series y pausa/reanuda. La integración con rutina, ubicación persistida, temporizador persistente, cierre/resumen, historial y exportación quedan pendientes.
- Unidad de carga actual: kg en sesión libre; paso de UI provisional de 0,5 kg. Debe integrarse con preferencias e inventario antes de ofrecer configuración avanzada.


## D-017 — Separar biblioteca, plantillas, rutinas y ejecución

- **Fecha:** 2026-12-30
- **Estado:** adoptada para la implementación inicial.
- **Decisión:** la biblioteca define ejercicios y variantes; las plantillas son puntos de partida editables; las rutinas guardadas contienen sesiones y ejercicios ordenados; FORJA ejecuta una sesión libre o un snapshot de una versión de rutina.
- **Motivo:** evitar mezclar catálogo, programación y ejecución. El historial debe registrar lo realizado, sin que editar la rutina reescriba sesiones pasadas.
- **Consecuencia:** la biblioteca inicial y las plantillas semilla se mantienen separadas del esquema Room actual; el usuario puede crear/editar rutinas y guardar versiones. La futura biblioteca persistente tendrá IDs estables y metadatos estructurados.

## D-018 — Mantener el borrador al navegar por FORJA

- **Fecha:** 2026-12-30
- **Estado:** adoptada.
- **Decisión:** Sesión y Rutinas permanecen compuestas en la misma pantalla y la navegación desplaza a la sección elegida. La biblioteca se abre en un diálogo desde el constructor.
- **Motivo:** no destruir el estado local del borrador al cambiar de sección o elegir un ejercicio.
- **Consecuencia:** el selector no guarda automáticamente; devuelve ID y nombre del ejercicio al editor. El usuario confirma los parámetros y guarda la versión.
