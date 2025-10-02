@echo off
echo ========================================
echo   Sistema de Gestión de Farmacia
echo ========================================
echo.
echo Compilando proyecto...
mvn clean package -DskipTests
echo.
echo Ejecutando aplicación...
java -jar target/escritorio-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
pause

