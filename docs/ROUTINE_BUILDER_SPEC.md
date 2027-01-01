# Especificación funcional: creador y gestión de rutinas

Versión 1.0 · 28-12-2026
Estado: diseñado; implementación y validación pendientes.

## 1. Objetivo

Permitir que cada persona construya una rutina a su gusto, utilice una propuesta generada por Gym House Training o registre fielmente una rutina prescrita por un profesional. Las tres modalidades pueden coexistir y cambiarse sin perder historial.

Principio: la app facilita organización, seguimiento y adaptación logística; no sustituye el criterio profesional ni convierte una prescripción en una recomendación propia.

## 2. Modalidades de rutina

### A. Rutina personal
- Crear desde cero o duplicar una rutina existente.
- Nombrar, describir, etiquetar y definir objetivo libre.
- Crear días/sesiones y ordenar, añadir, eliminar o mover ejercicios.
- Elegir ejercicio y variante desde el catálogo; configurar series, rango de repeticiones, carga opcional, esfuerzo objetivo opcional y descanso.
- Definir calentamiento o preparación, bloques principales, accesorios y vuelta a la calma opcional.
- Guardar como borrador, activar, pausar, archivar, duplicar y versionar.
- Elegir días fijos o una secuencia flexible (A/B/C) sin obligar a entrenar en días concretos.
- Reutilizar sesiones favoritas y crear alternativas cortas.
- La rutina personal no queda bloqueada por las recomendaciones automáticas.

### B. Rutina propuesta/adaptada por la aplicación
- Generar una propuesta a partir de objetivos priorizados, preferencias, experiencia, disponibilidad, duración, ubicación/equipamiento y contexto voluntario de recuperación.
- Permitir elegir entre propuesta equilibrada, sesiones cortas o mayor preferencia por ejercicios favoritos, siempre dentro de límites de seguridad.
- Explicar por qué aparece cada ejercicio y qué alternativas existen.
- El usuario puede aceptar, editar, sustituir, eliminar o rechazar cada elemento.
- Mostrar claramente qué partes son propuestas y qué datos faltan.
- Recalcular solo cuando el usuario lo solicite o autorice una adaptación concreta; presentar diferencias antes de aplicarlas.
- La aplicación nunca incrementa cargas automáticamente ni interpreta dolor o síntomas como un diagnóstico.

### C. Rutina indicada por un profesional
- Crear un programa identificado como «Indicado por profesional».
- Registrar opcionalmente nombre y tipo de profesional, centro/contacto, fecha de indicación, fecha de revisión y notas aportadas por el usuario. No exigir datos identificativos del profesional.
- Introducir manualmente sesiones, ejercicios, variantes, orden, series, repeticiones, cargas, descansos, frecuencia, restricciones, progresiones y criterios de parada tal como fueron indicados.
- Asociar instrucciones o límites específicos a un ejercicio, una sesión o al programa completo.
- Registrar fuente y fecha de cada cambio, diferenciando transcripción del usuario y cambios posteriores autorizados.
- Permitir adjuntar una referencia/documento en una fase futura; MVP no necesita OCR ni interpretación automática de documentos.
- No afirmar que la rutina está validada por el profesional solo porque el usuario marque esa modalidad.
- No inferir diagnóstico, tratamiento ni idoneidad clínica.

## 3. Protección de la prescripción profesional

Cada rutina profesional tendrá un modo de fidelidad configurable:
1. **Fiel a la indicación (predeterminado):** no alterar ejercicios, series, repeticiones, carga, esfuerzo, descanso, frecuencia ni progresión prescritos.
2. **Adaptaciones logísticas autorizadas:** permitir únicamente las opciones que el profesional/usuario haya marcado explícitamente como permitidas (por ejemplo, reordenar días, acortar calentamiento opcional o usar una variante previamente aprobada).
3. **Adaptación revisable:** cualquier cambio se presenta como propuesta pendiente de confirmación; nunca se aplica silenciosamente ni se etiqueta como prescripción original.

Reglas:
- No reemplazar un ejercicio profesional por otro solo por semejanza muscular.
- No modificar dosis de entrenamiento (volumen, intensidad, frecuencia, rango, descanso) por cuenta propia.
- Si falta equipamiento, hay conflicto con una restricción declarada o aparece una molestia/síntoma, detener la propuesta para ese elemento y mostrar «Consulta la alternativa con tu profesional»; permitir registrar el motivo y omitir/pausar sin inventar sustitución.
- Si el usuario indica que el profesional autorizó alternativas, guardar la alternativa concreta y su alcance; no extrapolar esa autorización.
- Mantener la versión original y un historial de cambios. Las sesiones pasadas conservan una instantánea del programa utilizado.
- El usuario puede editar los datos introducidos, pero la app debe advertir que esa edición ya no representa literalmente la indicación original.
- La app no debe presentar mensajes de «corrección» de una prescripción ni contradecirla.

## 4. Preferencias personales

Preferencias configurables:
- Favoritos, ejercicios que no gustan y ejercicios que se desean evitar.
- Movimientos que el usuario no desea realizar y motivo opcional (preferencia, incomodidad, falta de material u otro).
- Preferencia por máquinas, peso libre, autocarga, bandas, movilidad u otras categorías disponibles en el catálogo.
- Duración de sesión, número de ejercicios, variedad frente a repetición, guía visual/textual y nivel de detalle.
- Preferencia de división (cuerpo completo, tren superior/inferior, empuje/tirón/pierna u otra) como elección, no como prescripción automática.
- Preferencia por días fijos o secuencia flexible.
- La preferencia puede influir en rutinas personales y propuestas de la app. No puede anular restricciones de seguridad ni cambiar una rutina profesional fiel.

## 5. Constructor y flujo

1. Entrar en «Mis rutinas» y elegir crear, explorar propuestas o registrar una indicación profesional.
2. Nombrar la rutina y seleccionar modalidad.
3. Añadir sesiones/días.
4. Añadir ejercicios desde el catálogo filtrado por ubicación/equipamiento; ver instrucciones y variantes.
5. Configurar parámetros y descansos. Los valores desconocidos permanecen vacíos; no inventar cargas.
6. Revisar duración estimada, volumen planificado, equipo requerido y conflictos.
7. Guardar borrador o activar.
8. Antes de entrenar, mostrar la sesión concreta y ubicación; permitir cambios solo según modalidad y permisos.
9. Al terminar, guardar lo realizado sin reescribir la rutina base.

## 6. Versionado e historial

- Routine: identidad estable y modalidad.
- RoutineVersion: snapshot inmutable de sesiones, ejercicios, parámetros, reglas de fidelidad, origen y fecha.
- Cambiar una rutina activa crea una nueva versión; no altera sesiones previas.
- WorkoutSession referencia la versión exacta utilizada y almacena las desviaciones confirmadas (sustituciones, omisiones, cambios puntuales).
- Distinguir planificado, realizado y omitido.
- Archivar una rutina no borra sesiones ni versiones.
- Duplicar una rutina crea una nueva identidad; versionar conserva la identidad.

## 7. Seguridad y validaciones

- Validar rangos y unidades, pero no completar automáticamente datos ausentes.
- No proponer carga si el inventario no permite construirla.
- No permitir que una preferencia convierta una restricción declarada en permiso.
- Si hay dolor nuevo/progresivo, síntomas neurológicos, mareo o pérdida de fuerza: recomendar detener el ejercicio y buscar valoración sanitaria adecuada; no generar una rutina terapéutica alternativa.
- Fatiga alta, recuperación insuficiente o técnica no estable bloquean progresión automática; se puede ofrecer descanso o consultar el programa.
- Para rutina profesional, prevalece la indicación registrada: si el estado actual entra en conflicto, no modificarla; pausar el elemento y recomendar consultar al profesional.
- La app no diagnostica ni prescribe rehabilitación.

## 8. Privacidad

- Rutinas, preferencias y notas se guardan localmente en MVP.
- Datos de profesional y restricciones son opcionales y mínimos.
- No enviar programas ni datos de entrenamiento a terceros.
- Permitir exportar y borrar datos con confirmación y alcance claro.
- En una futura sincronización opt-in, proteger rutinas y datos sensibles de forma específica.

## 9. Criterios de aceptación

- El usuario crea una rutina desde cero, añade sesiones/ejercicios, cambia el orden y guarda borrador.
- El usuario configura favoritos y ejercicios evitados; una propuesta respeta esas preferencias si existe alternativa válida.
- Una rutina propuesta explica sus elecciones y permite edición/rechazo.
- Una rutina profesional conserva exactamente parámetros introducidos y deja visible su modo de fidelidad.
- Una falta de equipo o conflicto de seguridad no dispara una sustitución automática de una rutina profesional.
- Cualquier cambio en rutina crea una nueva versión y no altera sesiones históricas.
- La sesión registra rutina, versión, ubicación, ejercicios planificados y desviaciones reales.
- El usuario puede pausar, archivar o duplicar sin perder historial.
- Todos los estados vacíos, errores, conflictos y confirmaciones son accesibles y comprensibles.

## 10. Fuera de alcance inicial

- Diagnosticar, recomendar tratamiento o validar clínicamente una rutina.
- OCR/IA que lea y transforme automáticamente una prescripción.
- Compartir programas o datos con profesionales mediante nube.
- Recomendaciones de cargas basadas solo en edad, peso corporal o nivel autodeclarado.
- Reescritura automática de una rutina profesional.


## Biblioteca inicial de ejercicios y acceso desde FORJA — 2026-12-30

La primera biblioteca local de referencia contiene 12 entradas semilla: sentadilla goblet, peso muerto rumano con mancuernas, press de suelo, press inclinado, remo a una mano, jalón al pecho, press de hombros sentado, puente de glúteos, dead bug, elevación de gemelos, curl de bíceps y extensión de tríceps.

Cada entrada semilla expone ID, nombre, patrón, material, grupos musculares y una indicación textual breve. La búsqueda filtra nombre, grupos musculares y material; los filtros se basan en patrón. La acción «Añadir a mi rutina» preselecciona el nombre en el constructor: el usuario revisa y configura series, repeticiones y descanso antes de añadirlo. El catálogo inicial está embebido en la app y no constituye aún una base de datos editable ni un catálogo exhaustivo. Se ampliará a entidades persistidas, variantes, medios validados y favoritos.


## Plantillas iniciales — implementación semilla (2026-12-30)

Se han incorporado tres plantillas de partida: cuerpo completo de 2 días, torso/pierna de 4 días y sesiones breves de 3 días. Se cargan en el constructor con modalidad `APP_PROPOSAL`; no se activan ni guardan automáticamente. Cada plantilla tiene sesiones y ejercicios con series, rangos de repeticiones y descansos orientativos, sin cargas inventadas. El usuario puede editar el contenido antes de guardar una versión local. Estas plantillas son ejemplos editables, no recomendaciones individualizadas ni prescripciones profesionales. La lógica de generación adaptativa continúa pendiente.
