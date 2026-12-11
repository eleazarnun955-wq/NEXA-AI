# NEXA AI v173 — preparación segura de Home Assistant en la laptop

## Objetivo
Preparar una instalación de Home Assistant que pueda convivir con Windows y con el servidor SEBAS PLAY Fixed 2. No se debe reemplazar Windows, cambiar la configuración del módem, detener SEBAS PLAY ni modificar sus archivos.

## Estado actual
NEXA v172 ya incluye el cliente Android de Home Assistant: guarda la URL y el token cifrados con Android Keystore, prueba la conexión, consulta entidades y envía órdenes compatibles. La laptop anfitriona todavía no está instalada ni validada.

## Por qué primero se diagnostica
La instalación oficial de Home Assistant en Windows se ejecuta dentro de una máquina virtual. La documentación oficial indica un mínimo de 2 GB de RAM y 2 vCPU para la VM, además de firmware UEFI y una plataforma de virtualización compatible. Con una laptop de 4 GB que también ejecuta SEBAS PLAY, asignar esos recursos podría perjudicar Windows y el servidor multimedia. Si Windows es de 32 bits, no debemos intentar la VM oficial de 64 bits en ese entorno.

## Diagnóstico de solo lectura
1. Descarga `tools/Check-NexaHomeAssistantHost.ps1`.
2. En Windows, abre PowerShell. No cierres ni detengas SEBAS PLAY.
3. Ejecuta el archivo desde su carpeta con:
   `powershell -ExecutionPolicy Bypass -File .\Check-NexaHomeAssistantHost.ps1`
4. Copia el resultado completo. El script solo consulta Windows, RAM, CPU, virtualización, espacio libre y los puertos 8787/8123. No instala ni cambia nada.

## Reglas de seguridad
- No instalar Home Assistant OS directamente sobre el disco interno de Windows.
- No cambiar Fixed 2, el puerto 8787 ni la conexión Android↔laptop de SEBAS PLAY.
- No abrir puertos del módem ni publicar Home Assistant en Internet.
- No compartir el token de Home Assistant; NEXA lo almacena cifrado en el teléfono.
- No iniciar una VM hasta revisar el diagnóstico y confirmar que Windows y SEBAS PLAY conservarán recursos suficientes.

## Siguiente paso
Con el diagnóstico se decide si la laptop admite una VM sin comprometer SEBAS PLAY. Si no es viable, se mantiene la laptop intacta y se elige otra arquitectura compatible antes de instalar nada.


## Instalación automática: diseño obligatorio

La meta de producto es un instalador Windows de un solo inicio, no pedir al usuario que copie comandos ni configure servicios a mano. El flujo previsto es:

1. El usuario descarga y abre el instalador compañero de NEXA en Windows; Windows muestra el permiso/aviso correspondiente y el usuario lo autoriza.
2. El instalador ejecuta el preflight local antes de descargar o instalar componentes.
3. Solo si el host cumple los requisitos de virtualización de 64 bits, memoria, CPU y almacenamiento, presenta un resumen de cambios y pide confirmación explícita.
4. Tras esa confirmación, el instalador prepara Home Assistant OS en una VM aislada, configura el inicio automático y registra el agente local de NEXA.
5. NEXA se empareja por la LAN con el agente y con Home Assistant. Los tokens se generan o introducen en el equipo local; nunca se escriben en el repositorio ni se envían por el chat.

### Límites no negociables

- Una app Android no puede instalar silenciosamente un servicio privilegiado en Windows por Wi-Fi. Se requiere abrir el instalador en Windows y aceptar sus permisos una vez.
- El instalador no puede saltarse las limitaciones de arquitectura del sistema anfitrión. Windows de 32 bits es un bloqueo para el despliegue oficial de Home Assistant OS en VM.
- Con 4 GB de RAM y SEBAS PLAY ejecutándose, no se intentará forzar una VM aunque algún componente parezca instalarse.
- Nunca se detendrá, reemplazará, reconfigurará ni moverá el servicio SEBAS PLAY Fixed 2; el puerto 8787 queda reservado e intacto.
- No se instalarán controladores, hipervisores, servicios persistentes ni reglas de firewall sin mostrar primero el cambio y obtener aprobación.
- No se abrirán puertos del módem ni se expondrá Home Assistant a Internet.

### Estado de esta rama

La rama contiene el diagnóstico de solo lectura y esta especificación. Todavía no contiene un instalador Windows empaquetado, un agente residente ni una VM instalada; tampoco existe una APK v173 compilada. El preflight se está afinando para que informe correctamente la arquitectura real de la CPU, distinta de la arquitectura de Windows.
