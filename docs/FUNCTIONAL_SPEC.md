# Especificación funcional

## Perfil
Experiencia, objetivos, disponibilidad, preferencias y ejercicios excluidos. Datos personales mínimos y voluntarios.

## Gimnasios y equipamiento
El usuario podrá crear y mantener varios gimnasios o ubicaciones de entrenamiento: casa, gimnasio de la urbanización, gimnasio comercial, hotel o ubicación temporal de vacaciones. Cada ubicación tendrá un inventario independiente y podrá marcarse como habitual, temporal, activa o archivada.

El usuario seleccionará dónde va a entrenar antes de iniciar la sesión. El generador de rutinas solo propondrá ejercicios compatibles con el equipamiento disponible en esa ubicación. Si falta un equipo, ofrecerá una variante equivalente o permitirá omitir el ejercicio; nunca asumirá que el material de otro gimnasio está disponible.

El inventario registrará tipo de material, cantidad, características, cargas disponibles, incrementos, ajustes y notas. En mancuernas se podrá indicar si son pares o unidades sueltas y registrar pesos concretos o rangos discretos. Los detalles se desarrollan en [Gimnasios y equipamiento](GYMS_AND_EQUIPMENT.md).

## Ejercicios
Nombre y variantes; material; músculos principales y secundarios; patrón; posición inicial; pasos; respiración; errores; precauciones; dificultad y material visual validado.

## Planificación
Calendario semanal, distribución equilibrada, entrenamiento y descanso, duración objetivo, sustituciones por falta de material y adaptación tras ausencias sin recuperar de golpe el volumen perdido. El plan tendrá en cuenta los gimnasios disponibles y podrá proponer una versión alternativa de la sesión según la ubicación elegida.

## Sesión guiada
Ejercicio actual/siguiente, series, repeticiones, carga objetivo, temporizador, registro real, RPE o repeticiones en reserva, molestias antes/durante/después y opciones de reducir, sustituir o finalizar. Cada sesión guardará el gimnasio en el que se realizó.

## Progreso
Historial por ejercicio y grupo muscular, volumen y frecuencia contextualizados, evolución de cargas y repeticiones. Un estancamiento activa una revisión, no un aumento automático. El historial conservará la ubicación y el equipamiento utilizado para comparar resultados con contexto.

## MVP
Perfil, varios gimnasios, inventario por ubicación, catálogo, planificación asistida, selector de gimnasio antes de entrenar, sesión guiada e historial local. Posteriormente, recomendaciones adaptativas, estadísticas, exportación y sincronización opcional.
