# StorageGo - Sistema CRUD de Almacén de Mercancías

Una aplicación web completa para la gestión de almacenes de mercancías con autenticación JWT, notificaciones en tiempo real, generación de reportes PDF y arquitectura por capas con principios SOLID.

## 🚀 Características Principales

### 1. **Autenticación y Autorización**
- Login y registro de usuarios con JWT
- Dos roles: **ADMIN** y **USER** con permisos diferenciados
- Dashboards separados según el rol del usuario
- Gestión de usuarios (baneo, activación/desactivación)

### 2. **Gestión de Productos e Inventario**
- CRUD completo de productos
- Categorías de productos
- Búsqueda y filtros avanzados (precio, cantidad, categoría)
- Visualización de stock bajo
- Aumento y reducción de stock con auditoría

### 3. **Sistema de Notificaciones**
- Notificaciones automáticas para:
  - Productos agregados/removidos
  - Stock bajo
  - Movimientos de inventario
  - Usuarios registrados/baneados
- Marcado como leído/no leído
- Gestión de notificaciones por usuario

### 4. **Auditoría y Movimientos de Inventario**
- Registro automático de todas las operaciones
- Tipos de movimientos: ENTRADA, SALIDA, AJUSTE, DEVOLUCIÓN
- Trazabilidad completa (usuario, producto, fecha, cantidad)
- Reportes de movimientos por período

### 5. **Generación de Reportes en PDF**
- Reporte de movimientos completo
- Reporte por producto
- Reporte de inventario actual
- Reporte de stock bajo
- Reporte de usuarios registrados
- Reporte de actividad de usuario
- Reporte por tipo de movimiento

### 6. **Arquitectura y Calidad**
- ✅ Arquitectura por capas (Controller → Service → Repository)
- ✅ Manejo global centralizado de excepciones
- ✅ Principios SOLID aplicados
- ✅ Clean Code
- ✅ DTOs para transferencia de datos
- ✅ Paginación en listados
- ✅ Logging completo con SLF4J

## 🏗️ Arquitectura de Paquetes

```
com/parallex/storagego/
├── controller/              # Controladores REST
│   ├── AuthController
│   ├── UserController
│   ├── ProductController
│   ├── CategoryController
│   ├── NotificationController
│   ├── InventoryMovementController
│   └── ReportController
├── service/                # Interfaces de servicios
│   └── impl/              # Implementaciones
│       ├── AuthServiceImpl
│       ├── UserServiceImpl
│       ├── ProductServiceImpl
│       ├── CategoryServiceImpl
│       ├── NotificationServiceImpl
│       ├── InventoryMovementServiceImpl
│       └── ReportServiceImpl
├── repository/            # Data Access Layer (JPA)
├── entity/               # Entidades JPA
│   └── enums/
├── dto/                  # Data Transfer Objects
├── exception/            # Excepciones personalizadas
├── handler/              # Manejador global de errores
├── security/             # JWT y configuración de seguridad
│   ├── JwtTokenProvider
│   ├── CustomUserDetailsService
│   └── JwtAuthenticationFilter
└── config/               # Configuraciones
    └── SecurityConfig
```

## 📋 Endpoints Principales

### Autenticación
- `POST /api/auth/registro` - Registrar nuevo usuario
- `POST /api/auth/login` - Login de usuario
- `GET /api/auth/validar-token` - Validar token JWT

### Usuarios (ADMIN)
- `GET /api/usuarios` - Listar todos los usuarios
- `GET /api/usuarios/{id}` - Obtener usuario por ID
- `GET /api/usuarios/buscar?searchTerm=...` - Buscar usuarios
- `PUT /api/usuarios/{id}` - Actualizar usuario
- `POST /api/usuarios/{id}/banear` - Banear usuario
- `POST /api/usuarios/{id}/desbanear` - Desbanear usuario

### Productos
- `GET /api/productos` - Listar productos activos
- `GET /api/productos/{id}` - Obtener producto
- `GET /api/productos/buscar?searchTerm=...` - Buscar productos
- `GET /api/productos/categoria/{categoryId}` - Productos por categoría
- `GET /api/productos/precio?minPrice=...&maxPrice=...` - Filtro por precio
- `GET /api/productos/stock-bajo` - Productos con stock bajo
- `POST /api/productos` - Crear producto (ADMIN)
- `PUT /api/productos/{id}` - Actualizar producto (ADMIN)
- `DELETE /api/productos/{id}` - Desactivar producto (ADMIN)
- `POST /api/productos/{id}/aumentar-stock` - Aumentar stock
- `POST /api/productos/{id}/reducir-stock` - Reducir stock

### Categorías
- `GET /api/categorias` - Listar categorías
- `POST /api/categorias` - Crear categoría (ADMIN)
- `PUT /api/categorias/{id}` - Actualizar categoría (ADMIN)
- `DELETE /api/categorias/{id}` - Eliminar categoría (ADMIN)

### Movimientos de Inventario
- `GET /api/movimientos` - Listar movimientos
- `GET /api/movimientos/{id}` - Obtener movimiento
- `GET /api/movimientos/producto/{productId}` - Movimientos de producto
- `GET /api/movimientos/usuario/{userId}` - Movimientos de usuario
- `POST /api/movimientos/entrada` - Registrar entrada
- `POST /api/movimientos/salida` - Registrar salida
- `POST /api/movimientos/ajuste` - Ajuste de inventario (ADMIN)
- `POST /api/movimientos/devolucion` - Registrar devolución

### Notificaciones
- `GET /api/notificaciones/usuario/{userId}` - Notificaciones de usuario
- `GET /api/notificaciones/usuario/{userId}/no-leidas` - No leídas
- `PUT /api/notificaciones/{id}/leer` - Marcar como leída
- `DELETE /api/notificaciones/{id}` - Eliminar notificación

### Reportes (ADMIN)
- `GET /api/reportes/movimientos?startDate=...&endDate=...` - Reporte de movimientos
- `GET /api/reportes/inventario` - Reporte de inventario
- `GET /api/reportes/stock-bajo` - Reporte de stock bajo
- `GET /api/reportes/usuarios` - Reporte de usuarios
- `GET /api/reportes/usuario/{userId}` - Actividad de usuario

## 🔐 Autenticación JWT

Todos los endpoints protegidos requieren un token JWT en el header `Authorization`:

```
Authorization: Bearer <token>
```

El token se obtiene después del login y contiene información del usuario.

## 🗄️ Entidades de Base de Datos

### User
- Información de usuario (nombre, email, teléfono, dirección)
- Rol (ADMIN, USER)
- Estados (activo, baneado)

### Product
- Información del producto (nombre, descripción, precio)
- Stock actual y mínimo
- SKU único
- Categoría
- Estado (activo/inactivo)

### Category
- Nombre único
- Descripción

### InventoryMovement
- Tipo de movimiento (ENTRADA, SALIDA, AJUSTE, DEVOLUCIÓN)
- Producto y cantidad
- Usuario que realizó la operación
- Fecha y descripción

### Notification
- Tipo (PRODUCT_ADDED, STOCK_LOW, etc.)
- Mensaje y detalles
- Estado (leído/no leído)

## 🔧 Configuración

### application.properties
```properties
spring.application.name=storagego
server.port=8080

# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/storagego_db
spring.datasource.username=postgres
spring.datasource.password=password

# JWT
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidationPurposesOnly12345678901234567890
jwt.expiration=86400000

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
```

## 📦 Dependencias Principales

- **Spring Boot 4.0.5**
- **Spring Security** - Autenticación y autorización
- **Spring Data JPA** - ORM
- **PostgreSQL** - Base de datos
- **JWT (jjwt 0.12.3)** - Tokens JWT
- **iText 8.0.1** - Generación PDF
- **Lombok** - Reducir boilerplate
- **Swagger/OpenAPI** - Documentación API

## 🚀 Inicio Rápido

### 1. Requisitos
- Java 25+
- PostgreSQL
- Maven

### 2. Configurar base de datos
```sql
CREATE DATABASE storagego_db;
```

### 3. Clonar y compilar
```bash
git clone <repository>
cd storagego
mvn clean install
```

### 4. Ejecutar aplicación
```bash
mvn spring-boot:run
```

### 5. Acceder a Swagger
```
http://localhost:8080/swagger-ui.html
```

## 📝 Ejemplo de Uso

### 1. Registrar usuario
```bash
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan Pérez",
    "email": "juan@example.com",
    "password": "password123",
    "passwordConfirmation": "password123",
    "telefonoContacto": "+1234567890",
    "direccion": "Calle 123"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "juan@example.com",
    "password": "password123"
  }'
```

### 3. Crear categoría (ADMIN)
```bash
curl -X POST http://localhost:8080/api/categorias \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "nombre": "Electrónica",
    "descripcion": "Productos electrónicos"
  }'
```

### 4. Crear producto (ADMIN)
```bash
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "nombre": "Laptop Dell",
    "descripcion": "Laptop de alto rendimiento",
    "precio": 999.99,
    "cantidad": 50,
    "cantidadMinima": 10,
    "sku": "DELL-001",
    "categoriaId": 1
  }'
```

### 5. Registrar entrada de stock
```bash
curl -X POST "http://localhost:8080/api/movimientos/entrada?productoId=1&usuarioId=1&cantidad=20&descripcion=Compra a proveedor" \
  -H "Authorization: Bearer <token>"
```

## 🛠️ Manejo de Errores

La aplicación maneja centralizado todos los errores con respuestas consistentes:

```json
{
  "success": false,
  "message": "Error descripción",
  "errorCode": "ERROR_CODE",
  "timestamp": 1645123456789
}
```

Los códigos de error incluyen:
- `RESOURCE_NOT_FOUND` - 404
- `VALIDATION_ERROR` - 400
- `UNAUTHORIZED` - 401
- `ACCESS_DENIED` - 403
- `INSUFFICIENT_STOCK` - 409
- `INTERNAL_SERVER_ERROR` - 500

## 📊 Respuestas Exitosas

```json
{
  "success": true,
  "message": "Operación exitosa",
  "data": {...},
  "timestamp": 1645123456789
}
```

## 🔍 Logging

La aplicación usa SLF4J para logging en todos los niveles:
- DEBUG: Información detallada
- INFO: Eventos importantes
- WARN: Advertencias
- ERROR: Errores

## 📄 Licencia

Este proyecto es propiedad de StorageGo.

## 👨‍💻 Autor

Desarrollado como una solución empresarial completa para gestión de almacenes.

---

**Versión:** 1.0.0  
**Última actualización:** 2026

