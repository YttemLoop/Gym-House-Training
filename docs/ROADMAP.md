# Roadmap

El roadmap se gobierna por journeys completos y Quality Gates. No marcar una función como terminada por existir un diseño o una pantalla.

## Fase 0 — Fundamentos
- [x] Repositorio y documentación inicial.
- [x] Concepto de múltiples ubicaciones y equipo por ubicación.
- [x] Perfil configurable y edad opcional/no determinante.
- [x] Modalidades de rutinas personal/propuesta/profesional.
- [x] UX, temporizador y plan de pruebas inicial.
- [x] Product Blueprint, Quality Gates, User Research y Agent Team.
- [x] Skills Agent Skills y definiciones de roles.
- [ ] Inventario físico detallado de cada ubicación.
- [ ] Validación de UX con usuarios de distintos perfiles.

## Fase 1 — Prototipo de interfaz
- [x] Onboarding básico, navegación inferior y pantallas principales.
- [x] Temporizador de dominio y primera tarjeta Compose.
- [x] Constructor de borradores con sesiones y ejercicios.
- [x] Edición, eliminación y reordenación de ejercicios en memoria.
- [ ] Consolidar design tokens y componentes.
- [ ] Revisar contraste, TalkBack, escalado y tamaños táctiles.
- [ ] Completar estados vacío, error, carga, offline y permisos.
- [ ] Resolver instrumented tests en CI; causa conocida: emulador intenta arrancar sin aceleración hardware y termina por falta de CPU accelerator.

## Fase 2 — Fundamentos de persistencia (P0)
- [ ] ViewModels + StateFlow + UDF para onboarding, rutinas y navegación.
- [ ] Room y repositorios.
- [ ] DataStore para preferencias.
- [ ] Migraciones, transacciones y pruebas DAO.
- [ ] Persistir perfil y ajustes; restaurar estado al reiniciar.
- [ ] Persistir rutinas, sesiones y ejercicios.
- [ ] Versionado inmutable de rutinas y snapshots en sesiones.
- [ ] Exportar/importar datos locales con formato versionado.
- [ ] Borrado de perfil/historial y verificación.
- [ ] Probar integridad de datos tras cierre forzado y falta de espacio.

## Fase 3 — Catálogo y equipamiento (P0)
- [ ] CRUD de ubicaciones: casa, urbanización, gimnasio comercial, hotel/vacaciones y otras.
- [ ] Inventario independiente por ubicación, con unidades y cargas exactas.
- [ ] Soporte de mancuernas ajustables, pares, unidades sueltas y discos.
- [ ] Catálogo curado: patrón, músculos, material, pasos, respiración, errores y precauciones.
- [ ] Variantes y equivalencias validadas; favoritos, evitar y ejercicios personalizados.
- [ ] Filtro de ejercicios según material activo.
- [ ] Mantener snapshots históricos al editar o archivar ubicaciones/equipo.

## Fase 4 — Rutinas y planificación (P0/P1)
- [ ] Constructor completo: editar sesiones, duplicar, archivar, ordenar y versionar.
- [ ] Bloques de calentamiento, trabajo, superseries y circuitos.
- [ ] Series/reps/carga/unidad/RPE/RIR/descanso/notas; parámetros desconocidos permanecen nulos.
- [ ] Modo profesional fiel; alternativas por ejercicio solo con autorización explícita.
- [ ] Plantillas iniciales y propuestas adaptables editables.
- [ ] Motor determinista con explicaciones, filtros de seguridad y tests de reglas.
- [ ] Calendario flexible, sesión corta, reprogramar, recuperación o descanso.
- [ ] Adaptar ausencias sin acumular ni compensar automáticamente volumen perdido.

## Fase 5 — Sesión guiada y temporizador (P0)
- [ ] Flujo completo de inicio, pausa, reanudación, fin y recuperación.
- [ ] Ver última ejecución del ejercicio y prellenar con opción de aceptar/cambiar.
- [ ] Registro de series en pocos toques; editar/deshacer; registrar carga/reps por lado.
- [ ] Sustituir/omitir/reordenar ejercicio durante sesión sin perder el plan original.
- [ ] Temporizador configurable global/plan/ejercicio/puntual, presets, extender, retrasar y overtime.
- [ ] Persistencia del temporizador y comportamiento en segundo plano/reinicio.
- [ ] Avisos visuales/sonoros/vibración/notificación opt-in.
- [ ] Guardado transaccional e idempotente para evitar sesiones/series duplicadas.

## Fase 6 — Progreso y calidad profesional (P0)
- [ ] Historial y calendario.
- [ ] Evolución por ejercicio/variante, carga, reps, esfuerzo y volumen con definiciones visibles.
- [ ] Marcas personales y tendencias; sin métricas ficticias ni comparaciones no equivalentes.
- [ ] Adherencia y recuperación sin gamificación culpabilizadora.
- [ ] Exportación y borrado probados.
- [ ] Accesibilidad, rendimiento, batería y pruebas físicas Android.
- [ ] Ningún P0 abierto; release candidate y revisión de seguridad.

## Fase 7 — Ecosistema opcional (P2)
- [ ] Health Connect, Wear OS y widgets.
- [ ] Sincronización cifrada opt-in y multi-dispositivo.
- [ ] Funciones de entrenador, compartir y social solo tras revisión de privacidad y demanda real.
- [ ] Más idiomas y layouts avanzados.

## Próxima iteración prioritaria
1. Corregir el runner instrumentado para usar emulación TCG en hosted runners; verificar que la suite Compose realmente se ejecuta.
2. Separar estado de UI de Activity y composables con ViewModels.
3. Introducir Room y persistir rutinas con versiones inmutables.
4. Añadir tests de repositorio, migración y recreación de proceso.

La prioridad es una base fiable; no añadir decenas de pantallas mientras los datos sigan perdiéndose al cerrar la app.
