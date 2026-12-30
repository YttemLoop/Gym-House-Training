# Diseño Temple — Gym House Training

Assets y diseños de la app de entrenamientos, subidos por el CEO el
30 de diciembre de 2026 en el paquete
`stitch_sistema_ui_temple_android.zip` y organizados aquí para su uso
en el desarrollo Android.

## Qué contiene el paquete

- **Sistema de diseño Temple** (`sistema-diseno.md`): sistema visual
  táctil y de alto contraste para principiantes, basado en la escala
  térmica del temple del acero. Incluye tokens de color para tema
  oscuro y claro, tipografía Archivo, espaciado en rejilla de 4dp,
  radios y esquina forjada, movimiento y voz de contenido.
  - Escala de temple: paja `#E8C468` → bronce `#C8813F` →
    púrpura `#8B5A9E` → azul `#3F6FD1`. El color comunica esfuerzo,
    nunca decora, y siempre va acompañado de texto o cifra.
  - Zonas táctiles mínimas de 48dp en navegación y 64dp en controles
    de entrenamiento. Sin sombras difusas ni glassmorphism.
- **7 pantallas en HTML** (`pantallas-html/`): inicio, splash
  Android 12, tres variaciones de entrenamiento (A yunque directo,
  B fragua táctil, C templado guiado), descanso/enfriamiento y
  progresión/últimas marcas. Son referencia visual y de componentes
  para traducir a Compose, no código de producción.
- **Icono adaptativo** (`icono-adaptativo.svg`).
- **Catálogo completo** (`catalogo-pantallas.md`): las 85 carpetas de
  pantalla o asset del paquete, agrupadas por equipamiento, grupo
  muscular, modalidad y ejercicio.

## Assets gráficos del paquete original

El paquete contiene además 77 imágenes JPEG de ejercicios, grupos
musculares, equipamiento y modalidades, y 9 PNG de pantallas e
imágenes de apoyo (95 archivos, unos 81 MB descomprimidos). Esas
imágenes binarias no están en esta carpeta del repositorio: quedan
organizadas en local junto al paquete original y deben subirse por
una vía binaria, por ejemplo desde la web de GitHub a
`docs/diseno/temple-android/assets/`, o incorporarse directamente a
los recursos de la app cuando se implemente cada pantalla.

## Cómo usarlo en la app

1. Traducir los tokens de `sistema-diseno.md` al tema Compose:
   colores de temple, superficies oscuras y claras, tipografía
   Archivo con cifras tabulares, radios 4/12/20/píldora y esquina
   forjada en tarjetas y botones primarios.
2. Usar las pantallas HTML como referencia de composición y estados,
   eligiendo una de las tres variaciones de entrenamiento.
3. Usar el catálogo para saber qué imagen de ejercicio corresponde a
   cada pantalla antes de pedir o generar assets nuevos.
4. Iconografía propia en línea sobre rejilla de 24px; sin emojis
   como iconos ni fuentes de iconos externas.

## Qué falta

- Subir las 86 imágenes binarias por vía binaria o a recursos de la app.
- Elegir la variación de entrenamiento definitiva entre A, B y C.
- Los componentes que el sistema cita en `components/` no venían en
  el paquete.
- Fuente Archivo: no incluida; es de Google Fonts y debe incorporarse
  con su licencia al proyecto Android.
