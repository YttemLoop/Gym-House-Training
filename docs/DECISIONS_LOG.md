# Registro de decisiones de producto y arquitectura

Este registro conserva decisiones explícitas y su motivo. Una decisión nueva debe añadirse con fecha, contexto, alternativas y consecuencias; no borrar decisiones anteriores. Si una decisión se revoca, añadir una entrada posterior que la sustituya.

## D-001 — Aplicación configurable para distintos perfiles
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: no diseñar la app para un único usuario tipo. Adaptar planes a objetivos, experiencia, condición percibida/observada, disponibilidad, preferencias, recuperación, restricciones declaradas y material real.
- Motivo: las capacidades individuales no se deducen de la edad ni de una etiqueta general.
- Consecuencia: perfil progresivo, motor determinista y explicable, recomendaciones editables.

## D-002 — Edad opcional y no determinante
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: no exigir fecha de nacimiento. Permitir franja o edad opcional.
- Motivo: evitar recopilar datos innecesarios y evitar límites arbitrarios por edad.
- Consecuencia: las reglas se basan en variables individuales y rendimiento observado, no en techos por edad.

## D-003 — Adaptación a tiempo y energía reales
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: permitir sesión completa, sesión corta, reprogramación, recuperación activa o descanso.
- Motivo: el plan debe encajar en la vida del usuario, no obligarle a compensar ausencias.
- Consecuencia: no acumular sesiones perdidas ni penalizar descansos.

## D-004 — Varias ubicaciones con inventarios aislados
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: soportar casa, gimnasio de urbanización y ubicación temporal de vacaciones, además de otras ubicaciones.
- Motivo: el usuario entrena en entornos con equipamiento distinto.
- Consecuencia: selector visible antes de entrenar, filtro de ejercicios, pesos físicamente posibles y snapshot histórico.

## D-005 — Temporizador flexible y no autoritario
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: descansos globales, por plan, por ejercicio y ajustes puntuales; pausar, reanudar, extender, retrasar, editar y finalizar.
- Motivo: cada persona necesita tiempos distintos y puede necesitar más descanso en una sesión concreta.
- Consecuencia: el temporizador no inicia la siguiente serie, no acorta descansos automáticamente y sigue midiendo en segundo plano.

## D-006 — Valor inicial de descanso
- Fecha: 28-12-2026
- Estado: Provisional y editable
- Decisión: 90 segundos como valor global inicial de producto, con presets editables 30/45/60/90/120/180 s y rango 0–600 s.
- Motivo: ofrecer un valor inicial operativo, no imponer una recomendación universal.
- Consecuencia: permitir cambio global, específico y puntual; mostrar que es configurable.

## D-007 — Motor de entrenamiento determinista en MVP
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: reglas locales, explicables, versionadas y testeables; no usar IA generativa para decidir cargas, diagnosticar o saltarse seguridad.
- Motivo: reproducibilidad y control de riesgos.
- Consecuencia: lógica separada de UI y cobertura unitaria de reglas.

## D-008 — Privacidad offline-first
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: MVP sin cuenta obligatoria ni envío de datos de salud/entrenamiento a terceros.
- Motivo: minimizar exposición de datos personales.
- Consecuencia: persistencia local, edición y borrado; sincronización futura solo opt-in y con diseño específico.

## D-009 — No confundir estados de calidad
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: distinguir Diseñado, Implementado, Compilado, Probado y Publicado.
- Motivo: evitar afirmar que una función está verificada por existir documentación o código.
- Consecuencia: toda aceptación requiere caso de prueba ejecutado y evidencia.

## D-010 — Atención especial a cervicales y lumbares sin diagnóstico
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: reglas prudentes, registro opcional de molestias y bloqueos de progresión; no diagnosticar ni prescribir rehabilitación.
- Motivo: se indicó especial cuidado con estas zonas, sin aportar diagnóstico clínico.
- Consecuencia: síntomas nuevos/progresivos o neurológicos activan detención y orientación sanitaria; indicaciones profesionales prevalecen.

## D-011 — Diseño UX antes de ampliar lógica de negocio
- Fecha: 28-12-2026
- Estado: Aprobada
- Decisión: documentar onboarding, pantallas, estados, temporizador y pruebas antes de implementar las funciones.
- Motivo: definir el comportamiento completo y evitar pantallas que no correspondan a requisitos comprobables.
- Consecuencia: los próximos hitos de implementación deben vincularse a esta documentación.
