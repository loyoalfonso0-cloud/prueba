@echo off
echo === Probando endpoints del sistema de farmacia ===
echo.

echo 1. Probando endpoint de tasa (deberia ser publico)...
curl -s http://localhost:8080/api/tasa
echo.
echo.

echo 2. Probando endpoint de medicamentos (deberia ser publico)...
curl -s http://localhost:8080/api/medicamentos
echo.
echo.

echo 3. Probando login de administrador...
curl -s -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
echo.
echo.

echo 4. Probando login de cajero...
curl -s -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"cajero\",\"password\":\"caja123\"}"
echo.
echo.

echo === Pruebas completadas ===
pause

