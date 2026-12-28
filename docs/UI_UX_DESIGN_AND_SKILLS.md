# Diseño de interfaz y skills de UX/UI

**Estado:** investigación inicial, 28-12-2026. Recomendaciones de skills externas; ninguna se ha instalado ni incorporado como código al repositorio.

## Objetivo
Construir una aplicación Android clara, funcional, agradable y accesible para personas con distintas edades, experiencias y capacidades. La interfaz debe reducir fricción y ayudar a completar tareas, no impresionar con pantallas saturadas.

## Skills investigadas

### 1. Mobile Design — RubenGlez
- Repositorio: https://github.com/RubenGlez/mobile-design
- Catálogo: https://www.skills.sh/rubenglez/mobile-design
- Enfoque: diseño, implementación y revisión de interfaces móviles iOS/Android, flujos, estados, tokens y adaptación a tamaños de pantalla.
- Licencia del repositorio: MIT.
- Valor: encaja con Jetpack Compose y con el ciclo completo de diseño, crítica y refinamiento.
- Recomendación: primera candidata para el flujo de diseño móvil.

### 2. Android Design Skills — tawhidmonowar
- Repositorio: https://github.com/tawhidmonowar/android-design-skills
- Enfoque: skills específicas de Android y Jetpack Compose. Incluye fundamentos de layout, espaciado, jerarquía, layouts adaptativos, edge-to-edge, navegación, formularios, estados y list-detail.
- Licencia del repositorio: MIT.
- Valor: referencia práctica para traducir decisiones de diseño a componentes nativos Compose.
- Recomendación: complemento técnico para la implementación.

### 3. Mobile App UI/UX Pro Max — noumanzindani
- Repositorio: https://github.com/noumanzindani/mobile-app-uiux-pro-max-skill
- Enfoque declarado: diseño móvil multiplataforma, Material 3, WCAG 2.2, tokens y validadores automatizados.
- Licencia del repositorio: Apache-2.0.
- Valor: interesante como lista de comprobación y validación de calidad.
- Precaución: revisar scripts, dependencias, alcance y mantenimiento antes de ejecutar o instalar.

### 4. UX Designer — szilu
- Catálogo: https://www.skills.sh/szilu/ux-designer-skill/ux-designer
- Enfoque: investigación de UX, revisión de interfaces, jerarquía, accesibilidad, estados extremos y crítica basada en tareas.
- Valor: complemento útil para evaluar flujos y detectar fricción; revisar contenido y compatibilidad antes de adoptarla.

### 5. Design & UI — skills.sh
- Catálogo: https://www.skills.sh/topic/design
- Incluye skills de frontend design, design critique, polish, extracción de design systems y principios de interacción.
- Valor: catálogo para futuras búsquedas; algunas skills se orientan a web/React y no deben aplicarse sin adaptar al contexto Android.

## Recomendación
Usar como base:
1. Mobile Design para definir y revisar experiencia móvil.
2. Android Design Skills para decisiones y patrones Jetpack Compose.
3. UX Designer o una skill de critique para revisión independiente antes de cerrar cada flujo.

No instalar varias skills redundantes a la vez. Antes de incorporar cualquiera al repositorio:
- Revisar SKILL.md, licencia, autoría, compatibilidad y actividad.
- Inspeccionar scripts y dependencias; no ejecutar instaladores desconocidos automáticamente.
- Mantener la skill como herramienta de diseño, no como autoridad sobre requisitos de producto o seguridad.
- Adaptar patrones a Material 3 y accesibilidad Android.
- No copiar archivos de terceros sin revisar licencia y atribución.

## Principios visuales y de interacción
- Material 3 como base nativa; identidad propia mediante tokens, no componentes inconsistentes.
- Jerarquía clara: una acción primaria por pantalla.
- Navegación inferior simple para Inicio, Entrenar, Progreso y Perfil.
- Formularios progresivos: preguntar solo lo necesario en cada paso y explicar por qué se pide.
- Mostrar unidades, cargas y descanso con claridad.
- Controles grandes, legibles y con estados claros.
- Contraste suficiente, tipografía escalable y compatibilidad TalkBack.
- No depender solo del color para comunicar estados.
- Animación breve y funcional; respetar movimiento reducido.
- Evitar rachas culpabilizadoras, presión para entrenar y mensajes que minimicen dolor o fatiga.
- Probar listas largas, campos vacíos, errores, desconexión y texto ampliado.

## Flujos prioritarios
1. Primera apertura y configuración de perfil.
2. Elección de objetivo y disponibilidad.
3. Gestión de gimnasios e inventario.
4. Inicio y selección de ubicación.
5. Vista previa de sesión y sustitución de ejercicios.
6. Sesión activa con series, descansos y registro de esfuerzo.
7. Fin de sesión y resumen de progreso.
8. Día de entrenamiento reducido o descanso.
9. Perfil, preferencias, privacidad y edición de datos.

## Criterios de validación
- Una persona nueva puede configurar un perfil básico sin asistencia.
- Puede iniciar una sesión en la ubicación correcta sin navegar menús complejos.
- Entiende qué ejercicio toca, cómo ejecutarlo y cómo registrar una serie.
- Puede reducir, sustituir o terminar una sesión sin penalización.
- Puede usar la app con texto ampliado y TalkBack.
- Errores, estados offline y datos ausentes tienen mensajes y salidas claras.
- Personas de distintas edades y niveles pueden completar tareas principales en pruebas de usabilidad.

## Fuentes
- skills.sh — Design & UI: https://www.skills.sh/topic/design
- RubenGlez/mobile-design: https://github.com/RubenGlez/mobile-design
- tawhidmonowar/android-design-skills: https://github.com/tawhidmonowar/android-design-skills
- noumanzindani/mobile-app-uiux-pro-max-skill: https://github.com/noumanzindani/mobile-app-uiux-pro-max-skill
- szilu/ux-designer-skill: https://www.skills.sh/szilu/ux-designer-skill/ux-designer
