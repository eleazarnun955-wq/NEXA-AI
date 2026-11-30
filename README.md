# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

## v38 — estabilidad, velocidad y voz manos libres

Esta rama contiene una versión Android independiente (applicationId `com.eleazarcompany.nexaai.v38`, versionCode 38) y agrega la primera infraestructura opt-in de activación por voz:

- Servicio en primer plano con tipo de micrófono y notificación persistente.
- Permisos explícitos de micrófono y servicio de micrófono para Android moderno.
- Detección del nombre/apodo guardado en el perfil, con idioma español de México.
- Respuestas rápidas locales para saludos comunes, sin invocar el modelo generativo.
- Motor LiteRT-LM con modelo Qwen3 0.6B descargado fuera del APK y respuestas progresivas en el chat.
- Perfil personalizable (nombre, apodo y apariencia) y conversación persistida localmente.
- Respuesta hablada breve al detectar el nombre.
- El usuario debe iniciar la escucha desde la app abierta y puede detenerla; Android no permite iniciar libremente un servicio de micrófono desde segundo plano en todos los casos.

## Pendientes de validación y siguientes mejoras

- La API de reconocimiento de voz depende del proveedor instalado en el teléfono. Aunque se solicita preferencia offline, el proveedor puede requerir internet y no garantiza escucha continua.
- La detección de nombre no equivale a identificación biométrica del propietario. El registro/verificación local de hablante requiere un modelo dedicado y pruebas de falsos positivos/negativos; no se debe presentar como terminado.
- La respuesta conversacional completa mientras la interfaz está cerrada aún no está terminada: el servicio de voz actual confirma la activación y responde “Aquí estoy. Te escucho.”. Integrar conversación completa en segundo plano requiere mover el motor local de IA a un componente de servicio y probar memoria, consumo y ciclo de vida.
- No funciona después de forzar la detención de la app desde Ajustes; el usuario debe volver a abrirla y activar la escucha.

## Build

GitHub Actions builds a debug APK on pushes and manual runs. See Actions artifacts.
