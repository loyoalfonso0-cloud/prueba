@echo off
echo ========================================
echo   Sistema de Gestión de Farmacia
echo ========================================
echo.
echo Iniciando aplicación con Maven...
echo.

mvn spring-boot:run -Dspring-boot.run.profiles=dev

pause
