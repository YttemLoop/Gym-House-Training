# Temple — Fase 1: conceptos de pantalla de entrenamiento

- Fecha: 2026-12-28
- Estado: **aprobada por el usuario el 2026-12-28**; alternativa A — FORJA
- Ámbito: tres alternativas para la pantalla de sesión activa.
- Plataforma: Android nativo, Kotlin + Jetpack Compose.
- Principio rector: la aplicación se adapta al usuario, no al contrario.

> Aprobación recibida: FORJA como estructura principal. La aprobación no incluye todavía tokens, paleta final ni implementación. La fase 2 queda documentada por separado y requiere su propia aprobación.

## 1. Criterios de diseño

La pantalla debe permitir comprender en unos dos segundos:
1. qué ejercicio se está realizando;
2. qué serie toca;
3. cuántas repeticiones se buscan;
4. qué carga está configurada;
5. cuál es la acción principal.

Contexto de uso: de pie, una mano, manos sudadas, atención breve. Durante la sesión:
- controles principales de al menos 64 dp; el mínimo general Android de 48 dp no basta para acciones críticas de entrenamiento;
- acción primaria en la zona inferior y alcanzable con el pulgar;
- no depender de gestos, color, sonido o vibración para completar una tarea;
- sin scroll para registrar una serie normal;
- el sistema no avanza de serie ni ejercicio automáticamente;
- permitir corregir y deshacer;
- guardar cada serie confirmada de forma idempotente.

## 2. Tres alternativas

### A — FORJA: acción primero (recomendada)

Jerarquía:
1. nombre del ejercicio y variante;
2. etiqueta «Serie 3 de 4»;
3. objetivo grande «8–10 repeticiones»;
4. carga actual y referencia de la última serie;
5. descanso/RPE como información secundaria;
6. botón inferior ancho «Registrar serie»;
7. acciones secundarias «Editar» y «Omitir».

La pantalla prioriza el dato que se necesita ahora, no el resumen completo del plan. El historial de series se abre desde un control secundario y no ocupa el área principal.

Ventajas:
- mejor lectura en dos segundos;
- acción primaria única y fácil de alcanzar;
- menor densidad visual;
- adecuada para principiantes y usuarios avanzados.

Riesgos:
- usuarios que quieran comparar todas las series necesitarán abrir el historial;
- requiere una buena pantalla/hoja de edición de carga y repeticiones.

### B — YUNQUE: tabla de series

Jerarquía:
1. ejercicio y serie activa;
2. tabla compacta con serie, repeticiones y carga;
3. serie actual claramente seleccionada;
4. controles de carga y descanso;
5. botón «Registrar serie» anclado abajo.

Ventajas:
- permite comparar rápidamente lo completado y lo pendiente;
- familiar para usuarios que planifican series con precisión;
- facilita ver variaciones entre series.

Riesgos:
- más densidad y menor tamaño relativo de los controles;
- peor adaptación a pantallas pequeñas y texto ampliado;
- aumenta el coste visual para una persona que solo necesita registrar la serie actual.

### C — TEMPLE: foco en el esfuerzo

Jerarquía:
1. ejercicio y objetivo;
2. repeticiones y carga en cifras grandes;
3. indicador textual y cromático de RPE;
4. descanso y estado de recuperación;
5. acción primaria inferior.

Ventajas:
- identidad visual fuerte;
- da protagonismo al esfuerzo percibido y al descanso;
- puede ser útil para sesiones donde autorregular la intensidad sea central.

Riesgos:
- el RPE no siempre se registra ni es necesario;
- puede hacer que la escala de color parezca una medida objetiva de rendimiento;
- si se exagera, la estética compite con los datos que permiten ejecutar la serie.

## 3. Decisión propuesta

Elegir **A — FORJA** como base de la pantalla activa y tomar de B una consulta compacta del historial de series. C aporta el lenguaje cromático de esfuerzo, pero no su jerarquía visual.

No se adopta una pantalla de anillos o diales circulares de progreso. La progresión se representa con segmentos lineales y etiquetas explícitas.

## 4. Semántica de datos y color

La escala paja → bronce → púrpura → azul se reserva para **bandas de esfuerzo percibido RPE**, si el usuario registra ese dato. No representa peso, repeticiones, progreso histórico, calidad del entrenamiento ni riesgo médico.

Propuesta de bandas, pendiente de validación metodológica:
- RPE bajo: paja;
- RPE moderado: bronce;
- RPE alto: púrpura;
- RPE muy alto: azul.

Cada estado muestra el valor numérico y una etiqueta. Si no existe RPE, no se asigna color de esfuerzo. La carga se presenta en kg/lb y las repeticiones en números neutros.

El descanso puede usar azul → gris acero como transición de enfriamiento, siempre con tiempo restante y estado textual. El azul de descanso no debe confundirse con RPE alto: el contexto y la etiqueta «Descanso» son obligatorios.

## 5. Controles de sesión propuestos

- Registrar serie: un toque; confirmación visual inmediata y opción de deshacer.
- Mantener pulsado: no es el patrón predeterminado ni requisito para registrar.
- Repeticiones: cifra editable y controles +/−; dial solo como alternativa opcional, nunca única.
- Carga y repeticiones: edición por serie mediante botones −/+ y toque en la cifra para abrir teclado numérico. Cambiar una serie no altera las demás. El selector de discos solo se considera cuando el inventario real de la ubicación esté configurado.
- Descanso: tiempo grande, pausa/reanudar, +15/+30/+60 configurables, posponer aviso y finalizar. Nunca iniciar la siguiente serie automáticamente.
- RPE: opcional; selector con valor y etiqueta textual, sin inferirlo a partir de la carga.
- Editar/omitir: acciones secundarias visibles, no escondidas en gestos.

## 6. Auditoría preliminar de la paleta oscura propuesta

Contraste WCAG calculado sobre los fondos facilitados:
- Texto principal #F2EEE6: 16,47:1 sobre #0E1013; 14,92:1 sobre #181B20.
- Texto secundario #8A939E: 6,12:1 sobre #0E1013; 5,55:1 sobre #181B20.
- Paja #E8C468: 11,37:1 sobre #0E1013.
- Bronce #C8813F: 6,05:1 sobre #0E1013.
- Púrpura #8B5A9E: 3,68:1 sobre #0E1013 y 2,93:1 sobre #22262D; no alcanza 4,5:1 para texto normal ni 3:1 sobre superficie elevada.
- Azul #3F6FD1: 4,00:1 sobre #0E1013 y 3,19:1 sobre #22262D; no alcanza 4,5:1 para texto normal.

Conclusión: púrpura y azul no se usarán como texto pequeño sobre esos fondos. El púrpura necesita ajuste para controles sobre superficie elevada o quedar limitado a elementos no esenciales. Se diseñará una paleta semántica accesible para tema claro y oscuro en fase 2. No se dará por validado ningún contraste hasta medir todos los pares reales de componente/estado.

## 7. Autocrítica preliminar

| Criterio | A — Forja | B — Yunque | C — Temple |
|---|---:|---:|---:|
| Originalidad (estimación) | 8 | 7 | 9 |
| Coherencia (estimación) | 9 | 8 | 8 |
| Usabilidad en sesión (estimación) | 9 | 7 | 7 |
| Acabado conceptual (estimación) | 8 | 8 | 8 |

Las puntuaciones son hipótesis de diseño, no resultados de pruebas con usuarios. No equivalen a aprobación. Antes de cerrar fase 1 se validará:
- comprensión de ejercicio/serie/repeticiones/carga en menos de dos segundos;
- registro de una serie con un pulgar y control táctil de 64 dp;
- uso con texto al 200 %, TalkBack y pantallas pequeñas;
- posibilidad de deshacer un registro;
- que el color no se interprete como carga o rendimiento;
- movimiento reducido y estados sin sonido/vibración.

## 8. Elementos que quedan expresamente fuera de esta fase

Tokens completos, tipografía Archivo, radios y esquina forjada, familia de iconos, tema claro, animación/háptica/sonido, icono adaptativo, splash, catálogo de controles, pantallas adicionales, prototipo navegable y código Compose. Se abordarán por fases solo tras aprobar esta propuesta.

## 9. Referencias de diseño

Las imágenes generadas durante la exploración son referencias de composición, no especificaciones. Cualquier versión que incluya anillos circulares de progreso, iconografía de mancuerna como marca, fotografía decorativa o color sin semántica se considera descartada y no debe copiarse a producción.
