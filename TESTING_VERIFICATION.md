# ✅ Verificación Post-Migración - Testing Guide

Este documento contiene todos los tests necesarios para verificar que la migración fue exitosa.

---

## 📊 Matriz de Verificación

| Componente | Test | Estado | Fecha |
|-----------|------|--------|-------|
| Base de Datos | Conectividad | ❌ Pendiente | __ / __ / __ |
| Base de Datos | Integridad de datos | ❌ Pendiente | __ / __ / __ |
| Backend API | Servicio activo | ❌ Pendiente | __ / __ / __ |
| Backend API | Login endpoint | ❌ Pendiente | __ / __ / __ |
| Backend API | Leaderboard endpoint | ❌ Pendiente | __ / __ / __ |
| Android App | Conecta a URL correcta | ❌ Pendiente | __ / __ / __ |
| Android App | Login funciona | ❌ Pendiente | __ / __ / __ |
| Android App | Datos cargan (misiones) | ❌ Pendiente | __ / __ / __ |
| Firebase | FCM token obtenido | ❌ Pendiente | __ / __ / __ |
| Firebase | Notificaciones recibidas | ❌ Pendiente | __ / __ / __ |

---

## 🔧 Test 1: Conectividad de Base de Datos

### Desde tu máquina local

```bash
# Instalar MySQL client (si no lo tienes)
# Windows: choco install mysql
# Mac: brew install mysql-client
# Linux: sudo apt install mysql-client

# Conectar a la BD
mysql -h 3.151.237.193 -u habbyadmin -p

# Se pedirá contraseña
# Ingresar: [tu_contraseña_habbyadmin]
```

### Comandos de verificación (dentro de MySQL)

```sql
USE habby;

-- Test 1.1: Conectividad simple
SELECT 1 AS test;
-- ✅ Esperado: retorna 1

-- Test 1.2: Ver usuario actual
SELECT USER();
-- ✅ Esperado: habbyadmin@[IP_TU_MAQUINA]

-- Test 1.3: Contar usuarios
SELECT COUNT(*) AS total_users FROM user;
-- ✅ Esperado: número > 0 (hay datos migrados)

-- Test 1.4: Ver rol admin
SELECT * FROM rol WHERE rol = 'admin';
-- ✅ Esperado: fila con IDRol y rol='admin'

-- Test 1.5: Tabla de triggers
SHOW TRIGGERS;
-- ✅ Esperado: lista de triggers (RecalcularRanking, etc.)
```

### Resultado
- [ ] MySQL conecta sin errores
- [ ] Usuarios presentes en tabla `user`
- [ ] Rol admin existe
- [ ] Triggers activos

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 🌐 Test 2: Conectividad del Backend (Node.js)

### Desde terminal o Postman

```bash
# Test 2.1: Health check (si existe endpoint)
curl -X GET https://3.151.237.193/health -k
# ✅ Esperado: { "status": "ok" } o similar

# Test 2.2: Ver si Nginx redirige correctamente
curl -X GET http://3.151.237.193/api/users/login -k -v
# ✅ Esperado: redirección 301 a HTTPS

# Test 2.3: Conectividad HTTPS básica
curl -I https://3.151.237.193/ -k
# ✅ Esperado: HTTP 200 o 404 (no connection refused)
```

### Desde Postman

1. **Crear nueva request**
   - Method: GET
   - URL: `https://3.151.237.193/api/users/leaderboard`
   - Headers: (sin token, solo test)
   - SSL Verification: OFF (desactivar para certs auto-firmados)

2. **Send**
   - ✅ Esperado: 401 Unauthorized (porque falta token)
   - ❌ Fallido: Connection timeout o Connection refused

### Resultado
- [ ] Nginx escucha en puerto 443
- [ ] Backend responde a requests HTTPS
- [ ] Endpoints retornan errores esperados (no timeout)

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 🔐 Test 3: Login Endpoint

### Opción A: Usar usuario admin creado

```bash
# Test 3.1: Login con usuario admin
curl -X POST https://3.151.237.193/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email":"admin@habitree.com",
    "password":"tu_contraseña_admin"
  }' \
  -k

# ✅ Esperado: Respuesta JSON con accessToken y refreshToken
# Ejemplo:
# {
#   "accessToken": "eyJhbGciOiJIUzI1NiIs...",
#   "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
#   "user": {
#     "id": 1,
#     "email": "admin@habitree.com",
#     "role": "admin"
#   }
# }
```

### Opción B: Usar Postman

1. **Nueva request**
   - Method: POST
   - URL: `https://3.151.237.193/api/users/login`
   - Body (JSON): 
   ```json
   {
     "email": "admin@habitree.com",
     "password": "tu_contraseña_admin"
   }
   ```

2. **Send**
   - ✅ Esperado: 200 OK con accessToken
   - ❌ Fallido: 401 (credenciales incorrectas) o 500 (error del servidor)

### Verificaciones

```bash
# Test 3.2: Guardar el token para tests posteriores
TOKEN="eyJhbGciOiJIUzI1NiIs..."

# Test 3.3: Login con credenciales incorrectas (debe fallar)
curl -X POST https://3.151.237.193/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@habitree.com","password":"wrongpassword"}' \
  -k
# ✅ Esperado: 401 Unauthorized
```

### Resultado
- [ ] Login con credenciales correctas retorna token
- [ ] Login con credenciales incorrectas retorna 401
- [ ] accessToken tiene formato JWT (3 partes separadas por .)
- [ ] refreshToken presente

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 🏆 Test 4: Endpoints Autenticados (con Token)

### Guardar token de Test 3

```bash
# Copiar el accessToken del test anterior
TOKEN="eyJhbGciOiJIUzI1NiIs.eyJpc3MiOiI..."
```

### Test 4.1: Leaderboard

```bash
curl -X GET https://3.151.237.193/api/users/leaderboard \
  -H "Authorization: Bearer $TOKEN" \
  -k

# ✅ Esperado: Array de usuarios con ranking
# Ejemplo:
# [
#   { "rank": 1, "userId": 5, "email": "user1@ex.com", "level": 15 },
#   { "rank": 2, "userId": 3, "email": "user2@ex.com", "level": 12 },
#   ...
# ]
```

### Test 4.2: Stats de Usuario

```bash
curl -X GET https://3.151.237.193/api/users/stats/1 \
  -H "Authorization: Bearer $TOKEN" \
  -k

# ✅ Esperado: Objeto JSON con estadísticas del usuario
# Campos esperados: coins, level, missions_completed, etc.
```

### Test 4.3: Misiones

```bash
curl -X GET https://3.151.237.193/api/missions/1 \
  -H "Authorization: Bearer $TOKEN" \
  -k

# ✅ Esperado: Array de misiones disponibles
```

### Test 4.4: Inventario

```bash
curl -X GET https://3.151.237.193/api/users/inventory/1 \
  -H "Authorization: Bearer $TOKEN" \
  -k

# ✅ Esperado: Array de items en inventario (puede estar vacío)
```

### Resultado
- [ ] Leaderboard retorna usuarios
- [ ] Stats endpoint funciona
- [ ] Misiones cargan correctamente
- [ ] Sin errores 500 en logs

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 📱 Test 5: Android App - Conectividad

### Preparación

1. **Compilar app con NetworkModule.kt actualizado**
   ```bash
   ./gradlew clean
   ./gradlew assembleDebug
   ```

2. **Instalar en emulador o dispositivo**
   ```bash
   ./gradlew installDebug
   ```

### Abrir Android Studio Logcat

1. **Android Studio > View > Tool Windows > Logcat**
2. **Filtrar por:**
   - `habitree` (nombre del paquete)
   - O `Retrofit`
   - O `Network`

### Test 5.1: Verificar BASE_URL

```
Buscar en Logcat:
- "baseUrl: https://3.151.237.193/"
- O "Connected to: https://3.151.237.193"

✅ Esperado: Ver la nueva URL (no la antigua 18.216.73.22)
❌ Fallido: Ver url antigua o connection errors
```

### Test 5.2: Verificar Firebase Token

```
Buscar en Logcat:
- "Token Firebase:"
- O "FCM token obtained:"
- O "onNewToken:"

✅ Esperado: Token de 200+ caracteres
❌ Fallido: No hay token (revisar permisos POST_NOTIFICATIONS)
```

### Test 5.3: Intentar login en la app

1. **En la app Android:**
   - Ingresar email: `admin@habitree.com`
   - Ingresar contraseña: `tu_contraseña_admin`
   - Presionar Login

2. **Monitorear Logcat:**
   - Ver requests HTTP
   - Ver respuesta 200
   - Ver tokens guardados

### Resultado
- [ ] App muestra la URL correcta en logs
- [ ] Firebase token obtenido
- [ ] Login exitoso (pantalla principal carga)
- [ ] Sin errores "Connection refused"

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 🔔 Test 6: Firebase Cloud Messaging (FCM)

### Paso 1: Obtener Token FCM de la App

```
En Logcat, copiar el token:
"Token Firebase: cZR_...bZ6u" (200+ caracteres)
```

### Paso 2: Enviar Test Message desde Firebase Console

1. **Ir a:** https://console.firebase.google.com
2. **Seleccionar proyecto:** `habbybyzyber`
3. **Ir a:** Cloud Messaging > Send your first message
4. **Rellenar:**
   - Title: `Test Migration`
   - Body: `Migration successful!`
   - Target: Seleccionar **Topic** → `general`
   - (O usar Token específico si prefieres)
5. **Send test message**

### Paso 3: Verificar en App

```
Resultados esperados:
- Notificación aparece en barra de notificaciones
- O en Logcat: "Mensaje recibido: ..."
- O en MyFirebaseMessagingService.kt logs

✅ PASADO: Se recibe notificación
❌ FALLIDO: No hay notificación ni en logs
```

### Debug adicional

```bash
# Ver logs de FCM en terminal
adb logcat | grep -i firebase
adb logcat | grep -i messaging
adb logcat | grep -i fcm
```

### Resultado
- [ ] Token FCM obtenido en app
- [ ] Notificación test enviada desde Firebase
- [ ] Notificación recibida en dispositivo/emulador

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 🧪 Test 7: Flujo Completo de Usuario

### Escenario de Testing

1. **Login**
   - [ ] Usuario logueado con éxito

2. **Home Screen**
   - [ ] Datos cargan sin timeout
   - [ ] Muestra nombre, nivel, monedas

3. **Misiones**
   - [ ] Lista de misiones se carga
   - [ ] Puede marcar como completada

4. **Leaderboard**
   - [ ] Top 10 usuarios visible
   - [ ] Ranking correcto

5. **Notificación Push**
   - [ ] Recibe notificación en tiempo real
   - [ ] Al tocar, abre la app

### Resultado
- [ ] Login → Datos → Misiones → Leaderboard → Push
- [ ] Sin crashes ni timeouts
- [ ] Experiencia fluida

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 📋 Test 8: Base de Datos - Integridad de Datos

```sql
-- Ejecutar en MySQL para habby

-- Test 8.1: Verificar triggers están activos
SHOW TRIGGERS;
-- ✅ Esperado: Lista de triggers (min 3-5)

-- Test 8.2: Verificar procedures
SHOW PROCEDURE STATUS WHERE Db = 'habby';
-- ✅ Esperado: Procedures para rankings, ligas, etc.

-- Test 8.3: Contar registros clave
SELECT 
  (SELECT COUNT(*) FROM user WHERE deleted = 0) AS active_users,
  (SELECT COUNT(*) FROM tree) AS trees,
  (SELECT COUNT(*) FROM mission WHERE available = 1) AS available_missions,
  (SELECT COUNT(*) FROM ranking) AS rankings;
-- ✅ Esperado: Números > 0

-- Test 8.4: Verificar constraints (FKs)
SHOW CREATE TABLE user\G
-- ✅ Esperado: CONSTRAINT IDRol FOREIGN KEY...

-- Test 8.5: Test de trigger (actualizar árbol)
UPDATE tree SET level = level + 1 WHERE IDTree = 1;
-- ✅ Esperado: Ranking se actualiza automáticamente

-- Test 8.6: Verificar índices
SHOW INDEX FROM user;
-- ✅ Esperado: Índice en email (PRIMARY KEY, UNIQUE)
```

### Resultado
- [ ] Todos los triggers presentes
- [ ] Procedures funcionales
- [ ] Datos completos (no hay NULLs donde no deberían)
- [ ] Constraints aplicados

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 🚀 Test 9: Performance/Load

### Test de carga básico

```bash
# Usando Apache Bench (instalarlo primero)
# Windows: choco install apache-bench
# Mac: brew install httpd
# Linux: sudo apt install apache2-utils

# Test 1: 10 requests
ab -n 10 -c 1 https://3.151.237.193/api/users/leaderboard

# Test 2: Concurrency (5 simultáneos)
ab -n 50 -c 5 https://3.151.237.193/api/users/leaderboard

# ✅ Esperado:
# - Time per request: < 200ms
# - Failed requests: 0
```

### Test con token

```bash
# Más realista (con autenticación)
TOKEN="eyJhbGciOiJIUzI1NiIs..."

for i in {1..20}; do
  curl -X GET https://3.151.237.193/api/users/stats/1 \
    -H "Authorization: Bearer $TOKEN" \
    -k &
done
wait

# ✅ Esperado: Todos los requests retornan datos sin timeout
```

### Resultado
- [ ] Respuesta < 300ms por request
- [ ] Sin errores 500 bajo carga
- [ ] BD aguanta múltiples conexiones

**Status:** ✅ PASADO / ❌ FALLIDO

---

## 📊 Test 10: Logging y Monitoreo

### Backend Logs

```bash
# SSH en instancia EC2
ssh -i tu_pem.pem ubuntu@3.151.237.193

# Ver logs del backend
tail -f /var/log/syslog | grep -i habby
# O con PM2:
pm2 logs habby-backend

# ✅ Esperado: Logs de requests sin errores
```

### Nginx Logs

```bash
# Logs de Nginx
tail -f /var/log/nginx/habby_access.log
tail -f /var/log/nginx/habby_error.log

# ✅ Esperado:
# - 200 OK para requests exitosos
# - 401 para sin token
# - 500 minimal (0 idealmente)
```

### Resultado
- [ ] Logs muestran requests normales
- [ ] No hay errores repetidos
- [ ] Respuesta times razonables

**Status:** ✅ PASADO / ❌ FALLIDO

---

## ✅ Checklist Final de Verificación

Una vez todos los tests pasen:

- [ ] Test 1: BD conecta y datos íntegros
- [ ] Test 2: Backend/Nginx responde
- [ ] Test 3: Login funciona
- [ ] Test 4: Endpoints autenticados funcionan
- [ ] Test 5: Android conecta correctamente
- [ ] Test 6: FCM recibe notificaciones
- [ ] Test 7: Flujo completo sin crashes
- [ ] Test 8: Triggers y procedures activos
- [ ] Test 9: Performance aceptable
- [ ] Test 10: Logs limpios

---

## 🎯 Resumen de Resultados

| Test | Resultado | Notas |
|------|-----------|-------|
| 1. BD | ✅ / ❌ | |
| 2. Backend | ✅ / ❌ | |
| 3. Login | ✅ / ❌ | |
| 4. APIs | ✅ / ❌ | |
| 5. Android | ✅ / ❌ | |
| 6. FCM | ✅ / ❌ | |
| 7. Flujo | ✅ / ❌ | |
| 8. BD Integrity | ✅ / ❌ | |
| 9. Performance | ✅ / ❌ | |
| 10. Logs | ✅ / ❌ | |

**Veredicto Final:** ✅ MIGRACIÓN EXITOSA / ❌ REQUIERE AJUSTES

---

**Completado por:** _________________  
**Fecha:** _________________  
**Tiempo total de testing:** _________________  

---

**Próximos pasos:**
- [ ] Publicar en Google Play (si todo OK)
- [ ] Monitorear por 24h
- [ ] Comunicar a usuarios
