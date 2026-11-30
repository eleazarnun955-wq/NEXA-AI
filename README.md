# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

## v40 — paquete independiente y mejoras integradas

Esta rama prepara una versión Android independiente (applicationId com.eleazarcompany.nexaai.v40, versionCode 40), sin reemplazar v37 ni v38.

### Áreas de trabajo integradas

- **Rapidez:** saludos comunes resueltos sin invocar el modelo generativo; respuestas del modelo local con transmisión progresiva de texto.
- **Activación por nombre:** servicio opt-in en primer plano, nombre/apodo del perfil y reconocimiento configurado en español de México.
- **Cerebro local:** motor LiteRT-LM compartido entre chat y servicio de voz, con modelo Qwen3 0.6B descargado fuera del APK.
- **Estabilidad:** ciclo de vida del motor compartido protegido frente a liberaciones concurrentes; reintentos de escucha con espera progresiva.
- **Perfil:** nombre, apodo, apariencia y conversación guardados localmente.

- **Continuidad:** chat y voz incorporan contexto reciente local; el botón de papelera permite borrar historial y contexto guardados en el dispositivo.\n\n### Límites y pruebas pendientes

- La API de reconocimiento depende del proveedor instalado. La preferencia offline no garantiza que el proveedor pueda reconocer voz sin internet ni escuchar indefinidamente.
- La detección del nombre no es identificación biométrica del hablante. El reconocimiento del propietario requiere un modelo dedicado, inscripción voluntaria y pruebas de falsos positivos/negativos; no se anuncia como función terminada.
- Android puede detener el servicio por ahorro de batería, restricciones del fabricante o detención forzada. Para iniciar la escucha, el usuario debe abrir NEXA y activarla conscientemente.
- La versión debe probarse en el teléfono real para medir tiempos, consumo y estabilidad antes de considerarla lista.

## Build

GitHub Actions compila el APK debug y publica un artefacto descargable al ejecutar el flujo.
