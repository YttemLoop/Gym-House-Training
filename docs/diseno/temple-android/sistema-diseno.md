---
name: "Gym House Training — Temple"
description: "Sistema visual táctil y de alto contraste para principiantes en entrenamiento de fuerza, basado en la escala térmica del temple del acero."
---

## Overview

**Gym House Training** está diseñada para **principiantes en entrenamiento de fuerza** que usan el teléfono de pie, con las manos sudadas, a una sola mano y en miradas de menos de dos segundos.

El concepto **Temple** toma la física del acero al calentarse: paja → bronce → púrpura → azul. El color nunca decora; siempre comunica el nivel de esfuerzo acumulado, mientras que el descanso representa el enfriamiento hacia el acero gris. Todo indicador cromático va acompañado de texto o cifra explícita.

- **Estilo:** Utilitario de alta precisión, superficies mate oscuras (tema principal) con tema claro alternativo en base hueso, sin sombras difusas ni glassmorphism.
- **Reglas estrictas:** Prohibido negro con verde neón, anillos de progreso tipo reloj, tarjetas idénticas apiladas, degradados morado-rosa, fotos de stock, glassmorphism y emojis como iconos.
- **Iconografía:** Familia propia de iconos SVG en línea sobre rejilla de 24px, trazo de 2px y terminaciones biseladas coherentes con la esquina forjada. No usar fuentes de iconos externas ni emojis.

## Colors

El tema oscuro es el entorno principal de entrenamiento en gimnasio. El tema claro usa base hueso cálida (`#F3EFE6`) para lectura diurna sin deslumbramiento.

- **Escala de Temple:** Paja (`#E8C468`, inicio/calentamiento) → Bronce (`#C8813F`, trabajo efectivo) → Púrpura (`#8B5A9E`, alta exigencia) → Azul (`#3F6FD1`, máximo esfuerzo/récord).
- **Degradado único:** Solo existe `linear-gradient(90deg, #E8C468, #C8813F, #8B5A9E, #3F6FD1)` en ese orden estricto y únicamente para representar progresión.
- **Error:** `#E5604D`, separado de la escala de esfuerzo.

```yaml
colors:
  temper-straw: "#E8C468"
  on-temper-straw: "#241A00"
  temper-bronze: "#C8813F"
  on-temper-bronze: "#2E1500"
  temper-purple: "#8B5A9E"
  on-temper-purple: "#FFFFFF"
  temper-blue: "#3F6FD1"
  on-temper-blue: "#FFFFFF"
  cooling-steel: "#6C7684"
  error: "#E5604D"
  on-error: "#260000"
  dark:
    background: "#0E1013"
    surface: "#181B20"
    surface-elevated: "#22262D"
    on-surface: "#F2EEE6"
    on-surface-muted: "#8A939E"
    primary: "#E8C468"
    on-primary: "#241A00"
    outline: "#323741"
    outline-edge: "#3E4450"
  light:
    background: "#F3EFE6"
    surface: "#FAF7F0"
    surface-elevated: "#EBE5D9"
    on-surface: "#181B20"
    on-surface-muted: "#525862"
    primary: "#755B02"
    on-primary: "#FFFFFF"
    outline: "#D0C5B2"
    outline-edge: "#DFD7C8"
```

## Typography

Se utiliza **Archivo** (fuente variable de Google Fonts con ejes de peso `wght` y anchura `wdth`). Las cifras de peso, repeticiones y tiempo usan ancho expandido (`font-variation-settings: 'wdth' 125`) y `tabular-nums` para lectura instantánea a dos metros. El texto corriente usa ancho normal (`'wdth' 100`).

```yaml
typography:
  display-xl:
    fontFamily: "Archivo"
    fontSize: 56px
    fontWeight: 800
    lineHeight: 60px
    letterSpacing: -1px
    fontFeature: "'tnum' 1"
    fontVariation: "'wdth' 125"
  display-xl-mobile:
    fontFamily: "Archivo"
    fontSize: 32px
    fontWeight: 800
    lineHeight: 36px
    letterSpacing: -0.5px
    fontFeature: "'tnum' 1"
    fontVariation: "'wdth' 125"
  display-lg:
    fontFamily: "Archivo"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.5px
    fontFeature: "'tnum' 1"
    fontVariation: "'wdth' 125"
  display-lg-mobile:
    fontFamily: "Archivo"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 32px
    letterSpacing: -0.25px
    fontFeature: "'tnum' 1"
    fontVariation: "'wdth' 125"
  headline-md:
    fontFamily: "Archivo"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.2px
    fontVariation: "'wdth' 105"
  title-sm:
    fontFamily: "Archivo"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
    fontVariation: "'wdth' 100"
  body-md:
    fontFamily: "Archivo"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
    fontVariation: "'wdth' 100"
  label-lg:
    fontFamily: "Archivo"
    fontSize: 14px
    fontWeight: 700
    lineHeight: 20px
    letterSpacing: 0.4px
    fontVariation: "'wdth' 105"
  label-sm:
    fontFamily: "Archivo"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.5px
    fontVariation: "'wdth' 100"
```

## Layout & Spacing

Rejilla estricta de **4px (4dp)**. Zonas táctiles mínimas de **48px** en navegación y **64px** en controles activos durante el entrenamiento. Diseño optimizado para uso con un pulgar en la mitad inferior de la pantalla.

```yaml
spacing:
  unit: 4px
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  2xl: 32px
  3xl: 48px
  touch-min: 48px
  touch-workout: 64px
```

## Elevation & Depth

Cero sombras difusas (`box-shadow: none`). La jerarquía de planos se construye exclusivamente mediante saltos tonales de superficie (`background` → `surface` → `surface-elevated`) combinados con un filo de luz superior o perimetral de **1px** (`1dp`) en color `outline` / `outline-edge`.

## Shapes

Radios permitidos únicamente: **4px**, **12px**, **20px** y **píldora (9999px)**.

- **Esquina forjada (firma):** Tres esquinas a `20px` y una esquina a `4px` (`20px 20px 4px 20px` apuntando abajo-derecha para acción y avance). Se aplica a tarjetas protagonistas de ejercicio, botones primarios de serie («Fundir serie») y paneles de estado térmico.
- **Exentos:** Controles pequeños como casillas (`4px`), controles anidados (`12px`), chips y barras segmentadas (`9999px`).

```yaml
rounded:
  sm: 4px
  md: 12px
  lg: 20px
  pill: 9999px
```

## Motion & Micro-interaction

Física de muelle calibrada para respuesta inmediata con manos sudadas, con alternativa instantánea de opacidad para `prefers-reduced-motion`.

```yaml
motion:
  press:
    duration: 120ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0.9, 0.3, 1.15)
  confirm:
    duration: 280ms
    delay: 0ms
    timingFunction: cubic-bezier(0.18, 0.89, 0.32, 1.28)
  transition:
    duration: 320ms
    delay: 0ms
    timingFunction: cubic-bezier(0.22, 1, 0.36, 1)
  celebrate:
    duration: 450ms
    delay: 0ms
    timingFunction: cubic-bezier(0.16, 1, 0.3, 1)
```

## Voice & Content Strategy

- **Tono:** Directo, claro, alentador sin exagerar y didáctico para principiantes (explica el porqué de cada ajuste sin jerga innecesaria).
- **Verbos de acción:** Siempre orientados al resultado físico («Fundir serie», «Añadir disco», «Iniciar descanso», «Ver técnica»).
- **Cifras:** Siempre acompañadas de unidad (`kg`, `reps`, `s`) y etiqueta de nivel térmico («Paja · Calentamiento», «Bronce · Efectiva», «Púrpura · Exigente», «Azul · Tope»).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
