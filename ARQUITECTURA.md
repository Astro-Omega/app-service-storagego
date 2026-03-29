## 🏛️ ARQUITECTURA DETALLADA DE STORAGEGO

---

## **1. DIAGRAMA DE CAPAS**

```
┌─────────────────────────────────────────────────────────────┐
│                    CLIENT / FRONTEND                        │
│              (Web, Mobile, Desktop App)                     │
└─────────────────────────────────────────────────────────────┘
                          ↓ HTTP REST
┌─────────────────────────────────────────────────────────────┐
│                    API GATEWAY / CORS                       │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│                  CONTROLLER LAYER                           │
│  ┌──────────────────────────────────────────────────────┐  │
│  │ AuthController | ProductController | UserController │  │
│  │ CategoryController | NotificationController | etc    │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
           ↓ @PreAuthorize, @Transactional
┌─────────────────────────────────────────────────────────────┐
│                   SERVICE LAYER                             │
│  ┌──────────────────────────────────────────────────────┐  │
│  │ AuthService | ProductService | UserService         │  │
│  │ InventoryMovementService | NotificationService     │  │
│  │ ReportService | CategoryService                    │  │
│  └──────────────────────────────────────────────────────┘  │
│              (Lógica de negocio, validaciones)             │
└─────────────────────────────────────────────────────────────┘
           ↓ @Repository, save(), findById()
┌─────────────────────────────────────────────────────────────┐
│                 REPOSITORY LAYER (DAO)                      │
│  ┌──────────────────────────────────────────────────────┐  │
│  │ UserRepository | ProductRepository | etc            │  │
│  │ (JPA, Query methods, Custom @Queries)              │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
           ↓ SQL Queries
┌─────────────────────────────────────────────────────────────┐
│              DATABASE LAYER (POSTGRESQL)                    │
│  ┌──────────────────────────────────────────────────────┐  │
│  │ users | products | categories | movements | notif.  │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

---

## **2. FLUJO DE AUTENTICACIÓN**

```
┌─────────────┐
│  USUARIO    │
└──────┬──────┘
       │ Email + Password
       ↓
┌─────────────────────────────────┐
│  POST /api/auth/login           │
│  (AuthController)               │
└──────┬──────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  AuthService.login()            │
│  - Buscar usuario               │
│  - Validar contraseña (BCrypt)  │
│  - Generar JWT Token            │
└──────┬──────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  JwtTokenProvider               │
│  - Crear token con claims       │
│  - Firmar con secret key        │
│  - Token válido 24 horas        │
└──────┬──────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  Response: AuthResponseDto      │
│  {                              │
│    "token": "eyJhb...",         │
│    "tokenType": "Bearer",       │
│    "usuario": {...}             │
│  }                              │
└─────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  CLIENTE ALMACENA TOKEN         │
│  (localStorage, sessionStorage) │
└─────────────────────────────────┘

───────────────────────────────────

SOLICITUDES POSTERIORES:

┌─────────────────────────────────┐
│  GET /api/productos             │
│  Headers: {                     │
│    "Authorization": "Bearer..." │
│  }                              │
└──────┬──────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  JwtAuthenticationFilter        │
│  - Extrae token de header       │
│  - Valida firma                 │
│  - Valida expiración            │
│  - Obtiene email del token      │
└──────┬──────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  CustomUserDetailsService       │
│  - Busca usuario en BD          │
│  - Verifica activo/baneado      │
│  - Carga autoridades (roles)    │
└──────┬──────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  SecurityContext.setAuth()      │
│  (Usuario autenticado)          │
└──────┬──────────────────────────┘
       │
       ↓
┌─────────────────────────────────┐
│  @PreAuthorize validado         │
│  - Se ejecuta controller        │
│  - Acceso a recursos autenticado│
└─────────────────────────────────┘
```

---

## **3. FLUJO DE PRODUCTO**

```
                    CICLO DE VIDA DE UN PRODUCTO

┌──────────────────┐
│  CREAR PRODUCTO  │  POST /api/productos + ADMIN
└────────┬─────────┘
         │
         ↓
┌────────────────────────────────┐
│  ProductController.create()    │
│  - Validar datos (@Valid)      │
│  - Validar categoría existe    │
│  - Validar SKU único           │
└────────┬───────────────────────┘
         │
         ↓
┌────────────────────────────────┐
│  ProductService.create()       │
│  - Crear entidad Product       │
│  - Guardar en BD               │
│  - Disparar notificación       │
└────────┬───────────────────────┘
         │
         ↓
┌────────────────────────────────┐
│  Producto ACTIVO (cantidad=0)  │
└────────┬───────────────────────┘
         │
    ┌────┴────────────────────┐
    │                         │
    ↓                         ↓
┌──────────────┐      ┌──────────────────┐
│  AUMENTAR    │      │  BUSCAR/FILTRAR  │
│    STOCK     │      │     (GET)        │
│ POST +qty    │      │                  │
└──────┬───────┘      └──────────────────┘
       │
       ↓
┌────────────────────────────────┐
│  ProductService.increaseStock()│
│  - Validar cantidad > 0        │
│  - Aumentar quantity           │
│  - Crear InventoryMovement     │
│  - Notificar si stock bajo     │
└────────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│  Producto con NUEVO STOCK      │
└────────┬───────────────────────┘
       │
       ├─→ ¿Stock < Mínimo?
       │   ├─ SÍ → Notificar (LOW_STOCK)
       │   └─ NO → Sin acción
       │
       ↓
┌────────────────────────────────┐
│  REDUCIR STOCK                 │
│  POST /api/productos/id/bajar  │
└────────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│  ProductService.reduceStock()  │
│  - Validar stock disponible    │
│  - Lanzar excepción si no hay  │
│  - Reducir quantity            │
│  - Crear InventoryMovement     │
└────────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│  ¿Cantidad = 0?                │
│  ├─ SÍ → AGOTADO               │
│  └─ NO → Stock normal          │
└────────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│  REPORTES                      │
│  GET /api/reportes/inventario  │
│  → PDF con estado actual       │
└────────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│  DESACTIVAR PRODUCTO           │
│  DELETE /api/productos/id      │
└────────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│  Producto INACTIVO             │
│  (No aparece en listados)      │
└────────────────────────────────┘
```

---

## **4. FLUJO DE NOTIFICACIONES**

```
                    EVENTOS QUE GENERAN NOTIFICACIONES

┌─────────────────────┐     ┌──────────────────┐     ┌────────────────┐
│ EVENTO: Producto    │     │ EVENTO: Stock    │     │ EVENTO: Usuario│
│ Nuevo agregado      │     │ Stock Bajo       │     │ Nuevo registro │
└──────┬──────────────┘     └─────────┬────────┘     └────────┬───────┘
       │                              │                       │
       ↓                              ↓                       ↓
   ProductService          ProductService          AuthService
   .createProduct()        .reduceStock()          .register()
        │                        │                        │
        └────────┬───────────────┴─────────────┬──────────┘
                 │                            │
                 ↓                            ↓
   ┌──────────────────────────────────────────────────────┐
   │  NotificationService                                 │
   │  ┌─────────────────────────────────────────────────┐ │
   │  │ notifyProductAdded()                            │ │
   │  │ notifyLowStock()                                │ │
   │  │ notifyUserRegistered()                          │ │
   │  │ → Envía a todos los ADMINS                      │ │
   │  └─────────────────────────────────────────────────┘ │
   └──────────────────┬─────────────────────────────────────┘
                      │
                      ↓
   ┌──────────────────────────────────────────────────────┐
   │  NotificationRepository.save()                       │
   │  ┌─────────────────────────────────────────────────┐ │
   │  │ INSERT INTO notifications (                     │ │
   │  │   usuario_id,                                   │ │
   │  │   mensaje,                                      │ │
   │  │   tipo,                                         │ │
   │  │   leida = false                                 │ │
   │  │ )                                               │ │
   │  └─────────────────────────────────────────────────┘ │
   └──────────────────┬─────────────────────────────────────┘
                      │
                      ↓
   ┌──────────────────────────────────────────────────────┐
   │  ADMIN VE NOTIFICACIÓN                               │
   │                                                      │
   │  GET /api/notificaciones/usuario/{id}               │
   │  GET /api/notificaciones/usuario/{id}/no-leidas     │
   │  GET /api/notificaciones/usuario/{id}/contar        │
   └──────────────────┬─────────────────────────────────────┘
                      │
                      ↓
   ┌──────────────────────────────────────────────────────┐
   │  ADMIN MARCA COMO LEÍDA                              │
   │                                                      │
   │  PUT /api/notificaciones/{id}/leer                  │
   │  UPDATE notifications SET leida = true              │
   └──────────────────────────────────────────────────────┘
```

---

## **5. ARQUITECTURA DE REPORTES**

```
┌─────────────────────────────────────────┐
│     SOLICITUD DE REPORTE                │
│  GET /api/reportes/inventario           │
│  GET /api/reportes/movimientos?...      │
│  GET /api/reportes/stock-bajo           │
└──────┬──────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────┐
│     ReportController                    │
│  - Valida autorización @PreAuthorize    │
│  - Extrae parámetros (fechas, filtros) │
└──────┬──────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────┐
│     ReportService.generateReport()      │
│  - Obtiene datos de BD                  │
│  - Filtra según parámetros              │
└──────┬──────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────┐
│     iText PDF Generator                 │
│  ┌───────────────────────────────────┐ │
│  │ 1. Crear PdfDocument              │ │
│  │ 2. Agregar título                 │ │
│  │ 3. Agregar información de filtros │ │
│  │ 4. Crear tabla con datos          │ │
│  │ 5. Agregar totales/resumen        │ │
│  │ 6. Cerrar documento               │ │
│  └───────────────────────────────────┘ │
└──────┬──────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────┐
│     ByteArrayOutputStream               │
│  (PDF en memoria como bytes)            │
└──────┬──────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────┐
│     HTTP Response                       │
│  Content-Type: application/pdf          │
│  Content-Disposition: attachment       │
│  Content-Length: bytes.length           │
└──────┬──────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────┐
│     CLIENTE                             │
│  Descarga: reporte_*.pdf                │
└─────────────────────────────────────────┘
```

---

## **6. MODELO DE ENTIDADES (ER)**

```
┌─────────────────────────┐
│        USERS            │
├─────────────────────────┤
│ id (PK)                 │
│ nombre                  │
│ email (UNIQUE)          │
│ password (BCrypt)       │
│ role (ADMIN/USER)       │
│ activo                  │
│ baneado                 │
│ razon_baneo             │
│ telefono_contacto       │
│ direccion               │
│ fecha_creacion          │
│ ultima_actualizacion    │
└────────────┬────────────┘
             │ 1
             │
             │ N
             ├────────────────────────────────────────┐
             │                                        │
             ↓ 1                                     ↓ 1
    ┌─────────────────────┐           ┌──────────────────────────┐
    │  INVENTORY_MOVEMENTS│           │   NOTIFICATIONS          │
    ├─────────────────────┤           ├──────────────────────────┤
    │ id (PK)             │           │ id (PK)                  │
    │ producto_id (FK)    │           │ usuario_id (FK)          │
    │ usuario_id (FK)     │           │ mensaje                  │
    │ tipo_movimiento     │           │ tipo                     │
    │ cantidad            │           │ leida                    │
    │ descripcion         │           │ detalles                 │
    │ fecha_creacion      │           │ fecha_creacion           │
    │ fecha_procesamiento │           └──────────────────────────┘
    └────────┬────────────┘
             │ N
             │
             │ 1
             ↓
    ┌─────────────────────┐
    │      PRODUCTS       │
    ├─────────────────────┤
    │ id (PK)             │
    │ nombre              │
    │ descripcion         │
    │ precio              │
    │ cantidad            │
    │ cantidad_minima     │
    │ sku (UNIQUE)        │
    │ activo              │
    │ categoria_id (FK)   │
    │ fecha_creacion      │
    │ ultima_actualizacion│
    └────────┬────────────┘
             │ N
             │
             │ 1
             ↓
    ┌─────────────────────┐
    │    CATEGORIES       │
    ├─────────────────────┤
    │ id (PK)             │
    │ nombre (UNIQUE)     │
    │ descripcion         │
    │ fecha_creacion      │
    │ ultima_actualizacion│
    └─────────────────────┘
```

---

## **7. CICLO DE MANEJO DE ERRORES**

```
REQUEST
  ↓
[Controller]
  ↓
  ├─ @Valid ValidationException
  │    ↓
  │  GlobalExceptionHandler
  │  .handleValidation()
  │    ↓
  │  400 Bad Request
  │  {
  │    "errorCode": "VALIDATION_ERROR",
  │    "message": "...",
  │    "data": { "field": "error" }
  │  }
  │
[Service]
  ↓
  ├─ ResourceNotFoundException
  │    ↓
  │  GlobalExceptionHandler
  │  .handleResourceNotFound()
  │    ↓
  │  404 Not Found
  │
  ├─ InsufficientStockException
  │    ↓
  │  GlobalExceptionHandler
  │  .handleInsufficientStock()
  │    ↓
  │  409 Conflict
  │
  ├─ UnauthorizedException
  │    ↓
  │  GlobalExceptionHandler
  │  .handleUnauthorized()
  │    ↓
  │  401 Unauthorized
  │
  ├─ BusinessException
  │    ↓
  │  GlobalExceptionHandler
  │  .handleBusinessException()
  │    ↓
  │  400/409/500 (según código de error)
  │
  ├─ SecurityException / AccessDeniedException
  │    ↓
  │  GlobalExceptionHandler
  │  .handleAccessDenied()
  │    ↓
  │  403 Forbidden
  │
  └─ Exception (cualquier otra)
       ↓
     GlobalExceptionHandler
     .handleGlobalException()
       ↓
     500 Internal Server Error
     {
       "errorCode": "INTERNAL_SERVER_ERROR",
       "message": "Ha ocurrido un error interno..."
     }
```

---

## **8. FLUJO DE TRANSACCIONES**

```
@Transactional
public void updateProductAndMovement() {
    ↓
  [BEGIN TRANSACTION]
    ↓
  Product product = repository.findById(id)
    ↓
  product.setCantidad(cantidad + delta)
    ↓
  repository.save(product)  ← SQL UPDATE
    ↓
  movement = Movement.builder()...
    ↓
  movementRepository.save(movement)  ← SQL INSERT
    ↓
  ¿Exception?
  ├─ SÍ → ROLLBACK (deshacer cambios)
  │       Ninguna BD se modifica
  │
  └─ NO → COMMIT (persistir cambios)
          Ambas operaciones se guardan

}
```

---

## **9. ÍNDICES DE BASE DE DATOS**

```sql
-- Mejoran el rendimiento de búsquedas

CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_product_categoria_id ON products(categoria_id);
CREATE INDEX idx_movement_producto_id ON inventory_movements(producto_id);
CREATE INDEX idx_movement_usuario_id ON inventory_movements(usuario_id);
CREATE INDEX idx_movement_fecha ON inventory_movements(fecha_creacion);
CREATE INDEX idx_notification_usuario ON notifications(usuario_id);
CREATE INDEX idx_notification_leida ON notifications(leida);
```

---

## **10. CAPAS DE SEGURIDAD**

```
┌────────────────────────────────────────────┐
│  CAPA 1: HTTP/TLS (HTTPS en producción)   │
│  - Encriptación en tránsito                │
└────────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────────┐
│  CAPA 2: CORS Configuration                │
│  - Control de orígenes permitidos          │
└────────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────────┐
│  CAPA 3: JWT Authentication                │
│  - Validación de token                     │
│  - JwtAuthenticationFilter                 │
└────────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────────┐
│  CAPA 4: Authorization (Roles)             │
│  - @PreAuthorize("hasRole(...)")           │
│  - Control de acceso granular              │
└────────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────────┐
│  CAPA 5: Business Logic Validation         │
│  - Validaciones de datos                   │
│  - Reglas de negocio                       │
└────────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────────┐
│  CAPA 6: Error Handling                    │
│  - GlobalExceptionHandler                  │
│  - Sin exposición de información sensible  │
└────────────────────────────────────────────┘
```

---

Este diagrama muestra la **complejidad y robustez** de la arquitectura construida.
Cada componente trabaja en armonía para proporcionar una solución empresarial segura y escalable.

