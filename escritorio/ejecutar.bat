@echo off
echo ========================================
echo   Sistema de Gestión de Farmacia
echo ========================================
echo.
echo Iniciando aplicación...
echo.
echo NOTA: La aplicación se ejecutará en segundo plano
echo Una vez iniciada, podrás acceder a:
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
start /B mvn spring-boot:run -Dspring-boot.run.profiles=dev
echo.
echo Aplicación iniciada en segundo plano.
echo Espera unos segundos y luego abre http://localhost:8080
echo.
pause

