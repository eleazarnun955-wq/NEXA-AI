# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

## v43 — comandos naturales con activación por nombre

Paquete Android independiente: `com.eleazarcompany.nexaai.v43` (versionCode 43). Se instala junto con las versiones anteriores.

### Cambios de esta versión
- Si dices «NEXA, [tu pregunta]» en una sola frase, NEXA conserva y procesa la pregunta en lugar de pedirte que la repitas.
- La interfaz recibe estados más útiles cuando el proveedor de reconocimiento está listo o está reintentando.
- Se conserva el cerebro local LiteRT-LM, el historial de voz local y las respuestas rápidas a saludos.
- El APK no incluye el modelo de IA; se descarga por separado desde la app.

### Límites transparentes
- La activación depende del servicio de reconocimiento instalado en Android y de sus capacidades de idioma/sin conexión.
- Android y el fabricante pueden limitar el micrófono en segundo plano; inicia la escucha desde la app abierta y mantenla con su notificación visible.
- La identificación biométrica del hablante todavía requiere un modelo dedicado, enrolamiento voluntario y pruebas específicas; no se anuncia como incluida.

## Compilación
GitHub Actions compila y publica el APK independiente de depuración.
