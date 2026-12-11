# Control de versiones de NEXA AI

## Versión en desarrollo

- Versión: **NEXA AI v176 — Frases ampliadas por personalidad**
- Paquete: `com.eleazarcompany.nexaai.v176`
- `versionCode`: `176`
- `versionName`: `1.0.0-v176`
- Rama: `nexa-v176-expanded-personality-phrases`
- Base conservada: `nexa-v175-personality-modes`

## Regla de entrega

1. Cada APK incrementa nombre, `applicationId`, `versionCode` y `versionName`.
2. Cada versión se instala en paralelo con un `applicationId` distinto.
3. Ejecutar pruebas JVM, compilar el APK y verificar el paquete y la versión.
4. No anunciar una APK como lista si falla cualquiera de esos pasos.
5. Las pruebas automáticas no sustituyen la prueba física.
6. No modificar ramas ni APK anteriores.

## Mejoras v176

- 20–24 frases rotativas para cada personalidad con estilo fijo.
- Camaleón elige el banco de frases según el registro lingüístico observable.
- El modo Grosero usa aperturas respetuosas para contextos urgentes o delicados.
- Las frases se aplican a respuestas de herramientas, cerebro local y voz mediante la política compartida.
- Se preservan literalmente los hechos, números, listas, advertencias y resultados de acciones.

## Base v175 preservada

La rama `nexa-v175-personality-modes` conserva la primera integración de las nueve personalidades. Esta rama v176 se creó a partir de ella y no modifica v175.
