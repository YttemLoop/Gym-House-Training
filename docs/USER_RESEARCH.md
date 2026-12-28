# User Research — aplicaciones de seguimiento de entrenamiento

- Revisado: 2026-12-28
- Alcance: conversaciones públicas y experiencias relatadas por usuarios.
- Limitación: Gym House Training aún no tiene reseñas ni feedback real. La PR #1 no tenía comentarios de usuarios en el momento de la revisión. Los comentarios externos son señales cualitativas, no una muestra representativa.

## Temas repetidos observados

| Tema | Necesidad o fricción relatada | Implicación de producto | Prioridad |
|---|---|---|---|
| Registro rápido | Registrar una serie debe ser más rápido que usar Notas | Completar con un toque, precargar último valor, controles numéricos grandes y edición rápida | P0 |
| Rendimiento anterior | Saber qué se hizo la última vez | Mostrar carga/reps/series previas junto al objetivo actual | P0 |
| Flexibilidad | Corregir registros y cambiar ejercicios durante la sesión | Editar series, sustituir, omitir y reordenar sin perder historial | P0 |
| Propiedad de datos | Exportar/respaldar y evitar presión de suscripción | Local-first, exportación clara, sin cuenta ni upsell intrusivo | P0 |
| Temporizador | Descanso sencillo y fiable | Persistencia, overtime, retraso y no forzar siguiente serie | P0 |
| Rutinas y catálogo | Crear rutinas y encontrar ejercicios adecuados al material | Catálogo buscable, ejercicios propios, variantes y filtros | P0/P1 |
| Progreso | Saber si se mejora | Gráficas honestas, récords, historial, definiciones visibles e incompletitud explícita | P0 |
| Estructuras complejas | Superseries, giant sets y sustitución en vivo | Bloques y orden explícitos, no una lista plana | P1 |
| Fiabilidad | Bugs, duplicados y problemas con wearables provocan abandono | Recuperación, escrituras idempotentes y regresión; wearables después | P0/P2 |
| Interfaz sin ruido | Rechazo a pantallas saturadas y upsells repetidos | Divulgación progresiva y controles contextuales | P0 |

## Fuentes
1. Reddit r/workout, “What's your go-to fitness app and why?” (mayo 2026): rapidez, edición, rendimiento previo, exportación y gráficas que toleren registros imperfectos. https://www.reddit.com/r/workout/comments/1tm39j4/whats_your_goto_fitness_app_and_why_and_if_you/
2. Reddit r/workout, “What's best app for tracking workouts?” (octubre 2026): registro rápido, catálogo y problemas de fiabilidad/integración wearable. https://www.reddit.com/r/workout/comments/1xjzg2j/whats_best_app_for_tracking_workouts/
3. Reddit r/WorkoutRoutines, “What's your workout tracker app?” (octubre 2026): temporizador, rachas, seguimiento de ejercicios y bugs recurrentes. https://www.reddit.com/r/WorkoutRoutines/comments/1xev7ys/whats_your_workout_tracker_app/
4. Reddit r/jefit, “Best JEFIT Alternatives” (junio 2026): duplicación inesperada de ejercicios, wearables, superseries/giant sets y cambios de ejercicios en vivo. https://www.reddit.com/r/jefit/comments/1tx2efd/best_jefit_alternatives/
5. Reddit r/workout, “Workout app??” (julio 2026): constructor limpio, registro sencillo, historial útil y plan gratuito poco intrusivo. https://www.reddit.com/r/workout/comments/1un9nbr
6. Reddit r/workout, “Which tracking app to use?” (julio 2026): confusión en el cálculo de volumen para mancuernas y trabajo unilateral; caso de modelo de datos, no hallazgo poblacional. https://www.reddit.com/r/workout/comments/1vblx0g/which_workout_tracking_app_to_use/

## Decisiones derivadas
- La pantalla de sesión es la interfaz central del producto; un constructor de rutinas no basta.
- Rendimiento previo y corrección rápida deben ser funciones principales.
- El modelo debe distinguir unilateral/bilateral, repeticiones por lado, carga por mancuerna y carga externa total.
- Superseries y circuitos necesitan semántica explícita para evitar rediseñar el esquema.
- Exportación y fiabilidad son requisitos de confianza, no extras premium.
- Interfaz calmada, sin culpa, upsells invasivos ni mecánicas sociales innecesarias.
- Wearables después de asegurar el funcionamiento del móvil y el estado en segundo plano.

## Estándar de evidencia futura
Registrar URL, fecha, versión de app si se conoce, paráfrasis breve, contexto del usuario, área, confianza, contraejemplos e hipótesis verificable. No presentar comentarios anecdóticos como consenso general ni atribuir opiniones de otras apps a Gym House Training. Validar con pruebas directas de usabilidad.


## Validación adicional de comentarios — 28-12-2026

Dos hilos revisados directamente aportan señales más concretas:

- En r/jefit, una persona describe rutinas con ejercicios que reaparecen tras borrarlos, sesiones duplicadas, errores de reloj y pérdida de rutinas tras cambiar de plan. Otras respuestas valoran poder gestionar rutinas y cambiar ejercicios en plena sesión; también se mencionan carencias con superseries/giant sets. https://www.reddit.com/r/jefit/comments/1tx2efd/best_jefit_alternatives/
- En r/Hevy, una persona destaca la fluidez y la ausencia de funciones superfluas; otros usuarios piden un catálogo más amplio, medios/guías para ejercicios personalizados y temporizador de intervalos HIIT. https://www.reddit.com/r/Hevy/comments/1wa1zzr/hevy_seems_even_more_amazing_after_using_other/

### Requisitos refinados
1. Las operaciones de añadir, borrar, reordenar y completar deben ser idempotentes o protegidas contra doble toque; no generar ejercicios/sesiones duplicados.
2. Una edición de rutina nunca debe borrar historial ni versiones previas. Antes de importar o regenerar planes, conservar copia/snapshot y pedir confirmación.
3. Los cambios en vivo deben ser rápidos, pero la aplicación debe registrar plan original, sustitución y motivo.
4. Superseries, circuitos y giant sets requieren un modelo de bloques explícito; HIIT/intervalos será una función P1 separada del descanso de fuerza.
5. El catálogo necesita material visual validado y ejercicios personalizados con metadatos completos; permitir ejercicios propios no sustituye un catálogo bien mantenido.
6. No añadir wearables hasta que temporizador, sesión activa y recuperación tras interrupción sean fiables en el teléfono.

Estas observaciones siguen siendo anecdóticas. No son una encuesta representativa ni feedback de Gym House Training.
