# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

## v44 — reconocimiento local preferente y conversación continua

Paquete Android independiente: `com.eleazarcompany.nexaai.v44` (versionCode 44), con etiqueta visible NEXA AI v44.

### Mejoras
- Prefiere el reconocedor integrado en el dispositivo cuando Android 12 o posterior informa que está disponible.
- Si no existe reconocedor local, usa el proveedor de voz del sistema y solicita procesamiento sin conexión cuando el proveedor lo admita.
- Ajusta los silencios de entrada para reducir pausas excesivas, sujeto al soporte del proveedor.
- Después de responder, NEXA queda lista para escuchar una pregunta de seguimiento sin exigir repetir su nombre. La escucha se detiene desde el control de la aplicación.
- Conserva el procesamiento rápido de saludos, el historial local y el cerebro LiteRT-LM.

### Límites
- La disponibilidad y calidad del reconocimiento local dependen del motor de voz instalado y del paquete de idioma español descargado.
- La identificación biométrica del hablante aún no se incluye: requiere un modelo dedicado, inscripción voluntaria y pruebas de seguridad y precisión.
- Android puede limitar el micrófono en segundo plano. El usuario debe iniciar la escucha desde la aplicación y mantener visible su notificación.

## Compilación
GitHub Actions compila y publica el APK independiente de depuración.
