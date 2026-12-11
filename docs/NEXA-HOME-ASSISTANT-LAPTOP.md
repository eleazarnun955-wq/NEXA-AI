# NEXA AI v173 — preparación segura de Home Assistant en la laptop

## Objetivo
Preparar una instalación de Home Assistant que pueda convivir con Windows y con el servidor SEBAS PLAY Fixed 2. No se debe reemplazar Windows, cambiar la configuración del módem, detener SEBAS PLAY ni modificar sus archivos.

## Estado actual
NEXA v172 ya incluye el cliente Android de Home Assistant: guarda la URL y el token cifrados con Android Keystore, prueba la conexión, consulta entidades y envía órdenes compatibles. La laptop anfitriona todavía no está instalada ni validada.

## Por qué primero se diagnostica
La instalación oficial de Home Assistant OS en Windows requiere una máquina virtual compatible. La laptop reportada usa un Intel Pentium P6100, Windows de 32 bits y 4 GB de RAM, y además ejecuta SEBAS PLAY. El P6100 no ofrece Intel VT-x según las fichas técnicas consultadas; sin virtualización de hardware no puede arrancar la VM x86-64 que Home Assistant necesita. Además, 4 GB compartidos con Windows y SEBAS PLAY no dejan margen seguro para asignar los 2 GB y 2 vCPU mínimos de Home Assistant. El diagnóstico debe comprobar las extensiones reales de virtualización; la arquitectura de Windows por sí sola no se toma como prueba de incompatibilidad.

## Experiencia que debe tener el usuario
El objetivo es una instalación automática de un solo inicio, no pedir al usuario que copie comandos ni configure servicios a mano:
1. El usuario abre en Windows el instalador compañero de NEXA y acepta el aviso/permisos que Windows solicite.
2. El instalador realiza internamente un diagnóstico de solo lectura antes de descargar o instalar componentes.
3. Si el equipo no es compatible o no tiene recursos suficientes, el instalador se detiene sin cambiar nada y explica el motivo.
4. Solo si cumple los requisitos, muestra un resumen claro de los cambios y solicita aprobación explícita.
5. Después de aprobar, prepara Home Assistant OS en una VM aislada, configura el inicio automático y registra el agente local de NEXA.
6. NEXA se empareja por la LAN. Los tokens se generan o introducen localmente y se guardan de forma segura; nunca se escriben en el repositorio ni se envían por el chat.

El script `tools/Check-NexaHomeAssistantHost.ps1` es actualmente una herramienta interna de desarrollo y validación. **No se le debe pedir al usuario que abra PowerShell ni copie comandos.** La futura aplicación de instalación debe ejecutarlo de forma automática y mostrar el resultado en una interfaz sencilla.

## Reglas de seguridad
- No instalar Home Assistant OS directamente sobre el disco interno de Windows.
- No cambiar Fixed 2, el puerto 8787 ni la conexión Android↔laptop de SEBAS PLAY.
- No detener, reiniciar, reemplazar, reconfigurar ni mover el servicio SEBAS PLAY Windows Media Server ni sus archivos.
- No abrir puertos del módem ni publicar Home Assistant en Internet.
- No instalar controladores, hipervisores, servicios persistentes ni reglas de firewall sin mostrar primero el cambio y obtener aprobación.
- Una app Android no puede instalar silenciosamente un servicio privilegiado en Windows por Wi-Fi; se requiere abrir el instalador en Windows y aceptar sus permisos una vez.
- Si el procesador carece de VT-x/AMD-V o las extensiones no están habilitadas, no se intentará crear una VM.
- Con 4 GB de RAM y SEBAS PLAY en ejecución, no se intentará forzar una VM; el equipo debe conservar recursos para Windows y el servidor multimedia.
- Si el diagnóstico bloquea el equipo, se conserva la laptop intacta y se propone una arquitectura alternativa compatible; no se sustituye Windows ni se arriesga SEBAS PLAY.

## Diagnóstico de solo lectura
El preflight consulta Windows, arquitectura de CPU, RAM, virtualización, espacio libre y escucha en los puertos 8787 y 8123. No instala ni modifica nada. La arquitectura de Windows se informa, pero el bloqueo decisivo de la VM es la disponibilidad real de virtualización de hardware y los recursos del equipo. La validación automatizada del repositorio comprueba la sintaxis PowerShell y reglas para impedir operaciones destructivas conocidas.

## Estado de esta rama
La rama contiene el diagnóstico de solo lectura, la especificación de instalación automática y un flujo de CI que valida el script. Se corrigió una suposición: Windows de 32 bits no basta por sí solo para declarar incompatible el host; se debe comprobar VT-x/AMD-V. Para el Pentium P6100 reportado, las fuentes técnicas consultadas indican que no dispone de VT-x, por lo que se espera que el diagnóstico bloquee la VM. Todavía no contiene un instalador Windows empaquetado, un agente residente ni una VM instalada; tampoco existe una APK v173 compilada. No se ha ejecutado nada en la laptop del usuario.
