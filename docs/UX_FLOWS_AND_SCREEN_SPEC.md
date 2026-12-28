# Flujos UX y especificación de pantallas

Versión 1.0 · 28-12-2026 · Estado: especificación para diseño e implementación, pendiente de validación con usuarios.

## 1. Principio rector
**La aplicación se adapta al usuario; el usuario no tiene que adaptarse a la aplicación.** Plan, duración, ubicación, guía, descansos y dificultad configurables. El usuario puede editar, sustituir, aplazar, omitir, descansar o finalizar. Ninguna edad, racha o métrica presionará para entrenar. Descansar o elegir una sesión reducida nunca se penaliza.

## 2. Navegación
Navegación inferior: Inicio (acción de hoy), Entrenar (plan, biblioteca, ubicación), Progreso (historial y tendencias), Perfil (objetivos, disponibilidad, preferencias, gimnasios, privacidad y ajustes). La sesión activa mantiene acciones esenciales visibles. Confirmar antes de descartar una sesión con datos no guardados.

## 3. Onboarding progresivo
No convertir el alta en un interrogatorio. Preguntar lo mínimo y permitir completar después.

1. Bienvenida: explicar que la app organiza entrenamiento general y seguimiento; no diagnostica ni rehabilita. Sin cuenta obligatoria.
2. Objetivo: fuerza, hipertrofia, resistencia muscular, salud/actividad general, movilidad funcional o composición corporal. Prioridades ordenables y opción «aún no lo sé».
3. Experiencia: principiante, vuelvo tras pausa, intermedio, avanzado o no estoy seguro. La autopercepción no equivale a capacidad demostrada.
4. Disponibilidad: días preferidos/flexibles, duración habitual/máxima y semana variable. Nunca recuperar sesiones perdidas acumulando volumen.
5. Contexto: movimientos evitados, molestias o restricciones opcionales; explicar finalidad y almacenamiento local. Indicaciones profesionales prevalecen. No generar tratamiento.
6. Ubicación/equipamiento: crear o seleccionar ubicación; inventario guiado y opción de completar después. No inventar material ni cargas.
7. Preferencias: nivel de guía, kg/lb, descanso predeterminado, sonido/vibración opcionales. Respetar ajustes Android.
8. Resumen editable: mostrar datos usados, ausencias y motivo de la plantilla. Plan provisional claramente identificado si faltan datos.

Edad/franja de edad opcional; no exigir fecha de nacimiento. No asignar límites arbitrarios de carga, volumen o dificultad por edad.

## 4. Inicio
Responder «¿Qué puedo hacer hoy?». Mostrar siguiente sesión, duración estimada, ubicación activa y posibilidad de cambiarla. Acciones: Empezar, Sesión corta, Descanso/recuperación y Cambiar ubicación. Explicar en una frase cualquier adaptación. Sin plan: crear o explorar. Sin presión ni juicios.

## 5. Vista previa
Antes de iniciar, mostrar sesión, ubicación, equipamiento, ejercicios, series, repeticiones, carga solo si está validada, esfuerzo objetivo y descanso. Mostrar sustituciones y datos pendientes. Permitir editar, sustituir, cambiar duración, sesión corta, descanso o reprogramar. Nunca iniciar automáticamente.

## 6. Sesión activa
Por ejercicio: nombre/variante, instrucciones visuales y textuales validadas, serie actual/total, repeticiones objetivo y reales, carga, RIR/RPE opcional, descanso y controles. Acciones visibles: registrar serie, editar, sustituir, omitir, pausar/finalizar sesión y registrar molestias. No exigir RIR/RPE. Validar entradas antes de guardar. Conservar registros al sustituir u omitir.

## 7. Descanso
El temporizador permite iniciar, pausar, reanudar, añadir tiempo, retrasar aviso, editar, finalizar y continuar descansando tras cero. Nunca inicia la siguiente serie automáticamente. Configuración y comportamiento detallados en REST_TIMER_SPEC.md.

## 8. Fin de sesión
Resumen de series completadas/omitidas/modificadas, tiempo de sesión y descanso, esfuerzo y molestias opcionales. Comparar solo variantes equivalentes. Guardar trabajo realizado aunque se finalice antes. Mensajes neutrales.

## 9. Progreso
Tendencias de carga/repeticiones por variante, volumen/frecuencia contextualizados, adherencia flexible, filtros por ubicación y periodo. Mostrar insuficiencia de datos. No inferir composición corporal de métricas de pesas.

## 10. Perfil y ajustes
Editar objetivos, experiencia, disponibilidad, guía, unidades, ubicaciones, inventario, descanso global/por ejercicio, avisos, privacidad y datos. Exportar/borrar. Restablecer preferencias no debe borrar historial sin confirmación explícita.

## 11. Estados y accesibilidad
Diseñar vacío, carga, error, offline, datos incompletos, permiso denegado, temporizador pausado/finalizado/excedido/interrumpido, inventario incompatible, sesión recuperada, texto ampliado y TalkBack. Mensajes explican qué ocurrió y cómo seguir, sin culpabilizar.

## 12. Criterios de usabilidad
Completar onboarding básico sin ayuda; iniciar sesión con ubicación visible; registrar serie sin controles ocultos; extender descanso con una acción; volver de segundo plano sin perder sesión; sustituir/omitir conservando datos; elegir descanso sin penalización; completar tareas con TalkBack y texto ampliado. Validar con usuarios de distintos niveles y familiaridad tecnológica.
