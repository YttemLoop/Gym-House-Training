# Roadmap

## Fase 0 — Fundamentos
- [x] Crear repositorio público.
- [x] Documentación inicial.
- [x] Definir concepto de múltiples gimnasios y equipamiento por ubicación.
- [x] Definir primera metodología de entrenamiento, ciclos y sesiones reducidas.
- [x] Confirmar que las mancuernas de casa son ajustables.
- [x] Definir enfoque de perfil configurable para público amplio.
- [x] Investigar skills de diseño de interfaces móviles.
- [x] Documentar UX, temporizador y plan de pruebas funcionales.
- [x] Definir modalidades de rutinas personales, propuestas y profesionales.
- [ ] Completar inventario real de cada ubicación.
- [ ] Definir campos finales del perfil y onboarding con validación.
- [ ] Acordar dirección visual, tokens y navegación mediante prototipo.

## Fase 1 — Diseño de producto y UX
- [x] Especificación de flujos y pantallas.
- [x] Requisitos de temporizador y descansos ajustables.
- [x] Matriz inicial de pruebas funcionales y aceptación.
- [x] Primera iteración navegable de onboarding y navegación principal (prototipo Compose; datos aún en memoria).
- [x] Especificar constructor y gestión de rutinas.
- [ ] Validar contraste, TalkBack, escalado de texto y tamaños táctiles.
- [ ] Revisar diseño con personas de distintos niveles de experiencia y edades.

## Fase 2 — Esqueleto Android
- [x] Estructura Android y pantalla Compose inicial.
- [x] Configuración AndroidX requerida por Compose en `android/gradle.properties`.
- [ ] Incorporar Gradle Wrapper.
- [ ] Verificar compilación, unit tests y CI (primera ejecución bloqueada por configuración; corrección aplicada, revalidación pendiente).
- [x] Primera base visual Material 3 y navegación inferior Compose (pendiente consolidar componentes/tokens).

## Fase 3 — MVP local
- [ ] Perfil configurable persistente.
- [ ] Gestión de gimnasios/ubicaciones (crear, editar, seleccionar, archivar).
- [ ] Inventario independiente por ubicación.
- [ ] Catálogo revisado.
- [ ] Constructor completo de rutinas personales (persistencia, edición de sesiones, duplicar/archivar e historial).
  - [x] Primera UI Compose de borrador en memoria: modalidad, sesiones, ejercicios, series, repeticiones y descanso.\n  - [x] Editar, eliminar y reordenar ejercicios dentro de una sesión (estado en memoria).\n  - [ ] Persistir rutinas y operaciones de edición mediante Room; mantener snapshots/versiones inmutables.
- [ ] Preferencias de ejercicios y filtros de gustos.
- [ ] Registro fiel completo de rutinas profesionales y control de fidelidad.
  - [x] Primer selector de modalidad y fidelidad en el constructor; sin persistencia ni alternativas por ejercicio todavía.
- [ ] Versionado inmutable de rutinas y snapshot en sesiones.
- [ ] Plantillas y propuestas editables de entrenamiento.
- [ ] Motor determinista de adaptación explicable.
- [ ] Planificación semanal compatible con cada gimnasio.
- [ ] Sesión guiada, historial local y temporizador completo.
- [ ] Preferencias de descanso globales, por ejercicio y puntuales.

## Fase 4 — Adaptación responsable
- [ ] Reglas explicables de progresión.
- [ ] Adaptación tras ausencias y días de baja energía.
- [ ] Equilibrio muscular y recuperación.
- [ ] Registro de molestias y pruebas de seguridad.
- [ ] Sustituciones de ejercicios según equipamiento disponible, respetando modo de rutina.
- [ ] Evaluar recomendaciones con perfiles de prueba diversos.

## Fase 5 — Evolución
- [ ] Estadísticas, exportación y biblioteca visual.
- [ ] Evaluar sincronización opcional.
- [ ] Evaluar gestión de múltiples perfiles solo con un diseño de privacidad adecuado.

No avanzar por completar pantallas: cada flujo debe funcionar, probarse y respetar los límites de seguridad documentados. Un requisito no se marca terminado sin prueba ejecutada y evidencia.
