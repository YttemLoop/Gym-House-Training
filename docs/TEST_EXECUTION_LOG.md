# Registro de ejecución de pruebas

Este documento es el registro de evidencias reales. El plan de pruebas define qué ejecutar; este registro indica qué se ejecutó y qué resultado obtuvo. No convertir automáticamente los casos pendientes en aprobados.

## Estado inicial del proyecto
- Fecha de creación: 28-12-2026.
- Versión de app: 0.1.0.
- Build/commit de código bajo prueba: rama `feature/compose-onboarding-home-shell`.
- Estado: build de depuración y pruebas unitarias superaron una campaña anterior; las pruebas instrumentadas quedaron bloqueadas por arranque del emulador. La campaña actual está en curso.
- No se ha declarado todavía una APK publicada como validada en la campaña que contiene el constructor de rutinas.

## Campaña UI-01 — Onboarding, navegación y temporizador
- Fecha: 28-12-2026.
- PR: https://github.com/YttemLoop/Gym-House-Training/pull/1
- Workflow inicial: run `52306595681`.
- Build and unit tests: **Fail** por ausencia de `android.useAndroidX=true` en la configuración Gradle.
- Android instrumented tests: **Skipped**, porque el job de compilación falló.
- Corrección: AndroidX habilitado en `android/gradle.properties`; archivo raíz mal ubicado eliminado.

## Campaña ROUT-01 — Dominio y reglas de rutinas
- Commit con tests: `a6a00a85148a171656bb5f24d534b1cc4bf0200d`.
- Workflow `52308618277`: **Cancelled** antes de concluir.
- Workflow `52308712159`:
  - Build y pruebas unitarias: **Pass**.
  - Android instrumented tests: **Fail/Blocked por infraestructura**. Los logs muestran que el emulador `emulator-5554` no llegó a estar disponible y terminó con `Timeout waiting for emulator to boot`; no se alcanzó a ejecutar la suite Compose.
  - No atribuir este resultado a un fallo funcional de la app.
- Workflow `52311850417` (commit `047d9a7`): build y unit tests **Pass**; artefacto APK publicado. Las pruebas instrumentadas continuaban en ejecución en la última comprobación; resultado global aún no cerrado.
- Artefacto `gym-house-training-debug-apk`, ID `18054799987`, tamaño 10,794,269 bytes, creado 28-12-2026 14:11:57 UTC, expiración 29-12-2026 14:11:55 UTC. Es la APK de ese commit, anterior a los últimos cambios de validación UI.
- Workflow `52312488623` (commit `60a38c9`): build y unit tests **Pass**; APK artefactada. Pruebas instrumentadas en ejecución en la última comprobación.
- Artefacto más reciente disponible: ID `18057261659`, nombre `gym-house-training-debug-apk`, tamaño 10,795,371 bytes, creado 28-12-2026 14:14:54 UTC, expiración 29-12-2026 14:14:53 UTC. Commit `60a38c9` incluye el constructor Compose y la validación de entradas.
- Workflow `52312892640` (commit `9373fc9`): build, unit tests y publicación de APK **Pass**; job instrumentado **Fail/Blocked por infraestructura**. El log muestra `adb: device 'emulator-5554' not found` repetidamente y termina en `Timeout waiting for emulator to boot`; la suite Compose no llegó a ejecutarse.
- Release estable creada: [latest-dev](https://github.com/YttemLoop/Gym-House-Training/releases/tag/latest-dev), asset `app-debug.apk` (11,249,090 bytes), SHA-256 `f93d88c7d30e7c2fa50b55c638d106d2e78636caa44e16c66b2570ec75f529af`, commit `9373fc9`. El enlace permanente queda habilitado y se reemplazará en cada build de desarrollo correcto.
- Workflow `52317283975` (código del editor de ejercicios): build/unit tests en ejecución al actualizar este registro; workflow posterior `52317326146` en cola. No hay APK de estos cambios todavía.

## Campaña ROUT-UI-01 — Constructor Compose
- Fecha: 28-12-2026.
- Código añadido: `RoutineBuilderCard.kt`, integrado en la pestaña Entrenar.
- Flujo implementado: seleccionar modalidad personal/propuesta/profesional; añadir sesiones; añadir ejercicios; configurar series, rango de repeticiones y descanso; guardar borrador como snapshot de dominio.
- La modalidad de propuesta todavía no genera ejercicios automáticamente; la interfaz lo explica.
- Los borradores siguen en memoria y se pierden al cerrar la app; Room aún no está integrado.
- Pruebas instrumentadas añadidas para crear/guardar un borrador personal y para editar, eliminar y reordenar ejercicios. La campaña que contiene la primera prueba (`52312488623`) terminó con fallo en el job instrumentado por infraestructura/emulador; los nuevos casos todavía esperan una ejecución posterior.
- ROUT-16/17/18: automatización Compose añadida en la rama; resultado **Pending CI**, no declarar Pass hasta ejecución real.
- Validación de campos añadida para rangos de repeticiones y valores numéricos. Prueba negativa incluida en el plan, pendiente de automatizar y ejecutar.

## Corrección de infraestructura CI — 28-12-2026
- Causa raíz confirmada por log: el runner Linux arranca el emulador con `-accel off`; el binario rechaza el modo sin acelerador salvo que se fuerce TCG mediante `ANDROID_I_WANT_MY_TCG=yes`.
- Corrección aplicada en `.github/workflows/android-ci.yml`: runner fijado a `ubuntu-24.04`, `ANDROID_I_WANT_MY_TCG=yes`, `-no-metrics`, `-no-snapshot`, `-wipe-data` y timeout de job 30 min. La nueva ejecución debe confirmar si TCG es suficientemente estable y rápido; no declarar resuelto hasta ejecutar los tests.
- Se mantiene la distinción entre bloqueo de infraestructura y fallo funcional.

## Política de APK y almacenamiento
- La CI publica `app-debug.apk` como artefacto descargable solo si el build y las pruebas unitarias pasan. En push de la rama de desarrollo también actualiza el release estable `latest-dev` con el mismo archivo.
- Nombre único de artefacto: `gym-house-training-debug-apk`.
- Retención automática: **1 día**.
- Antes de subir el nuevo artefacto, el workflow elimina artefactos anteriores con ese nombre. No borra otros artefactos del repositorio.
- No se versionan APK en Git ni se crean releases diferentes para cada build; el único asset `latest-dev/app-debug.apk` se reemplaza en cada build correcto.
- El enlace a la última APK solo se comunicará cuando el artefacto exista y se haya verificado en la ejecución correspondiente.

## Plantilla por campaña

### Campaña: [ID y objetivo]
- Fecha/hora:
- Versión de app:
- Commit:
- Dispositivo y versión Android:
- Build type:
- Resultado global: Pending / Pass / Fail / Blocked

| Caso | Resultado | Evidencia | Defecto / incidencia | Notas |
|---|---|---|---|---|
| ROUT-UI-01 | Pendiente | Workflow de CI por confirmar | — | Crear y guardar borrador personal |

## Registro histórico
| Fecha | Alcance | Resultado | Evidencia |
|---|---|---|---|
| 28-12-2026 | Especificación UX, temporizador y plan de pruebas | Documentación creada; sin ejecución de pruebas de app | Historial GitHub |
| 28-12-2026 | UI-01: onboarding y navegación Compose | Build inicial falló por configuración AndroidX; instrumentadas omitidas; corregido | Workflow 52306595681 |
| 28-12-2026 | ROUT-01: dominio y política de rutinas | Build y unit tests Pass; instrumentadas bloqueadas por timeout de emulador | Workflow 52308712159 |
| 28-12-2026 | ROUT-UI-01: constructor Compose | Borrador, edición, eliminación y reordenación de ejercicios implementados; nuevos tests Compose añadidos, pendientes de ejecución | Rama `feature/compose-onboarding-home-shell`; workflow posterior por confirmar |

## Reglas
1. Cada ejecución debe usar un commit identificable.
2. Adjuntar logs, capturas, vídeos o reportes de test cuando sea posible.
3. Registrar fallos y bloqueos sin ocultarlos.
4. Tras corregir un defecto, repetir el caso original y la regresión relacionada.
5. No marcar Pass si solo se ha revisado código o documentación.
6. No marcar una versión como lista si queda un P0 abierto.

## Campaña ROUT-PERSIST-01 — Persistencia Room de rutinas (28-12-2026)

- Código: Room 2.8.5 + KSP, schema v1, repositorio, transacción de versionado y ViewModel/StateFlow.
- ROUT-19/20: prueba instrumentada añadida para guardar una rutina, cerrar y reabrir la base, cargar el snapshot, crear una segunda versión y comprobar que la primera no se altera. Estado: **Pending CI**.
- ROUT-UI: prueba Compose de guardado actualizada para comprobar mensaje de versión y listado de rutinas guardadas. Estado: **Pending CI**.
- Workflow asociado más reciente: https://github.com/YttemLoop/Gym-House-Training/actions/runs/52320893034, pendiente en el momento de registrar.
- No se ha generado ni validado una APK que incluya Room todavía.
- Las pruebas instrumentadas anteriores no se ejecutaron porque el emulador se lanzó sin aceleración hardware. El log de QEMU identifica el error Software CPU emulation (-accel off) is not supported; el workflow fuerza ahora ANDROID_I_WANT_MY_TCG=yes y usa runner ubuntu-24.04.
- Otra incidencia CI independiente: la acción softprops falló al actualizar metadata de la release con Resource not accessible by integration. Se ha sustituido por gh release upload --clobber; debe verificarse en el siguiente build.


## Verificación de infraestructura TCG — run 52320382812

- Commit bajo prueba: cad8642 (antes de incorporar Room).
- Build, unit tests y APK: **Pass**.
- Publicación del artefacto temporal y sustitución del asset latest-dev: **Pass** mediante GitHub CLI.
- Job instrumentado: **In progress** en la última comprobación. El emulador ya no termina inmediatamente con el error de aceleración; la ejecución debe cerrarse antes de confirmar que TCG ha resuelto el problema.
- APK publicada por este run todavía no contiene Room. La siguiente ejecución pendiente debe compilar el código Room y ejecutar RoutinePersistenceTest.


## Estado consolidado al 28-12-2026 — última comprobación

- Run 52320382812, commit cad8642: build, unit tests, APK y publicación latest-dev **Pass**; instrumented tests **In progress** con TCG. No contiene Room.
- Run 52321655986, commit b72a6a5: **Pending** por concurrencia; contiene Room, ViewModel, prueba de persistencia, guardia anti-doble guardado y exportación de schema en CI.
- Los runs intermedios que quedaron en cola fueron cancelados por nuevas actualizaciones de la misma rama; no se consideran pruebas fallidas ni aprobadas.
- La APK que sirve ahora el enlace latest-dev corresponde al build cad8642, anterior a Room. No instalarla esperando persistencia de rutinas.


## 28-12-2026 — Room CI e integración FORJA/Temple

- Run 52321655986, commit b72a6a5: job Build, unit tests and debug APK **success**; exportación del schema Room **success**; publicación de APK latest-dev **success**. Job Android instrumented tests **failure**.
- Causa raíz confirmada en logs del job instrumentado: ese job ejecutaba Gradle 9.9.3 por no fijar versión; Android Gradle Plugin 8.13.0 falla porque depende de InternalProblems, API interna eliminada en Gradle 9.6. No es un fallo de los tests de aplicación.
- Corrección aplicada en .github/workflows/android-ci.yml: ambos jobs fijan Gradle 8.13.
- Nuevo código FORJA/Temple: workflows recientes quedan pendientes de ejecución al registrar. No declarar compilación ni tests aprobados para FORJA hasta obtener resultados.
- APK latest-dev disponible de Room no incluye todavía FORJA/Temple ni el editor de sesión nuevo. No sustituirla por un build no validado.


## 28-12-2026 — CI de Compose y persistencia de sesión

- Run `52328509037`, commit `455fb89`: build, unit tests, exportación de schema y publicación de APK **Pass**. Instrumented tests **Fail en compilación de tests**, antes de ejecutar la suite. Causas exactas:
  - `MainActivityTest.kt`: import inexistente de `assertExists`.
  - Dos llamadas a `onNodeWithText` pasaban `Regex`, pero la API espera `String`.
- Corrección aplicada: usar `assertIsDisplayed` y coincidencia de texto parcial. Se mantienen los tests y su intención funcional.
- Room schema se amplía de v1 a v2 con `workout_sessions`, `workout_session_exercises` y `workout_sets`; migración explícita 1→2. La verificación CI de schema se actualiza a `2.json`.
- Añadido test instrumentado de reapertura de base de datos para sesión/serie, y tests FORJA con Room in-memory para registrar, editar y deshacer.
- Run `52339494985`, commit `199e7bf`: cancelado por commits posteriores antes de iniciar jobs; no aporta resultado de validación.
- La APK `latest-dev` no se considera actualizada con esta implementación hasta que el run correspondiente complete build y publicación.


- Run `52338830278`, commit `cde11e6`: build, unit tests, exportación schema v1 y publicación de APK **Pass**. Instrumented tests **In progress** en la última consulta. Este commit contiene la corrección de matchers de Compose, pero es anterior a la persistencia de sesiones.
- Run `52340325211`, commit `9d80f91`: cancelado por una actualización posterior de código antes de ejecutar jobs; no aporta resultado de validación.

- Run `52340585653`, commit `f843ccf`: **Pending** en la última consulta; corresponde al código con Room v2, snapshot de ubicación y corrección para conservar el objetivo de edición hasta confirmar el guardado. Es la ejecución que debe validar la revisión actual.
- Run `52338830278`, commit `cde11e6`: el job de build/unit/schema/APK pasó; el job instrumentado seguía en curso en la última consulta. Este run no contiene la persistencia de sesiones.


## 28-12-2026 — Rutinas y temporizador, iteración UI

- Cambios en `RoutineBuilderCard.kt`: contenedor Temple, FlowRow para selector de sesiones, teclado numérico en series/repeticiones/descanso, límites de entrada y tags de test.
- Límites implementados: 1–50 series, 1–999 repeticiones, 0–600 s descanso. Se añadió test instrumentado de rechazo de descanso 601 s.
- Cambios en `MainActivity.kt`: presets de descanso 45/60/90/120/180 s; selección no inicia el reloj; CTA principal adopta el token de acción FORJA. Se añadió test del preset 120 s.
- Estado de las pruebas nuevas: **Pending CI**. No hay resultado Pass disponible todavía.
- Revisión visual en dispositivo/emulador 360 dp, fuente ampliada, TalkBack y tema claro/oscuro: **Pending**.
- La última APK conocida sigue siendo anterior a los commits de esta iteración; no comunicarla como versión que contiene estos cambios.

## 28-12-2026 — Corrección de compilación y edición versionada de rutinas

- Run `52370719430`, commit `c41ff2b`: **Fail** en `:app:compileDebugKotlin`. Causa exacta: `RoutineBuilderCard.kt:90`, secuencia literal `\\n` entre dos llamadas `Text`, que Kotlin interpreta como tokens inesperados. El job instrumentado se omitió por fallo del job de build; no se ejecutaron pruebas ni se publicó APK.
- Corrección: sustituida la secuencia literal por un salto de línea real. Commit de corrección: `44cb409`.
- Implementación añadida después: `RoutineViewModel.loadVersion`, carga de la versión actual desde Room y restauración en el constructor (nombre, modalidad, fidelidad, referencia profesional, sesiones y ejercicios). La acción «Cargar y editar» permite guardar el resultado como nueva versión.
- Test instrumentado ROUT-22 añadido para crear, cargar, editar y guardar una segunda versión. **Pendiente de CI**; no declarar validado hasta ejecución verde.
- La APK `latest-dev` no se actualiza con esta iteración mientras la compilación y los tests no finalicen correctamente.


## 29-12-2026 — Integración inicial de rutinas con FORJA

- Corregido el fallo RoutineBuilderCard.kt:71 (clearEditor no resuelto) sustituyendo la llamada prematura por el reinicio explícito del estado del editor.
- El dominio RoutineVersion conserva ahora versionId; el repositorio devuelve el ID inmutable al guardar y cargar. El editor utiliza ese ID y los días del snapshot guardado para iniciar sesiones, evitando asociar cambios locales no guardados a una versión anterior.
- FORJA puede iniciar una sesión desde una sesión guardada de una rutina. Room guarda la referencia a rutina/versión, ubicación, nombre de sesión y todos los ejercicios ordenados con sus parámetros previstos.
- FORJA permite seleccionar cada ejercicio de la sesión y registra las series por posición de ejercicio. Se muestran objetivos de series/repeticiones/descanso y se precargan carga y repeticiones previstas cuando existen.
- Una rutina no puede reemplazar una sesión activa que ya tenga series; la operación es transaccional y preserva los datos existentes. Una sesión vacía puede convertirse en sesión de rutina.
- Tests añadidos: ForjaSessionCardTest.routineSessionShowsMultipleExercisesAndRecordsSetsAgainstSelectedExercise y WorkoutSessionPersistenceTest.routineSessionKeepsVersionSnapshotAndRoutesSetsToTheSelectedExercise.
- Ejecución CI para HEAD: pendiente. No se afirma compilación ni tests aprobados hasta que finalicen build, unit tests e instrumented tests.
- La APK latest-dev permanece en la versión publicada anterior; no contiene esta iteración.
- Añadido cierre de sesión con confirmación y resumen calculado desde los registros reales (ejercicios con registros, series, repeticiones, volumen externo y duración); se aclara que el volumen no estima carga corporal. El test Compose amplía el recorrido multi-ejercicio y comprueba el resumen y el bloqueo de nuevas series. CI pendiente.


## 2026-12-30 — CI #71 (run 52328509037)

- Build, unit tests, APK debug y exportación de esquema Room: PASS.
- Android instrumented tests: FAIL antes de ejecutar pruebas, durante `compileDebugAndroidTestKotlin`.
- Errores concretos: `MainActivityTest.kt:3:33` import inexistente de `assertExists`; líneas 66 y 78, paso de `Regex` a `onNodeWithText`, cuyo argumento es `String`.
- Correcciones realizadas en la rama: import explícito de `assertExists`, matcher por `testTag` para temporizador y búsquedas por texto parcial para versiones de rutina.
- La pantalla Entrenar también ha cambiado de jerarquía; los tests de constructor ahora seleccionan explícitamente la sección Rutinas.
- Resultado de la corrección: pendiente de una nueva ejecución CI. No se considera aprobada la suite instrumentada ni la APK nueva como validada.


## Iteración FORJA Hub y plantillas — 2026-12-30

- Se añadieron tests instrumentados para el flujo Biblioteca → preselección en constructor y para cargar/guardar una plantilla editable.
- Se preservan IDs estables de catálogo al pasar un ejercicio desde Biblioteca al constructor; si el usuario cambia manualmente el nombre, se genera la identidad libre correspondiente.
- El run 52647124378 (#177) aparece pendiente y aún no devuelve jobs. No hay resultado de compilación ni de pruebas para esta iteración.
- La suite no se declara verde y la PR no se fusiona mientras la validación requerida y la condición mergeable sigan sin resolverse.


## Estado de validación tras FORJA Hub — 2026-12-30

- La ejecución #177 (run 52647124378) y la ejecución #185 (run 52647445284) aparecen pendientes en GitHub Actions; al último chequeo no devuelven jobs. No hay evidencia de que el código más reciente haya sido compilado ni probado por CI.
- Se añadieron y actualizaron pruebas para: selector de biblioteca en diálogo, carga/guardado de plantillas y conservación del borrador al alternar Sesión/Rutinas.
- La PR #1 continúa abierta y GitHub devuelve `mergeable=false`; no se ha fusionado.

## Iteración visual FORJA — 2026-12-30

- Inicio: simplificación de jerarquía, hero FORJA y contexto personal sin CTA duplicadas.
- Sesión: controles horizontales de carga/repeticiones y progreso real de series planificadas.
- Navegación: cabecera FORJA y selección con color de acción Temple.
- Progreso: pantalla vacía con métricas «—» hasta disponer de sesiones finalizadas; no se generan datos ficticios.
- Tests Compose añadidos/actualizados para Inicio y estado vacío de Progreso.
- Build y tests de esta revisión: pendientes. GitHub Actions run 52733301890 aparecía pending y sin jobs en el último chequeo; no se ha podido confirmar compilación.
- No se ha generado APK nueva ni se ha actualizado `latest-dev`. La APK publicada sigue siendo anterior a los cambios FORJA descritos.


## Corrección de CI y ampliación de catálogo — 2026-12-30

- Causa identificada de la ausencia de runs en la PR: el workflow escuchaba los eventos opened, reopened y ready_for_review, pero no synchronize; por tanto, nuevos commits sobre una PR ya abierta no disparaban validación. El evento push tampoco incluía la rama de trabajo actual para publicación de release.
- Workflow actualizado: añade synchronize y publica latest-dev desde feature/compose-onboarding-home-shell tras build y tests unitarios.
- Run de validación de la corrección: 52746682571, iniciado para el commit 532d9cc046c8665f57db26430a295e9aa7859764. Ese run valida la configuración y el código existente en ese commit, no los commits posteriores del catálogo.
- Biblioteca ampliada de 12 a 35 movimientos; test Compose añadido para contador y nuevos ejercicios. Los commits posteriores requieren su propia ejecución CI.
- No se declara APK nueva hasta confirmar que la ejecución correspondiente al último commit termina correctamente y el asset se puede descargar.


## Identificación de APK y campaña CI — 2026-12-30

- Convención de nombre incorporada al workflow: `Gym-House-Training-v{versionName}-debug-build{run_number}.apk`. La versión funcional procede de `android/app/build.gradle.kts`; el número de build identifica la ejecución de GitHub Actions.
- Se mantiene el enlace estable `latest-dev`, cuyo asset se reemplaza con la APK nombrada de cada build de desarrollo correcto.
- Run push #209 (`52747074616`), commit `8d5613ed249ea27c37fc417d96b3e0ea19a23579`: build, tests unitarios, schema Room, artifact y publicación de latest-dev **success**. Job instrumentado seguía **in_progress** en la última consulta.
- Run PR #212 (`52747115870`), commit de PR `9e8733a7ebf818943f749a140c2f48e91f54c54c`: build/unit tests **in_progress** en la última consulta; no se declara resultado final.
- La APK publicada por #209 incluye el catálogo de 35 ejercicios y filtros de equipamiento. La nueva convención de nombre se aplicará a las ejecuciones posteriores al cambio de workflow; la APK actual aún puede conservar el nombre anterior.
- La suite instrumentada debe terminar antes de considerar validada la campaña. Build y unit tests verdes no equivalen a validación funcional completa.


## Convención de APK versionada — seguimiento de CI

- Workflow reparado y simplificado en commit `758b38c403509b6af4553a5efb130550d84cc815`.
- Nombre previsto: `Gym-House-Training-v0.1.0-debug-build{run_number}.apk`.
- La publicación de `latest-dev` elimina el APK anterior de desarrollo y publica un único asset versionado; se conserva el enlace de descarga directa al asset actual.
- La convención aún no está validada por una ejecución posterior al cambio. No anunciar un nombre de archivo versionado como publicado hasta que el run termine con build/unit success y el asset se verifique.
- La PR #1 sigue abierta; el estado de mergeability ha cambiado a `false` en la última lectura y debe revisarse antes de cualquier integración. No se fuerza el merge.


## Rediseño FORJA — seguimiento 2026-12-31

- Commit `90558035`: especificación de producto y diseño v1. Run #226 falló al compilar: `ForjaVisuals.kt:245`, referencia inexistente `RoutineDay.name`.
- Corrección: cambiar preview a `RoutineDay.label`, commit `228bad932`.
- Commit `228b240d`: paleta semántica alineada con el sistema visual.
- Commit `49c8979e`: separar vista de sesión y planificación.
- Commit `5418fb5f`: retirar requesters de scroll obsoletos.
- Runs #227–#233 generados durante la secuencia de cambios; los runs anteriores quedaron duplicados/cancelados o en cola. El estado de validación de los últimos commits debe confirmarse en el run asociado al SHA final.
- No hay APK rediseñada publicada a fecha de este registro. El asset latest-dev existente es anterior a estos cambios.


## Campaña SESSION-START-01 — Inicio explícito de sesión libre (2026-12-31)

- Cambio: `startOrResume` ahora busca una sesión activa existente y no crea una sesión nueva al entrar en Entrenar.
- Cambio: se añade el CTA `forja_start_free_session` para iniciar una sesión libre de forma deliberada.
- Recuperación: una sesión activa existente sigue observándose al entrar; las rutinas continúan iniciándose desde su acción propia.
- Test Compose: el helper de `ForjaSessionCardTest` espera el estado vacío, verifica/pulsa el CTA explícito y después ejecuta los casos de registro, edición, pausa y finalización.
- Resultado de ejecución: **Pending**. No se ha ejecutado CI ni se declara compilación o test aprobados.
- Restricción de infraestructura: GitHub Actions está temporalmente sin cuota disponible hasta el 01-01-2027; no se fuerza un gasto ni se activa un runner externo.
- Commits de implementación: `74ddd052` (repositorio/ViewModel), `de87ecbf` (UI), `00fffad2` (test Compose).

### Ampliación SESSION-START-01 — ciclo de vida completo
- La observación de Room termina al recibir estado `FINISHED` o `INTERRUPTED`; esto libera el ViewModel para iniciar una sesión posterior sin conservar un colector obsoleto.
- La pantalla de resumen ofrece «Empezar otra sesión».
- Nuevas pruebas instrumentadas: `lookingForAnActiveSessionDoesNotCreateOne` y `finishingSessionAllowsStartingAnotherFreeSession`.
- Estado: **Pending CI**. Se añadieron casos; no se han ejecutado.
- Commit adicional: `19786e7d` (observación terminal), `bd964c65` (CTA siguiente sesión), `df5ecbdb` y `8991287a` (tests).


## Ajuste de CI — 2026-12-31
- Se elimina el disparador `pull_request` duplicado; la validación del SHA de la rama se ejecuta en `push` y sus checks quedan asociados al commit de la PR.
- Concurrencia por nombre de rama y `cancel-in-progress: true` para no acumular campañas obsoletas ni duplicar gasto/espera.
- Último commit de workflow: `6a370cd1`.
- Run asociado: `52877345672`, evento `push`, estado observado **queued** (31-12-2026 01:17 UTC). Aún no hay jobs ni resultados; no declarar build/test Pass.


## Campaña REST-INTEGRATION-01 — Temporizador ligado a la sesión (2026-12-31)

**Implementación**
- `WorkoutSessionEntity` ya contenía campos para estado, duración, tiempo restante y deadline; se reutilizan sin alterar el esquema Room.
- Se añade actualización transaccional de esos campos desde el repositorio.
- Una serie nueva inicia el temporizador con el descanso específico del ejercicio o 90 s por defecto. Editar no lo reinicia.
- Pausar sesión pausa el descanso; terminar/interrumpir limpia el temporizador; deshacer la serie cancela el descanso automático.
- La UI restaura el estado desde el deadline persistido; el tiempo transcurre aunque la app esté en segundo plano o el proceso se recree.

**Pruebas añadidas/actualizadas**
- Unitarias: restauración de temporizador en marcha, vencido (overtime) y pausado.
- Room instrumentada: persistencia del estado del temporizador tras cerrar y reabrir la base de datos.
- Compose instrumentadas: descanso automático tras registrar, cancelación al deshacer, descanso específico de rutina y pausa coordinada con la sesión.
- Estado de ejecución: **Pending CI**. Los tests están escritos, no se afirman como aprobados hasta que finalice la campaña del SHA final.

**Riesgos pendientes**
- La notificación/sonido de fin de descanso y el snooze persistente del aviso no forman parte de esta iteración.
- Se debe validar el comportamiento real en emulador y dispositivo físico, incluyendo matar el proceso durante el descanso.
