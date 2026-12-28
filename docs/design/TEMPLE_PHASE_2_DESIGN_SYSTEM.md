# Temple — Fase 2: sistema visual y tokens

- Fecha: 2026-12-28
- Estado: **aprobada por el usuario el 2026-12-28**. Implementación inicial de paletas clara/oscura en `TempleTheme.kt`; resto del sistema sigue pendiente.
- Fase 1: aprobada por el usuario el 2026-12-28. Dirección elegida: **A — FORJA**.
- Nueva decisión: peso y repeticiones se editan por serie mediante botones −/+ y teclado numérico.
- Plataforma: Android, Kotlin, Jetpack Compose; Material 3 solo como infraestructura.

## 1. Principios

1. FORJA es una interfaz de acción, no un panel de métricas.
2. La jerarquía se conserva con texto, espacio y posición; el color solo añade semántica.
3. Los datos se distinguen: carga (kg/lb), repeticiones, RPE y descanso nunca comparten significado cromático.
4. Los controles críticos son alcanzables y utilizables con una mano.
5. Cada componente tiene estados definidos, no estilos improvisados.
6. La esquina forjada es una firma excepcional, no el radio por defecto de toda la aplicación.
7. Accesibilidad, movimiento reducido y tema claro son parte del sistema, no adaptaciones posteriores.

## 2. Paleta propuesta

### Tema oscuro

| Token | Valor | Uso |
|---|---|---|
| bg/base | #0E1013 | Fondo raíz |
| surface/default | #181B20 | Superficie principal |
| surface/elevated | #22262D | Controles y superficies elevadas |
| text/primary | #F2EEE6 | Texto principal |
| text/secondary | #8A939E | Texto secundario |
| effort/straw | #E8C468 | RPE bajo |
| effort/bronze | #C8813F | RPE moderado |
| effort/purple | #B58AC5 | RPE alto, variante accesible |
| effort/blue | #7FA2FF | RPE muy alto, variante accesible |
| rest/blue | #3F6FD1 | Identidad visual del descanso, nunca texto pequeño |
| error | #E5604D | Error/acción destructiva |
| success | #65B98A | Confirmación no relacionada con esfuerzo |

Los tonos originales #8B5A9E y #3F6FD1 se conservan como referencias de marca/ilustración, pero no se usan como texto pequeño sobre fondos oscuros. Las variantes purple y blue de la tabla son las candidatas para usos informativos accesibles.

### Tema claro

| Token | Valor | Uso |
|---|---|---|
| bg/base | #F3F0E8 | Fondo hueso |
| surface/default | #E9E5DC | Superficie principal |
| surface/elevated | #FFFDF8 | Superficie elevada |
| text/primary | #202329 | Texto principal |
| text/secondary | #555E68 | Texto secundario |
| effort/straw | #855B0A | RPE bajo |
| effort/bronze | #96501F | RPE moderado |
| effort/purple | #70427F | RPE alto |
| effort/blue | #315DB2 | RPE muy alto |
| rest/blue | #315DB2 | Descanso |
| error | #B9362B | Error/acción destructiva |
| success | #246B49 | Confirmación no relacionada con esfuerzo |

El color de texto sobre botones rellenos se define por par explícito; no se asume automáticamente blanco o negro. La paleta deberá verificarse sobre cada estado real de componente.

## 3. Contraste verificado preliminarmente

Contraste WCAG calculado con luminancia relativa sRGB. Cifras para texto normal requieren al menos 4,5:1; componentes y gráficos esenciales, al menos 3:1.

Tema oscuro:
- #F2EEE6 sobre #0E1013: 16,47:1.
- #8A939E sobre #0E1013: 6,12:1.
- #8A939E sobre #22262D: 4,88:1.
- #E8C468 sobre #0E1013: 11,37:1.
- #C8813F sobre #0E1013: 6,05:1.
- #B58AC5 sobre #22262D: 5,35:1.
- #7FA2FF sobre #22262D: 6,16:1.

Tema claro:
- #202329 sobre #F3F0E8: 13,82:1.
- #555E68 sobre #F3F0E8: 5,79:1.
- #855B0A sobre #E9E5DC: 4,78:1.
- #96501F sobre #E9E5DC: 4,82:1.
- #70427F sobre #E9E5DC: 6,02:1.
- #315DB2 sobre #E9E5DC: 5,00:1.

Pendiente: contrastes de texto sobre botones, bordes, iconos, focus rings, deshabilitados y estados de error/éxito. Los controles deshabilitados no deben ser la única forma de comunicar una condición.

## 4. Tipografía

Familia propuesta: **Archivo Variable**, empaquetada dentro de la aplicación para disponibilidad offline y renderizado consistente. Verificar licencia y conservar el archivo de licencia junto a los recursos de fuente antes de incorporarla.

- Cifras: peso 600–700, anchura tabular (tabular figures), alineación estable.
- Texto corriente: peso 400–500.
- Títulos: 600–700.
- No usar condensación artificial ni tracking negativo que perjudique accesibilidad.

Escala:
| Token | sp | Uso |
|---|---:|---|
| display/hero | 48 | Repeticiones/carga/tiempo principal |
| display/large | 40 | Cifras destacadas |
| headline/large | 32 | Título de pantalla |
| headline/medium | 28 | Nombre de ejercicio en contexto amplio |
| title/large | 24 | Título de sección |
| title/medium | 20 | Nombre de ejercicio compacto |
| title/small | 18 | Subtítulos |
| body/large | 16 | Texto de lectura |
| body/medium | 14 | Información secundaria |
| label/large | 14 | Etiquetas de control |
| label/medium | 12 | Metadatos |
| numeric/timer | 48–64 | Tiempo restante, según espacio y escalado |

La escala es base nominal. Debe respetar el escalado de fuente Android; no fijar alturas que recorten texto al 200 %. En pantallas compactas, reducir composición antes que impedir el escalado.

## 5. Forma y esquina forjada

Radios permitidos:
- 4 dp: contorno técnico, separadores y controles compactos.
- 12 dp: campos, botones secundarios, paneles pequeños.
- 20 dp: superficies principales, paneles de ejercicio y hojas.
- píldora: chips y controles completamente redondeados.

La esquina forjada (tres esquinas de 20 dp y una de 4 dp) se reserva para:
- panel principal de sesión;
- sello/resumen de entrenamiento;
- cabeceras de sección de marca.

Orientación: la esquina de 4 dp apunta hacia la acción o dirección de avance del contenido. En componentes de sesión apunta hacia el botón «Registrar serie»; en resúmenes hacia el siguiente paso. No rotar aleatoriamente ni aplicarla a controles pequeños, campos, listas, iconos o todos los contenedores.

## 6. Espaciado y profundidad

Rejilla base 4 dp. Tokens:
- space/1 = 4 dp
- space/2 = 8 dp
- space/3 = 12 dp
- space/4 = 16 dp
- space/5 = 20 dp
- space/6 = 24 dp
- space/8 = 32 dp
- space/10 = 40 dp
- space/12 = 48 dp

Profundidad por tono de superficie y filo superior/lateral de 1 dp. Sin sombras difusas por defecto. El borde debe conservar contraste suficiente sin convertirse en decoración.

## 7. Iconografía

Familia propia, rejilla 24×24 dp, trazo 2 dp, extremos y uniones coherentes. Zona táctil independiente mínima 48×48 dp; 64×64 dp en acciones durante el entrenamiento. Iconos siempre acompañados por texto cuando la acción pueda ser ambigua. No usar emoji como iconografía de interfaz. No usar una mancuerna como símbolo de marca.

## 8. Movimiento

Propuesta inicial de física de muelle (valores a validar en prototipo; no aplicar rebote ornamental):
- pulsación: stiffness 500, dampingRatio 0.9; respuesta corta, sin desplazamiento que cambie el objetivo táctil;
- confirmación de serie: stiffness 420, dampingRatio 0.92; transición breve de estado y check textual;
- cambio de pantalla: stiffness 350, dampingRatio 1.0; transición contenida, sin paralaje;
- celebración de récord: stiffness 300, dampingRatio 0.82; una única señal breve, sin confeti continuo ni bloquear interacción.

Movimiento reducido:
- sin muelle, escala ni desplazamiento;
- transiciones por cambio de estado inmediato o fade breve;
- ninguna información depende de animación.

Los tiempos exactos se medirán en dispositivo y se ajustarán para evitar latencia percibida. No añadir esperas artificiales.

## 9. Control de edición por serie: decisión aprobada

El peso y las repeticiones son propiedades editables de cada serie. Cambiar una serie no modifica silenciosamente otras series ni la plantilla de rutina.

### Tres alternativas evaluadas

A. **Controles inline − / cifra / + y teclado al tocar la cifra.** La opción elegida: rápida con pulgar, visible y sin navegación adicional.

B. Hoja inferior de edición con campos de peso y repeticiones. Se descarta como flujo principal por requerir más pasos, pero puede ser útil para edición avanzada o accesibilidad.

C. Dial/rueda de arrastre. Se descarta como mecanismo principal por precisión, descubribilidad y accesibilidad; no se implementa en esta fase.

### Comportamiento

- Repeticiones: −1 / valor / +1; toque en el valor abre teclado numérico entero.
- Peso: −/+ según incremento configurable de la ubicación/equipo; toque en valor abre teclado decimal localizado.
- No asumir incrementos de discos ni pesos disponibles. Si el usuario no ha configurado incrementos, usar ajuste manual y no inventar un salto.
- Permitir cero solo donde tenga sentido para una serie sin carga externa; validar valores negativos y entradas inválidas.
- Mostrar unidad kg/lb siempre junto al peso.
- La edición es por serie: cada serie conserva su propio peso y repeticiones.
- Si se copia el valor anterior como sugerencia, se presenta como valor inicial editable, no como una imposición.
- Antes de registrar, los valores editados son borrador. Registrar guarda una instantánea de esa serie.
- Después de registrar, editar exige una acción explícita y actualiza el registro con trazabilidad; ofrecer deshacer cuando proceda.
- El botón de registro no se activa con valores inválidos; explicar el motivo junto al campo.
- Evitar que el teclado tape el botón primario; ajustar ventana/scroll y conservar contexto.

### Medidas y estados

- Zona táctil de −/+ y acción primaria: 64 dp durante la sesión.
- Cifra editable: altura mínima 64 dp, ancho suficiente para 4–6 dígitos y unidad visible.
- Separación entre controles: mínimo 8 dp.
- Estados: normal, pulsado, foco, editando, seleccionado, deshabilitado, error y guardando.
- Botones +/− tienen etiquetas TalkBack específicas, p. ej. «Aumentar peso 0,5 kilogramos»; valor anuncia unidad y serie.
- Repetir pulsación puede incrementar en pasos discretos, con aceleración solo si pruebas demuestran control suficiente; nunca aceleración sorpresa.

## 10. Aplicación a pantalla FORJA

Orden:
1. ejercicio/variante y contexto;
2. serie actual/total;
3. repeticiones objetivo y registro actual;
4. peso por serie;
5. control inline de repeticiones y peso;
6. descanso/RPE opcional;
7. acción «Registrar serie» fija en zona inferior;
8. «Editar» y «Omitir» como secundarias.

En pantallas estrechas o texto ampliado se permite scroll de la información secundaria, pero el control de registro y los valores esenciales deben seguir accesibles. Se comprobará con ventanas de 360 dp y más pequeñas.

## 11. No incluido en fase 2

Icono adaptativo/splash, catálogo completo de componentes y estados, diseño de todas las pantallas, prototipo navegable, implementación Compose. Esos elementos pertenecen a fases posteriores y requieren aprobación separada.

## 12. Criterios de aceptación para aprobar fase 2

- Tema oscuro y claro con tokens completos y contraste documentado por pares reales.
- Escala tipográfica Archivo y escalado de fuente hasta 200 % sin recorte.
- Esquina forjada usada con moderación y orientación semántica.
- Iconos coherentes y sin emojis.
- Rejilla de espaciado y radios limitada a los tokens.
- Movimiento con modo reducido.
- Peso y repeticiones modificables por serie con −/+, teclado y TalkBack.
- No se alteran otras series al editar una.
- Sin scroll obligatorio para registrar una serie en tamaño de texto estándar.
- Prototipo validado en pantallas compactas y uso con una mano.


## 13. Implementación visual FORJA — 28-12-2026

La revisión visual se ha aplicado al código Android, no solo al documento:

- **Paleta Temple:** tokens semánticos centralizados para fondo, grafito, acero, texto, paja, bronce, violeta, azul, descanso, éxito y error. El botón principal de FORJA usa el tono paja/bronce en oscuro y ocre de alto contraste en claro. El azul queda reservado para descanso/recuperación.
- **Tipografía Archivo:** se incorpora la fuente variable Archivo desde Google Fonts, junto con su licencia SIL OFL. El archivo se guarda como recurso fuente codificado y Gradle lo decodifica a un recurso Android durante la compilación; no requiere conexión en tiempo de ejecución.
- **Escala tipográfica:** tamaños y pesos Temple se aplican mediante `MaterialTheme.typography`, con cifras tabulares en las escalas de display.
- **Geometría:** esquina de FORJA con tres radios amplios y una esquina de 4 dp, bordes finos y elevación por tono; radios Material 3 personalizados para el resto.
- **Sesión:** cabecera FORJA y estado, ubicación y privacidad local, ejercicio actual, panel principal de serie, campos grandes de carga/repeticiones, controles +/−, CTA de 68 dp y sección secundaria YUNQUE para el historial.
- **Edición:** la serie seleccionada conserva su ID hasta que ViewModel confirma el guardado. Un fallo de persistencia no debe convertir una edición en una inserción.
- **Descanso:** tarjeta Temple diferenciada, cifra azul grande y estado explícito.
- **Tema claro/oscuro:** sigue la preferencia del sistema; ambos usan el mismo lenguaje visual y tokens semánticos.

### Validación pendiente
- La nueva compilación Android debe verificar la generación del recurso Archivo y los tests Compose.
- Comprobar la composición real en pantallas de 360 dp y 200 % de escala de fuente, teclado abierto, tema claro y tema oscuro.
- La tipografía y los tamaños no deben provocar desbordamiento ni ocultar la acción principal.
- No se declara la APK actualizada hasta que CI compile esta revisión y publique el artefacto.
