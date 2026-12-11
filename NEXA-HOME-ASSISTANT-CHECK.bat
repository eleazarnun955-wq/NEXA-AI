@echo off
setlocal
title NEXA AI - Diagnostico Home Assistant
set "REPORT=%USERPROFILE%\Desktop\NEXA-HomeAssistant-diagnostico.txt"

echo NEXA AI - comprobacion segura del equipo
echo Este proceso NO instala software ni modifica Windows.
echo.

powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\Check-NexaHomeAssistantHost.ps1" > "%REPORT%" 2>&1
set "RESULT=%ERRORLEVEL%"

type "%REPORT%"
echo.
echo Informe guardado en: "%REPORT%"
if "%RESULT%"=="0" (
  echo El equipo puede pasar a una evaluacion adicional. Esto NO inicia una instalacion.
) else if "%RESULT%"=="2" (
  echo BLOQUEADO: no se instalara ninguna maquina virtual.
) else (
  echo REVISION NECESARIA: no se instalara nada automaticamente.
)
echo.
pause
exit /b %RESULT%
