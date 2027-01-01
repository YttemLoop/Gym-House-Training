# Plan de pruebas funcionales y criterios de aceptación

Versión 1.1 · 28-12-2026 · Todos los casos comienzan como Pendiente. No declarar pruebas ejecutadas sin evidencia.

## 1. Convenciones y Definition of Done
IDs estables: ONB, PRO, LOC, EQP, ROUT, PLAN, SES, TMR, SAFE, HIS, PRV, A11Y. Prioridad P0 bloquea uso seguro/flujo principal; P1 importante; P2 mejora. Registrar versión, dispositivo/Android, datos de prueba, pasos, resultado esperado/real, evidencia y defecto. Resultado: Pass / Fail / Blocked / Not run. Un P0 fallido impide declarar listo el MVP.
Estados distintos: Diseñado (requisito documentado), Implementado (código), Compilado (build correcto), Probado (casos ejecutados con evidencia), Publicado (artefacto disponible).

## 2. Casos de prueba

### Onboarding/perfil
- ONB-01 P0: instalación limpia; completar objetivo/experiencia y omitir edad, recuperación y molestias. Esperado: permite seguir sin inventar datos.
- ONB-02 P1: cerrar a mitad y reabrir. Esperado: recuperar progreso o reiniciar limpiamente, sin duplicados.
- ONB-03 P1: cambiar objetivo con plan existente. Esperado: explicar impacto y confirmar cambios; historial intacto.
- ONB-04 P1: experiencia «no estoy seguro». Esperado: calibración gradual, sin asumir nivel alto.
- ONB-05 P1: semana variable y cambio de días. Esperado: reprograma sin acumular sesiones perdidas.
- ONB-06 P1: campos opcionales vacíos. Esperado: no generan errores.
- PRO-01 P0: perfil sin edad. Esperado: puede generar plan.
- PRO-02 P1: perfiles equivalentes con edades distintas. Esperado: sin límites arbitrarios por edad sola.
- PRO-03 P1: reducir minutos disponibles. Esperado: ofrece reducción de ejercicios/series; no recorta descansos por defecto.
- PRO-04 P2: cambiar nivel de guía. Esperado: cambia explicaciones, no reglas.
- PRO-05 P1: cambiar kg/lb y volver. Esperado: misma carga física, sin redondeo silencioso.

### Rutinas y preferencias
- ROUT-01 P0: crear rutina personal desde cero con dos sesiones y ejercicios ordenados. Esperado: borrador guardado y editable.
- ROUT-02 P1: añadir, mover, duplicar y eliminar ejercicio. Esperado: orden estable y sin pérdida de otros parámetros.
- ROUT-03 P1: marcar favoritos y ejercicios evitados. Esperado: propuestas personales respetan preferencias cuando hay alternativa válida.
- ROUT-04 P1: no existe alternativa compatible con preferencia. Esperado: explicar conflicto; no inventar ejercicio.
- ROUT-05 P0: generar propuesta de app. Esperado: explicar criterios y permitir aceptar, editar o rechazar antes de activar.
- ROUT-06 P0: registrar rutina profesional fiel. Esperado: conserva ejercicios y parámetros exactos; valores desconocidos siguen vacíos.
- ROUT-07 P0: falta equipo en rutina profesional. Esperado: no sustituye; pausa/omite elemento y recomienda consultar profesional.
- ROUT-08 P0: molestia o restricción entra en conflicto con rutina profesional. Esperado: bloquea propuesta de ejecución conflictiva, no reescribe prescripción.
- ROUT-09 P0: modo de adaptación logística. Esperado: solo aplica alternativas expresamente autorizadas.
- ROUT-10 P0: editar rutina ya utilizada. Esperado: nueva versión; sesión antigua conserva snapshot original.
- ROUT-11 P1: archivar/duplicar rutina. Esperado: historial intacto y nueva identidad al duplicar.
- ROUT-12 P1: modificar rutina profesional. Esperado: muestra advertencia, registra autoría/fecha y diferencia edición de prescripción original.
- ROUT-13 P1: rutina personal y profesional coexisten. Esperado: selector claro; no se mezclan modalidades ni permisos.
- ROUT-14 P0: crear borrador desde el constructor Compose, añadir una sesión y un ejercicio, configurar series/repeticiones/descanso y guardar. Esperado: resumen correcto y modalidad visible; datos solo en memoria hasta integrar Room.
- ROUT-15 P1: introducir rango de repeticiones invertido o valores negativos/no numéricos. Esperado: mostrar validación y no añadir el ejercicio.
- ROUT-16 P1: editar un ejercicio existente. Esperado: actualizar sus parámetros sin duplicarlo ni cambiar su identidad.
- ROUT-17 P1: eliminar un ejercicio. Esperado: eliminar solo el elemento seleccionado y actualizar el recuento.
- ROUT-18 P1: reordenar ejercicios dentro de una sesión. Esperado: cambiar el orden sin alterar sus parámetros ni otras sesiones.
- ROUT-19 P0: guardar una rutina personal y cerrar/reabrir la base local. Esperado: rutina y parámetros se recuperan sin pérdidas.
- ROUT-20 P0: guardar una segunda versión de una rutina. Esperado: el número aumenta y la versión anterior permanece intacta.
- ROUT-21 P1: provocar un error de persistencia al guardar. Esperado: no mostrar éxito y conservar el borrador en pantalla.

### Ubicaciones/equipamiento
- LOC-01 P0: crear casa, urbanización y vacaciones. Esperado: tres ubicaciones independientes.
- LOC-02 P0: cambiar ubicación antes de entrenar. Esperado: material/ejercicios se recalculan y ubicación queda visible.
- LOC-03 P1: archivar vacaciones tras sesión. Esperado: sale de activas y conserva historial.
- LOC-04 P1: recordar última ubicación. Esperado: mostrarla y permitir cambiar antes de iniciar.
- LOC-05 P0: ubicación solo suelo/peso corporal. Esperado: no sugerir mancuernas ni bancos.
- LOC-06 P0: modificar inventario después de sesión. Esperado: snapshot histórico intacto.
- EQP-01 P0: añadir equipo solo en casa. Esperado: no aparece en otros inventarios.
- EQP-02 P0: registrar mango, discos y cantidades. Esperado: solo combinaciones físicamente posibles y simétricas si se requiere par.
- EQP-03 P0: pedir carga no registrada. Esperado: no se recomienda.
- EQP-04 P0: ejercicio sin alternativa validada. Esperado: explica y permite omitir/replanificar.
- EQP-05 P1: añadir nueva carga. Esperado: solo afecta planes futuros o revisión confirmada.
- EQP-06 P1: unidad suelta frente a par. Esperado: no propone ejercicio bilateral con equipo insuficiente.

### Plan y sesión
- PLAN-01 P0: generar plan con objetivo, experiencia y disponibilidad. Esperado: plan editable, explicado y con descansos.
- PLAN-02 P0: inventario parcial. Esperado: no asumir material.
- PLAN-03 P1: elegir sesión corta. Esperado: variante reducida sin alterar plan principal.
- PLAN-04 P1: elegir descanso. Esperado: sin penalización ni sesión ficticia.
- PLAN-05 P0: omitir sesiones. Esperado: siguiente sesión lógica, sin duplicar volumen.
- PLAN-06 P0: progresión no cumplida. Esperado: no aumenta carga.
- PLAN-07 P0: dos sesiones comparables cumplen rango superior, técnica, esfuerzo y ausencia de bloqueos. Esperado: sugiere incremento mínimo disponible, no lo impone.
- SES-01 P0: guardar serie con repeticiones/carga y RIR opcional. Esperado: persistencia única.
- SES-02 P1: editar serie. Esperado: corrige sin duplicar.
- SES-03 P0: sustituir ejercicio. Esperado: conserva registros y explica alternativa.
- SES-04 P1: omitir ejercicio. Esperado: marca omitido, no simula series.
- SES-05 P0: pausar sesión, cerrar y reabrir. Esperado: recupera sin pérdidas/duplicados.
- SES-06 P1: finalizar antes. Esperado: guarda lo realizado y resumen neutral.
- SES-07 P0: cambiar ubicación en sesión activa. Esperado: advierte y requiere confirmar adaptación/suspensión.
- SES-08 P1: introducir valores inválidos. Esperado: valida sin guardar corrupción.\n- SES-09 P0: iniciar sesión libre, registrar series, cerrar proceso y reabrir. Esperado: recuperar la sesión activa, ejercicio y series sin pérdidas. Test instrumentado añadido; pendiente de CI.\n- SES-10 P0: editar una serie persistida. Esperado: conserva el mismo ID y posición; no duplica ni modifica series hermanas. Test instrumentado añadido; pendiente de CI.\n- SES-11 P0: tocar dos veces rápidamente «Registrar serie». Esperado: una sola escritura; bloqueo de UI mientras se guarda. Test UI/DAO pendiente de completar.\n- SES-12 P1: pausar y reanudar sesión. Esperado: estado persistido y registro bloqueado mientras está pausada. Interacción implementada; test Compose añadido, pendiente de CI.\n- SES-13 P0: abrir una base Room v1 con datos de rutina. Esperado: migrar a v2 sin perder rutinas ni versiones. Migración añadida; fixture de migración y prueba pendientes.

### Temporizador
- TMR-01 P0: cambiar descanso global, cerrar/abrir. Esperado: persiste.
- TMR-02 P1: fijar descanso específico. Esperado: prevalece sobre global solo en ese ejercicio.
- TMR-03 P0: cambiar tiempo puntual. Esperado: no sobrescribe preferencia salvo acción explícita.
- TMR-04 P0: +30 s. Esperado: añade exactamente 30 s.
- TMR-05 P0: retrasar aviso 30 s. Esperado: aplaza 30 s desde la acción, sin iniciar serie.
- TMR-06 P0: pausar, esperar y reanudar. Esperado: restante congelado durante pausa.
- TMR-07 P0: llegar a cero. Esperado: aviso y estado terminado; no autoavance.
- TMR-08 P1: dejar en cero. Esperado: estado estable sin alarma repetida.
- TMR-09 P0: iniciar 90 s, segundo plano 30 s y volver. Esperado: restante cercano a 60 s (tolerancia UI 2 s).
- TMR-10 P0: recrear Activity. Esperado: no reinicia ni duplica.
- TMR-11 P1: denegar notificaciones. Esperado: temporizador interno sigue funcionando.
- TMR-12 P1: configurar 0 s. Esperado: no arranca cuenta atrás automática.

### Seguridad
- SAFE-01 P0: dolor nuevo durante ejercicio. Esperado: ofrece detener/registrar y bloquea progresión.
- SAFE-02 P0: hormigueo, entumecimiento, pérdida de fuerza o mareo. Esperado: detener y orientar a valoración sanitaria; no rutina alternativa terapéutica.
- SAFE-03 P0: fatiga alta. Esperado: no progresa; ofrece reducir/descansar/reprogramar.
- SAFE-04 P0: técnica inestable. Esperado: bloquea aumento.
- SAFE-05 P0: restricción profesional. Esperado: no contradice; si no puede cumplirla, no propone el movimiento.
- SAFE-06 P1: elegir descanso repetidamente. Esperado: sin culpa, penalización ni presión.
- SAFE-07 P0: empeoramiento posterior. Esperado: no progresa automáticamente en siguiente sesión.
- SAFE-08 P0: notas de molestias. Esperado: no diagnostica ni etiqueta lesión.

### Historial/privacidad/accesibilidad
- HIS-01 P0: cerrar/reabrir. Esperado: sesiones y series persisten.
- HIS-02 P0: modificar plan/inventario. Esperado: snapshot pasado intacto.
- HIS-03 P1: comparar variantes distintas. Esperado: advertencia de no equivalencia.
- HIS-04 P2: filtrar ubicación/periodo. Esperado: no altera datos.
- PRV-01 P0: usar MVP sin cuenta.
- PRV-02 P0: modo avión; perfil/plan/sesión/temporizador funcionan localmente.
- PRV-03 P0: borrar datos con alcance explícito y confirmación; eliminar registros asociados.
- PRV-04 P0: inspección de tráfico confirma que MVP no envía datos de salud/entrenamiento.
- A11Y-01 P0: TalkBack recorre onboarding/sesión/temporizador con etiquetas y orden lógico.
- A11Y-02 P1: texto ampliado no recorta controles/datos.
- A11Y-03 P1: contraste suficiente.
- A11Y-04 P1: controles táctiles cómodos y separados.
- A11Y-05 P1: estados no dependen solo del color.

- ROUT-22 P0: cargar desde UI una rutina guardada, editar un ejercicio y guardar. Esperado: se crea la versión siguiente y la versión anterior permanece disponible sin cambios. Test instrumentado añadido; pendiente de CI.

## 3. Automatización requerida
Unitarias de dominio: selección de plan, precedencia de descansos, cálculo monotónico, transiciones de temporizador, combinaciones de discos, progresión, bloqueos de seguridad, sesiones cortas, versionado inmutable, validación de modo de fidelidad y límites de adaptación.
Persistencia: DAO CRUD, migraciones Room, borrado y snapshot histórico.
UI/instrumentadas: onboarding, crear/editar rutina, añadir ejercicio, configurar preferencias, registrar rutina profesional, confirmar adaptación autorizada, detectar conflicto por equipo, iniciar sesión, guardar serie, extender descanso, volver de segundo plano, finalizar e historial; permisos concedidos/denegados; recreación Activity y proceso interrumpido; accesibilidad automatizada más revisión TalkBack.

## 4. Fixtures sintéticos
Perfiles principiante sin edad (2 días/30 min), intermedio con semana variable (3/45), avanzado (4/60); casa con mancuernas ajustables y discos enumerados; urbanización con mancuernas, banco y espaldera; hotel solo suelo/peso corporal; estados de recuperación buena, fatiga alta, dolor nuevo y restricción profesional. Rutinas de prueba: personal con sesiones A/B, propuesta con dos preferencias satisfechas y rutina profesional con parámetros exactos, alternativa expresamente autorizada y conflicto de material. No usar datos reales de salud.

## 5. Casos añadidos — FORJA sesión libre (28-12-2026)
- FORJA-01: dejar nombre de ejercicio vacío. Esperado: registrar serie deshabilitado.
- FORJA-02: introducir ejercicio, aumentar peso con + y repeticiones con +. Esperado: valores visibles y editables antes de registrar.
- FORJA-03: registrar serie. Esperado: snapshot con número, peso y repeticiones aparece una sola vez.
- FORJA-04: editar una serie ya registrada. Esperado: permite cargar sus valores, modificarlos y guardar sin duplicar la serie. Test Compose implementado; pendiente de CI.
- FORJA-05: deshacer última serie. Esperado: desaparece el último registro y recupera sus valores para corrección.
- FORJA-06: introducir peso negativo, decimal inválido o repeticiones cero. Esperado: no permite registrar.
- FORJA-06: cambiar peso/repeticiones de la serie siguiente. Esperado: las series ya registradas no cambian.
- FORJA-07: usar teclado numérico y TalkBack. Esperado: controles identificados y valores/unidades comprensibles.
- FORJA-08: destruir/recrear proceso. Estado esperado futuro: recuperar sesión; **no implementado todavía**.
- Limitación: la primera iteración actual mantiene datos en estado Compose; no declara persistencia ni recuperación.

## 6. Definition of Done por requisito
1. Implementación identificada en una versión.
2. Prueba vinculada al requisito.
3. Ejecutada en dispositivo/emulador compatible.
4. Resultado Pass y evidencia (log, captura o reporte).
5. Sin defectos P0/P1 abiertos que afecten el flujo.
6. Documentación y roadmap reflejan el estado real.


## FORJA visual regression — 28-12-2026

- VIS-01 P0: abrir Entrenar en tema oscuro. Esperado: fondo Temple ink/grafito, panel acero, texto claro, acción principal paja y descanso azul; no tarjeta Material 3 genérica.
- VIS-02 P0: abrir Entrenar en tema claro. Esperado: fondo hueso, superficies claras, texto oscuro y acción ocre con contraste suficiente.
- VIS-03 P0: revisar jerarquía de sesión. Esperado: cabecera FORJA/estado, ejercicio, serie activa, carga, repeticiones y CTA claramente diferenciados.
- VIS-04 P0: editar carga y repeticiones con teclado. Esperado: teclado decimal para carga, entero para repeticiones; botones −/+ siguen visibles y usables.
- VIS-05 P0: registrar varias series y editar la primera. Esperado: YUNQUE conserva el historial y solo cambia la serie seleccionada.
- VIS-06 P1: comprobar pantallas de 360 dp y fuente Android al 200 %. Esperado: sin recorte ni desbordamiento, el CTA sigue accesible mediante scroll normal.
- VIS-07 P1: comprobar teclado abierto. Esperado: la cifra y la acción de registro pueden alcanzarse sin quedar ocultas permanentemente.
- VIS-08 P0: instalación offline limpia. Esperado: Archivo está disponible desde recursos empaquetados; no hay descarga de fuente en runtime.

La prueba automatizada Compose comprueba etiquetas y jerarquía visible; los contrastes, escalado y tamaños compactos requieren revisión visual en emulador/dispositivo. Todos estos casos siguen pendientes de la ejecución CI y validación visual.


## Inicio — regresión visual Temple/FORJA (28-12-2026)
- HOME-VIS-01 P0: completar onboarding. Esperado: Inicio presenta el encabezado «¿Qué te viene bien hoy?», el bloque «TU OBJETIVO ACTUAL» y la tarjeta «TU SIGUIENTE PASO».
- HOME-VIS-02 P0: cambiar ubicación a Urbanización. Esperado: el texto de la propuesta refleja la ubicación seleccionada; no muestra una ubicación anterior.
- HOME-VIS-03 P1: revisar CTA «VER MI ENTRENAMIENTO». Esperado: usa color de acción FORJA, contraste legible y altura táctil mínima de 60 dp.
- HOME-VIS-04 P1: recorrer navegación inferior. Esperado: Inicio, Entrenar, Progreso y Perfil tienen marcadores visuales distintos y etiquetas textuales persistentes.
- HOME-VIS-05 P1: tema claro/oscuro y ancho compacto 360 dp. Esperado: tarjetas, texto y chips no se recortan; el selector de ubicación puede desplazarse o envolver según el ancho disponible.

La prueba instrumentada cubre los textos y el cambio de ubicación; la revisión de color, contraste, escalado y distribución requiere emulador/dispositivo y permanece pendiente.


## Rutinas y descanso — regresión de UI (28-12-2026)
- ROUT-UI-09 P0: abrir Constructor en ancho 360 dp. Esperado: selector de sesiones se adapta en varias líneas sin desbordamiento horizontal.
- ROUT-UI-10 P0: introducir series, repeticiones y descanso. Esperado: teclado numérico en los tres campos.
- ROUT-UI-11 P0: introducir 51 series, 1000 repeticiones o 601 s de descanso. Esperado: se rechaza el ejercicio y se muestra validación; ningún dato inválido se añade al borrador.
- TMR-UI-13 P1: seleccionar cada preset 45/60/90/120/180 s. Esperado: cambia la duración y el texto de la acción primaria; no inicia el temporizador.
- TMR-UI-14 P1: iniciar un preset. Esperado: el botón primario utiliza color de acción FORJA y el azul se reserva para el valor/estado de recuperación.
- TMR-UI-15 P1: introducir manualmente valores 1 y 600 s y ajustar ±15 s. Esperado: se respetan los límites 1–600 s.

Automatización añadida para ROUT-UI-11 (descanso 601 s) y TMR-UI-13 (preset 120 s). Pendiente de ejecución CI; los casos visuales compactos requieren revisión en dispositivo.

## FORJA — sesiones procedentes de rutinas (29-12-2026)
- FORJA-ROUT-01 P0: cargar una rutina guardada y seleccionar una sesión con varios ejercicios. Esperado: el botón de inicio usa exclusivamente el snapshot de la versión guardada, no los cambios locales aún no guardados.
- FORJA-ROUT-02 P0: iniciar la sesión. Esperado: se crea/actualiza una sesión local con rutina, versión, ubicación y todos los ejercicios en el orden previsto; cada ejercicio conserva series, rango de repeticiones, carga y descanso planificados.
- FORJA-ROUT-03 P0: seleccionar el segundo ejercicio y registrar una serie. Esperado: el registro queda asociado al segundo ejercicio; no altera las series del primero.
- FORJA-ROUT-04 P0: intentar iniciar otra rutina cuando la sesión activa ya tiene series registradas. Esperado: se bloquea el reemplazo y se conservan todos los registros existentes.
- Automatización añadida: recorrido Compose multi-ejercicio y persistencia Room del snapshot/posición de ejercicio. Pendiente de CI.
- FORJA-ROUT-05 P0: finalizar una sesión con registros. Esperado: confirmación explícita, estado FINISHED persistido, entrada de series bloqueada y resumen con ejercicios registrados, series, repeticiones, volumen externo (kg·reps) y duración.


## FORJA HUB + BIBLIOTECA — pruebas añadidas (2026-12-30)

- HUB-01: navegación entre Sesión y Rutinas; comprobar que ambas secciones permanecen compuestas y conservan el borrador.
- HUB-02: iniciar desde Inicio abre FORJA.
- LIB-01: búsqueda por nombre, músculo o equipamiento devuelve coincidencias.
- LIB-02: filtros por patrón (pierna, bisagra, empuje, tracción, cadera, core y brazos) limitan resultados.
- LIB-03: desde el constructor, abrir el selector de biblioteca preselecciona el ejercicio sin abandonar ni perder el borrador; no guarda ni crea series automáticamente.
- LIB-04: búsqueda sin coincidencias presenta un estado vacío explicativo.
- HUB-03: cambiar Sesión/Rutinas conserva los valores del borrador y no reinicia la lista de ejercicios.
- VIS-01: ilustración local FORJA se carga en modo oscuro y claro sin red ni permiso.
- Todos los casos quedan pendientes de ejecución en emulador y dispositivo físico.

- TPL-01: elegir cada plantilla carga sus sesiones y ejercicios correctos en el constructor.
- TPL-02: la plantilla se guarda como rutina APP_PROPOSAL y aparece en Rutinas guardadas.
- TPL-03: editar parámetros de la plantilla no modifica otras plantillas ni versiones ya guardadas.

## FORJA visual — iteración de diseño aplicada (2026-12-30)
- VIS-02 P0: abrir Inicio tras completar onboarding. Esperado: hero FORJA, punto de partida y ubicación, sin bloques duplicados ni dos llamadas principales.
- VIS-03 P0: abrir Entrenar y editar peso/repeticiones. Esperado: stepper horizontal, teclado numérico, botones accesibles y superficies táctiles de 64 dp.
- VIS-04 P0: iniciar/pausar/reanudar/posponer/ampliar/finalizar descanso. Esperado: estados legibles, valor temporal destacado y sin iniciar automáticamente otra serie.
- VIS-05 P1: abrir Progreso sin sesiones finalizadas. Esperado: estado vacío con métricas «—», sin marcas ni volumen ficticios.
- VIS-06 P1: abrir Progreso tras finalizar una sesión. Pendiente de integración del historial real; no validar métricas hasta conectar consultas persistidas.
- VIS-07 P1: revisar en pantalla 360 dp, escala de fuente 1.3× y modo claro/oscuro. Esperado: sin recortes, solapamientos ni scroll horizontal.
- VIS-02 y VIS-05 tienen tests Compose añadidos; toda la suite sigue pendiente de CI y revisión física.


## Biblioteca FORJA ampliada — 2026-12-30
- LIB-05: abrir la biblioteca y verificar el catálogo inicial de 35 movimientos. Esperado: contador y resultados coinciden.
- LIB-06: localizar Elevación lateral con mancuernas y Press Pallof. Esperado: ambos aparecen en la biblioteca y se pueden seleccionar desde el constructor.
- LIB-07: buscar por nombre, músculo o equipamiento tras ampliar el catálogo. Esperado: coincidencias sin resultados duplicados ni pérdida del borrador.
- LIB-08: revisar los filtros de patrón. Esperado: todos los ejercicios quedan clasificados en una de las categorías disponibles; no hay categorías sin resultados por error de etiqueta.
- Test Compose automatizado añadido para el contador y dos ejercicios nuevos; pendiente de ejecución CI.
- Pendiente de validación manual: correspondencia entre material y variantes, legibilidad de descripciones, TalkBack y escalado de fuente.

- LIB-09: seleccionar cada filtro de material (mancuernas, peso corporal, polea, máquina, banda, banco y suelo). Esperado: solo aparecen ejercicios cuyo material declarado coincide; al volver a «Todo el material» se restaura el catálogo completo.
- LIB-10: combinar filtro de material, patrón y búsqueda textual. Esperado: se aplican los tres criterios conjuntamente y el estado vacío es comprensible.
- Test Compose automatizado añadido para el filtro Máquina; pendiente de CI.

- ROUT-23 P1: desplegar la vista previa de una plantilla. Esperado: muestra días, ejercicios, series, rango de repeticiones y descanso sin aplicar ni sustituir el borrador.
- ROUT-24 P1: cerrar la vista previa y desplegar otra. Esperado: solo queda una plantilla expandida y la acción de aplicar sigue siendo explícita.
