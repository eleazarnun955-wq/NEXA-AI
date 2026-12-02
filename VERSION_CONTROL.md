# Control de versiones de NEXA AI

## Versión activa en esta rama

- Versión de producto: **NEXA AI v122**
- Paquete Android: `com.eleazarcompany.nexaai.v122`
- `versionCode`: `121`
- `versionName`: `1.0.0-v122`
- APK de CI: `NEXA-AI-v122-50-fichas.apk`
- Rama: `nexa-v122-50-knowledge-cards-versioned-apk`
- Base funcional: `nexa-v120-four-track-knowledge-wakefix`

## Regla obligatoria para cada entrega

1. Incrementar el número de versión en el nombre del APK, `applicationId`, `versionCode` y `versionName`.
2. Mantener cada `applicationId` nuevo para que las versiones de prueba puedan instalarse en paralelo sin reemplazar las anteriores.
3. Nombrar el artefacto de compilación `NEXA-AI-vNNN-<resumen>.apk`.
4. Ejecutar pruebas JVM y compilar el APK.
5. Verificar con Android build tools el paquete y los números de versión del APK resultante.
6. No anunciar un APK como listo si la compilación, las pruebas o la verificación del paquete fallan.
7. Las pruebas automatizadas no sustituyen la instalación y prueba física en el teléfono.

## Importante

El número de la versión del repositorio identifica el APK compilado desde esa rama. No demuestra qué versión está instalada actualmente en un teléfono; eso debe comprobarse en la información de la aplicación del dispositivo.

## Registro de v122

La biblioteca incorpora 50 fichas nuevas verificadas por prueba unitaria. La compilación de entrega debe ejecutarse sobre el último commit de esta rama, no sobre una ejecución anterior cancelada.


## Registro de v122

La biblioteca médica inicial incorpora 44 fichas educativas en 20 áreas, con límites explícitos para diagnóstico, prescripción y urgencias. Esta versión es acumulativa respecto de v121.


## Registro de v123

Versión acumulativa e independiente de v122. Añade 55 fichas médicas educativas y una respuesta preventiva prioritaria para síntomas que pueden indicar emergencias. Incluye pruebas automáticas de contenido y de escalamiento; no sustituye validación clínica ni pruebas físicas.
