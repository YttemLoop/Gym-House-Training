# Especificación funcional

## Propósito y público
Gym House Training será una aplicación Android configurable para personas adultas con distintos niveles de experiencia, condición física, objetivos, edades, disponibilidad y equipamiento. No estará diseñada alrededor de un único usuario tipo ni asignará capacidades por edad. Ofrece entrenamiento general y seguimiento; no diagnostica, trata lesiones ni sustituye una valoración profesional.

## Perfil configurable
El perfil permitirá configurar progresivamente, sin exigir un formulario extenso:
- Edad o franja de edad opcional; no exigir fecha de nacimiento.
- Experiencia: principiante, retomando, intermedio o avanzado, según autopercepción y experiencia reciente.
- Condición física inicial: autovaloración sencilla (baja, media, alta) y objetivos; ajustar con sesiones, adherencia y recuperación. No inferir condición médica.
- Objetivos priorizados: fuerza, hipertrofia, resistencia muscular, salud/actividad general, movilidad funcional o composición corporal.
- Disponibilidad: días, duración preferida y flexibilidad semanal.
- Preferencias y adherencia: ejercicios favoritos/rechazados, actividades alternativas, idioma, nivel de guía y notificaciones opcionales.
- Recuperación: sueño, fatiga, estrés y tiempo desde la última sesión, siempre opcionales.
- Molestias, restricciones conocidas e indicaciones profesionales: datos voluntarios, mínimos y privados en el dispositivo.
- Gimnasios e inventario por ubicación.

La edad será una variable de contexto para adaptar comunicación, recuperación y recomendaciones generales, pero nunca sustituirá la evaluación individual. No aplicar techos o mínimos de carga, volumen o dificultad por grupo de edad sin fundamento individual.

## Personalización y motor de planes
El motor combinará objetivos, experiencia, condición percibida/observada, disponibilidad, preferencias, recuperación, limitaciones declaradas y equipamiento real.
Cada recomendación debe explicar brevemente por qué se propone, mostrar qué variables influyeron, poder editarse/sustituirse/rechazarse, diferenciar datos declarados de observaciones y estimaciones, y ajustarse gradualmente. El MVP utilizará reglas locales deterministas; no dependerá de IA generativa para decidir cargas o seguridad.
Plantillas iniciales: inicio desde cero, vuelta tras pausa, fuerza general, hipertrofia, mantenimiento/actividad general y plan flexible con sesiones cortas. Son plantillas editables, no etiquetas permanentes ni programas asignados solo por edad.

## Rutinas personales y profesionales
El usuario podrá crear rutinas desde cero, elegir propuestas adaptadas de la aplicación o registrar una rutina indicada por un profesional. Las modalidades podrán coexistir. El constructor permitirá organizar sesiones, ejercicios, variantes, series, repeticiones, cargas opcionales, esfuerzo, descansos y calendario flexible. Las preferencias (favoritos, ejercicios evitados, división, variedad, duración y guía) influirán en rutinas personales y propuestas, sin anular reglas de seguridad.

Las rutinas profesionales tendrán modo «Fiel a la indicación» por defecto: no se cambiarán silenciosamente ejercicios ni parámetros prescritos. Las adaptaciones logísticas solo se permitirán si están expresamente autorizadas; cualquier otra modificación será una propuesta pendiente de confirmación y no se presentará como prescripción original. Si falta material o aparece un conflicto de seguridad, se pausará ese elemento y se recomendará consultar al profesional, sin inventar sustituciones. La app no valida clínicamente el programa ni interpreta documentos en el MVP. Ver [Creador y gestión de rutinas](ROUTINE_BUILDER_SPEC.md).

## Gimnasios y equipamiento
El usuario podrá crear y mantener varios gimnasios o ubicaciones: casa, gimnasio de la urbanización, gimnasio comercial, hotel o ubicación temporal. Cada ubicación tendrá inventario independiente y podrá marcarse habitual, temporal, activa o archivada. Antes de iniciar la sesión se seleccionará la ubicación. Solo se propondrán ejercicios compatibles; si falta equipo, se ofrecerá una variante o la opción de omitirlo. Nunca se asumirá que el material de otro gimnasio está disponible.
El inventario registrará tipo, cantidad, características, cargas disponibles, incrementos, ajustes y notas. En mancuernas se indicará si son pares, unidades sueltas o ajustables, con discos y combinaciones realmente posibles. Detalles en [Gimnasios y equipamiento](GYMS_AND_EQUIPMENT.md).

## Ejercicios
Nombre y variantes; material; músculos principales/secundarios; patrón; posición inicial; pasos; respiración; errores; precauciones; dificultad y material visual validado. La equivalencia de variantes considerará patrón, estabilidad, rango, carga y tolerancia, no solo el músculo.

## Planificación
Calendario flexible, distribución equilibrada, entrenamiento y descanso, duración objetivo, sesiones reducidas, sustituciones por falta de material y adaptación tras ausencias sin recuperar de golpe el volumen perdido.

## Sesión guiada
Ejercicio actual/siguiente, series, repeticiones, carga objetivo, temporizador, registro real, RPE o repeticiones en reserva, molestias antes/durante/después y opciones de reducir, sustituir o finalizar. Cada sesión guardará ubicación, equipamiento y perfil/programa que la generó.

### Temporizador y descansos
- Descanso configurable globalmente, por plan, por ejercicio y puntualmente durante la sesión.
- Precedencia: ajuste puntual > ejercicio > plan > global.
- Iniciar, pausar, reanudar, añadir +15/+30/+60 s, retrasar avisos, editar o finalizar.
- Al llegar a cero, avisar sin iniciar automáticamente la siguiente serie.
- Permitir tiempo excedido y seguir descansando.
- Sonido, vibración y notificación opcionales; denegar notificaciones no bloquea el temporizador.
- Mantener precisión en segundo plano y al recrear Activity; gestionar interrupciones/reinicios sin inventar tiempo.
- No acortar descansos automáticamente para encajar la sesión.
- Especificación completa: [Temporizador y descansos](REST_TIMER_SPEC.md).

## Progreso
Historial por ejercicio y grupo muscular, volumen y frecuencia contextualizados, evolución de cargas y repeticiones, adherencia, recuperación y tendencias de esfuerzo. Un estancamiento activa una revisión, no un aumento automático. Distinguir variantes no comparables.

## Experiencia de usuario
- Inicio con la siguiente acción clara: entrenar, continuar o revisar plan.
- Onboarding por pasos cortos, con opción de omitir preguntas no esenciales.
- Configuración avanzada accesible después, sin bloquear el primer uso.
- Lenguaje claro y no culpabilizador; evitar rachas o mensajes que empujen a entrenar con dolor.
- Acciones principales accesibles con una mano, objetivos táctiles cómodos, contraste suficiente y tipografía escalable.
- Estados completos: inicial, vacío, carga, error, sin conexión, éxito y permiso denegado.
- Información compleja presentada progresivamente; evitar pantallas saturadas.
- Flujos detallados: [UX Flows](UX_FLOWS_AND_SCREEN_SPEC.md).

## Privacidad y control
MVP offline-first, sin cuenta obligatoria ni envío de datos de salud a terceros. Recoger solo datos necesarios, hacer opcionales los datos sensibles, permitir editar y borrar perfil/historial y explicar el uso de cada dato. La sincronización futura será opt-in y requerirá un diseño específico de privacidad.

## Verificación funcional
Cada requisito debe tener criterios de aceptación y pruebas reproducibles. Ver [Plan de pruebas funcionales](FUNCTIONAL_TEST_PLAN.md). Diseñado, implementado, compilado, probado y publicado son estados diferentes; no declarar verificación sin evidencia.

## MVP
Perfil configurable, varias ubicaciones, inventario, catálogo, plantillas de planes, rutinas personales/profesionales, reglas explicables de adaptación, planificación semanal, sesión guiada, temporizador completo e historial local. Posteriormente, personalización avanzada, estadísticas, exportación y sincronización opcional.
