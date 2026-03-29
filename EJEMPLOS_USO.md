## 💡 EJEMPLOS PRÁCTICOS DE USO

### **Casos de uso reales y cómo implementarlos**

---

## **1. REGISTRAR UN NUEVO USUARIO**

### **Caso de Uso: Admin quiere registrar un nuevo usuario**

```bash
# Request
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Carlos García",
    "email": "carlos@storagego.com",
    "password": "SecurePass123!",
    "passwordConfirmation": "SecurePass123!",
    "telefonoContacto": "+34912345678",
    "direccion": "Calle Principal 123, Madrid"
  }'

# Response (201 Created)
{
  "success": true,
  "message": "Usuario registrado exitosamente",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJjYXJsb3NAc3RvcmFnZWdvLmNvbSIsImlhdCI6MTcxMTk1NjM4NiwiZXhwIjoxNzEyMDQyNzg2fQ.5kL...",
    "tokenType": "Bearer",
    "usuario": {
      "id": 2,
      "nombre": "Carlos García",
      "email": "carlos@storagego.com",
      "role": "USER",
      "activo": true,
      "baneado": false,
      "telefonoContacto": "+34912345678",
      "direccion": "Calle Principal 123, Madrid",
      "fechaCreacion": "2024-03-28T10:15:30"
    }
  },
  "timestamp": 1711956386123
}
```

**¿Qué pasó internamente?**
1. AuthController validó el DTO
2. AuthService verificó que email no existe
3. AuthService hasheo la contraseña con BCrypt
4. Se guardó el usuario en la BD
5. Se generó un JWT token
6. Se creó una notificación para admins

---

## **2. CREAR UN PRODUCTO**

### **Caso de Uso: Admin quiere agregar una laptop al almacén**

```bash
# PASO 1: Primero necesitamos obtener una categoría
curl -X GET http://localhost:8080/api/categorias \
  -H "Authorization: Bearer <token_admin>"

# Response (asumimos que existe categoría con ID 1)
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "nombre": "Electrónica",
        "descripcion": "Productos electrónicos",
        "fechaCreacion": "2024-03-28T09:00:00"
      }
    ]
  }
}

# PASO 2: Crear el producto
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token_admin>" \
  -d '{
    "nombre": "Laptop Dell XPS 15",
    "descripcion": "Laptop de alto rendimiento para profesionales",
    "precio": 1299.99,
    "cantidad": 5,
    "cantidadMinima": 2,
    "sku": "DELL-XPS-15-001",
    "categoriaId": 1
  }'

# Response (201 Created)
{
  "success": true,
  "message": "Producto creado exitosamente",
  "data": {
    "id": 101,
    "nombre": "Laptop Dell XPS 15",
    "descripcion": "Laptop de alto rendimiento para profesionales",
    "precio": 1299.99,
    "cantidad": 5,
    "cantidadMinima": 2,
    "sku": "DELL-XPS-15-001",
    "activo": true,
    "categoriaId": 1,
    "categoriaNombre": "Electrónica",
    "stockBajo": false,
    "fechaCreacion": "2024-03-28T11:30:00",
    "ultimaActualizacion": "2024-03-28T11:30:00"
  }
}

# EFECTO: Se crea una notificación: 
# "Nuevo producto agregado: Laptop Dell XPS 15"
# enviada a todos los ADMIN
```

**¿Qué validaciones se ejecutan?**
- ✅ Email autenticado es ADMIN
- ✅ Nombre no está vacío
- ✅ Precio es positivo
- ✅ Categoría existe en BD
- ✅ SKU es único
- ✅ Stock inicial >= 0

---

## **3. AUMENTAR STOCK DE PRODUCTO**

### **Caso de Uso: Usuario recibe mercancía del proveedor**

```bash
# Primero listamos los productos para obtener el ID
curl -X GET "http://localhost:8080/api/productos?page=0&size=10" \
  -H "Authorization: Bearer <token>"

# Response
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 101,
        "nombre": "Laptop Dell XPS 15",
        "cantidad": 5,
        "stockBajo": false
      }
    ]
  }
}

# PASO 2: Registrar entrada de mercancía
curl -X POST "http://localhost:8080/api/movimientos/entrada?productoId=101&usuarioId=2&cantidad=10&descripcion=Compra%20al%20proveedor%20Dell%20con%20factura%20INV-2024-001" \
  -H "Authorization: Bearer <token_user>"

# Response (201 Created)
{
  "success": true,
  "message": "Entrada registrada",
  "data": {
    "id": 1001,
    "productoId": 101,
    "productoNombre": "Laptop Dell XPS 15",
    "usuarioId": 2,
    "usuarioNombre": "Carlos García",
    "tipoMovimiento": "ENTRADA",
    "cantidad": 10,
    "descripcion": "Compra al proveedor Dell con factura INV-2024-001",
    "fechaCreacion": "2024-03-28T14:20:00"
  }
}

# EFECTO AUTOMÁTICO:
# 1. Stock de producto aumentó: 5 + 10 = 15 unidades
# 2. Se creó registro en tabla INVENTORY_MOVEMENTS
# 3. Se notificó a todos los admins:
#    "Stock aumentado: Laptop Dell XPS 15 (+10 unidades)"
```

**BD actualizada:**
```sql
-- PRODUCTS
UPDATE products SET cantidad = 15, ultima_actualizacion = NOW() 
WHERE id = 101;

-- INVENTORY_MOVEMENTS
INSERT INTO inventory_movements (
  producto_id, usuario_id, tipo_movimiento, cantidad, descripcion, 
  fecha_creacion, fecha_procesamiento
) VALUES (
  101, 2, 'ENTRADA', 10, 
  'Compra al proveedor Dell con factura INV-2024-001',
  NOW(), NOW()
);

-- NOTIFICATIONS
INSERT INTO notifications (usuario_id, mensaje, tipo, leida, fecha_creacion)
SELECT id, 
  'Stock aumentado: Laptop Dell XPS 15 (+10 unidades)',
  'MOVEMENT_CREATED',
  false,
  NOW()
FROM users WHERE role = 'ADMIN' AND baneado = false;
```

---

## **4. REDUCIR STOCK (SALIDA)**

### **Caso de Uso: Usuario vende una laptop a cliente**

```bash
curl -X POST "http://localhost:8080/api/movimientos/salida?productoId=101&usuarioId=2&cantidad=1&descripcion=Venta%20a%20cliente%20empresa%20ABC" \
  -H "Authorization: Bearer <token_user>"

# Response (201 Created)
{
  "success": true,
  "message": "Salida registrada",
  "data": {
    "id": 1002,
    "productoId": 101,
    "productoNombre": "Laptop Dell XPS 15",
    "tipoMovimiento": "SALIDA",
    "cantidad": 1,
    "description": "Venta a cliente empresa ABC",
    "fechaCreacion": "2024-03-28T15:45:00"
  }
}

# EFECTO AUTOMÁTICO:
# Stock: 15 - 1 = 14 unidades
# Se registra la salida con trazabilidad completa
```

**Si intentamos sacar MÁS de lo que hay:**

```bash
curl -X POST "http://localhost:8080/api/movimientos/salida?productoId=101&usuarioId=2&cantidad=100" \
  -H "Authorization: Bearer <token_user>"

# Response (409 Conflict)
{
  "success": false,
  "message": "Stock insuficiente para Laptop Dell XPS 15. Se requieren 100 pero solo hay 14 disponibles",
  "errorCode": "INSUFFICIENT_STOCK",
  "data": {
    "requerido": 100,
    "disponible": 14
  }
}
```

---

## **5. ALERTAS DE STOCK BAJO**

### **Caso de Uso: Stock baja por debajo del mínimo**

```bash
# Continuando con el ejemplo anterior:
# Stock actual: 14, Mínimo: 2

# Si sacamos 13 unidades más:
curl -X POST "http://localhost:8080/api/movimientos/salida?productoId=101&usuarioId=2&cantidad=13" \
  -H "Authorization: Bearer <token_user>"

# Respuesta: Exitosa
# Stock actual: 14 - 13 = 1 unidad
# Mínimo: 2

# EFECTO AUTOMÁTICO:
# 1. Stock (1) < Mínimo (2) → STOCK BAJO DETECTADO
# 2. Sistema crea automáticamente 2 notificaciones:
#
#    a) MOVEMENT_CREATED
#       "Stock reducido: Laptop Dell XPS 15 (-13 unidades)"
#
#    b) STOCK_LOW
#       "⚠️ ALERTA: Stock bajo en Laptop Dell XPS 15"
#       Detalles: "Stock actual: 1, Mínimo requerido: 2"
#
# 3. Se envían a todos los ADMINS
```

**Admin verá en Swagger o cliente:**

```bash
# Ver alertas de stock bajo
curl -X GET "http://localhost:8080/api/productos/stock-bajo?page=0" \
  -H "Authorization: Bearer <token_admin>"

# Response
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 101,
        "nombre": "Laptop Dell XPS 15",
        "cantidad": 1,
        "cantidadMinima": 2,
        "stockBajo": true,
        "descripcion": "CRÍTICO: Solo queda 1 unidad"
      }
    ]
  }
}
```

---

## **6. GENERAR REPORTE DE MOVIMIENTOS**

### **Caso de Uso: Admin quiere reporte de movimientos del mes**

```bash
# Generar reporte del mes de marzo
curl -X GET "http://localhost:8080/api/reportes/movimientos?startDate=2024-03-01T00:00:00&endDate=2024-03-31T23:59:59" \
  -H "Authorization: Bearer <token_admin>" \
  --output reporte_movimientos_marzo.pdf

# Response: PDF descargado
# Headers:
# Content-Type: application/pdf
# Content-Disposition: attachment; filename="reporte_movimientos_20240328_153000.pdf"

# El PDF contiene:
# - Título: REPORTE DE MOVIMIENTOS DE INVENTARIO
# - Período: 01/03/2024 00:00 - 31/03/2024 23:59
# - Tabla con:
#   * ID Movimiento
#   * Producto
#   * Usuario
#   * Tipo (ENTRADA/SALIDA/etc)
#   * Cantidad
#   * Fecha
#   * Descripción
# - Total de movimientos
```

---

## **7. REPORTE DE INVENTARIO COMPLETO**

### **Caso de Uso: Auditoría anual de inventario**

```bash
curl -X GET "http://localhost:8080/api/reportes/inventario" \
  -H "Authorization: Bearer <token_admin>" \
  --output inventario_actual.pdf

# El PDF contiene:
# ┌──────────────────────────────────────┐
# │  REPORTE DE INVENTARIO               │
# │  Generado: 28/03/2024 16:30          │
# ├──────────────────────────────────────┤
# │ ID │ Producto │ Cant │ Min │ Precio │ Categoría │ Estado │
# ├────┼──────────┼──────┼─────┼────────┼───────────┼────────┤
# │ 101│ Laptop   │  1   │  2  │ 1299.99│Electrónica│Bajo⚠️  │
# │ 102│ Monitor  │ 15   │  5  │  299.99│Electrónica│Activo  │
# │ 103│ Mouse    │  200 │ 50  │  19.99 │Periféricos│Activo  │
# └────┴──────────┴──────┴─────┴────────┴───────────┴────────┘
```

---

## **8. BUSCAR Y FILTRAR PRODUCTOS**

### **Caso de Uso: Usuario busca laptops baratas**

```bash
# Búsqueda por término
curl -X GET "http://localhost:8080/api/productos/buscar?searchTerm=laptop&page=0&size=20" \
  -H "Authorization: Bearer <token>"

# Filtro por rango de precio
curl -X GET "http://localhost:8080/api/productos/precio?minPrice=500&maxPrice=1500&page=0" \
  -H "Authorization: Bearer <token>"

# Filtro por categoría
curl -X GET "http://localhost:8080/api/productos/categoria/1?page=0" \
  -H "Authorization: Bearer <token>"

# Combinaciones en el frontend:
# - Buscar "dell" + Categoría "Electrónica" + Precio $1000-2000
# - Filtrar por "en stock" (cantidad > 0)
# - Ordenar por nombre, precio, stock
```

---

## **9. GESTIÓN DE USUARIOS ADMIN**

### **Caso de Uso: Admin banea a usuario sospechoso**

```bash
# Ver usuarios registrados
curl -X GET "http://localhost:8080/api/usuarios?page=0" \
  -H "Authorization: Bearer <token_admin>"

# Banear usuario
curl -X POST "http://localhost:8080/api/usuarios/5/banear?razonBaneo=Múltiples%20intentos%20de%20fraude%20detectados" \
  -H "Authorization: Bearer <token_admin>"

# Response
{
  "success": true,
  "message": "Usuario baneado",
  "data": {
    "id": 5,
    "nombre": "Usuario Sospechoso",
    "email": "sospechoso@example.com",
    "baneado": true,
    "razonBaneo": "Múltiples intentos de fraude detectados",
    "activo": false
  }
}

# EFECTO AUTOMÁTICO:
# 1. Usuario no puede hacer login (CustomUserDetailsService lo rechaza)
# 2. Si intenta usar token antiguo, será rechazado
# 3. Los admins reciben notificación:
#    "Usuario baneado: Usuario Sospechoso"
#    "Razón: Múltiples intentos de fraude detectados"
```

**Si el usuario sospechoso intenta hacer login:**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "sospechoso@example.com", "password": "password"}'

# Response (401 Unauthorized)
{
  "success": false,
  "message": "El usuario ha sido baneado",
  "errorCode": "AUTHENTICATION_ERROR"
}
```

---

## **10. NOTIFICACIONES EN TIEMPO REAL**

### **Caso de Uso: Admin revisa notificaciones no leídas**

```bash
# Contar no leídas
curl -X GET "http://localhost:8080/api/notificaciones/usuario/1/no-leidas/contar" \
  -H "Authorization: Bearer <token_admin>"

# Response
{
  "success": true,
  "data": 3  // 3 notificaciones sin leer
}

# Obtener notificaciones no leídas
curl -X GET "http://localhost:8080/api/notificaciones/usuario/1/no-leidas?page=0" \
  -H "Authorization: Bearer <token_admin>"

# Response
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 501,
        "mensaje": "Nuevo producto agregado: Laptop Dell XPS 15",
        "tipo": "PRODUCT_ADDED",
        "leida": false,
        "detalles": "Categoría: Electrónica, Precio: $1299.99",
        "fechaCreacion": "2024-03-28T11:30:00"
      },
      {
        "id": 502,
        "mensaje": "Stock reducido: Laptop Dell XPS 15 (-13 unidades)",
        "tipo": "MOVEMENT_CREATED",
        "leida": false,
        "detalles": "Venta a cliente empresa ABC",
        "fechaCreacion": "2024-03-28T15:50:00"
      },
      {
        "id": 503,
        "mensaje": "⚠️ ALERTA: Stock bajo en Laptop Dell XPS 15",
        "tipo": "STOCK_LOW",
        "leida": false,
        "detalles": "Stock actual: 1, Mínimo requerido: 2",
        "fechaCreacion": "2024-03-28T15:50:05"
      }
    ]
  }
}

# Marcar una como leída
curl -X PUT "http://localhost:8080/api/notificaciones/501/leer" \
  -H "Authorization: Bearer <token_admin>"

# Marcar todas como leídas
curl -X PUT "http://localhost:8080/api/notificaciones/usuario/1/leer-todas" \
  -H "Authorization: Bearer <token_admin>"
```

---

## **11. REPORTE DE USUARIO**

### **Caso de Uso: Auditor revisa actividad de usuario específico**

```bash
curl -X GET "http://localhost:8080/api/reportes/usuario/2" \
  -H "Authorization: Bearer <token_admin>" \
  --output actividad_carlos_garcia.pdf

# El PDF contiene:
# REPORTE DE ACTIVIDAD - Carlos García
# Email: carlos@storagego.com
# Rol: USER
# Fecha de Registro: 28/03/2024 10:15
#
# MOVIMIENTOS REGISTRADOS:
# ┌─────────┬─────────────────┬────────┬──────────┬──────────┐
# │ ID Mov. │ Producto        │ Tipo   │ Cantidad │ Fecha    │
# ├─────────┼─────────────────┼────────┼──────────┼──────────┤
# │ 1001    │ Laptop Dell XPS │ ENTRADA│   10     │ 14:20:00 │
# │ 1002    │ Laptop Dell XPS │ SALIDA │    1     │ 15:45:00 │
# │ 1003    │ Laptop Dell XPS │ SALIDA │   13     │ 15:50:00 │
# └─────────┴─────────────────┴────────┴──────────┴──────────┘
#
# Total de movimientos: 3
```

---

## **MANEJO DE ERRORES - EJEMPLOS**

### **Validación fallida**

```bash
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "",  # Vacío - error
    "email": "invalid-email",  # Email inválido
    "password": "123",  # Contraseña corta
    "passwordConfirmation": "456"  # No coincide
  }'

# Response (400 Bad Request)
{
  "success": false,
  "message": "Error en la validación de los datos",
  "errorCode": "VALIDATION_ERROR",
  "data": {
    "nombre": "El nombre no puede estar vacío",
    "email": "El email debe ser válido",
    "password": "La contraseña debe tener al menos 8 caracteres",
    "passwordConfirmation": "Las contraseñas no coinciden"
  }
}
```

### **Recurso no encontrado**

```bash
curl -X GET "http://localhost:8080/api/productos/99999" \
  -H "Authorization: Bearer <token>"

# Response (404 Not Found)
{
  "success": false,
  "message": "Producto no encontrado con ID: 99999",
  "errorCode": "RESOURCE_NOT_FOUND"
}
```

### **Acceso denegado**

```bash
# Usuario intenta crear producto sin ser ADMIN
curl -X POST "http://localhost:8080/api/productos" \
  -H "Authorization: Bearer <token_user>"
  -d '{...}'

# Response (403 Forbidden)
{
  "success": false,
  "message": "No tienes permisos suficientes para acceder a este recurso",
  "errorCode": "ACCESS_DENIED"
}
```

---

Estos ejemplos demuestran cómo usar **cada funcionalidad** de la aplicación en **escenarios reales** del almacén.

