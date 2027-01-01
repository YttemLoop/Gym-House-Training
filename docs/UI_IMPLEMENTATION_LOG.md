# Registro de implementación UI-01

Fecha: 28-12-2026  
Rama: `feature/compose-onboarding-home-shell`  
Estado: UI inicial y primer constructor de rutinas añadidos; build y pruebas CI pendientes de superar.

## Alcance implementado
- Tema Material 3 inicial con paleta verde/neutral.
- Onboarding inicial en una pantalla desplazable: objetivo, experiencia, días disponibles y duración habitual.
- Las opciones son editables antes de completar; edad, molestias y recuperación no se exigen.
- Navegación inferior: Inicio, Entrenar, Progreso y Perfil.
- Inicio: resumen de objetivo/disponibilidad y selección visual de ubicación Casa / Urbanización / Vacaciones.
- Entrenar: vista de sesión ilustrativa, primer constructor de rutinas y tarjeta de temporizador.
- Progreso: estado informativo sin métricas ficticias.
- Perfil: resumen de las elecciones del onboarding.
- Nuevo dominio Kotlin puro para rutinas: modalidad personal/propuesta/profesional, versiones, sesiones, parámetros opcionales, restricciones y alternativas expresamente autorizadas.
- Primer constructor Compose: crear un borrador, elegir modalidad, añadir sesiones, añadir ejercicios, indicar series/repeticiones/descanso y guardar snapshot de RoutineVersion en estado de pantalla.
- La modalidad «Propuesta» se muestra como borrador manual en esta fase; el generador adaptativo real aún no está conectado.
- La rutina profesional muestra controles de fidelidad y referencia opcional. La selección de alternativas autorizadas está advertida como pendiente de configuración por ejercicio.
- Política de dominio: las rutinas personales/propuestas pueden ofrecer alternativas conocidas; las profesionales solo ofrecen alternativas expresamente autorizadas y nunca se reescriben silenciosamente. Conflictos con restricciones bloquean la ejecución propuesta.
- Tests unitarios añadidos para fidelidad profesional, alternativas autorizadas, conflicto con restricciones y parámetros desconocidos.
- Prueba instrumentada añadida para crear y guardar un borrador personal.

## Decisiones de implementación
- Mantener esta primera iteración en un único módulo Android y componentes Compose separados para validar flujo antes de introducir más capas.
- Usar Material 3 estándar; no incorporar bibliotecas externas ni recursos gráficos todavía.
- Los datos del onboarding y los borradores de rutina viven solo en estado Compose en memoria. No hay Room/DataStore en esta iteración.
- Las ubicaciones son opciones de demostración, no entidades persistidas ni inventarios reales.
- Se ha añadido edición, eliminación y reordenación de ejercicios dentro de una sesión del borrador; los identificadores se conservan al editar o mover. Estas operaciones siguen en memoria y no equivalen a persistencia ni a historial de versiones.
- No se incluyen aún catálogo real, edición/eliminación/reordenación de sesiones, cargas, progresión, generador adaptativo ni sesión de entrenamiento completa.
- Motor del temporizador implementado en Kotlin puro con reloj monotónico inyectable, estados IDLE/RUNNING/PAUSED/COMPLETED/OVERTIME/INTERRUPTED, precedencia de ajustes, pausa/reanudación, ampliación y posposición del aviso.
- El temporizador no avanza automáticamente a la siguiente serie.

## Limitaciones conocidas
- Al cerrar el proceso, se pierde el estado del onboarding y los borradores.
- No existe edición persistente del perfil.
- El selector de ubicación solo cambia el contexto visible; no filtra ejercicios todavía.
- No hay pantalla de inventario ni catálogo.
- El constructor no persiste, no valida equivalencias de ejercicios, no edita sesiones y aún no registra alternativas profesionales por ejercicio. La edición, eliminación y reordenación de ejercicios solo modifica el borrador en memoria.
- No hay control de versiones editable ni historial de cambios persistido.
- El temporizador no conserva el estado tras destrucción del proceso y todavía no envía notificaciones, sonido ni vibración.
- No existe todavía motor de planificación ni prescripción de cargas.
- Las pruebas instrumentadas y unitarias están añadidas, pero no se han ejecutado correctamente todavía.

## Pruebas añadidas
- Unit tests del motor: precedencia de ajustes, pausa/reanudación, extensión, finalización sin avance automático, tiempo excedido, posposición, extensión tras cero y temporizador desactivado.
- Tests de RoutinePolicy: no sustituir automáticamente en rutina profesional, filtrar alternativas explícitamente autorizadas, permitir alternativas conocidas en rutina personal, bloquear conflicto con restricciones y conservar parámetros vacíos.
- Prueba Compose para iniciar y ampliar temporizador.
- Prueba Compose ROUT-UI-01 para crear y guardar un borrador personal desde Entrenar.
- Primera ejecución CI (run 52306595681): falló en `:app:checkDebugAarMetadata` porque faltaba `android.useAndroidX=true`; las pruebas instrumentadas quedaron omitidas.
- Run 52308618277: cancelado antes de concluir.
- Run 52308712159: fallo; revisar logs para determinar causa exacta.
- Run 52311850417 (commit 047d9a7): build y pruebas unitarias **Pass**; APK de depuración generada y artefacto publicado (10,794,269 bytes; caduca 29-12-2026 14:11:55 UTC). Las pruebas instrumentadas seguían ejecutándose al registrar esta actualización; el resultado final no está confirmado.
- Run 52312488623 (commit 60a38c9): build y unit tests **Pass**; APK generada y artefacto publicado (10,795,371 bytes; caduca 29-12-2026 14:14:53 UTC). Incluye validación de entradas y test Compose añadido. Las pruebas instrumentadas siguen en ejecución; no se declara CI global Pass.
- Run 52312892640 (commit 9373fc9): build, unit tests y publicación de APK **Pass**; pruebas instrumentadas **Fail/Blocked por infraestructura**. El emulador no llegó a aparecer en ADB (`emulator-5554 not found`) y el job terminó con `Timeout waiting for emulator to boot`; no se ejecutó la suite Compose. La release estable `latest-dev` sí quedó creada y publicada.
- Run 52317283975 (commit a030000f, editor de ejercicios): build y unit tests en ejecución al actualizar este registro; el test instrumentado de edición/reordenación/eliminación está pendiente de ejecución.
- Run 52317326146 (commit 0a7049c, tests Compose adicionales): en cola al actualizar este registro.

## Actualización de calidad y alcance — 28-12-2026
- Se añadieron Product Blueprint, Quality Gates, User Research y Agent Team.
- Se añadieron 7 skills compatibles con Agent Skills y 7 definiciones reutilizables de agentes.
- El manifiesto cambia `android:allowBackup` a `false` para no realizar backup automático implícito antes de ofrecer exportación controlada.
- La app sigue siendo prototipo: no tiene Room, DataStore, ViewModels, sesión guiada, catálogo, inventarios persistidos ni progreso real.

## Próxima iteración técnica
1. Confirmar build y tests del workflow 52311850417 y de la ejecución que incluya el nuevo test UI.
2. Persistir perfiles, rutinas y versiones con Room; definir migraciones y política de borrado.
3. Completar editor: editar sesiones, validar campos en pruebas instrumentadas y añadir duplicado/archivo de rutinas.
4. Implementar catálogo de ejercicios y preferencias.
5. Conectar ubicaciones e inventario a la validación de compatibilidad.
6. Implementar generador determinista de propuestas con explicación.
7. Implementar sesión guiada e historial con snapshot de versión.
8. Completar temporizador: preferencias globales/por plan/por ejercicio/puntuales, persistencia, recuperación y avisos.

## Actualización 28-12-2026 — Persistencia local de rutinas

- Añadida base Room 2.8.5 con KSP y schema v1 exportado a android/app/schemas.
- Tablas: routines, routine_versions, routine_days y routine_exercises; claves foráneas con cascada e índices de orden y unicidad de versión.
- Guardado de versión en transacción; cada guardado genera un número de versión nuevo y conserva los snapshots anteriores.
- Añadido RoomRoutineRepository para mapear el dominio puro a persistencia y viceversa.
- Añadido RoutineViewModel con StateFlow; el constructor Compose solicita el guardado al ViewModel y muestra estado, errores y rutinas guardadas.
- La app inicializa Room mediante GymHouseTrainingApplication y AppContainer.
- Backup automático Android desactivado; la exportación/restauración manual todavía no está implementada.
- Test instrumentado RoutinePersistenceTest: guarda versión 1, cierra/reabre la base de datos, lee el snapshot, guarda versión 2 y verifica que la versión 1 no cambia.
- Test Compose de creación actualizado para comprobar que la rutina guardada aparece en el listado.
- Límites actuales: solo se persisten rutinas; borradores no guardados siguen en memoria. Aún no se pueden cargar/editar rutinas persistidas desde UI; perfil, ubicación, inventario, sesión real, historial de entrenamientos y preferencias siguen pendientes.
- Estado CI de esta implementación: workflow 52320893034 pendiente de ejecución al registrar este cambio. No declarar compilación ni tests aprobados hasta revisar el resultado.


### Corrección de estado CI — 28-12-2026
- El run 52320893034 y otros runs intermedios se cancelaron por nuevas actualizaciones de la rama; no ejecutaron la validación Room.
- Run 52320382812: build/unit tests y publicación de APK correctos; instrumented tests en curso con TCG, código anterior a Room.
- Run 52321655986: ejecución pendiente con el código Room más reciente (commit b72a6a5); incluye verificación y artifact del schema Room.
- La APK latest-dev todavía no contiene Room. No presentar el nuevo guardado local como probado hasta completar run 52321655986.


## Actualización 28-12-2026 — Temple y FORJA vertical slice

- El usuario aprobó la dirección FORJA y el sistema visual Temple.
- Añadido `TempleTheme.kt`: esquemas semánticos claro/oscuro, selección según tema del sistema y roles de color. La paleta ya está conectada al shell Compose.
- Añadido `ForjaSessionCard.kt`: sesión libre con nombre de ejercicio, peso por serie, repeticiones por serie, botones −/+ y teclado numérico, descanso configurable, registro de una pulsación y deshacer última serie.
- Integrado FORJA en la pestaña Entrenar; se mantiene el temporizador y el constructor de rutinas existentes.
- Añadido `ForjaSessionCardTest.kt`: verifica edición por stepper, registro, deshacer y bloqueo con ejercicio vacío.
- Limitaciones explícitas: la sesión libre aún no se persiste; no se recupera tras cerrar la app; no está conectada a rutinas guardadas ni catálogo; no implementa edición retroactiva de series; no se ha validado TalkBack ni texto 200 %.
- Archivo de fuente Archivo, icono adaptativo, splash y paquete de iconos propios pendientes. La generación del símbolo se aplazó por indisponibilidad temporal del generador de imágenes.
- Estado CI de este cambio: pendiente de ejecutar/verificar; no marcar build ni tests como Pass hasta consultar el workflow.

- Ampliación FORJA: cada serie registrada tiene acción explícita «Editar»; al confirmar reemplaza el registro existente en vez de duplicarlo. Test Compose añadido para modificar una serie ya registrada y verificar unicidad.
- Temporizador: duración inicial editable entre 1 y 600 segundos, teclado numérico y ajustes de ±15 s antes de iniciar. La pausa, reanudación, extensión, posposición y overtime existentes se conservan.

- CI retrospectiva: Room build y unit tests pasaron en run 52321655986, schema exportado y APK publicada; instrumented falló antes de ejecutar tests por Gradle 9.9.3 incompatible con AGP 8.13.0. Se ha fijado Gradle 8.13 también en el job instrumentado; corrección pendiente de nueva ejecución.
- FORJA/Temple código y tests Compose añadidos en commits posteriores; aún no validados por CI. La nueva APK debe esperar al build de la revisión actual y, para declarar calidad completa, a los instrumented tests.


## Actualización 28-12-2026 — FORJA con sesión persistente (Room v2)

- Añadidas las entidades `WorkoutSessionEntity`, `WorkoutSessionExerciseEntity` y `WorkoutSetEntity`, con relaciones y claves foráneas. La sesión conserva estado y timestamps; el ejercicio conserva snapshot de nombre/parámetros; cada serie conserva carga, unidad, repeticiones, RPE/RIR opcionales, estado y fecha.
- Room sube de schema v1 a v2 mediante `MIGRATION_1_2`; no se usa `fallbackToDestructiveMigration`. La CI comprueba ahora el archivo exportado `2.json`.
- Añadidos DAO, repositorio Room y `WorkoutSessionViewModel`. FORJA abre o recupera sesión activa al entrar en Entrenar; no crea una sesión vacía durante el onboarding.
- El registro y edición de serie son transaccionales. Editar requiere que exista el ID original; si ya no existe, falla sin insertar un duplicado. El ViewModel bloquea envíos repetidos mientras hay una escritura en curso. Deshacer elimina solo la última serie.
- FORJA muestra estado de sesión, contador de series guardadas, tarjetas de series con edición, estado de error y acciones de pausa/reanudación. El campo ejercicio se bloquea después de registrar series para proteger el snapshot.
- Tests instrumentados añadidos: reapertura de base de datos, recuperación de sesión/serie, edición conservando ID y flujo UI con Room in-memory. Pendientes de ejecutar en CI.
- Se corrigieron los matchers de Compose en `MainActivityTest.kt` que impedían compilar los tests instrumentados (aserciones de visibilidad y búsquedas por texto parcial).
- Limitaciones actuales: la sesión libre maneja un ejercicio por sesión en la UI; no se ha conectado a rutina guardada, catálogo o inventario; la pausa/reanudación sí se persiste, pero el temporizador aún no está conectado a los campos de estado reservados; finalización/resumen e historial visual siguen pendientes.
- No declarar compilación ni persistencia validadas hasta completar la nueva ejecución CI.

- Refinamiento de fiabilidad FORJA: el identificador de edición permanece seleccionado hasta que Room confirma la actualización. Si la escritura falla, el usuario puede reintentar sin que la acción se convierta en una inserción nueva.
- La ubicación activa se copia al crear la sesión; si se vuelve a abrir una sesión, se muestra la ubicación guardada y no se cambia silenciosamente.
- Añadido test instrumentado para pausa/reanudación y bloqueo del registro mientras la sesión está pausada; pendiente de CI.


## Actualización 28-12-2026 — FORJA visual implementada en Compose

- Se sustituye la tarjeta genérica anterior por una composición de entrenamiento acción-primero: cabecera FORJA/estado, ubicación, ejercicio actual, panel de serie activa, dos controles grandes de carga y repeticiones, acción primaria y registro YUNQUE.
- El botón «REGISTRAR SERIE» tiene jerarquía y contraste propios; edición, pausa y deshacer permanecen como acciones secundarias.
- Carga y repeticiones se muestran en paneles separados, con teclado decimal/entero y controles −/+ accesibles. Cada serie mantiene edición independiente.
- El historial usa filas compactas con número de serie, carga, repeticiones y edición explícita.
- Se incorporan los tokens Temple a paletas clara/oscura, tipografía Archivo, geometría de esquina forjada, bordes y espaciado. Archivo se empaqueta en el repositorio y se genera como recurso Android durante el build para mantener funcionamiento offline.
- La tarjeta de descanso usa el azul de recuperación, cifra destacada y estado legible; el azul no se usa como color de la acción principal.
- Añadido test de jerarquía visual FORJA y actualizado el test de navegación que todavía esperaba una pantalla de ejemplo.
- Estado: código y documentación actualizados en `feature/forja-visual-system`; falta CI, revisión en emulador y publicación de APK. No afirmar que el usuario ya puede ver este diseño hasta que la nueva APK esté publicada.


## Actualización 28-12-2026 — Home alineado con Temple/FORJA

- Se ha refinado la pantalla Inicio para abandonar la tarjeta azul genérica como elemento dominante y aplicar jerarquía Temple: contexto breve, objetivo actual en superficie acero/hueso, selector de ubicación y siguiente paso en una tarjeta separada.
- La acción «VER MI ENTRENAMIENTO» usa el color de acción FORJA y un objetivo táctil mínimo de 60 dp; la forma de esquina forjada se mantiene en las tarjetas principales.
- Se han diferenciado los marcadores de navegación de Entrenar y Progreso (antes ambos usaban la misma flecha).
- Se han actualizado pruebas instrumentadas para verificar los nuevos bloques de Inicio y el texto de ubicación.
- Incidencia CI detectada y corregida: diez interpolaciones Kotlin en `ForjaSessionCard.kt` estaban escapadas como texto literal (`\\${...}`), causando errores de compilación en la línea de los textos de serie e historial. El escape accidental se ha eliminado en un commit específico.
- Validación pendiente: confirmar que GitHub Actions ejecuta build/unit/instrumented tests sobre el último commit; no se ha publicado una APK nueva ni se declara la UI validada visualmente en dispositivo.


## Actualización 28-12-2026 — coherencia visual de pantallas secundarias

- Onboarding: cada bloque de elección se presenta ahora como una superficie Temple independiente, con contorno sutil, forma asimétrica y separación consistente. Se conserva la selección por chips, sin añadir pasos obligatorios ni pedir datos sensibles.
- Perfil: encabezado jerárquico y tarjetas de información con el mismo lenguaje de superficies, contornos y esquinas que Inicio/FORJA. Los datos se muestran como valores actuales; todavía no se presentan como controles editables porque la edición persistente del perfil no está implementada.
- Progreso: el estado vacío usa una tarjeta de superficie secundaria y se ha corregido el texto para no afirmar que el almacenamiento local está pendiente; Room ya está incorporado, pero el historial/analítica de progreso aún no está implementado.
- Se mantiene la distinción entre funcionalidad existente y placeholders: la pantalla Progreso no muestra métricas ficticias ni gráficas con datos inventados.
- Estado de validación: revisión estática del código y actualización de pruebas; falta ejecución CI sobre el HEAD actual y revisión visual real en emulador/dispositivo.


## Actualización 28-12-2026 — Rutinas y descanso, segunda iteración UI

- Constructor de rutinas: superficie Temple con fondo de tarjeta, borde tenue y esquina forjada; cabecera con jerarquía tipográfica y etiqueta de sección.
- Selector de sesiones pasa a FlowRow para adaptarse a anchuras reducidas y evitar que los chips salgan del área visible.
- Series, repeticiones y descanso usan teclado numérico; se han añadido tags estables para automatización.
- Validación explícita de parámetros: 1–50 series, 1–999 repeticiones y 0–600 segundos de descanso. Los valores inválidos no se añaden al borrador.
- Etiqueta de repeticiones abreviada para reducir truncamiento en pantallas compactas.
- Temporizador: presets rápidos 45/60/90/120/180 s, además de entrada manual y controles ±15 s. El preset seleccionado actualiza la acción primaria.
- La acción primaria de inicio del descanso usa el color de acción FORJA en lugar del primario azul; azul queda reservado al significado de recuperación/tiempo.
- Añadidas pruebas instrumentadas para rechazar descanso >600 s y para seleccionar el preset de 120 s. Pendientes de CI.
- Persistencia del temporizador, preferencias y ejecución visual en dispositivo siguen pendientes; los presets actuales viven en el estado Compose de la pantalla.


## Actualización 28-12-2026 — Carga y edición de rutinas guardadas

- Cada rutina guardada muestra su versión actual, número de sesiones y ejercicios, junto con la acción «Cargar y editar».
- La carga restaura el snapshot persistido completo en el constructor: modalidad, fidelidad, fuente profesional, sesiones y ejercicios. No reconstruye los datos a partir de etiquetas visibles.
- El identificador de rutina se conserva durante la edición. Al guardar, Room crea la siguiente versión inmutable; no se modifica la versión previa.
- Se incorpora estado de carga y mensajes de error. Si la carga falla, la versión persistida no se altera.
- Test Compose de recorrido completo añadido; ejecución CI y revisión visual aún pendientes.

- Refinamiento visual adicional: las rutinas guardadas se presentan en tarjetas Temple independientes, con etiqueta de estado, metadatos compactos y acción de carga a ancho completo; el área mantiene separación y jerarquía sin añadir ruido visual.


## 29-12-2026 — FORJA conectada a rutinas guardadas

- Tras cargar una rutina persistida, el editor conserva el ID de la versión exacta y un snapshot separado de sus sesiones. El botón «Iniciar … en FORJA» utiliza ese snapshot; los cambios no guardados del editor nunca se atribuyen falsamente a la versión persistida.
- La acción de inicio aparece junto al selector de sesiones y se desactiva si la sesión guardada no contiene ejercicios.
- FORJA muestra el nombre de la rutina/sesión, la ubicación y la navegación entre ejercicios mediante controles compactos adaptables.
- Al cambiar de ejercicio se cargan su nombre y objetivos previstos; carga y repeticiones se precargan si la rutina los define. Los registros se muestran y guardan por ejercicio, no como una lista global.
- Se mantiene la edición libre cuando la sesión no procede de una rutina.
- Pendiente: revisión visual en dispositivo (360 dp, escalado de fuente, TalkBack y tema claro/oscuro), pruebas CI y validación de cierre/resumen de sesión.
- Cierre de sesión: acción con confirmación explícita; al finalizar se muestra un resumen persistido con ejercicios registrados, series, repeticiones, volumen de carga externa y duración. La pantalla distingue el volumen externo y no lo presenta como volumen total corporal.


## Iteración FORJA + Temple — 2026-12-30

- La pantalla Inicio incorpora un hero original de FORJA, con ilustración vectorial local (`forja_hero_art.xml`), mensaje motivacional no culpabilizante y CTA directo a entrenar.
- Entrenar ofrece dos destinos de navegación, Sesión y Rutinas, con desplazamiento entre secciones sin desmontar el constructor. La Biblioteca se abre dentro del constructor como selector en diálogo, de modo que elegir ejercicios no destruye el borrador.
- La biblioteca inicial incluye 12 ejercicios estructurados por patrón, equipamiento, grupos musculares y descripción breve; admite búsqueda y filtro, y permite preseleccionar un ejercicio en el constructor.
- El constructor conserva la escritura libre de ejercicios y ahora puede recibir la selección de la biblioteca.
- Pendiente: fotos/vídeos validados por ejercicio, detalle de técnica, catálogo ampliado y assets por familia de movimiento. La ilustración vectorial es un asset propio, no una fotografía ni una demostración biomecánica.
- La validación CI #71 detectó errores de compilación en `MainActivityTest.kt` (matcher `assertExists` sin import y uso de `Regex` con un overload de texto que espera `String`). Corregidos en la rama; nueva ejecución pendiente.

- Se incorporan tres plantillas de rutina editables (cuerpo completo 2 días, torso/pierna 4 días y sesiones breves 3 días). Al elegir una, se cargan sesiones y ejercicios en el constructor como propuesta de la app; el usuario puede revisar y modificar antes de guardar.

- El constructor incorpora un selector de biblioteca en diálogo: permite elegir un ejercicio sin abandonar la edición del borrador. La pestaña Biblioteca queda como espacio de exploración, evitando que navegar entre secciones destruya el estado local del constructor.


## Revisión visual FORJA basada en el paquete Temple — 30-12-2026

### Referencias revisadas en GitHub
- Sistema visual: `docs/diseno/temple-android/sistema-diseno.md`.
- Siete referencias HTML: inicio, splash, variaciones A/B/C de sesión, descanso y progresión.
- Catálogo de pantallas y recursos: `docs/diseno/temple-android/catalogo-pantallas.md`.
- 86 imágenes gráficas disponibles en `docs/diseno/temple-android/assets/` en la rama `main`.
- Se han comparado las referencias con la implementación Compose de la rama `feature/compose-onboarding-home-shell`.

### Criterio de diseño para esta iteración
- La sesión toma como referencia de interacción la variación B (Fragua Táctil), conservando el ajuste directo de carga y repeticiones de la variación A y la lectura de esfuerzo de la C.
- La referencia es una guía de composición, no una captura para incrustar como pantalla.
- Se conserva la navegación funcional existente mientras no haya equivalencia completa de destinos y estados en la nueva propuesta.
- No se copian métricas ficticias de las pantallas de referencia. El inicio muestra únicamente objetivo, experiencia, disponibilidad y ubicación que existen en el estado actual.
- La ubicación sigue siendo contexto visual; no se afirma que el inventario real filtre todavía el catálogo.

### Cambios aplicados
- Inicio simplificado: eliminado el bloque duplicado de «siguiente paso» y la repetición de llamadas a la acción.
- Hero FORJA: acción principal más visible, esquina forjada normalizada a 20/20/4/20 dp, ilustración ajustada para evitar recortes y botón con el color de acción Temple.
- Contexto personal agrupado en un único panel: objetivo, experiencia, días y duración.
- Ubicación separada como decisión operativa, con una nota explícita sobre la futura conexión al inventario persistido.
- Controles de carga y repeticiones reorganizados en una fila horizontal: menos, cifra editable mediante teclado y más. Cada botón mantiene etiqueta de accesibilidad y 64 dp de superficie táctil.
- Pruebas Compose de inicio actualizadas para comprobar la nueva jerarquía y la acción principal.

### Pendiente de integración y validación
- Los 86 recursos binarios y los diseños HTML se encuentran en `main`; la rama de desarrollo de la PR #1 todavía está cuatro commits por detrás de `main`. No se han copiado ni duplicado esos binarios dentro de los recursos Android en esta iteración.
- Próximo trabajo visual: adaptar las imágenes de ejercicios a fichas reales del catálogo, sustituir el hero ilustrativo por el recurso de inicio adecuado si su licencia/uso y dimensiones son correctos, y desarrollar la pantalla de descanso con barra de enfriamiento sin anillo circular.
- Revisar navegación inferior, estados vacíos, tipografía con escalado Android, contraste y zonas táctiles en emulador.
- La implementación de esta iteración queda pendiente de build, pruebas unitarias e instrumentadas y revisión visual en dispositivo. No declarar validación hasta obtener resultados CI.

- Navegación inferior: se unifica el fondo con la superficie Temple y el destino seleccionado usa el tono de acción paja; cabecera renombrada a GYM HOUSE TRAINING / FORJA.
- Sesión: cuando el ejercicio tiene series planificadas, se muestra una barra horizontal con el progreso real de series registradas; no se inventa una meta cuando la rutina no la define.

- Progreso: sustituido el placeholder genérico por una pantalla FORJA con jerarquía propia, panel de historial, métricas vacías explícitas y criterio de comparación justa. Las cifras se muestran como «—» hasta que existan sesiones finalizadas; no se simulan marcas ni volumen.
- Prueba Compose añadida para verificar el estado vacío del progreso.


## Catálogo FORJA ampliado — 2026-12-30

- La biblioteca inicial pasa de 12 a 35 ejercicios de referencia.
- Se incorporan variantes de pierna, bisagra/cadera, empuje, tracción, brazos y core, con identificación estable, patrón, material, grupos musculares y una indicación breve de ejecución.
- Se incluyen opciones de peso corporal, mancuernas, banco, polea, máquinas y banda; el catálogo describe material necesario, pero todavía no valida inventario ni compatibilidad automática por ubicación.
- Se añade prueba Compose para verificar el tamaño del catálogo y localizar movimientos añadidos.
- El contenido es informativo, no una prescripción ni una biblioteca clínica. Las descripciones no sustituyen aprendizaje técnico supervisado.
- Pendiente: media validada por ejercicio, instrucciones por pasos, errores frecuentes, variantes/equivalencias revisadas, favoritos, ejercicios personalizados y filtros por inventario real.


## Filtro por equipamiento — 2026-12-30

- La biblioteca incorpora un segundo eje de filtrado por material: mancuernas, peso corporal, polea, máquina, banda, banco y suelo.
- Los filtros de patrón y equipamiento se combinan con la búsqueda por nombre, grupos musculares y material.
- No se infiere que el usuario disponga del material: el filtro sirve para explorar y preparar una rutina. La comprobación contra inventarios reales por ubicación queda pendiente.
- Se añade prueba Compose para comprobar que seleccionar Máquina muestra ejercicios de máquina y excluye movimientos incompatibles.


## Vista previa de plantillas de rutina — 2026-12-30

- Las tarjetas de plantilla permiten desplegar el detalle antes de aplicarlas al editor.
- La vista previa muestra sesiones/días, ejercicios, número de series, rango de repeticiones y descanso configurado.
- Se mantiene una sola plantilla expandida para evitar una pantalla excesivamente larga.
- La acción «Usar esta plantilla» permanece separada de «Ver sesiones y ejercicios»: inspeccionar no sustituye el borrador.
- Los parámetros siguen siendo propuestas editables, no recomendaciones individualizadas ni prescripciones.
- Pendiente validar en Compose, escalado de texto y pantallas compactas mediante CI y dispositivo.


## Rediseño FORJA — primera pasada de implementación — 2026-12-31

- Se crea `docs/FORJA_PRODUCT_AND_DESIGN_SPEC_v1.md` como fuente funcional y visual del rediseño.
- Se corrige el preview de plantillas: el modelo `RoutineDay` expone `label`, no `name`; el uso incorrecto impedía compilar.
- La paleta semántica se alinea con la especificación: ámbar para acción primaria, bronce para trabajo, púrpura para esfuerzo alto y acero para descanso; se ajustan roles Material 3 en tema claro y oscuro.
- Se separa la vista de sesión de la vista de planificación: la pestaña Entrenar presenta una superficie de sesión enfocada; las rutinas/plantillas se consultan en su sección propia y se vuelve a sesión con acción explícita.
- Se elimina el scroll automático hacia secciones que ya no están montadas simultáneamente.
- Pendiente: CI del commit más reciente, instrumentadas, modo sesión verdaderamente a pantalla completa, persistencia de onboarding/perfil/ubicación, timer conectado a evento de serie y persistencia real de timer, historial consultable y revisión visual en dispositivo.
