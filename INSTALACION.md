## 📚 GUÍA COMPLETA DE INSTALACIÓN Y CONFIGURACIÓN

### **Paso 1: Requisitos Previos**

Asegúrate de tener instalados:
- **Java Development Kit (JDK) 25 o superior**
  ```bash
  java -version
  ```
- **Apache Maven 3.8.1 o superior**
  ```bash
  mvn -version
  ```
- **PostgreSQL 12 o superior**
  ```bash
  psql --version
  ```
- **Git** (opcional, para clonar repositorio)

### **Paso 2: Crear Base de Datos**

Conectate a PostgreSQL y ejecuta:

```sql
-- Crear usuario para la aplicación (opcional)
CREATE USER storagego_user WITH PASSWORD 'securepassword';

-- Crear base de datos
CREATE DATABASE storagego_db OWNER storagego_user;

-- Conectar a la BD
\c storagego_db

-- Dar permisos
GRANT ALL PRIVILEGES ON DATABASE storagego_db TO storagego_user;
GRANT USAGE ON SCHEMA public TO storagego_user;
GRANT CREATE ON SCHEMA public TO storagego_user;
```

### **Paso 3: Configurar application.properties**

Edita `src/main/resources/application.properties`:

```properties
# Aplicación
spring.application.name=storagego
server.port=8080

# Base de Datos PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/storagego_db
spring.datasource.username=storagego_user
spring.datasource.password=securepassword
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQL10Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.jdbc.batch_size=20

# Logging
logging.level.root=INFO
logging.level.com.parallex.storagego=DEBUG
logging.level.org.springframework.security=INFO

# JWT - CAMBIAR VALORES EN PRODUCCIÓN
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidationPurposesOnly12345678901234567890
jwt.expiration=86400000

# Mail Configuration (opcional para notificaciones por email)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=tu-email@gmail.com
spring.mail.password=tu-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# OpenAPI/Swagger
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.enabled=true
```

### **Paso 4: Descargar Dependencias**

```bash
cd storagego
mvn clean install
```

Esto descargará todas las dependencias necesarias.

### **Paso 5: Ejecutar la Aplicación**

**Opción A: Con Maven**
```bash
mvn spring-boot:run
```

**Opción B: Compilar y ejecutar JAR**
```bash
mvn clean package
java -jar target/storagego-0.0.1-SNAPSHOT.jar
```

**Opción C: Desde el IDE (IntelliJ IDEA)**
1. Click derecho en `StoragegoApplication.java`
2. Selecciona "Run 'StoragegoApplication.main()'"

La aplicación estará disponible en: `http://localhost:8080`

### **Paso 6: Acceder a la API**

1. **Swagger UI** (Documentación interactiva):
   ```
   http://localhost:8080/swagger-ui.html
   ```

2. **OpenAPI JSON**:
   ```
   http://localhost:8080/api-docs
   ```

### **Paso 7: Crear Usuario Admin Inicial**

Para crear el primer usuario admin, ejecuta este SQL:

```sql
-- Insertar usuario admin
INSERT INTO users (
    nombre, email, password, role, activo, baneado, 
    telefono_contacto, fecha_creacion, ultima_actualizacion
) VALUES (
    'Administrador',
    'admin@storagego.com',
    '$2a$10$slYQmyNdGzin7olVN3p5Be7DX5AIVcQMGWyPVd2.Zy4xFMfT0Yxm2',
    'ADMIN',
    true,
    false,
    '+1234567890',
    NOW(),
    NOW()
);

-- La contraseña es "admin123" hasheada con BCrypt
```

### **Paso 8: Realizar Primer Login**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@storagego.com",
    "password": "admin123"
  }'
```

Respuesta:
```json
{
  "success": true,
  "message": "Autenticación exitosa",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "tokenType": "Bearer",
    "usuario": {
      "id": 1,
      "nombre": "Administrador",
      "email": "admin@storagego.com",
      "role": "ADMIN",
      "activo": true,
      "baneado": false
    }
  }
}
```

### **Paso 9: Configurar IDE (IntelliJ IDEA)**

1. **Abrir proyecto**:
   - File → Open → Seleccionar carpeta `storagego`

2. **Configurar JDK**:
   - File → Project Structure → SDK → Seleccionar Java 25

3. **Marcar carpetas como Source**:
   - `src/main/java` → Mark as → Sources Root
   - `src/test/java` → Mark as → Test Sources Root
   - `src/main/resources` → Mark as → Resources Root

4. **Habilitar anotaciones**:
   - File → Settings → Compiler → Annotation Processors
   - Enable annotation processing ✓

### **Estructura de Directorios**

```
storagego/
├── src/
│   ├── main/
│   │   ├── java/com/parallex/storagego/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   │   └── impl/
│   │   │   ├── repository/
│   │   │   ├── entity/
│   │   │   │   └── enums/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── handler/
│   │   │   └── security/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── target/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README_APLICACION.md
```

### **Solución de Problemas**

#### Error: "Cannot find symbol" para Lombok
- **Solución**: Habilitar anotaciones en el compilador
  - Settings → Compiler → Annotation Processors → Enable

#### Error de conexión a PostgreSQL
- Verifica que PostgreSQL esté ejecutándose
- Comprueba las credenciales en `application.properties`
- Verifica que la BD existe: `\l` en psql

#### Puerto 8080 ya en uso
- Cambia el puerto en `application.properties`:
  ```properties
  server.port=8081
  ```

#### Error de dependencias Maven
```bash
mvn clean install -U  # Actualizar dependencias
mvn dependency:resolve-plugins
```

#### Validar JWT
- El JWT tiene formato: `header.payload.signature`
- Duración: 24 horas (configurable)
- Almacenador en cliente (localStorage, cookies, etc)

### **Configuración de Seguridad para Producción**

1. **Cambiar JWT Secret**:
   ```bash
   # Generar nueva clave secreta
   openssl rand -base64 48
   ```

2. **HTTPS**:
   ```properties
   server.ssl.key-store=classpath:keystore.p12
   server.ssl.key-store-password=password
   server.ssl.key-store-type=PKCS12
   ```

3. **CORS en Producción**:
   - Editar `SecurityConfig.java`
   - Cambiar `"*"` por dominios específicos

4. **Variables de Entorno**:
   ```properties
   spring.datasource.url=${DB_URL}
   spring.datasource.username=${DB_USER}
   spring.datasource.password=${DB_PASS}
   jwt.secret=${JWT_SECRET}
   ```

### **Comandos Útiles**

```bash
# Ver logs en tiempo real
tail -f logs/application.log

# Parar la aplicación
Ctrl + C

# Limpiar cache Maven
mvn clean

# Ejecutar tests
mvn test

# Generar JAR para producción
mvn clean package -DskipTests

# Ver versión de dependencias
mvn dependency:tree

# Actualizar todas las dependencias
mvn versions:use-latest-versions
```

### **Health Check de la Aplicación**

```bash
# Verificar que está funcionando
curl http://localhost:8080/actuator/health
```

### **Documentación API**

La documentación interactiva está disponible en:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec: `http://localhost:8080/api-docs`

Puedes probar los endpoints directamente desde Swagger sin usar curl.

---

✅ **¡Aplicación lista para usar!**

Para más detalles, consulta `README_APLICACION.md`

