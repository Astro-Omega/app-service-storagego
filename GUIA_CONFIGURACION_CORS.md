# 🔐 GUÍA DE CONFIGURACIÓN DE CORS - StorageGO

## 📋 ESTADO ACTUAL

✅ **CORS ha sido configurado dinámicamente** para leer desde `application.properties`
✅ **Soporta múltiples entornos**: Desarrollo (dev), Producción (prod)
✅ **Flexible**: Permite cambiar los orígenes sin recompilar el código
✅ **Seguro**: Usa variables de entorno en producción

---

## 🔧 CONFIGURACIÓN ACTUAL

### Orígenes Permitidos (Default - Desarrollo)
```properties
http://localhost:3000    # React app (Create React App)
http://localhost:5173    # React app (Vite)
http://localhost:8000    # Otra app de desarrollo
http://localhost:8080    # Backend (mismo server)
```

### Métodos HTTP Permitidos
```
GET, POST, PUT, DELETE, PATCH, OPTIONS
```

### Headers Permitidos
```
* (Todos)
```

### Headers Expuestos
```
Authorization    # Para JWT token
Content-Type     # Para respuestas JSON
```

---

## 🚀 CÓMO CAMBIAR LOS CORS CUANDO ME DES LA DIRECCIÓN

### Opción 1: CAMBIO RÁPIDO (para testing)

Cuando me pases la dirección de tu frontend, simplemente actualiza el `application.properties`:

```properties
# application.properties - CAMBIAR ESTA LÍNEA
app.cors.allowed-origins=https://yourdomain.com,https://www.yourdomain.com
```

**Luego:**
1. Guarda el archivo
2. Reinicia el servidor Spring Boot
3. Listo ✅

### Opción 2: USANDO PROFILES (Recomendado para Producción)

#### Paso 1: Crea un archivo `application-prod.properties` (YA EXISTE)
```properties
app.cors.allowed-origins=https://yourdomain.com,https://www.yourdomain.com
```

#### Paso 2: Ejecuta la aplicación con el profile
```bash
# En IDE
- Run → Edit Configurations
- Busca: Spring Boot
- En "VM options": -Dspring.profiles.active=prod

# Línea de comando
java -jar -Dspring.profiles.active=prod storagego.jar

# Maven
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

#### Paso 3: El servidor cargará `application-prod.properties` 🎯

---

## 📝 FORMATO CORRECTO DE ORÍGENES

### ❌ INCORRECTO
```
localhost:3000
http://localhost:3000/
*
```

### ✅ CORRECTO
```
http://localhost:3000
https://yourdomain.com
https://app.yourdomain.com
https://www.yourdomain.com
```

### 📌 REGLAS
1. Incluye el protocolo: `http://` o `https://`
2. Incluye el puerto si es necesario: `:3000`
3. NO incluyas path: `/dashboard`
4. NO incluyas trailing slash: `/`
5. Separa múltiples orígenes con comas: `,`

---

## 🌍 EJEMPLOS DE CONFIGURACIÓN

### Ejemplo 1: Frontend en Vercel
```properties
app.cors.allowed-origins=https://storagego.vercel.app,https://www.storagego.vercel.app
```

### Ejemplo 2: Frontend en Netlify
```properties
app.cors.allowed-origins=https://storagego.netlify.app
```

### Ejemplo 3: Dominio propio
```properties
app.cors.allowed-origins=https://app.tuempresa.com,https://tuempresa.com
```

### Ejemplo 4: Múltiples entornos
```properties
app.cors.allowed-origins=http://localhost:3000,http://localhost:5173,https://app.tuempresa.com,https://tuempresa.com
```

### Ejemplo 5: Desarrollo vs Producción
```
# application-dev.properties
app.cors.allowed-origins=http://localhost:3000,http://localhost:5173,http://localhost:8000

# application-prod.properties
app.cors.allowed-origins=https://app.tuempresa.com,https://tuempresa.com
```

---

## 🔒 SEGURIDAD Y MEJORES PRÁCTICAS

### ❌ NUNCA HAGAS ESTO EN PRODUCCIÓN
```properties
# MAL - Permite cualquier origen (inseguro)
app.cors.allowed-origins=*
```

### ✅ SIEMPRE HAZ ESTO EN PRODUCCIÓN
```properties
# BIEN - Solo tus dominios específicos
app.cors.allowed-origins=https://app.tuempresa.com,https://tuempresa.com
```

### ⚠️ CREDENCIALES
```properties
# Si necesitas cookies/credenciales:
app.cors.allow-credentials=true

# Pero entonces los orígenes NO pueden ser * (wildcard)
# Deben ser específicos: https://tuempresa.com
```

---

## 📋 ESTRUCTURA DE ARCHIVOS

```
src/main/resources/
├── application.properties          ← Configuración base (DESARROLLO)
├── application-dev.properties      ← Perfil desarrollo (NUEVO)
└── application-prod.properties     ← Perfil producción (NUEVO)
```

---

## 🔄 PROCESO CUANDO ME PASES LA DIRECCIÓN

1. Me das la dirección del frontend (ej: https://app.tuempresa.com)
2. Yo actualizo `application-prod.properties` con:
   ```properties
   app.cors.allowed-origins=https://app.tuempresa.com
   ```
3. Tú activas el profile `prod`
4. El servidor lee los CORS correctamente
5. Frontend se conecta sin problemas ✅

---

## 🧪 CÓMO VERIFICAR QUE CORS ESTÁ FUNCIONANDO

### 1. Ver los logs al iniciar el servidor
```
=== CORS Configuration Loaded ===
Allowed Origins: [http://localhost:3000, http://localhost:5173]
Allowed Methods: [GET, POST, PUT, DELETE, PATCH, OPTIONS]
Allowed Headers: [*]
Exposed Headers: [Authorization, Content-Type, X-Total-Count]
Allow Credentials: false
Max Age: 3600 seconds
================================
```

### 2. Hacer un test desde el navegador (DevTools Console)
```javascript
// Abre DevTools (F12) en tu frontend y ejecuta:
fetch('http://localhost:8080/api/productos', {
  headers: {
    'Authorization': 'Bearer tu-token-aqui'
  }
})
  .then(r => r.json())
  .then(d => console.log(d))
  .catch(e => console.error('CORS Error:', e));
```

### 3. Revisar headers en Network tab
```
✅ Correcto:
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
Access-Control-Exposed-Headers: Authorization, Content-Type

❌ Error CORS:
Access-Control-Allow-Origin: (no aparece)
```

---

## 🐛 TROUBLESHOOTING

### Error: "No 'Access-Control-Allow-Origin' header"
```
CAUSA: El origen de tu frontend NO está en app.cors.allowed-origins
SOLUCIÓN: Agrega tu dominio a application.properties
```

### Error: "Origin is not allowed" (Preflight request failed)
```
CAUSA: El servidor no está enviando los headers CORS correctamente
SOLUCIÓN: 
1. Verifica logs al iniciar (ves "CORS Configuration Loaded"?)
2. Reinicia el servidor
3. Limpia el cache del navegador
```

### Error: "Method not allowed"
```
CAUSA: El método HTTP (GET, POST, etc) no está en allowed-methods
SOLUCIÓN: Agrega el método a app.cors.allowed-methods
```

---

## 📱 VARIABLES DE ENTORNO (Para Producción)

En `application-prod.properties` puedes usar variables de entorno:

```properties
# Leer desde variable de entorno
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS}

# Entonces ejecutar:
export CORS_ALLOWED_ORIGINS="https://app.tuempresa.com,https://tuempresa.com"
java -jar storagego.jar
```

---

## 📌 RESUMEN RÁPIDO

| Situación | Qué hacer |
|-----------|-----------|
| Desarrollo local | Usar `application.properties` (default) |
| Testing en Vercel | Cambiar `app.cors.allowed-origins` en `application.properties` + reiniciar |
| Producción | Usar `application-prod.properties` + activar profile `prod` |
| Múltiples dominios | Separarlos con comas: `domain1.com,domain2.com` |
| Credenciales necesarias | Poner `allow-credentials=true` + especificar orígenes (NO wildcards) |

---

## ✅ CHECKLIST FINAL

- [ ] Tienes la dirección del frontend
- [ ] Actualizaste `application-prod.properties`
- [ ] Configuraste el profile `prod` en la ejecución
- [ ] Reiniciaste el servidor
- [ ] Ves el log "CORS Configuration Loaded"
- [ ] Frontend se conecta sin errores CORS
- [ ] Puedes hacer requests GET/POST/PUT/DELETE

---

**¡Cuando me pases la dirección, actualizaré los CORS al instante!** 🚀


