# Registro de implementación UI-01

Fecha: 28-12-2026  
Rama: `feature/compose-onboarding-home-shell`  
Estado: Implementación inicial añadida; compilación y ejecución pendientes.

## Alcance implementado
- Tema Material 3 inicial con paleta verde/neutral.
- Onboarding inicial en una pantalla desplazable: objetivo, experiencia, días disponibles y duración habitual.
- Las opciones son editables antes de completar; edad, molestias y recuperación no se exigen.
- Navegación inferior: Inicio, Entrenar, Progreso y Perfil.
- Inicio: resumen de objetivo/disponibilidad y selección visual de ubicación Casa / Urbanización / Vacaciones.
- Entrenar: vista de sesión ilustrativa y explicación de que ejercicios y cargas dependerán del inventario real.
- Progreso: estado informativo sin métricas ficticias.
- Perfil: resumen de las elecciones del onboarding.
- Etiquetas de test para flujos críticos.

## Decisiones de implementación
- Mantener esta primera iteración en un único módulo y archivo para validar flujo y estructura antes de extraer paquetes.
- Usar Material 3 estándar; no incorporar bibliotecas externas ni recursos gráficos todavía.
- Los datos del onboarding viven solo en estado Compose en memoria. No hay Room/DataStore en esta iteración.
- Las ubicaciones son opciones de demostración, no entidades persistidas ni inventarios reales.
- No se incluyen aún ejercicios, cargas, series ni temporizador funcional para evitar simular capacidades no implementadas.

## Limitaciones conocidas
- Al cerrar el proceso, se pierde el estado del onboarding.
- No existe edición persistente del perfil.
- El selector de ubicación solo cambia el contexto visible; no filtra ejercicios todavía.
- No hay pantalla de inventario ni catálogo.
- Motor de dominio del temporizador implementado con reloj monotónico inyectable, precedencia de ajustes, pausa/reanudación, ampliación, posposición de aviso y estado de tiempo excedido.
- Tarjeta de temporizador conectada a la pantalla Entrenar: iniciar 90 s, pausar, reanudar, añadir 30 s, posponer aviso y finalizar.
- Persistencia tras cierre del proceso, notificaciones, sonido y vibración todavía no implementados.
- No se ha ejecutado Gradle, build, pruebas instrumentadas ni prueba manual en dispositivo.

## Pruebas añadidas
- Pruebas unitarias del motor: precedencia de ajustes, pausa/reanudación, extensión, finalización sin avance automático, tiempo excedido, posposición de aviso, extensión tras cero y temporizador desactivado.
- Prueba Compose para iniciar y ampliar el descanso.
- Estado de todas las pruebas: Pendiente de ejecución en CI.

## Verificación prevista
Workflow `.github/workflows/android-ci.yml`:
1. Compilar debug y ejecutar unit tests.
2. Ejecutar pruebas Compose instrumentadas en emulador API 35.
3. Revisar resultados antes de actualizar este documento y `TEST_EXECUTION_LOG.md`.

## Próximo incremento técnico
1. Extraer tokens y componentes Compose.
2. Modelar perfil y ubicaciones en dominio.
3. Añadir persistencia local Room/DataStore y migraciones.
4. Implementar inventario por ubicación.
5. Diseñar sesión guiada con registro de series.
6. Implementar temporizador con reloj monotónico y pruebas unitarias antes de conectar la UI.
