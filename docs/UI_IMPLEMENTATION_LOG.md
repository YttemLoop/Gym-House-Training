# Registro de implementación UI-01

Fecha: 28-12-2026  
Rama: `feature/compose-onboarding-home-shell`  
Estado: UI inicial y primer dominio de rutinas añadidos; compilación y pruebas CI pendientes de superar.

## Alcance implementado
- Tema Material 3 inicial con paleta verde/neutral.
- Onboarding inicial en una pantalla desplazable: objetivo, experiencia, días disponibles y duración habitual.
- Las opciones son editables antes de completar; edad, molestias y recuperación no se exigen.
- Navegación inferior: Inicio, Entrenar, Progreso y Perfil.
- Inicio: resumen de objetivo/disponibilidad y selección visual de ubicación Casa / Urbanización / Vacaciones.
- Entrenar: vista de sesión ilustrativa y tarjeta de temporizador.
- Progreso: estado informativo sin métricas ficticias.
- Perfil: resumen de las elecciones del onboarding.
- Etiquetas de test para flujos críticos.
- Nuevo dominio Kotlin puro para rutinas: modalidad personal/propuesta/profesional, versiones, sesiones, parámetros opcionales, restricciones y alternativas expresamente autorizadas.
- Política inicial de ejecución: las rutinas personales/propuestas pueden ofrecer alternativas conocidas; las profesionales solo ofrecen alternativas expresamente autorizadas y nunca se reescriben silenciosamente. Conflictos con restricciones bloquean la ejecución propuesta.
- Tests unitarios añadidos para fidelidad profesional, alternativas autorizadas, conflicto con restricciones y parámetros desconocidos.

## Decisiones de implementación
- Mantener esta primera iteración en un único módulo y archivo para validar flujo y estructura antes de extraer paquetes.
- Usar Material 3 estándar; no incorporar bibliotecas externas ni recursos gráficos todavía.
- Los datos del onboarding viven solo en estado Compose en memoria. No hay Room/DataStore en esta iteración.
- Las ubicaciones son opciones de demostración, no entidades persistidas ni inventarios reales.
- No se incluyen aún catálogo real, editor Compose de rutinas, cargas recomendadas, series ejecutables ni sesión de entrenamiento completa.
- Motor del temporizador implementado en Kotlin puro con reloj monotónico inyectable, estados IDLE/RUNNING/PAUSED/COMPLETED/OVERTIME/INTERRUPTED, precedencia de ajustes, pausa/reanudación, ampliación y posposición del aviso.
- Tarjeta de temporizador conectada a Entrenar: iniciar 90 s, pausar, reanudar, añadir 30 s, posponer aviso y finalizar.
- El temporizador no avanza automáticamente a la siguiente serie.

## Limitaciones conocidas
- Al cerrar el proceso, se pierde el estado del onboarding.
- No existe edición persistente del perfil.
- El selector de ubicación solo cambia el contexto visible; no filtra ejercicios todavía.
- No hay pantalla de inventario ni catálogo.
- El dominio de rutinas aún no está conectado a pantallas ni persistencia Room.
- El temporizador no conserva el estado tras destrucción del proceso y todavía no envía notificaciones, sonido ni vibración.
- No existe todavía motor de planificación ni prescripción de cargas.
- Las pruebas unitarias e instrumentadas están añadidas, pero no se han ejecutado correctamente todavía.

## Pruebas añadidas
- Unit tests del motor: precedencia de ajustes, pausa/reanudación, extensión, finalización sin avance automático, tiempo excedido, posposición, extensión tras cero y temporizador desactivado.
- Prueba Compose para iniciar y ampliar temporizador.
- Tests de RoutinePolicy: no sustituir automáticamente en rutina profesional, filtrar alternativas explícitamente autorizadas, permitir alternativas conocidas en rutina personal, bloquear conflicto de restricción y conservar parámetros vacíos.
- Primera ejecución CI (run 52306595681): falló en `:app:checkDebugAarMetadata` porque faltaba `android.useAndroidX=true`; las pruebas instrumentadas quedaron omitidas.
- Corrección de configuración ubicada en `android/gradle.properties` (commit `2b41672`); archivo raíz mal ubicado eliminado en `42b523e`.
- Nueva ejecución asociada al commit de tests: run `52308618277`, estado **queued** al registrar esta actualización. No declarar ningún test como Pass hasta recibir evidencia.

## Próxima iteración técnica
1. Confirmar build y tests del workflow 52308618277.
2. Conectar el dominio de rutinas a un editor Compose de tres modalidades.
3. Definir persistencia Room y migraciones para rutinas/versiones.
4. Implementar catálogo de ejercicios y preferencias.
5. Conectar ubicaciones e inventario a la validación de compatibilidad.
6. Implementar sesión guiada e historial con snapshot de versión.
7. Completar temporizador: preferencias globales/por plan/por ejercicio/puntuales, persistencia, recuperación y avisos.
