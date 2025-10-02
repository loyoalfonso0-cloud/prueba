@echo off
echo ========================================
echo   Sistema de Gestión de Farmacia
echo ========================================
echo.
echo Iniciando aplicación Spring Boot...
echo.
echo La aplicación estará disponible en:
echo - Interfaz Web: http://localhost:8080
echo - Consola H2: http://localhost:8080/h2-console
echo.
echo Usuarios disponibles:
echo - Admin: admin / admin123
echo - Cajero: cajero / caja123
echo.
echo Presiona cualquier tecla para continuar...
pause > nul
echo.
echo Ejecutando aplicación...
mvn spring-boot:run
pause
