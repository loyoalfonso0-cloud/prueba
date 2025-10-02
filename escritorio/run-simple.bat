@echo off
echo ========================================
echo   Sistema de Gestión de Farmacia
echo ========================================
echo.
echo Verificando Java...
java -version
echo.
echo Compilando con Maven...
call mvn clean compile -q
echo.
echo Ejecutando aplicación...
call mvn exec:java -Dexec.mainClass="com.de.escritorio.escritorio.EscritorioApplication" -Dexec.args="--spring.profiles.active=dev" -q
pause

