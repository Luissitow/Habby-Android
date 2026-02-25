# 🚀 Checklist Detallado de Migración AWS
## De 18.216.73.22 (Javi3) → 3.151.237.193 (Habby - Zyber)

---

## 📋 Resumen de Cambios

| Componente | Anterior | Nuevo |
|-----------|----------|-------|
| **BD Host** | `18.216.73.22` | `3.151.237.193` |
| **BD User** | `usuarioremoto` | `habbyadmin` |
| **BD Name** | `javi3` | `habby` |
| **BD Port** | `3306` | `3306` |
| **App Base URL** | `https://18.216.73.22/` | `https://3.151.237.193/` |
| **Firebase Project** | `habbybyzyber` | `habbybyzyber` (sin cambios) |
| **AWS Account** | Javi3's | Zyber's (NUEVA) |

---

## 🔧 Fase 1: Backend (Node.js + Express)

### 1.1 Actualizar .env
```bash
# Ubicación: raíz del proyecto backend
nano .env  # o tu editor preferido
```

**Cambios requeridos:**
```env
# ANTERIOR
DB_HOST=18.216.73.22
DB_USER=usuarioremoto
DB_PASSWORD=... (anterior)
DB_NAME=javi3

# NUEVO
DB_HOST=3.151.237.193
DB_USER=habbyadmin
DB_PASSWORD=... (tu contraseña nueva)
DB_NAME=habby
```

- [ ] Actualizado `DB_HOST`
- [ ] Actualizado `DB_USER`
- [ ] Actualizado `DB_PASSWORD`
- [ ] Actualizado `DB_NAME`
- [ ] Guardado `.env`

### 1.2 Configurar SSL/TLS (Nginx)

En la instancia EC2 (3.151.237.193):

```bash
# Si ya tienes certificado:
sudo ls -la /etc/ssl/certs/
sudo ls -la /etc/ssl/private/

# Editar Nginx
sudo nano /etc/nginx/sites-available/default
```

**Configuración recomendada:**
```nginx
upstream nodejs_backend {
    server localhost:4002;
}

# Redirigir HTTP → HTTPS
server {
    listen 80;
    server_name _;
    return 301 https://$server_name$request_uri;
}

# HTTPS (puerto 443)
server {
    listen 443 ssl http2;
    server_name 3.151.237.193;  # O usa dominio DNS aquí

    # Certificados (auto-firmados en desarrollo, Let's Encrypt en producción)
    ssl_certificate /etc/ssl/certs/server.crt;
    ssl_certificate_key /etc/ssl/private/server.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    location / {
        proxy_pass http://nodejs_backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Timeouts
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # Log
    access_log /var/log/nginx/habby_access.log;
    error_log /var/log/nginx/habby_error.log;
}
```

- [ ] Nginx configurado
- [ ] SSL certificados en lugar
- [ ] Testeo: `sudo nginx -t`
- [ ] Reload: `sudo systemctl reload nginx`

### 1.3 Iniciar/Reiniciar Backend

```bash
# SSH en instancia EC2
ssh -i tu_keypair.pem ubuntu@3.151.237.193

# Ir a carpeta proyecto
cd /ruta/proyecto/backend

# Instalar dependencias (si es primera vez)
npm install

# Iniciar servidor
npm start

# O con PM2 (recomendado para producción)
pm2 start app.js --name "habby-backend"
pm2 save
pm2 startup

# Verificar que escucha en puerto 4002
sudo netstat -tlnp | grep 4002
```

- [ ] Servidor Backend iniciado
- [ ] Escuchando en `localhost:4002`
- [ ] Nginx proxy activo

### 1.4 Test 1: Conectividad de BD desde Backend

```bash
# Desde máquina local o EC2
curl -X POST https://3.151.237.193/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@habitree.com","password":"test123"}' \
  -k

# Si la BD está bien, debería retornar:
# { "accessToken": "...", "refreshToken": "...", "user": {...} }

# Si falla, revisa:
# - Logs del backend: tail -f /var/log/syslog
# - Conectividad BD: mysql -h 3.151.237.193 -u habbyadmin -p habby
```

- [ ] BD accesible desde backend
- [ ] Login endpoint retorna token

---

## 🔐 Fase 2: Base de Datos (MariaDB)

### 2.1 Preparar BD en nueva instancia (si no lo has hecho)

```bash
# SSH en EC2 (3.151.237.193)
ssh -i tu_keypair.pem ubuntu@3.151.237.193

# Conectar a MariaDB como root
mysql -u root -p

# En MySQL console:
```

```sql
-- Crear usuario si no existe
CREATE USER IF NOT EXISTS 'habbyadmin'@'%' IDENTIFIED BY 'tu_contraseña_segura';

-- Dar permisos
GRANT ALL PRIVILEGES ON habby.* TO 'habbyadmin'@'%';
FLUSH PRIVILEGES;

-- Crear BD (si no existe)
CREATE DATABASE IF NOT EXISTS habby CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE habby;

-- (Ya que ejecutaste el dump SQL, las tablas ya están aquí)
-- Verificar:
SHOW TABLES;
```

- [ ] Usuario `habbyadmin` creado
- [ ] Permisos asignados
- [ ] BD `habby` existe
- [ ] Tablas visibles

### 2.2 Verificar integridad de datos

```sql
-- En MySQL console, conectado como habbyadmin
mysql -h 3.151.237.193 -u habbyadmin -p habby

-- Contar registros principales
SELECT 'users' AS tabla, COUNT(*) AS records FROM user
UNION ALL
SELECT 'trees', COUNT(*) FROM tree
UNION ALL
SELECT 'missions', COUNT(*) FROM mission
UNION ALL
SELECT 'quiz', COUNT(*) FROM quiz
UNION ALL
SELECT 'rankings', COUNT(*) FROM ranking;

-- Verificar roles
SELECT * FROM rol;

-- Verificar triggers
SHOW TRIGGERS;

-- Verificar procedures
SHOW PROCEDURE STATUS WHERE Db = 'habby';
```

- [ ] Datos migrados exitosamente
- [ ] Triggers activos
- [ ] Procedures presentes

### 2.3 Crear usuario Admin (si es necesario)

```sql
-- Primero, verificar que existe rol "admin"
SELECT IDRol FROM rol WHERE rol = 'admin';

-- Si no existe, créalo:
INSERT INTO rol (rol, deleted) VALUES ('admin', 0);

-- Obtén el IDRol asignado:
SELECT @admin_role_id := IDRol FROM rol WHERE rol = 'admin';

-- Crear usuario admin (cambiar email y usar hash bcrypt)
-- Nota: Necesitas generar un hash bcrypt seguro
-- En Node.js: const hash = await bcrypt.hash('password123', 10);

INSERT INTO user (email, password, IDRol, deleted)
VALUES ('admin@habitree.com', '$2b$10$...hash_bcrypt_aqui...', @admin_role_id, 0);
```

**Generar hash bcrypt en Node.js:**
```bash
node -e "
const bcrypt = require('bcrypt');
bcrypt.hash('tu_contraseña_admin', 10).then(hash => {
  console.log('Hash:', hash);
});
"
```

- [ ] Rol admin creado
- [ ] Usuario admin creado con contraseña hash

---

## 📱 Fase 3: Aplicación Android

### 3.1 Actualizar NetworkModule.kt

**Archivo:** `app/src/main/java/com/example/habitree_app/di/NetworkModule.kt`

**Busca esta línea (~85):**
```kotlin
.baseUrl("https://18.216.73.22/")
```

**Reemplazar por:**
```kotlin
.baseUrl("https://3.151.237.193/")
```

**Código completo (ejemplo):**
```kotlin
@Provides
@Singleton
fun provideRetrofit(
    okHttpClient: OkHttpClient,
    gson: Gson
): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://3.151.237.193/")  // ← ACTUALIZADO
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
}
```

- [ ] NetworkModule.kt actualizado
- [ ] Base URL cambio de `18.216.73.22` a `3.151.237.193`

### 3.2 Verificar google-services.json

**Archivo:** `app/google-services.json`

Debe tener:
```json
{
  "project_info": {
    "project_id": "habbybyzyber",  // ← DEBE SER IGUAL
    "project_number": "53597663363"
  },
  ...
}
```

- [ ] `project_id` es `habbybyzyber` (correcto)
- [ ] Firebase Cloud Messaging habilitado en Firebase Console

### 3.3 Compilar APK Debug (testing)

```bash
# En la carpeta raíz del proyecto Android
cd c:\Users\Luxxo\AppHabitos\TRIBU_ANDROID\habby_app

# Limpiar build anterior
.\gradlew clean

# Compilar debug
.\gradlew assembleDebug

# APK estará en:
# app/build/outputs/apk/debug/app-debug.apk

# Instalar en emulador/dispositivo
.\gradlew installDebug
```

- [ ] Build clean ejecutado
- [ ] `./gradlew assembleDebug` exitoso
- [ ] APK generado sin errores

### 3.4 Test en Emulador

```bash
# Abrir emulador de Android
# Instalar app: .\gradlew installDebug

# En Android Studio, abre Logcat y busca:
# "Token Firebase: ..."  <- Token FCM
# "Connected to: https://3.151.237.193/..."  <- Verificar URL

# Pruebas manuales en la app:
# 1. Login con usuario test
# 2. Ver pantalla home (debe cargar datos sin timeout)
# 3. Abrir Logcat > Filter por "Retrofit" o "Network"
```

- [ ] App instalada en emulador
- [ ] Login exitoso
- [ ] Datos cargan desde nuevo servidor

### 3.5 Compilar AAB para Google Play (Release)

```bash
# Asegurar que keystore.properties está correcto
cat keystore.properties

# Compilar release (firmado)
.\gradlew bundleRelease

# AAB estará en:
# app/build/outputs/bundle/release/app-release.aab

# Verificar firma:
# jarsigner -verify -verbose app/build/outputs/bundle/release/app-release.aab
```

- [ ] `keystore.properties` configurado
- [ ] Build release ejecutado exitosamente
- [ ] AAB generado y firmado

### 3.6 Subir a Google Play Console

1. Abre [Google Play Console](https://play.google.com/console)
2. Selecciona tu app
3. Ve a **Release > Releases > Create new release**
4. Sube el archivo AAB (`app-release.aab`)
5. Completa notas de lanzamiento y testing
6. **Review and rollout** (puede ser 100% o gradual)

- [ ] AAB subido a Play Console
- [ ] Testing completado (internal track recomendado primero)
- [ ] Release programado o publicado

---

## ✅ Fase 4: Verificaciones Post-Migración

### 4.1 Test de Conectividad BD

```bash
# Desde tu máquina local
mysql -h 3.151.237.193 -u habbyadmin -p

# Dentro de MySQL:
USE habby;
SELECT COUNT(*) FROM user;
SELECT COUNT(*) FROM mission;
```

**Resultados esperados:**
- Conexión exitosa sin errores
- Datos visibles (not NULL)

- [ ] MySQL conecta a 3.151.237.193
- [ ] BD `habby` accesible
- [ ] Datos presentes

### 4.2 Test de Login (Postman o cURL)

```bash
# Sin certificado válido (development)
curl -X POST https://3.151.237.193/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"usuario@example.com","password":"password123"}' \
  -k  # -k ignora certificado auto-firmado

# Respuesta esperada:
# {
#   "accessToken": "eyJhbGciOiJIUzI1NiIs...",
#   "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
#   "user": { "id": 1, "email": "usuario@example.com", ... }
# }
```

- [ ] Login retorna `accessToken`
- [ ] Login retorna `refreshToken`
- [ ] Usuario data visible

### 4.3 Test de Leaderboard (con token)

```bash
# Copiar access_token del test anterior
TOKEN="eyJhbGciOiJIUzI1NiIs..."

curl -X GET https://3.151.237.193/api/users/leaderboard \
  -H "Authorization: Bearer $TOKEN" \
  -k

# Respuesta esperada:
# [
#   { "rank": 1, "userId": 5, "username": "Top Player", "coins": 5000, ... },
#   ...
# ]
```

- [ ] Leaderboard retorna usuarios
- [ ] Rankings calculados correctamente
- [ ] Sin timeout

### 4.4 Test de FCM (Notificaciones)

1. Abre la app en emulador/dispositivo
2. Ve a **Android Studio > Logcat**
3. Busca: `Token Firebase: ...` y copia el token
4. Ve a [Firebase Console](https://console.firebase.google.com)
5. Proyecto: `habbybyzyber`
6. **Messaging > Send your first message**
7. **Send a test message**:
   - Title: "Test"
   - Body: "Mensaje de prueba"
   - Target: Topic `general` o Token específico
   - **Send**

**Resultado esperado:**
- Notificación recibida en dispositivo/emulador
- Mensaje visible en barra de notificaciones

- [ ] FCM token obtenido
- [ ] Notificación recibida
- [ ] Topic "general" funciona

### 4.5 Test de Misiones/Stats

```bash
# Obtener stats de usuario (con token válido)
curl -X GET https://3.151.237.193/api/users/stats/1 \
  -H "Authorization: Bearer $TOKEN" \
  -k

# Obtener misiones
curl -X GET https://3.151.237.193/api/missions/1 \
  -H "Authorization: Bearer $TOKEN" \
  -k

# Completar misión
curl -X POST https://3.151.237.193/api/missions/complete \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"missionId": 1}' \
  -k
```

- [ ] Stats endpoint funciona
- [ ] Misiones cargan
- [ ] Completar misión retorna confirmación

---

## 🔄 Plan de Rollback (si algo falla)

### Opción 1: Revertir App Android
```kotlin
// En NetworkModule.kt, volver a:
.baseUrl("https://18.216.73.22/")

// Recompilir y subir versión anterior a Play Console
./gradlew bundleRelease
```

### Opción 2: Revertir Backend .env
```bash
# Restaurar .env anterior
git checkout -- .env
# O editar manualmente
nano .env
# Reiniciar servidor
pm2 restart habby-backend
```

### Opción 3: Backup de BD
```bash
# En cualquier momento, hacer backup:
mysqldump -h 3.151.237.193 -u habbyadmin -p habby > backup_habby_$(date +%Y%m%d_%H%M%S).sql

# Restaurar desde backup:
mysql -h 3.151.237.193 -u habbyadmin -p habby < backup_habby_YYYYMMDD_HHMMSS.sql
```

---

## 📊 Estado Final

| Componente | Estado | Fecha |
|-----------|--------|-------|
| Backend (.env) | ✅ Actualizado | __ / __ / __ |
| BD (habby) | ✅ Migrada | __ / __ / __ |
| Android (NetworkModule) | ✅ Actualizado | __ / __ / __ |
| APK/AAB (release) | ✅ Compilado | __ / __ / __ |
| Play Console | ✅ Publicado | __ / __ / __ |
| Tests (BD, API, FCM) | ✅ Pasados | __ / __ / __ |

---

## 📞 Notas importantes

1. **Certificados SSL:** 
   - Desarrollo: Certificados auto-firmados (aceptar con `-k` en curl)
   - Producción: Let's Encrypt o certificado válido

2. **Firebase:** 
   - El proyecto `habbybyzyber` debe estar configurado en ambas cuentas AWS
   - Si cambia, actualizar `google-services.json`

3. **Backups:**
   - Antes de cada paso importante, hacer backup de BD
   - Mantener versión anterior en Play Store por 24h

4. **Monitoreo:**
   - Verificar logs del backend: `tail -f /var/log/syslog`
   - Verificar logcat en Android: `adb logcat | grep habby`
   - Verificar Google Play Console para crashes

---

**Completado por:** _________________  
**Fecha:** _________________  
**Notas adicionales:**  
_____________________________________________________________  
_____________________________________________________________  

