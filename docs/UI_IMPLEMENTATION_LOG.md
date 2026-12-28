# Registro de implementación UI-01

Fecha: 28-12-2026  
Rama: `feature/compose-onboarding-home-shell`  
Estado: Implementación inicial añadida; build y pruebas CI pendientes de superar.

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

## Decisiones de implementación
- Mantener esta primera iteración en un único módulo y archivo para validar flujo y estructura antes de extraer paquetes.
- Usar Material 3 estándar; no incorporar bibliotecas externas ni recursos gráficos todavía.
- Los datos del onboarding viven solo en estado Compose en memoria. No hay Room/DataStore en esta iteración.
- Las ubicaciones son opciones de demostración, no entidades persistidas ni inventarios reales.
- No se incluyen aún ejercicios, cargas, series ni sesión de entrenamiento completa.
- Motor del temporizador implementado en Kotlin puro con reloj monotónico inyectable, estados IDLE/RUNNING/PAUSED/COMPLETED/OVERTIME/INTERRUPTED, precedencia de ajustes, pausa/reanudación, ampliación y posposición del aviso.
- Tarjeta de temporizador conectada a Entrenar: iniciar 90 s, pausar, reanudar, añadir 30 s, posponer aviso y finalizar.
- El temporizador no avanza automáticamente a la siguiente serie.

## Limitaciones conocidas
- Al cerrar el proceso, se pierde el estado del onboarding.
- No existe edición persistente del perfil.
- El selector de ubicación solo cambia el contexto visible; no filtra ejercicios todavía.
- No hay pantalla de inventario ni catálogo.
- El temporizador no conserva el estado tras destrucción del proceso y todavía no envía notificaciones, sonido ni vibración.
- No existe todavía motor de planificación ni prescripción de cargas.
- Las pruebas unitarias e instrumentadas están añadidas, pero no se han ejecutado correctamente todavía.

## Pruebas añadidas
- Unit tests del motor: precedencia de ajustes, pausa/reanudación, extensión, finalización sin avance automático, tiempo excedido, posposición, extensión tras cero y temporizador desactivado.
- Prueba Compose para iniciar y ampliar el descanso.
- Primera ejecución CI (run 52306595681): falló en `:app:checkDebugAarMetadata` porque faltaba `android.useAndroidX=true`; las pruebas instrumentadas quedaron omitidas.
- Corrección de configuración ubicada en `android/gradle.properties` (commit `2b41672`); archivo raíz mal ubicado eliminado en `42b523e`.
- Revalidación CI pendiente. No declarar ningún test como Pass hasta recibir evidencia.

## Próxima iteración técnica
1. Verificar compilación y unit tests en CI; resolver fallos reales antes de ampliar alcance.
2. Incorporar Gradle Wrapper para reproducibilidad local y CI.
3. Extraer tokens y componentes Compose.
4. Modelar perfil y ubicaciones en dominio.
5. Añadir persistencia local Room/DataStore y migraciones.
6. Implementar inventario por ubicación.
7. Diseñar sesión guiada con registro de series.
8. Completar temporizador: preferencias globales/por plan/por ejercicio/puntuales, persistencia, recuperación y avisos.
