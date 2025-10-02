@echo off
echo Iniciando Sistema de Gestion de Farmacia...
echo.

cd /d "%~dp0"

echo Compilando aplicacion...
call mvn clean compile -q

if %ERRORLEVEL% neq 0 (
    echo Error al compilar la aplicacion
    pause
    exit /b 1
)

echo.
echo Ejecutando aplicacion...
echo La aplicacion estara disponible en: http://localhost:8080/api
echo Consola H2: http://localhost:8080/api/h2-console
echo.
echo Presiona Ctrl+C para detener la aplicacion
echo.

call mvn org.springframework.boot:spring-boot-maven-plugin:run

pause
