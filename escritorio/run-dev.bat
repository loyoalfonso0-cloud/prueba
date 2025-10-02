@echo off
echo Iniciando Sistema de Farmacia...
echo.
echo Ejecutando con perfil de desarrollo (H2 en memoria)...
echo.

gradlew.bat bootRun --args="--spring.profiles.active=dev" --no-daemon

pause

