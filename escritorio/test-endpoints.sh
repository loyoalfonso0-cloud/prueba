#!/bin/bash

echo "=== Verificando que el proyecto Spring Boot esté ejecutándose ==="

# Esperar un poco para que la aplicación se inicie
sleep 10

echo "Probando endpoint de tasa de cambio..."
curl -s http://localhost:8080/api/tasa || echo "Error: No se pudo conectar al servidor"

echo ""
echo "Probando endpoint de medicamentos..."
curl -s http://localhost:8080/api/medicamentos || echo "Error: No se pudo conectar al servidor"

echo ""
echo "Probando autenticación..."
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' || echo "Error: No se pudo conectar al servidor"

echo ""
echo "=== Verificación completada ==="
