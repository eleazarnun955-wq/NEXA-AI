# Control de versiones de NEXA AI

## Versión en desarrollo

- Versión: **NEXA AI v151 - CASA**
- Paquete: `com.eleazarcompany.nexaai.v151`
- `versionCode`: `151`
- `versionName`: `1.0.0-v151`
- Rama: `nexa-v151-roku-audio-safety`
- Base conservada: NEXA AI v150

## Regla de entrega

1. Cada APK incrementa nombre, `applicationId`, `versionCode` y `versionName`.
2. Cada versión se instala en paralelo con un `applicationId` distinto.
3. Ejecutar pruebas JVM, compilar APK y verificar metadatos.
4. No anunciar una APK como lista si falla cualquiera de esos pasos.
5. Las pruebas automáticas no sustituyen la prueba física.
6. No modificar ramas ni APK anteriores.

## Mejoras v151

- No envía el botón Roku `VolumeMute` para solicitudes MUTE/UNMUTE porque ese botón alterna el estado y ECP no proporciona aquí una lectura fiable del estado actual.
- Informa claramente que no ejecutó esa acción hasta que exista una forma segura de consultar el estado.
- Corrige la detección de la app Max para exigir la palabra completa y no confundirla con «máximo».
- Añade pruebas JVM para el mapeo de órdenes y la ambigüedad del nombre Max.

## Límites que siguen vigentes

- Roku requiere misma red local y ECP accesible; la prueba física sigue pendiente.
- Descubrimiento general de equipos, control del router, luces, enchufes y AC necesitan adaptadores específicos.
- No se afirma bloqueo de Internet ni control de hogar sin respuesta real del dispositivo.
