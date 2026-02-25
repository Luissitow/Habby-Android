# 🔗 Guía: Adaptar Conexión Android a Habby Control Center

Este documento explica cómo el Android actual se conecta a BD y Firebase, y cómo adaptarlo a tu nuevo backend Habby.

---

## 📱 Arquitectura Actual del Android (TRIBU)

```
┌─────────────────────────────────────────────────────────────────┐
│                    ANDROID APP (Kotlin)                         │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ Jetpack Compose UI                                       │  │
│  │ (IntroScreen, LoginScreen, HomeScreen, etc)              │  │
│  └──────────┬─────────────────────────────────────────────┘  │
│             │                                                 │
│  ┌──────────▼─────────────────────────────────────────────┐  │
│  │ Hilt Dependency Injection                               │  │
│  │ (NetworkModule: proporciona Retrofit, OkHttp, etc)     │  │
│  └──────────┬─────────────────────────────────────────────┘  │
│             │                                                 │
│  ┌──────────▼──────────────────┬──────────────────────────┐  │
│  │ Retrofit Services (12+)      │ AuthManager              │  │
│  │ - LoginApiService            │ (SharedPreferences)      │  │
│  │ - MissionApiService          │ - Guarda tokens JWT      │  │
│  │ - InventoryApiService        │ - Guarda user data       │  │
│  │ - LeaderboardService         │ - Gestiona sesión        │  │
│  │ - QuizzService               │ - StateFlow para UI      │  │
│  │ - etc.                       │                          │  │
│  └──────────┬────────────────────────────────────────────┘  │
│             │                                                 │
│  ┌──────────▼─────────────────────────────────────────────┐  │
│  │ AuthInterceptor (OkHttp)                                │  │
│  │ - Inyecta header Authorization: Bearer [token]         │  │
│  │ - Maneja refresh de tokens automático                  │  │
│  └──────────┬─────────────────────────────────────────────┘  │
│             │                                                 │
│  ┌──────────▼─────────────────────────────────────────────┐  │
│  │ Firebase Cloud Messaging                                │  │
│  │ - MyFirebaseMessagingService                            │  │
│  │ - Recibe push notifications                             │  │
│  │ - onMessageReceived()                                   │  │
│  │ - onNewToken() - sincroniza token FCM con backend      │  │
│  └──────────┬─────────────────────────────────────────────┘  │
│             │                                                 │
└─────────────┼─────────────────────────────────────────────────┘
              │ HTTPS (REST API)
              │
┌─────────────▼──────────────────────────────────────────────────┐
│    BACKEND (Node.js + Express)                                 │
│    URL: https://18.216.73.22/                                  │
│    Endpoints: /api/users, /api/missions, /api/shop, etc        │
│                                                                  │
│    ├─ Valida JWT tokens                                         │
│    ├─ Conecta a MySQL                                           │
│    ├─ Envía push via Firebase FCM                              │
│    └─ Retorna datos en JSON                                     │
└──────────────────────────────────────────────────────────────────┘
```

---

## 🔌 Conexión 1: Retrofit (API REST)

### ¿Cómo funciona actualmente?

**Archivo:** `app/src/main/java/com/example/habitree_app/di/NetworkModule.kt`

```kotlin
@Provides
@Singleton
fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://18.216.73.22/")  // ← URL base actual
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
}
```

**Qué hace:**
1. Define la URL base de todos los endpoints
2. Configura cliente HTTP con SSL bypass (para desarrollo)
3. Configura interceptor de autenticación (AuthInterceptor)
4. Usa Gson para serialización/deserialización JSON

### 12+ Servicios Retrofit (Interfaces)

Cada servicio es una interfaz que define endpoints:

```kotlin
// Ejemplo: LoginApiService.kt
interface LoginApiService {
    @POST("api/users/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/users/refresh-token")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<RefreshTokenResponse>
}
```

---

## 🔑 Conexión 2: Autenticación JWT + SharedPreferences

### ¿Cómo funciona actualmente?

**Archivo:** `app/src/main/java/com/example/habitree_app/data/repository/AuthManager.kt`

```kotlin
@Singleton
class AuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Guarda tokens en SharedPreferences (almacenamiento local encriptado)
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("habby_auth", Context.MODE_PRIVATE)
    
    private val _sessionState = MutableStateFlow(false)
    val sessionState: StateFlow<Boolean> = _sessionState
    
    // Guarda tokens después del login
    fun saveTokens(accessToken: String, refreshToken: String, expiresAt: Long) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_REFRESH_TOKEN_EXPIRES, expiresAt)
            .apply()
    }
    
    // Guarda datos del usuario
    fun saveUser(user: UserDomain) {
        val userJson = gson.toJson(user)
        prefs.edit()
            .putString(KEY_USER, userJson)
            .apply()
    }
    
    // Verifica si está logueado
    fun isLoggedIn(): Boolean {
        val hasToken = prefs.contains(KEY_ACCESS_TOKEN)
        val hasUser = getUser() != null
        val notExpired = !isRefreshTokenExpired()
        return hasToken && hasUser && notExpired
    }
}
```

**Qué hace:**
- Almacena tokens JWT (acceso + refresh) localmente
- Almacena datos del usuario (email, nombre, rol)
- Proporciona StateFlow para observar cambios de sesión
- Verifica si el refresh token expiró
- Limpia sesión al logout

### AuthInterceptor (Auto-inyecta token)

```kotlin
// Cada request HTTP incluye automáticamente:
// Header: Authorization: Bearer [access_token]

class AuthInterceptor(private val authManager: AuthManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Si hay token, lo agrega al header
        val token = authManager.getAccessToken()
        val newRequest = if (token != null) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }
        
        return chain.proceed(newRequest)
    }
}
```

---

## 🔔 Conexión 3: Firebase Cloud Messaging (Push Notifications)

### ¿Cómo funciona actualmente?

**Archivo:** `app/src/main/java/com/example/habitree_app/MyFirebaseMessagingService.kt`

```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    
    // Se llama cuando llega una notificación push
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        // Datos del mensaje
        remoteMessage.data.isNotEmpty().let {
            Log.d("FCM", "Datos: ${remoteMessage.data}")
        }
        
        // Título y cuerpo de la notificación
        remoteMessage.notification?.let {
            Log.d("FCM", "Notificación: ${it.body}")
        }
    }
    
    // Se llama cuando Firebase genera/actualiza el token
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Nuevo token FCM: $token")
        
        // El backend debería guardar este token para enviar notificaciones
        // Típicamente se envía al backend en el siguiente login
    }
}
```

**En MainActivity:**

```kotlin
@Composable
fun MainActivity() {
    // Obtener token FCM
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
        if (task.isSuccessful) {
            val token = task.result
            Log.d("FCM", "Token: $token")
            
            // Suscribirse a topic para broadcast notifications
            FirebaseMessaging.getInstance().subscribeToTopic("general")
        }
    }
}
```

**Configuración en build.gradle.kts:**

```kotlin
dependencies {
    implementation(platform("com.google.firebase:firebase-bom:34.3.0"))
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-analytics")
}
```

**Configuración en AndroidManifest.xml:**

```xml
<!-- Declarar el servicio de Firebase -->
<service
    android:name=".MyFirebaseMessagingService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>

<!-- Clave de API de Google (para Google Sign-In) -->
<meta-data
    android:name="com.google.android.gms.version"
    android:value="@integer/google_play_services_version" />
```

**google-services.json:**

```json
{
  "project_info": {
    "project_id": "habbybyzyber",
    "project_number": "53597663363"
  },
  "client": [{
    "client_info": {
      "mobilesdk_app_id": "1:53597663363:android:...",
      "android_client_info": {
        "package_name": "com.example.habby_app"
      }
    },
    "api_key": [
      {
        "current_key": "AIzaSyBc0eolbjtUZOChWomv8ihf55WXoGDbA_A"
      }
    ],
    "services": {
      "appinvite_service": {
        "other_platform_oauth_client": []
      }
    }
  }],
  "configuration_version": "1"
}
```

---

## ⚙️ Cómo Adaptar a Habby Control Center

Tu backend está en `http://localhost:4002` (Node.js Express). Aquí está cómo adaptarlo:

### 1️⃣ Cambiar URL Base de Retrofit

**Archivo:** `app/src/main/java/com/example/habitree_app/di/NetworkModule.kt`

```kotlin
@Provides
@Singleton
fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
    return Retrofit.Builder()
        .baseUrl("http://localhost:4002/")  // ← Cambiar a tu backend Habby
        // O si es producción con HTTPS:
        // .baseUrl("https://tu-dominio.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
}
```

### 2️⃣ Crear Nuevos Servicios Retrofit para Habby

Tu backend expone estos endpoints. Crea interfaces como:

```kotlin
// app/src/main/java/com/example/habby_app/data/remote/api/HabbyLoginApiService.kt
interface HabbyLoginApiService {
    @POST("api/users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("api/users/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<RefreshTokenResponse>
    
    @POST("api/users/signup")
    suspend fun signup(@Body request: SignupRequest): Response<SignupResponse>
}

// app/src/main/java/com/example/habitree_app/data/remote/api/HabbyMissionApiService.kt
interface HabbyMissionApiService {
    @GET("api/missions/{userId}")
    suspend fun getMissions(@Path("userId") userId: String): Response<List<Mission>>
    
    @POST("api/missions/complete")
    suspend fun completeMission(@Body request: CompleteMissionRequest): Response<CompleteMissionResponse>
    
    @POST("api/missions/submit-evidence")
    suspend fun submitEvidence(@Body request: SubmitEvidenceRequest): Response<SubmitEvidenceResponse>
}

// Otros servicios para:
// - Shop (comprar items)
// - Rewards (cupones)
// - Quizzes (preguntas)
// - Leaderboard (ranking)
```

**Agregar a NetworkModule.kt:**

```kotlin
@Provides
@Singleton
fun provideHabbyLoginApiService(retrofit: Retrofit): HabbyLoginApiService {
    return retrofit.create(HabbyLoginApiService::class.java)
}

@Provides
@Singleton
fun provideHabbyMissionApiService(retrofit: Retrofit): HabbyMissionApiService {
    return retrofit.create(HabbyMissionApiService::class.java)
}
```

### 3️⃣ Los Datos Models Deben Coincidir con tu BD

Revisa la estructura de tu BD Habby y crea data classes que coincidan:

```kotlin
// app/src/main/java/com/example/habitree_app/data/remote/dto/

// Para /api/users/login
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserResponse
)

data class UserResponse(
    val id: Int,
    val email: String,
    val name: String,
    val role: String,
    val coins: Int,
    val level: Int
)

// Para /api/missions/complete
data class CompleteMissionRequest(
    val userId: Int,
    val missionId: Int,
    val evidence: String  // URL de la foto o base64
)

data class CompleteMissionResponse(
    val success: Boolean,
    val message: String,
    val reward: RewardData
)

// Más models según tus endpoints...
```

### 4️⃣ Firebase (Notificaciones Push)

Tu backend puede enviar notificaciones. Necesita:

1. **Crear nuevo proyecto Firebase** o reutilizar uno
   - Ir a https://console.firebase.google.com
   - Crear proyecto "Habby-Control-Center"
   - Descagar `google-services.json`

2. **Actualizar google-services.json:**
   ```json
   {
     "project_info": {
       "project_id": "habby-control-center",
       "project_number": "..."
     }
   }
   ```

3. **Backend debe guardar FCM tokens:**
   - Cuando `onNewToken()` se ejecuta, enviar token al backend
   
   ```kotlin
   // En MainActivity o AuthManager
   override fun onNewToken(token: String) {
       super.onNewToken(token)
       
       // Enviar token al backend para guardarlo
       CoroutineScope(Dispatchers.IO).launch {
           try {
               val request = SaveFCMTokenRequest(token)
               habbyLoginApiService.saveFCMToken(request)
           } catch (e: Exception) {
               Log.e("FCM", "Error saving token", e)
           }
       }
   }
   ```

4. **Backend puede enviar notificaciones:**
   ```typescript
   // En tu backend Node.js (Habby Control Center)
   const admin = require('firebase-admin');
   
   // Enviar a un usuario específico (por su FCM token)
   await admin.messaging().send({
       token: userFCMToken,
       notification: {
           title: 'Misión Aprobada',
           body: 'Tu misión fue validada. ¡Cupón liberado!'
       }
   });
   
   // O enviar a topic
   await admin.messaging().send({
       topic: 'general',
       notification: {
           title: 'Nuevo Evento',
           body: 'Hay nuevas misiones disponibles'
       }
   });
   ```

---

## 📊 Tabla de Comparación

| Aspecto | Android Actual | Habby Control Center |
|--------|---|---|
| **URL Base** | `https://18.216.73.22/` | `http://localhost:4002/` (dev) o `https://tu-dominio/` (prod) |
| **BD** | MariaDB en AWS | MySQL en servidor local |
| **Auth** | JWT (15min) + Refresh (30d) | JWT (15min) + Refresh (30d) - ¡IGUAL! |
| **Storage Local** | SharedPreferences (habby_auth) | SharedPreferences (igual, reutilizar) |
| **Firebase Project** | habbybyzyber | nuevo proyecto (habby-control-center) |
| **Endpoints** | 12+ services | Tus nuevos endpoints del backend |
| **Push Notifs** | FCM topic "general" | Mismo sistema, diferentes rules |

---

## 🚀 Checklist de Implementación

- [ ] Cambiar `.baseUrl()` en NetworkModule.kt
- [ ] Crear nuevas interfaces ApiService para tus endpoints
- [ ] Crear data classes que coincidan con tu BD
- [ ] Crear nuevo proyecto Firebase (o reutilizar)
- [ ] Actualizar `google-services.json`
- [ ] Implementar método para enviar FCM token al backend
- [ ] Actualizar AndroidManifest.xml si cambió package name
- [ ] Probar login con credenciales de tu BD Habby
- [ ] Probar endpoints GET/POST con Postman primero
- [ ] Compilar APK de debug y testear

---

## 📝 Ejemplo Completo: Login en Habby Control Center

### Backend Node.js espera:
```
POST /api/users/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}

Responde con:
{
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John",
    "role": "user"
  }
}
```

### Android hace:
```kotlin
// 1. Crear request
val loginRequest = LoginRequest(
    email = "user@example.com",
    password = "password123"
)

// 2. Llamar a API (vía Retrofit)
val response = habbyLoginApiService.login(loginRequest)

// 3. Guardar tokens
authManager.saveTokens(
    response.accessToken,
    response.refreshToken,
    expiresAt = System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000) // 30 días
)

// 4. Guardar usuario
authManager.saveUser(
    UserDomain(
        id = response.user.id,
        email = response.user.email,
        name = response.user.name
    )
)

// 5. Navigator a Home
navController.navigate("home")
```

---

## 🔐 Seguridad: Cambios a Considerar

Tu backend Node.js tiene:

```env
ENCRYPTION_KEY=clave_hex_64_caracteres
```

Si quieres encriptar datos sensibles en el móvil también, puedes usar Tink:

```kotlin
// build.gradle.kts
dependencies {
    implementation("com.google.crypto.tink:tink-android:1.10.0")
}

// Encriptar datos sensibles localmente
val encryptedData = EncryptionHelper.encrypt(sensitiveData, context)
prefs.edit().putString("encrypted", encryptedData).apply()
```

---

## 📞 Diferencias Clave

| Old Backend | New Backend Habby |
|---|---|
| IP: 18.216.73.22 | localhost:4002 |
| Tablas: user, tree, mission, quiz, shop, rewards, ranking | Tablas: user, mission, evidence, reward, coupon, league, quiz |
| Endpoints: /api/users, /api/missions, /api/shop, /api/quizzes | Endpoints: /api/users, /api/missions, /api/missions/submit-evidence, /api/shop, /api/quizzes |
| Autenticación: JWT (igual) | Autenticación: JWT (igual) |
| Push: FCM tema "general" | Push: FCM (mismo sistema) |

---

## ✅ Checklist Final

Antes de compilar:

- [ ] BASE_URL está apuntando a tu servidor
- [ ] Todos los ApiServices están creados
- [ ] Todos los data classes coinciden con tu BD
- [ ] AuthManager sigue siendo utilizado igual
- [ ] MyFirebaseMessagingService está actualizado
- [ ] google-services.json tiene el proyecto Firebase correcto
- [ ] AndroidManifest.xml tiene servicio FCM declarado
- [ ] build.gradle.kts tiene dependencias correctas
- [ ] Compilas sin errores: `./gradlew clean assembleDebug`

---

**¡Listo para adaptar tu Android a Habby Control Center! 🌱**

