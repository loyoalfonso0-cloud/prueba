@echo off
echo ========================================
echo   Sistema de Gestión de Farmacia
echo ========================================
echo.
echo Paso 1: Verificando Java...
java -version
echo.
echo Paso 2: Compilando proyecto...
call mvn clean compile -q
echo.
echo Paso 3: Ejecutando aplicación...
echo La aplicación se iniciará en http://localhost:8080
echo.
call mvn exec:java -Dexec.mainClass="com.de.escritorio.escritorio.EscritorioApplication" -Dexec.args="--spring.profiles.active=dev"
echo.
echo Aplicación terminada.
pause

