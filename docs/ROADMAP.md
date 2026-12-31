# Roadmap

El roadmap se gobierna por journeys completos y Quality Gates. No marcar una función como terminada por existir un diseño o una pantalla.

Leyenda: [x] implementado y validado; [~] implementación en curso o pendiente de validación; [ ] pendiente.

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
- [~] Tokens semánticos Temple en tema claro/oscuro, tipografía Archivo offline y formas/bordes conectados a Inicio, onboarding, perfil, FORJA y constructor; falta revisión de contraste por componente, tamaños, estados y dispositivo.
- [~] Pantalla FORJA: edición de carga/repeticiones por serie, edición de series ya registradas, registro, deshacer y persistencia Room; integración con rutinas, varios ejercicios y temporizador persistente pendientes.
- [~] Revisar contraste, TalkBack, escalado y tamaños táctiles; automatización parcial añadida, validación manual pendiente.
- [~] Estados vacío, error y carga parciales en Inicio/constructor/FORJA; estados offline y permisos pendientes.
- [~] Ejecutar instrumented tests en CI; el modo TCG y Gradle 8.13 están configurados, pero la última iteración de UI todavía requiere una ejecución verde.

## Fase 2 — Fundamentos de persistencia (P0)
- [~] Room 2.8.5 + KSP integrados; schema v2 añade sesiones y series con migración explícita 1→2. Validación CI pendiente.
- [~] Repositorio Room y ViewModel/StateFlow para guardar y listar rutinas.
- [~] Test instrumentado de persistencia y versionado tras reabrir base de datos; pendiente de ejecución CI.
- [~] Cargar la versión actual de una rutina desde UI, restaurar su snapshot y guardar una nueva versión inmutable; test instrumentado añadido, CI pendiente.
- [ ] DataStore para preferencias.
- [ ] Persistir perfil y ajustes; restaurar onboarding al reiniciar.
- [~] Migración Room explícita 1→2 añadida; falta ejecutar test de migración desde schema v1 y validar integridad en CI.
- [ ] Persistir ubicaciones e inventario.
- [~] Persistir sesión libre, ejercicio snapshot y series; edición/deshacer por ID, pausa/reanudación y recuperación al reabrir. Falta integrar rutina/ubicación, cierre y temporizador persistente.
- [ ] Exportar/importar datos locales con formato versionado.
- [ ] Borrado de perfil/historial y verificación.
- [ ] Probar integridad ante cierre forzado y falta de espacio.

## Fase 3 — Catálogo y equipamiento (P0)
- [ ] CRUD de ubicaciones: casa, urbanización, gimnasio comercial, hotel/vacaciones y otras.
- [ ] Inventario independiente por ubicación, con unidades y cargas exactas.
- [ ] Soporte de mancuernas ajustables, pares, unidades sueltas y discos.
- [ ] Catálogo curado: patrón, músculos, material, pasos, respiración, errores y precauciones.
- [ ] Variantes y equivalencias validadas; favoritos, evitar y ejercicios personalizados.
- [ ] Filtro de ejercicios según material activo.
- [ ] Snapshots históricos al editar/archivar ubicaciones y equipo.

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
- [~] Inicio/pausa/reanudación y recuperación de sesión activa implementados en FORJA; finalización/resumen aún pendiente.
- [ ] Ver última ejecución del ejercicio y prellenar con opción de aceptar/cambiar.
- [~] Registro libre de series en pocos toques con Room; edición por serie con −/+, teclado y deshacer persistidos. Constructor visual Temple y validación de series/reps/descanso mejorados; falta enlazar rutina y permitir múltiples ejercicios en una sesión.
- [ ] Sustituir/omitir/reordenar ejercicio durante sesión sin perder plan original.
- [~] Temporizador puntual con entrada manual, presets 45/60/90/120/180 s, ±15 s, pausa, extensión, posponer aviso y overtime; configuración global/plan/ejercicio y persistencia pendientes.
- [ ] Persistencia del temporizador y comportamiento en segundo plano/reinicio.
- [ ] Avisos visuales/sonoros/vibración/notificación opt-in.
- [~] Guardado transaccional e IDs estables; bloqueo de doble toque y edición que actualiza la misma serie. Pendiente prueba instrumentada y concurrencia.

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
- [ ] Funciones de entrenador, compartir y social tras revisión de privacidad y demanda real.
- [ ] Más idiomas y layouts avanzados.

## Próxima iteración prioritaria
1. Obtener resultado de CI del primer vertical slice FORJA + Temple; corregir cualquier fallo.
2. Validar Room v2, migración y recuperación de sesiones/series en CI.
3. [~] Conectar FORJA a rutinas guardadas: inicio desde snapshot versionado, varios ejercicios ordenados y registro de series por ejercicio; CI y pruebas instrumentadas pendientes.
4. Completar cierre de sesión, resumen real y recuperación de sesión interrumpida.
5. Persistir preferencias, perfil, ubicaciones e inventario; completar catálogo validado y controles de sesión.

La prioridad es cerrar el ciclo de entrenamiento sin perder datos antes de ampliar pantallas.


## Actualización 2026-12-30 — FORJA / Temple

- [x] Reorganizar Entrenar en Sesión y Rutinas, con biblioteca integrada en el constructor.
- [x] Añadir ilustración motivacional vectorial offline y hero de Inicio.
- [x] Catálogo semilla ampliado a 35 ejercicios con búsqueda, filtros combinables de patrón/equipamiento y enlace al constructor (CI build/unit success; instrumentadas pendientes).
- [ ] Integrar biblioteca con entidades persistidas, variantes y medios de técnica validados.
- [~] Catálogo ampliado a 35 ejercicios y tres plantillas editables; pendiente enriquecer técnica por pasos, variantes/equivalencias y revisión metodológica.
- [ ] Validar accesibilidad, tamaños de pantalla y contraste; ejecutar CI corregida.

- [x] Añadir tres plantillas semilla editables de rutina (2 días full body, 4 días torso/pierna y 3 sesiones breves).
- [ ] Diseñar el generador adaptativo con metodología versionada, explicaciones y validación de seguridad; las plantillas no equivalen a un plan personalizado.

- [x] Añadir selector de ejercicios dentro del constructor para no perder borradores al explorar la biblioteca.


## Calidad de entrega — 2026-12-30

- [x] Convención de nombre de APK con versión de producto y número de build incorporada al workflow. El enlace estable `latest-dev` se conserva.
- [~] Validar la nueva convención en la siguiente ejecución CI y confirmar que el asset de release se descarga con el nombre esperado.
- [~] Catálogo de 35 movimientos y filtro por equipamiento implementados; el build/unit test del run #209 terminó correctamente. Instrumented tests pendientes de resultado.
- [ ] Completar el ciclo de entrenamiento: varios ejercicios en una sesión, cierre/resumen, temporizador persistente y recuperación robusta.
- [ ] Persistir preferencias, perfil, ubicaciones e inventario para que los filtros de material se basen en el equipo real de cada ubicación.


## Rediseño de producto FORJA — 2026-12-31

- [x] Definir especificación funcional y visual completa v1: `docs/FORJA_PRODUCT_AND_DESIGN_SPEC_v1.md`.
- [x] Corregir error de compilación en preview de plantillas (`RoutineDay.label`).
- [x] Alinear roles de color Material 3 con paleta FORJA (acción ámbar, trabajo bronce, esfuerzo púrpura, descanso acero).
- [x] Separar navegación de sesión y planificación para evitar presentar constructor y registro como una única pantalla interminable.
- [ ] Convertir sesión en modo enfocado real, con navegación global oculta y salida/pausa explícitas.
- [ ] Eliminar creación automática de sesión al entrar en Entrenar; inicio libre y de rutina deben ser acciones explícitas.
- [ ] Conectar descanso al registro de serie y persistir timer en Room, incluyendo deadline, pausa, extensión, aviso y recuperación.
- [ ] Persistir onboarding, perfil, preferencias, ubicaciones e inventario; no mostrar ubicaciones o equipamiento ficticios como configurados.
- [ ] Consultar rendimiento anterior comparable y mostrarlo junto al objetivo actual.
- [ ] Hacer funcional el historial/progreso desde sesiones reales.
- [ ] Pasar pruebas instrumentadas y revisión física de pantallas antes de publicar APK candidata.


## Iteración 2026-12-31 — Inicio explícito de sesión libre

- [x] La entrada en Entrenar consulta si existe una sesión activa sin crear otra por efecto secundario.
- [x] Estado vacío con CTA explícita «Empezar sesión libre»; iniciar una sesión requiere una acción del usuario.
- [x] La recuperación de sesiones activas y el inicio de sesiones desde rutinas comparten el observador persistente.
- [x] Test Compose actualizado para comprobar el estado vacío y pulsar el inicio explícito antes de validar el registro.
- [ ] Ejecutar build, unit tests y suite instrumentada en el SHA final. No hay validación CI de esta iteración.

Motivo: abrir la pestaña Entrenar no debe iniciar ni persistir un entrenamiento que la persona no ha decidido comenzar.

### Ajuste de ciclo de vida de sesión — 2026-12-31
- [x] Cerrar la observación al finalizar/interrumpir una sesión para permitir iniciar la siguiente sin salir de la pestaña.
- [x] Añadir CTA «Empezar otra sesión» tras mostrar el resumen.
- [x] Añadir cobertura instrumentada para finalizar y crear una nueva sesión, además de comprobar que consultar sesión activa no crea registros.
- [ ] Ejecutar pruebas en CI cuando vuelva a estar disponible la cuota; los tests añadidos no están validados por ejecución.


## Iteración 2026-12-31 — Descanso integrado y persistente

- [x] Registrar una serie nueva inicia el descanso automáticamente; editar una serie existente no reinicia el descanso.
- [x] La duración respeta el descanso configurado para el ejercicio; si no existe configuración, se aplica el valor inicial de 90 segundos, modificable por la persona.
- [x] El temporizador usa deadline de reloj de pared persistido en la sesión, de modo que el tiempo sigue transcurriendo fuera de la app y se recupera tras recrear el proceso.
- [x] Recuperación de estados en marcha, pausado y tiempo excedido.
- [x] Pausar el entrenamiento pausa el temporizador; finalizar/interrumpir limpia el temporizador.
- [x] Deshacer el registro de una serie cancela el descanso automático asociado.
- [x] Ajustes manuales del temporizador (iniciar, pausar, reanudar, ampliar, posponer aviso y finalizar) se guardan en la sesión.
- [x] Pruebas unitarias de recuperación desde deadline, tiempo excedido y pausa; pruebas instrumentadas de persistencia Room, descanso específico por ejercicio, inicio automático, deshacer y pausa de sesión.
- [ ] Validar build, unit tests y Android instrumented tests en el SHA final. No se declara todavía una APK de esta iteración.

Decisión de producto: el temporizador nunca inicia la siguiente serie. Solo propone y registra el descanso; la persona decide cuándo continuar.
