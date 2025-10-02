# Sistema de Gestión de Farmacia - Escritorio

Sistema profesional de gestión de farmacia desarrollado con Spring Boot, que incluye gestión de inventario, ventas, usuarios y reportes avanzados.

## 🚀 Características Principales

### Gestión de Inventario
- ✅ Control de stock en tiempo real
- ✅ Gestión de medicamentos y proveedores
- ✅ Alertas de stock bajo
- ✅ Validaciones de inventario automáticas

### Sistema de Ventas
- ✅ Facturación completa con múltiples métodos de pago
- ✅ Cálculo automático de totales y conversiones
- ✅ Control de stock durante las ventas
- ✅ Historial de transacciones

### Gestión de Usuarios
- ✅ Autenticación JWT segura
- ✅ Roles y permisos
- ✅ Encriptación de contraseñas
- ✅ Validaciones robustas

### Reportes y Estadísticas
- ✅ Dashboard ejecutivo
- ✅ Reportes de ventas por período
- ✅ Estadísticas de crecimiento
- ✅ Análisis por método de pago

### Auditoría y Logging
- ✅ Logging profesional con Logback
- ✅ Auditoría de operaciones críticas
- ✅ Logs de seguridad
- ✅ Rotación automática de archivos

## 🛠️ Tecnologías Utilizadas

- **Backend**: Spring Boot 2.7.18
- **Base de Datos**: H2 (desarrollo), MySQL (producción)
- **Seguridad**: Spring Security + JWT
- **Validación**: Bean Validation
- **Logging**: Logback
- **Documentación**: Swagger/OpenAPI
- **Java**: 17+

## 📋 Prerrequisitos

- Java 17 o superior
- Maven 3.6 o superior
- MySQL 8.0+ (para producción)

## 🚀 Instalación y Configuración

### 1. Clonar el repositorio
```bash
git clone <repository-url>
cd escritorio
```

### 2. Configurar la base de datos

#### Desarrollo (H2 - In-Memory)
```properties
# Ya configurado por defecto
spring.datasource.url=jdbc:h2:mem:testdb
```

#### Producción (MySQL)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/escritorio_db
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
spring.jpa.hibernate.ddl-auto=update
```

### 3. Ejecutar la aplicación

#### Con Maven
```bash
mvn spring-boot:run
```

#### Con JAR
```bash
mvn clean package
java -jar target/escritorio-0.0.1-SNAPSHOT.jar
```

#### Con scripts incluidos
```bash
# Windows
run-maven.bat
# o
run-jar.bat

# Linux/Mac
./run-maven.sh
# o
./run-jar.sh
```

## 📚 API Endpoints

### Autenticación
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/register` - Registrar usuario

### Usuarios
- `GET /api/usuarios` - Listar usuarios
- `POST /api/usuarios` - Crear usuario
- `PUT /api/usuarios/{id}` - Actualizar usuario
- `DELETE /api/usuarios/{id}` - Eliminar usuario

### Ventas
- `GET /api/ventas` - Listar ventas
- `POST /api/ventas` - Crear venta
- `POST /api/ventas/facturar` - Facturar venta
- `GET /api/ventas/hoy` - Ventas del día
- `GET /api/ventas/rango` - Ventas por rango de fechas

### Estadísticas
- `GET /api/stats/dashboard` - Dashboard principal
- `GET /api/stats/ventas/diario` - Estadísticas diarias
- `GET /api/stats/ventas/rango` - Estadísticas por rango
- `GET /api/stats/resumen-ejecutivo` - Resumen ejecutivo

### Medicamentos
- `GET /api/medicamentos` - Listar medicamentos
- `POST /api/medicamentos` - Crear medicamento
- `PUT /api/medicamentos/{id}` - Actualizar medicamento
- `DELETE /api/medicamentos/{id}` - Eliminar medicamento

## 🔧 Configuración Avanzada

### Variables de Entorno
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=escritorio_db
export DB_USER=usuario
export DB_PASSWORD=password
export JWT_SECRET=tu_secreto_jwt_muy_seguro
```

### Logging
Los logs se guardan en la carpeta `logs/`:
- `escritorio-app.log` - Logs generales de la aplicación
- `audit.log` - Logs de auditoría
- `security.log` - Logs de seguridad
- `business.log` - Logs de operaciones de negocio
- `error.log` - Solo errores

### Monitoreo
- Health Check: `http://localhost:8080/api/actuator/health`
- Métricas: `http://localhost:8080/api/actuator/metrics`
- H2 Console: `http://localhost:8080/api/h2-console`

## 🏗️ Arquitectura

```
src/main/java/com/de/escritorio/escritorio/
├── controller/          # Controladores REST
├── service/            # Lógica de negocio
├── repository/         # Acceso a datos
├── model/             # Entidades JPA
├── dto/               # Objetos de transferencia
├── exception/         # Manejo de excepciones
├── security/          # Configuración de seguridad
├── config/            # Configuraciones
└── payload/           # DTOs de peticiones
```

## 🔒 Seguridad

- Autenticación JWT con tokens seguros
- Encriptación de contraseñas con BCrypt
- Validación de entrada en todos los endpoints
- CORS configurado para desarrollo
- Logs de seguridad para auditoría

## 📊 Características de Negocio

### Control de Stock
- Validación automática de stock antes de ventas
- Restauración de stock al cancelar ventas
- Alertas de stock bajo

### Cálculos Automáticos
- Totalización automática de ventas
- Conversión de monedas (Bs ↔ USD)
- Cálculo de cambio

### Reportes Avanzados
- Dashboard en tiempo real
- Estadísticas de crecimiento
- Análisis por método de pago
- Reportes por período

## 🧪 Testing

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar tests con cobertura
mvn test jacoco:report
```

## 📈 Monitoreo y Métricas

La aplicación incluye endpoints de monitoreo:
- Health checks
- Métricas de aplicación
- Logs estructurados
- Auditoría de operaciones

## 🚀 Despliegue

### Docker
```dockerfile
FROM openjdk:17-jre-slim
COPY target/escritorio-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Producción
1. Configurar base de datos MySQL
2. Establecer variables de entorno
3. Configurar logging para producción
4. Configurar SSL/TLS
5. Configurar backup de base de datos

## 🤝 Contribución

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📝 Licencia

Este proyecto está bajo la Licencia MIT. Ver el archivo `LICENSE` para más detalles.

## 📞 Soporte

Para soporte técnico o preguntas:
- Crear un issue en GitHub
- Contactar al equipo de desarrollo

## 🔄 Changelog

### v1.0.0
- ✅ Sistema base de gestión de farmacia
- ✅ Autenticación JWT
- ✅ Gestión de inventario
- ✅ Sistema de ventas
- ✅ Reportes y estadísticas
- ✅ Logging y auditoría profesional
- ✅ Validaciones robustas
- ✅ Manejo de excepciones
- ✅ DTOs para transferencia segura