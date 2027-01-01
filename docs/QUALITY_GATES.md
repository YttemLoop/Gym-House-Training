# Quality Gates — Gym House Training

Fecha: 2026-12-28

Estados separados: **especificado → implementado → compilado → probado automáticamente → verificado manualmente → publicado**.

## A. Producto
- Problema, usuario, viaje y exclusiones documentados.
- Criterios de aceptación para éxito, límites, error, offline, interrupción y recuperación.
- Ningún placeholder se describe como terminado.
- Las recomendaciones son explicables y editables salvo bloqueo de seguridad.

## B. Arquitectura
- UI no accede directamente a Room ni DataStore.
- ViewModels exponen estado inmutable mediante StateFlow y reciben acciones explícitas.
- Repositorios separan acceso a datos.
- Dominio puro donde sea posible.
- Transacciones para escrituras relacionadas.
- Snapshots históricos inmutables.
- Coroutines main-safe; ningún bloqueo en hilo principal.
- Migraciones explícitas y probadas desde esquemas anteriores; prohibido fallback destructivo en producción.

## C. Corrección funcional
- Cada criterio P0 tiene pruebas automatizadas cuando sea viable.
- Unit tests para dominio; DAO/repository tests para persistencia y transacciones; pruebas de migración; Compose tests para journeys críticos.
- Verificar recreación de proceso, modo offline y recuperación de sesiones interrumpidas.
- No mostrar éxito antes de confirmar persistencia.

## D. Seguridad del entrenamiento
- Sin diagnóstico, rehabilitación ni autorización clínica.
- Dolor o restricción bloquea progresión automática y ofrece detener/revisar.
- Rutinas profesionales nunca se reescriben silenciosamente.
- No progresar solo porque haya transcurrido tiempo.
- Comparaciones con definiciones explícitas y variantes equivalentes.
- El usuario puede parar, reducir, omitir o descansar sin penalización.

## E. UX y accesibilidad
- Objetivos táctiles de al menos 48dp.
- Texto al 200% sin recortes.
- Semántica, etiquetas, roles y estados TalkBack.
- Contraste comprobado, incluidos estados deshabilitados.
- Acciones de sesión accesibles con una mano y pocos pasos.
- Estados vacío, carga, error, offline, éxito y permiso denegado.
- Respeto a movimiento reducido.

## F. Privacidad
- Recoger solo datos necesarios y justificados.
- Sin cuenta obligatoria, permiso de red ni telemetría de terceros en el MVP offline.
- Exportación, restauración y borrado probados antes de primera versión estable.
- Backup explícito y controlado por el usuario; no contradecir la promesa local.
- No registrar molestias ni datos de entrenamiento en logs.

## G. Calidad Android
- Probar rango de API soportado y target SDK actual.
- Sin crashes, ANR, referencias filtradas o trabajo de fondo ilimitado.
- Medir inicio y renderizado, no estimarlos.
- Probar texto grande, pantallas compactas, horizontal y escalado.
- Verificar batería, temporizador, notificaciones y restricciones de segundo plano en dispositivos físicos.
- CI con build, unit tests, instrumented tests e integridad del artefacto.

## H. Publicación
- Registrar CI, SHA de commit, versión, package ID, SHA-256 y URL.
- Documentar limitaciones.
- Nunca marcar tests no ejecutados como Pass.
- PR revisada antes de merge; sin push directo a main.

## Severidad
- P0: pérdida/corrupción de datos, progresión insegura, alteración silenciosa de rutina profesional, fuga de privacidad o crash en sesión activa.
- P1: registro de sesión inutilizable, temporizador incorrecto, historial erróneo o barrera de accesibilidad en flujo principal.
- P2: fallo secundario o confusión no crítica.
- P3: pulido visual.

## Regla de iteración
Cada entrega debe ser una porción vertical coherente: requisito, implementación, pruebas, evidencia, documentación y limitaciones. Preferir una función pequeña que funcione a mucho andamiaje sin verificar.
