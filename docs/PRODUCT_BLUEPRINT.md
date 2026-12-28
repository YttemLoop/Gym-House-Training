# Gym House Training — Product Blueprint

- Versión: 1.0
- Fecha: 2026-12-28
- Estado: línea base de producto; implementación parcial
- Principio: **la aplicación se adapta al usuario, no el usuario a la aplicación.**

## 1. Promesa

Acompañar el entrenamiento de fuerza y actividad general adaptándolo a objetivos, experiencia, preferencias, tiempo, recuperación, restricciones declaradas y equipamiento disponible en cada ubicación. Debe ser útil para principiantes y flexible para usuarios avanzados, sin fingir ser un profesional sanitario.

## 2. Pilares

1. Entrenar sin fricción: registro rápido, controles grandes, siguiente acción clara y mínima escritura entre series.
2. Ser dueño del entrenamiento: rutinas propias, propuestas editables y rutinas profesionales fieles.
3. Adaptarse a la realidad: tiempo, energía, ausencias, material y preferencias pueden cambiar sin culpa ni compensaciones inseguras.
4. Entender el progreso: historial, marcas personales y tendencias contextualizadas; nunca inventar progreso.
5. Confiar en el producto: datos locales, exportación, borrado, recuperación fiable y permisos transparentes.
6. Evidencia antes que afirmaciones: reglas explicables y metodología versionada.

## 3. Mapa funcional

### P0 — Calidad esencial para un MVP profesional

| Área | Capacidades esperadas | Evidencia de aceptación |
|---|---|---|
| Onboarding y perfil | Alta progresiva; editar después; objetivos, experiencia, tiempo, disponibilidad y gustos; edad, recuperación y restricciones opcionales | Se puede pausar y continuar; perfil persiste; no se inventan datos |
| Ubicaciones y equipo | Crear, editar, activar y archivar casa/gimnasio/viaje; inventarios separados; mancuernas ajustables e incrementos reales | Solo se usa material de la ubicación activa; historial no cambia al editar inventario |
| Biblioteca | Buscar, filtrar por patrón/músculo/material, variantes, instrucciones, favoritos, evitar, ejercicios propios | Funciona offline; equivalencias explícitas; datos exportables |
| Rutinas | Personal, propuesta y profesional; sesiones, calentamiento, series, reps, carga, RPE/RIR, descanso, notas, superseries/circuitos; ordenar, duplicar, archivar y versionar | Persiste; cada edición crea versión; rutina profesional no cambia silenciosamente |
| Sesión guiada | Iniciar, pausar, reanudar, finalizar; registrar series; ver valores anteriores; corregir, omitir, sustituir, notas y recuperación ante interrupción | No se pierden series confirmadas; plan y ejecución quedan separados |
| Temporizador | Ajustes globales/plan/ejercicio/puntuales; presets, pausa, extensión, retraso, overtime, sonido/vibración/notificación opcionales | No inicia la serie siguiente; se comporta correctamente en segundo plano y reinicio |
| Progreso | Historial, evolución por ejercicio, marcas personales, volumen/reps/carga, adherencia, filtros por variante/ubicación y exportación | Datos incompletos identificados; variantes no equivalentes no se comparan |
| Privacidad | Offline-first, sin cuenta obligatoria, sin transferir datos de salud a terceros, exportar/restaurar/borrar | Pruebas de privacidad, exportación y borrado |
| Accesibilidad y fiabilidad | Estados vacíos/error/carga/offline/permisos; TalkBack, escalado, contraste, objetivos táctiles, movimiento reducido | Automatización y checklist manual en dispositivos físicos |

### P1 — Entrenamiento avanzado
- Generador determinista de planes con explicaciones y restricciones editables.
- Planificación semanal flexible, recuperación, descarga y adaptación a ausencias sin recuperar volumen perdido.
- Sugerencias de progresión basadas en registros válidos, esfuerzo y recuperación; el usuario confirma.
- Calentamientos, superseries, circuitos, drop sets y semántica de trabajo unilateral/pares.
- Plantillas, favoritos, ejercicios personalizados y duplicación rápida.
- Recordatorios locales y widgets opcionales; denegar notificaciones no bloquea entrenar.
- Analítica honesta: 1RM estimado solo con datos suficientes y fórmulas declaradas.

### P2 — Ecosistema opcional
- Sincronización cifrada opt-in y resolución de conflictos multi-dispositivo.
- Health Connect y Wear OS tras diseñar y probar permisos, privacidad y segundo plano.
- Compartir con entrenador, perfiles domésticos o retos sociales solo tras revisión de privacidad.
- Más idiomas y layouts para tablets y plegables.

## 4. Viajes principales
1. Primera apertura → objetivo → experiencia y disponibilidad → ubicación/equipo opcionales → propuesta explicable.
2. Preparar rutina → elegir ejercicios/plantilla → configurar parámetros → validar → guardar versión.
3. Iniciar sesión → confirmar ubicación → ver rendimiento anterior → registrar series → descansar → corregir/sustituir/omitir → finalizar y revisar.
4. Volver tras una pausa → sesión completa, corta, reprogramar o descansar; sin penalización ni volumen de compensación.
5. Revisar progreso → filtrar periodo/ejercicio → entender cambios y datos ausentes.
6. Cambiar material → sesiones futuras se adaptan; sesiones históricas permanecen intactas.
7. Exportar o borrar datos → control del usuario.

## 5. Reglas de producto
- El plan es una propuesta, no una obligación.
- Planificado, realizado y omitido son registros distintos.
- Valores ausentes permanecen desconocidos.
- Toda recomendación explica el motivo y puede aceptarse, editarse o rechazarse.
- Seguridad prevalece sobre optimización.
- Rutinas profesionales fieles por defecto; solo se ofrecen alternativas expresamente autorizadas.
- Ninguna racha o notificación avergüenza ni empuja a entrenar con dolor.
- Descansar no es un fallo.
- Los snapshots de sesiones no cambian al editar rutina o inventario.
- Las funciones esenciales siguen disponibles offline.

## 6. Fuera del MVP
Diagnóstico, rehabilitación, autorización médica, decisiones autónomas de carga por IA, cuentas obligatorias, feed social, anuncios, suscripciones intrusivas o transferencia cloud de registros de salud.

## 7. Definición de MVP profesional
No se considerará profesional hasta que todos los viajes P0 estén implementados, persistidos, exportables, probados en dispositivos Android físicos, accesibles y sin defectos críticos conocidos de pérdida de datos o seguridad. Una APK que compila no equivale a una versión lista para producción.
