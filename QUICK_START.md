# ⚡ Quick Start - 10 Minutos

¡Comienza la migración en 10 pasos rápidos!

---

## 🎯 Antes de Empezar

- ✅ Tener Android Studio abierto
- ✅ Tener acceso SSH a EC2 (3.151.237.193)
- ✅ Tener MySQL conectado a BD `habby`
- ✅ Haber generado hash bcrypt para admin

---

## ⚡ 10 Pasos Rápidos

### 1️⃣ Cambiar URL en Android (2 min)

**Archivo:** `app/src/main/java/com/example/habitree_app/di/NetworkModule.kt`

**Busca (línea ~85):**
```kotlin
.baseUrl("https://18.216.73.22/")
```

**Reemplaza por:**
```kotlin
.baseUrl("https://3.151.237.193/")
```

**Guarda el archivo** (Ctrl+S)

---

### 2️⃣ Compilar Android (2 min)

En terminal (carpeta raíz del proyecto):
```bash
./gradlew clean
./gradlew assembleDebug
```

✅ Cuando termine, APK está en: `app/build/outputs/apk/debug/app-debug.apk`

---

### 3️⃣ Actualizar .env Backend (1 min)

SSH en EC2:
```bash
ssh -i tu_keypair.pem ubuntu@3.151.237.193
nano /ruta/proyecto/backend/.env
```

Actualizar estas líneas:
```env
DB_HOST=3.151.237.193      # de 18.216.73.22
DB_USER=habbyadmin         # de usuarioremoto
DB_NAME=habby              # de javi3
DB_PASSWORD=[tu_contraseña_nueva]
```

Guardar: `Ctrl+X`, `Y`, `Enter`

---

### 4️⃣ Reiniciar Backend (1 min)

En la terminal SSH:
```bash
pm2 restart habby-backend
# O si usas npm:
# npm start
```

✅ Verificar: `pm2 status`

---

### 5️⃣ Crear Usuario Admin en BD (2 min)

En MySQL:
```sql
USE habby;

-- Copiar y ejecutar esto (reemplaza [HASH]):
INSERT INTO user (email, password, IDRol, deleted)
VALUES (
  'admin@habitree.com',
  '[HASH_BCRYPT_AQUI]',
  (SELECT IDRol FROM rol WHERE rol='admin'),
  0
);

-- Verificar:
SELECT * FROM user WHERE email='admin@habitree.com';
```

✅ Debe retornar 1 fila

---

### 6️⃣ Test 1: Login (1 min)

```bash
curl -X POST https://3.151.237.193/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@habitree.com","password":"tu_contraseña_admin"}' \
  -k
```

✅ Debe retornar JSON con `accessToken` y `refreshToken`

---

### 7️⃣ Test 2: Leaderboard (1 min)

Copiar el `accessToken` del test anterior, luego:
```bash
TOKEN="eyJhbGci..."
curl -X GET https://3.151.237.193/api/users/leaderboard \
  -H "Authorization: Bearer $TOKEN" \
  -k
```

✅ Debe retornar array de usuarios

---

### 8️⃣ Test 3: Android Login (MANUAL)

1. Instalar APK en emulador: `./gradlew installDebug`
2. Abrir app
3. Login con: `admin@habitree.com` / `tu_contraseña_admin`
4. ✅ Debe cargar pantalla principal

---

### 9️⃣ Test 4: Firebase (MANUAL)

1. Abrir Logcat en Android Studio
2. Buscar: `Token Firebase:`
3. Ir a Firebase Console > Cloud Messaging > Send message
4. Topic: `general`
5. ✅ Notificación debe llegar al dispositivo

---

### 🔟 Publicar en Play Store (MANUAL)

1. Compilar release: `./gradlew bundleRelease`
2. Ir a Google Play Console
3. Release > New release
4. Subir AAB: `app/build/outputs/bundle/release/app-release.aab`
5. ✅ Publicar (staged rollout recomendado)

---

## ✅ Verificación Rápida

```bash
# Todo debe retornar sin errores:

# BD
mysql -h 3.151.237.193 -u habbyadmin -p -e "USE habby; SELECT COUNT(*) FROM user;"

# API
curl -k https://3.151.237.193/api/users/login

# Android Log
adb logcat | grep -i "3.151.237.193"
```

---

## 🚨 Si Algo Falla

| Problema | Solución |
|----------|----------|
| `Connection refused` en curl | Backend no está corriendo. Revisar: `pm2 logs habby-backend` |
| `401 Unauthorized` en login | Contraseña admin incorrecta. Revisar hash bcrypt generado |
| App no conecta | BASE_URL aún tiene `18.216.73.22`. Verificar NetworkModule.kt |
| FCM no recibe token | Revisar permisos en AndroidManifest.xml |
| BD "Connection refused" | 3.151.237.193:3306 no accesible. Verificar security group AWS |

---

## 📞 Documentación Completa

Si necesitas más detalles:

- **Paso a paso:** [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md)
- **Tests detallados:** [`TESTING_VERIFICATION.md`](TESTING_VERIFICATION.md)
- **SQL templates:** [`SQL_TEMPLATES.md`](SQL_TEMPLATES.md)
- **Índice:** [`INDICE.md`](INDICE.md)

---

## ⏱️ Timeline Esperado

- **Pasos 1-5:** 10 minutos
- **Pasos 6-7:** 5 minutos
- **Pasos 8-9:** 15 minutos (testing manual)
- **Paso 10:** 5 minutos
- **TOTAL:** ~35 minutos para migración básica
- **Con testing completo:** 2-3 horas

---

## 🎯 Estado Final

Al terminar todos los pasos:

- ✅ Android conecta a `3.151.237.193`
- ✅ Backend responde con datos de BD `habby`
- ✅ Usuario admin logueado exitosamente
- ✅ Leaderboard y misiones cargan
- ✅ FCM recibe notificaciones
- ✅ App publicada en Google Play

---

**¡Éxito! 🚀**

Para detalles más específicos, consulta los otros documentos.
