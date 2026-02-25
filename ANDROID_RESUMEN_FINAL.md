# 📱 RESUMEN: Cómo Android Se Conecta a BD y Firebase

Tu pregunta: **"¿En Android cómo este proyecto se está conectando a la base de datos y a firebase?"**

---

## 🎯 La Respuesta Rápida

### Android **NO conecta directamente** a la BD

```
┌──────────────┐
│  Android App │
│  (Kotlin)    │
└────────┬─────┘
         │ HTTP/HTTPS
         │ REST API
         │
┌────────▼──────────────────┐
│   Backend (Node.js)        │
│   (La que conecta a BD)    │
└────────┬──────────────────┘
         │ TCP
         │ mysql/mariab
         │
┌────────▼──────────────────┐
│   MySQL/MariaDB            │
│   (Base de Datos)          │
└───────────────────────────┘
```

---

## 🔌 Las 3 Conexiones Importantes

### 1️⃣ Retrofit (HTTP REST API)

**¿Cómo?** Android hace requests HTTP al backend usando **Retrofit**

**Archivo:** `NetworkModule.kt`

```kotlin
.baseUrl("https://18.216.73.22/")  // Backend Node.js
```

**Flujo:**
```
Android App (Retrofit)
    ↓ POST /api/users/login
Node.js Backend
    ↓ Query MySQL
MySQL Database
```

**Ejemplos de API calls:**
- `POST /api/users/login` → retorna JWT token
- `GET /api/missions/1` → retorna lista de misiones
- `POST /api/missions/complete` → completar misión

### 2️⃣ SharedPreferences (Almacenamiento Local)

**¿Cómo?** Android guarda el JWT token en **SharedPreferences** encriptado

**Archivo:** `AuthManager.kt`

```kotlin
private val prefs: SharedPreferences = 
    context.getSharedPreferences("habby_auth", MODE_PRIVATE)

// Guardar tokens después del login
prefs.edit()
    .putString(KEY_ACCESS_TOKEN, accessToken)
    .putString(KEY_REFRESH_TOKEN, refreshToken)
    .apply()
```

**Qué se guarda:**
- `access_token` (válido 15 minutos)
- `refresh_token` (válido 30 días)
- `user_data` (email, nombre, rol)

**Cada request HTTP incluye automáticamente:**
```
Header: Authorization: Bearer [access_token]
```

### 3️⃣ Firebase Cloud Messaging (Push Notifications)

**¿Cómo?** Firebase envía notificaciones push al móvil

**Archivo:** `MyFirebaseMessagingService.kt`

```kotlin
override fun onMessageReceived(remoteMessage: RemoteMessage) {
    // Se ejecuta cuando llega notificación del backend
}

override fun onNewToken(token: String) {
    // Se ejecuta cuando Firebase genera nuevo token
    // El token se debe enviar al backend
}
```

**Flujo:**
```
Backend (Node.js)
    ↓ Firebase Admin SDK
Firebase Cloud Messaging
    ↓ Push
Android App (onMessageReceived)
```

---

## 📊 Arquitectura Actual vs Habby Control Center

### Arquitectura Actual (TRIBU)

```
┌─────────────────────────────────────┐
│        Android (Kotlin)              │
│  - Jetpack Compose UI                │
│  - Retrofit (12 ApiServices)          │
│  - AuthManager (SharedPreferences)    │
│  - Firebase FCM                       │
└──────────────┬──────────────────────┘
               │ HTTPS
┌──────────────▼──────────────────────┐
│   Backend: 18.216.73.22              │
│   - Node.js + Express                │
│   - MariaDB: javi3 / usuarioremoto   │
│   - Firebase: habbybyzyber project   │
└──────────────┬──────────────────────┘
               │ MySQL
┌──────────────▼──────────────────────┐
│   AWS RDS MariaDB                    │
│   - user, tree, mission, quiz, shop  │
│   - ranking, rewards, leagues        │
└─────────────────────────────────────┘
```

### Habby Control Center (NUEVO)

```
┌─────────────────────────────────────┐
│        Android (Kotlin)              │
│  - Jetpack Compose UI                │
│  - Retrofit (Nuevos ApiServices)     │
│  - AuthManager (REUTILIZAR)          │
│  - Firebase FCM (REUTILIZAR)         │
└──────────────┬──────────────────────┘
               │ HTTP (dev) o HTTPS (prod)
┌──────────────▼──────────────────────┐
│   Backend: localhost:4002            │
│   - Node.js + Express                │
│   - MySQL: habby / root              │
│   - Firebase: nuevo proyecto         │
└──────────────┬──────────────────────┘
               │ MySQL
┌──────────────▼──────────────────────┐
│   Servidor Local MySQL               │
│   - user, mission, evidence, coupon  │
│   - league, shop, quiz, reward       │
└─────────────────────────────────────┘
```

---

## 🔄 Cómo Cambiar de Backend

### Cambio 1: URL Base

**Antes:**
```kotlin
.baseUrl("https://18.216.73.22/")
```

**Después:**
```kotlin
.baseUrl("http://localhost:4002/")  // Desarrollo
.baseUrl("https://api.habby.com/")   // Producción
```

### Cambio 2: Endpoints API

Habby tiene estos endpoints (ver tu backend):

```
POST /api/users/login
POST /api/users/signup
POST /api/users/refresh-token
POST /api/users/save-fcm-token
GET  /api/missions/{userId}
POST /api/missions/complete
POST /api/missions/submit-evidence
GET  /api/shop/{userId}
POST /api/shop/buy
GET  /api/users/{userId}/rewards
GET  /api/users/leaderboard
```

### Cambio 3: DTOs (Estructura de Datos)

Los DTOs deben coincidir con la BD de Habby. Si tu BD tiene columnas diferentes, ajusta los data classes:

```kotlin
// Habby Control Center
data class HabbyMission(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,           // "recycle", "water-save"
    val rewardCoins: Int,
    val rewardCoupon: String?,      // Nuevo: cupones
    val status: String,              // "available", "completed", "pending-review"
    val evidenceRequired: Boolean    // Nuevo: requiere foto
)
```

---

## 📋 Archivos Creados para Adaptación

He creado **4 documentos** para ti:

### 📖 ANDROID_CONEXION_A_BACKEND.md
- Explicación detallada de cada conexión
- Diagramas de arquitectura
- Tabla comparativa antes/después

### 💻 EJEMPLOS_CODIGO_ANDROID.md
- Código completo de los 7 archivos principales
- Todos los DTOs con comentarios
- Repository pattern
- Ejemplos funcionales

### 🚀 PASOS_PRACTICOS_30MIN.md
- **Paso a paso para implementar en 30 minutos**
- 8 pasos prácticos con código
- Checklist de errores comunes
- Cómo testear con Postman

### 📱 ESTE DOCUMENTO (Resumen)
- Respuesta corta y clara
- Comparación antes/después
- Lo que necesitas saber

---

## 🎯 Para Adaptar Tu Android a Habby Control Center

### Los 4 cambios principales:

1. **Base URL** (1 línea)
   ```kotlin
   .baseUrl("http://localhost:4002/")
   ```

2. **New ApiServices** (crear 5-6 interfaces)
   - HabbyLoginApiService
   - HabbyMissionApiService
   - HabbyShopApiService
   - HabbyLeaderboardApiService
   - HabbyQuizzApiService

3. **DTOs** (crear 10-15 data classes)
   - HabbyMission
   - CompleteMissionRequest
   - SubmitEvidenceRequest
   - SaveFCMTokenRequest
   - etc.

4. **Firebase** (opcional)
   - Crear nuevo proyecto en Firebase Console
   - Descargar nuevo `google-services.json`
   - O reutilizar proyecto existente

### Lo que **NO** necesita cambiar:

- ✅ AuthManager.kt (reutilizar igual)
- ✅ MyFirebaseMessagingService.kt (misma lógica)
- ✅ MainActivity.kt (misma inicialización)
- ✅ SharedPreferences (misma estructura)
- ✅ JWT token flow (igual: 15min access + 30d refresh)

---

## 🧪 Testing Recomendado

### 1. Antes de compilar Android

Testea tu backend primero con Postman:

```
POST http://localhost:4002/api/users/login
{
  "email": "test@example.com",
  "password": "password123"
}
```

### 2. Después de cambiar NetworkModule.kt

```bash
./gradlew clean assembleDebug
```

### 3. En el emulador Android

- Login con usuario de tu BD
- Verificar Logcat para ver requests/responses
- Verificar que FCM token se obtiene
- Test de endpoints GET/POST

---

## 📞 Preguntas Frecuentes

**P: ¿Android conecta a MySQL directamente?**  
R: NO. Android → Retrofit → HTTP → Node.js → MySQL

**P: ¿Dónde están las credenciales de BD?**  
R: En `.env` del backend (NO están en Android)

**P: ¿Por qué 2 tokens (access + refresh)?**  
R: Access corta duración (15min) por seguridad. Refresh larga duración (30d) para no pedir contraseña constantemente.

**P: ¿Firebase necesita conexión a BD?**  
R: NO. Firebase solo envía notificaciones. El backend guarda los tokens FCM.

**P: ¿Qué pasa si el token expira?**  
R: AuthInterceptor detecta 401 y usa refresh token automáticamente.

**P: ¿Cómo sabe Android a qué servidor conectar?**  
R: Base URL está hardcodeada en NetworkModule.kt. Se puede usar BuildConfig para ambiente.

---

## 🚀 Próximos Pasos

1. Leer **PASOS_PRACTICOS_30MIN.md** (está en la carpeta raíz)
2. Seguir los 8 pasos
3. Compilar y testear
4. Crear más ApiServices según necesites

---

## 📚 Documentación Adicional

Si necesitas más detalles:

| Aspecto | Documento |
|--------|-----------|
| Paso a paso en 30 min | `PASOS_PRACTICOS_30MIN.md` |
| Código completo | `EJEMPLOS_CODIGO_ANDROID.md` |
| Arquitectura detallada | `ANDROID_CONEXION_A_BACKEND.md` |
| Índice general | `INDICE.md` |

---

## ✅ Resumen Ejecutivo

| Aspecto | Cómo Funciona |
|--------|-------|
| **BD** | Android NO conecta. Backend conecta via MySQL. Android solo consume API. |
| **API** | Retrofit + HTTP REST. Base URL en NetworkModule.kt |
| **Auth** | JWT tokens + SharedPreferences. AccessToken corta duración, RefreshToken larga. |
| **Firebase** | Push notifications. Token se guarda en backend. MyFirebaseMessagingService recibe notificaciones. |
| **Adaptación** | 1 cambio URL + 5 nuevos ApiServices + 10 DTOs = ~30 minutos |

---

## 🎯 Cambio Clave Recordar

```kotlin
// ANTES (TRIBU)
.baseUrl("https://18.216.73.22/")

// DESPUÉS (Habby)
.baseUrl("http://localhost:4002/")
```

Ese es el cambio principal. Todo lo demás sigue el mismo patrón.

---

**¡Ahora entiende exactamente cómo tu Android se conecta a BD y Firebase! 🌱**

Ve a `PASOS_PRACTICOS_30MIN.md` cuando estés listo para implementar.

