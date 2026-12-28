# Especificación funcional: temporizador y descansos

Versión 1.0 · 28-12-2026 · Requisito de producto para MVP.

## 1. Objetivo
Permitir que cada persona descanse lo que necesita. El temporizador orienta, nunca decide cuándo comienza la siguiente serie.

## 2. Configuración
Valor global inicial de producto: 90 segundos, editable y no presentado como recomendación universal. Presets editables: 30, 45, 60, 90, 120 y 180 s. Rango configurable: 0–600 s; cero significa sin temporizador. Niveles: global, plan, ejercicio y ajuste puntual. Precedencia: puntual > ejercicio > plan > global. Cambiar global no sobrescribe valores específicos sin consentimiento. Se puede guardar un valor como predeterminado global o de ejercicio.

## 3. Controles durante descanso
- Pausar/reanudar conservando tiempo restante.
- +15, +30 y +60 segundos.
- Retrasar el aviso 15, 30 o 60 segundos (configurable).
- Editar tiempo restante.
- Finalizar/omitir descanso sin iniciar serie.
- Seguir descansando después de cero.
En pantallas compactas, +30 s y finalizar permanecen visibles; controles accesibles, no escondidos en menús.

## 4. Al llegar a cero
Emitir solo los avisos elegidos (visual/sonido/vibración). Mostrar «Descanso terminado. Empieza cuando estés preparado». No cambiar ejercicio ni iniciar serie. Permanecer en estado terminado, permitir extender, editar o continuar. Sin interacción, no repetir alarmas molestas. Puede mostrar tiempo excedido sin urgencia.

## 5. Avisos
Sonido, vibración y notificación en segundo plano configurables por separado. Solicitar permiso de notificación solo al necesitarlo y explicar su utilidad. Denegar permiso no impide usar el temporizador dentro de la app. Respetar canales Android y permitir probar avisos desde ajustes.

## 6. Precisión y ciclo de vida
Usar referencia monotónica de tiempo (por ejemplo, elapsed realtime) y calcular restante desde timestamps; no depender de restar un segundo por tick de UI. Al pausar, persistir restante. Al volver de segundo plano, recalcular. Recrear Activity/recomponer UI no reinicia. Tras cierre inesperado, recuperar si la referencia sigue siendo válida. Tras reinicio del dispositivo, marcar interrumpido si no puede verificarse el tiempo y pedir decisión; no inventar tiempo transcurrido. No mantener un servicio en primer plano permanentemente sin justificar batería y permisos.

## 7. Modelo de datos conceptual
RestTimerPreference: id, scopeType (global/plan/exercise), scopeId opcional, defaultDurationSeconds, delayPresetsSeconds, extensionPresetsSeconds, soundEnabled, vibrationEnabled, notificationEnabled, updatedAt.
RestTimerState: sessionId, exerciseId opcional, setNumber opcional, status (idle/running/paused/completed/overtime/interrupted), configuredDurationSeconds, remainingAtAnchorSeconds, anchorElapsedRealtimeMillis opcional, startedAt, pausedAt, completedAt, lastAction, updatedAt.
No almacenar ticks por segundo.

## 8. Reglas
No iniciar descanso automáticamente si está desactivado. Preferencia UX inicial: tras guardar serie, ofrecer «Iniciar descanso» y recordar la decisión si el usuario lo elige. No acortar descanso automáticamente para encajar sesión. Si falta tiempo, ofrecer reducir ejercicios/series o reprogramar con confirmación. Cero no implica permiso para subir carga. El usuario puede finalizar en cualquier momento.

## 9. Datos locales opcionales
Descanso configurado/real, extensiones/retrasos y duración entre series pueden ayudar a personalizar. No inferir fatiga o capacidad solo por descansos largos.

## 10. Aceptación
TMR-01 persistencia global; TMR-02 descanso por ejercicio; TMR-03 precedencia puntual; TMR-04 extensión exacta; TMR-05 retraso exacto; TMR-06 pausa/reanudación; TMR-07 cero sin autoavance; TMR-08 tiempo excedido sin alarmas repetidas; TMR-09 segundo plano coherente; TMR-10 recreación Activity sin reinicio; TMR-11 permiso denegado no bloquea; TMR-12 cero segundos desactiva temporizador. Debe funcionar con TalkBack y texto ampliado.
