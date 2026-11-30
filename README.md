# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

## v36 — prioridad de voz manos libres

Esta rama prepara una versión Android independiente (applicationId `com.eleazarcompany.nexaai.v36`, versionCode 36) y agrega la primera infraestructura opt-in de activación por voz:

- Servicio en primer plano con tipo de micrófono y notificación persistente.
- Permisos explícitos de micrófono y servicio de micrófono para Android moderno.
- Detección del nombre/apodo guardado en el perfil, con idioma español de México.
- Respuesta hablada breve al detectar el nombre.
- El usuario debe iniciar la escucha desde la app abierta y puede detenerla; Android no permite iniciar libremente un servicio de micrófono desde segundo plano en todos los casos.

## Limitaciones que requieren trabajo y pruebas

- La API de reconocimiento de voz depende del proveedor instalado en el teléfono. Aunque se solicita preferencia offline, el proveedor puede requerir internet y no garantiza escucha continua.
- La detección de nombre no equivale a identificación biométrica del propietario. El registro/verificación local de hablante requiere un modelo dedicado y pruebas de falsos positivos/negativos; no se debe presentar como terminado.
- La respuesta conversacional completa mientras la interfaz está cerrada requiere mover el motor local de IA a un componente de servicio/proceso y probar memoria, consumo y ciclo de vida. En esta etapa se confirma la palabra de activación y se responde “Aquí estoy. Te escucho.”
- No funciona después de forzar la detención de la app desde Ajustes; el usuario debe volver a abrirla y activar la escucha.

## Build

GitHub Actions builds a debug APK on pushes and manual runs. See Actions artifacts.
