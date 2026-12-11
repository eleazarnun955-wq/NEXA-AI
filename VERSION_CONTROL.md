# Control de versiones de NEXA AI

## Versión en desarrollo

- Versión: **NEXA AI v175 — Personalidades**
- Paquete: `com.eleazarcompany.nexaai.v175`
- `versionCode`: `175`
- `versionName`: `1.0.0-v175`
- Rama: `nexa-v175-personality-modes`
- Base conservada: `nexa-v174-windows-bridge`

## Regla de entrega

1. Cada APK incrementa nombre, `applicationId`, `versionCode` y `versionName`.
2. Cada versión se instala en paralelo con un `applicationId` distinto.
3. Ejecutar pruebas JVM, compilar el APK y verificar el paquete y la versión.
4. No anunciar una APK como lista si falla cualquiera de esos pasos.
5. Las pruebas automáticas no sustituyen la prueba física.
6. No modificar ramas ni APK anteriores.

## Mejoras v175

- Modos Cholo, Grosero, Educado, Intelectual, Sabio, Divertido, Profesional, Personalizado y Camaleón.
- Camaleón adapta el registro solo según señales del mensaje actual; no deduce identidad, edad ni características personales.
- El estilo se integra con respuestas instantáneas, cerebro local, texto y voz.
- Las preferencias quedan guardadas localmente.
- El estilo no modifica datos, resultados de herramientas, listas, advertencias ni acciones.
- Pruebas unitarias y flujo CI para compilar y validar el APK v175.

## Base v174 preservada

La rama `nexa-v174-windows-bridge` conserva la integración del puente Windows y los ajustes de Home Assistant. Esta rama v175 se creó a partir de ella y no modifica la rama v174.

