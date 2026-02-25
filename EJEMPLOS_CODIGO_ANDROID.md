# 💻 Ejemplos de Código: Adaptar Android a Habby Control Center

Aquí están los archivos que necesitas crear/modificar con ejemplos de código completo.

---

## 📁 Estructura de Archivos a Crear

```
app/src/main/java/com/example/habitree_app/
├── di/
│   └── NetworkModule.kt  (MODIFICAR)
├── data/
│   ├── remote/
│   │   ├── api/
│   │   │   ├── HabbyLoginApiService.kt  (CREAR)
│   │   │   ├── HabbyMissionApiService.kt  (CREAR)
│   │   │   ├── HabbyShopApiService.kt  (CREAR)
│   │   │   ├── HabbyQuizzApiService.kt  (CREAR)
│   │   │   └── HabbyLeaderboardApiService.kt  (CREAR)
│   │   └── dto/
│   │       ├── HabbyLoginRequest.kt  (CREAR)
│   │       ├── HabbyLoginResponse.kt  (CREAR)
│   │       ├── HabbyMission.kt  (CREAR)
│   │       └── ... (otros DTOs)
│   └── repository/
│       ├── AuthManager.kt  (USAR IGUAL)
│       └── HabbyMissionRepository.kt  (CREAR)
├── MyFirebaseMessagingService.kt  (MODIFICAR)
└── MainActivity.kt  (MODIFICAR)
```

---

## 1️⃣ NetworkModule.kt - MODIFICACIÓN

**Ubicación:** `app/src/main/java/com/example/habitree_app/di/NetworkModule.kt`

```kotlin
package com.example.habitree_app.di

import android.content.Context
import com.example.habitree_app.BuildConfig
import com.example.habitree_app.data.remote.AuthInterceptor
import com.example.habitree_app.data.remote.api.HabbyLoginApiService
import com.example.habitree_app.data.remote.api.HabbyMissionApiService
import com.example.habitree_app.data.remote.api.HabbyShopApiService
import com.example.habitree_app.data.remote.api.HabbyQuizzApiService
import com.example.habitree_app.data.remote.api.HabbyLeaderboardApiService
import com.example.habitree_app.data.repository.AuthManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .serializeNulls()
            .create()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        // ⚠️ SSL trust-all es SOLO para desarrollo
        // En producción usar certificados válidos
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, java.security.SecureRandom())

        val clientBuilder = OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .addInterceptor(authInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)

        // Solo agregar logging en debug
        if (BuildConfig.DEBUG) {
            clientBuilder.addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
        }

        return clientBuilder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            // ✅ CAMBIO PRINCIPAL: URL del backend Habby Control Center
            .baseUrl("http://localhost:4002/")  // Desarrollo
            // En producción sería:
            // .baseUrl("https://api.habby.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // ========== SERVICIOS HABBY ==========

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

    @Provides
    @Singleton
    fun provideHabbyShopApiService(retrofit: Retrofit): HabbyShopApiService {
        return retrofit.create(HabbyShopApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideHabbyQuizzApiService(retrofit: Retrofit): HabbyQuizzApiService {
        return retrofit.create(HabbyQuizzApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideHabbyLeaderboardApiService(retrofit: Retrofit): HabbyLeaderboardApiService {
        return retrofit.create(HabbyLeaderboardApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthManager(@ApplicationContext context: Context): AuthManager {
        return AuthManager(context)
    }
}
```

---

## 2️⃣ HabbyLoginApiService.kt - CREAR

**Ubicación:** `app/src/main/java/com/example/habitree_app/data/remote/api/HabbyLoginApiService.kt`

```kotlin
package com.example.habitree_app.data.remote.api

import com.example.habitree_app.data.remote.dto.HabbyLoginRequest
import com.example.habitree_app.data.remote.dto.HabbyLoginResponse
import com.example.habitree_app.data.remote.dto.HabbySignupRequest
import com.example.habitree_app.data.remote.dto.HabbySignupResponse
import com.example.habitree_app.data.remote.dto.RefreshTokenRequest
import com.example.habitree_app.data.remote.dto.RefreshTokenResponse
import com.example.habitree_app.data.remote.dto.SaveFCMTokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Servicio Retrofit para autenticación en Habby Control Center
 *
 * Endpoints:
 * - POST /api/users/login
 * - POST /api/users/signup
 * - POST /api/users/refresh-token
 * - POST /api/users/save-fcm-token
 */
interface HabbyLoginApiService {

    /**
     * Login con email y contraseña
     *
     * Retorna: JWT tokens (access + refresh) + datos del usuario
     */
    @POST("api/users/login")
    suspend fun login(
        @Body request: HabbyLoginRequest
    ): Response<HabbyLoginResponse>

    /**
     * Registrar nuevo usuario
     */
    @POST("api/users/signup")
    suspend fun signup(
        @Body request: HabbySignupRequest
    ): Response<HabbySignupResponse>

    /**
     * Renovar token de acceso usando refresh token
     *
     * Se llama cuando access token expira (15 minutos)
     */
    @POST("api/users/refresh-token")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<RefreshTokenResponse>

    /**
     * Guardar token FCM en backend
     *
     * Se llama cuando Firebase genera nuevo token
     */
    @POST("api/users/save-fcm-token")
    suspend fun saveFCMToken(
        @Body request: SaveFCMTokenRequest
    ): Response<Unit>
}
```

---

## 3️⃣ HabbyMissionApiService.kt - CREAR

**Ubicación:** `app/src/main/java/com/example/habitree_app/data/remote/api/HabbyMissionApiService.kt`

```kotlin
package com.example.habitree_app.data.remote.api

import com.example.habitree_app.data.remote.dto.HabbyMission
import com.example.habitree_app.data.remote.dto.CompleteMissionRequest
import com.example.habitree_app.data.remote.dto.SubmitEvidenceRequest
import com.example.habitree_app.data.remote.dto.SubmitEvidenceResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Servicio Retrofit para operaciones de misiones en Habby
 *
 * Endpoints:
 * - GET /api/missions/:userId - Obtener misiones disponibles
 * - POST /api/missions/complete - Completar misión
 * - POST /api/missions/submit-evidence - Enviar foto de evidencia
 */
interface HabbyMissionApiService {

    /**
     * Obtener todas las misiones disponibles para el usuario
     *
     * Retorna lista de misiones con estado (disponible, completada, pendiente revisión)
     */
    @GET("api/missions/{userId}")
    suspend fun getMissions(
        @Path("userId") userId: Int
    ): Response<List<HabbyMission>>

    /**
     * Marcar misión como completada
     *
     * El usuario debe proporcionar evidencia fotográfica
     */
    @POST("api/missions/complete")
    suspend fun completeMission(
        @Body request: CompleteMissionRequest
    ): Response<Unit>

    /**
     * Enviar foto de evidencia para la misión
     *
     * Próximamente: Soportará multipart/form-data con archivo
     * Actualmente: Enviar como base64 string
     */
    @POST("api/missions/submit-evidence")
    suspend fun submitEvidence(
        @Body request: SubmitEvidenceRequest
    ): Response<SubmitEvidenceResponse>
}
```

---

## 4️⃣ DTOs - Data Transfer Objects

### HabbyLoginRequest.kt

```kotlin
package com.example.habitree_app.data.remote.dto

/**
 * Request para login
 * POST /api/users/login
 */
data class HabbyLoginRequest(
    val email: String,
    val password: String
)
```

### HabbyLoginResponse.kt

```kotlin
package com.example.habitree_app.data.remote.dto

/**
 * Response del login
 * Incluye tokens JWT y datos básicos del usuario
 */
data class HabbyLoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: HabbyUserData
)

data class HabbyUserData(
    val id: Int,
    val email: String,
    val name: String,
    val role: String,  // "user", "moderator", "admin"
    val coins: Int,
    val level: Int
)
```

### HabbySignupRequest.kt

```kotlin
package com.example.habitree_app.data.remote.dto

data class HabbySignupRequest(
    val email: String,
    val password: String,
    val name: String
)

data class HabbySignupResponse(
    val success: Boolean,
    val message: String,
    val userId: Int?
)
```

### RefreshTokenRequest.kt

```kotlin
package com.example.habitree_app.data.remote.dto

/**
 * Request para renovar token de acceso
 * Se envía cuando access token expira
 */
data class RefreshTokenRequest(
    val refreshToken: String
)

/**
 * Response con nuevo token
 */
data class RefreshTokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int  // segundos hasta expiración
)
```

### SaveFCMTokenRequest.kt

```kotlin
package com.example.habitree_app.data.remote.dto

/**
 * Request para guardar FCM token en backend
 * Se envía cuando Firebase genera nuevo token
 */
data class SaveFCMTokenRequest(
    val fcmToken: String,
    val deviceName: String = "Android Device",
    val deviceVersion: String = android.os.Build.VERSION.RELEASE
)
```

### HabbyMission.kt

```kotlin
package com.example.habitree_app.data.remote.dto

/**
 * DTO para Misiones en Habby
 * Se mapea desde la tabla "mission" en la BD
 */
data class HabbyMission(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,  // "recycle", "water-save", "transport", etc.
    val rewardCoins: Int,
    val rewardCoupon: String?,  // Código del cupón si aplica
    val status: String,  // "available", "completed", "pending-review"
    val evidenceRequired: Boolean,
    val createdAt: String,
    val completedAt: String?
)

/**
 * Request para completar una misión
 */
data class CompleteMissionRequest(
    val userId: Int,
    val missionId: Int,
    val evidence: String?  // Base64 de la foto, o URL
)

/**
 * Request para enviar evidencia fotográfica
 */
data class SubmitEvidenceRequest(
    val missionId: Int,
    val userId: Int,
    val photoBase64: String  // Foto en base64
)

/**
 * Response al enviar evidencia
 */
data class SubmitEvidenceResponse(
    val success: Boolean,
    val message: String,
    val evidenceId: Int?,
    val status: String  // "pending", "approved", "rejected"
)
```

---

## 5️⃣ MyFirebaseMessagingService.kt - MODIFICACIÓN

```kotlin
package com.example.habitree_app

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.example.habitree_app.data.remote.api.HabbyLoginApiService
import com.example.habitree_app.data.remote.dto.SaveFCMTokenRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var habbyLoginApiService: HabbyLoginApiService

    /**
     * Se llama cuando llega una notificación push
     * 
     * El backend Habby puede enviar:
     * - Misión aprobada
     * - Nuevo cupón disponible
     * - Nueva misión
     * - Eventos del sistema
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("FCM", "Mensaje recibido de: ${remoteMessage.from}")

        // Datos del mensaje (custom payload)
        if (remoteMessage.data.isNotEmpty()) {
            Log.d("FCM", "Datos: ${remoteMessage.data}")

            // Ejemplo: procesar evento
            val eventType = remoteMessage.data["eventType"]
            val eventData = remoteMessage.data["data"]

            when (eventType) {
                "mission_approved" -> {
                    Log.d("FCM", "Misión aprobada: $eventData")
                    // Actualizar UI, actualizar coins, etc.
                }
                "new_mission" -> {
                    Log.d("FCM", "Nueva misión disponible: $eventData")
                }
                "coupon_earned" -> {
                    Log.d("FCM", "Nuevo cupón: $eventData")
                }
            }
        }

        // Notificación estándar (título + cuerpo)
        remoteMessage.notification?.let {
            Log.d("FCM", "Título: ${it.title}")
            Log.d("FCM", "Cuerpo: ${it.body}")
            
            // Mostrar notificación en barra
            showNotification(it.title ?: "Habby", it.body ?: "")
        }
    }

    /**
     * Se llama cuando Firebase genera o actualiza el token FCM
     * 
     * ✅ IMPORTANTE: Enviar el nuevo token al backend para poder
     *    enviar notificaciones push al usuario
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Nuevo token FCM: $token")

        // Enviar token al backend de Habby
        saveTokenToBackend(token)

        // Suscribirse a topic para broadcast notifications
        FirebaseMessaging.getInstance().subscribeToTopic("general")
        Log.d("FCM", "Suscrito a topic: general")
    }

    /**
     * Guardar FCM token en el backend
     * Se ejecuta cuando hay nuevo token o en cada login
     */
    private fun saveTokenToBackend(token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val request = SaveFCMTokenRequest(
                    fcmToken = token,
                    deviceName = android.os.Build.DEVICE,
                    deviceVersion = android.os.Build.VERSION.RELEASE
                )
                habbyLoginApiService.saveFCMToken(request)
                Log.d("FCM", "Token guardado en backend")
            } catch (e: Exception) {
                Log.e("FCM", "Error saving token to backend", e)
            }
        }
    }

    /**
     * Mostrar notificación en barra del sistema
     */
    private fun showNotification(title: String, body: String) {
        Log.d("FCM", "Notificación para mostrar: $title - $body")
        // Implementar NotificationManager si es necesario
    }
}
```

---

## 6️⃣ MainActivity.kt - MODIFICACIÓN

```kotlin
package com.example.habitree_app

import android.Manifest
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import android.util.Log

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("FCM", "Permiso de notificaciones otorgado")
        } else {
            Log.d("FCM", "Permiso de notificaciones denegado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ NUEVO: Pedir permiso de notificaciones (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            HabbyApp()
        }
    }
}

@Composable
fun HabbyApp() {
    // Obtener FCM token e inicializar Firebase
    LaunchedEffect(Unit) {
        initializeFirebase()
    }

    // Tu UI aquí
    // ...
}

/**
 * Inicializar Firebase Cloud Messaging
 */
fun initializeFirebase() {
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
        if (task.isSuccessful) {
            val token = task.result
            Log.d("FCM", "Token FCM obtenido: $token")

            // Suscribirse a topic para broadcast notifications
            FirebaseMessaging.getInstance().subscribeToTopic("general") { error ->
                if (error == null) {
                    Log.d("FCM", "Suscrito a topic: general")
                } else {
                    Log.e("FCM", "Error suscribiendo a topic", error)
                }
            }

            // Enviar token al backend en el siguiente login
            // (ya se hace en MyFirebaseMessagingService.onNewToken)
        } else {
            Log.e("FCM", "Error obteniendo token", task.exception)
        }
    }
}
```

---

## 7️⃣ Repository Pattern - HabbyMissionRepository.kt

```kotlin
package com.example.habitree_app.data.repository

import com.example.habitree_app.data.remote.api.HabbyMissionApiService
import com.example.habitree_app.data.remote.dto.HabbyMission
import com.example.habitree_app.data.remote.dto.CompleteMissionRequest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para manejar lógica de negocio de misiones
 * Actúa como intermediario entre UI y API
 */
@Singleton
class HabbyMissionRepository @Inject constructor(
    private val missionApiService: HabbyMissionApiService,
    private val authManager: AuthManager
) {

    /**
     * Obtener misiones disponibles del usuario
     */
    suspend fun getMissions(): Result<List<HabbyMission>> {
        return try {
            val userId = authManager.getUser()?.id
                ?: return Result.failure(Exception("Usuario no autenticado"))

            val response = missionApiService.getMissions(userId)

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Completar una misión
     */
    suspend fun completeMission(missionId: Int, evidence: String?): Result<Unit> {
        return try {
            val userId = authManager.getUser()?.id
                ?: return Result.failure(Exception("Usuario no autenticado"))

            val request = CompleteMissionRequest(
                userId = userId,
                missionId = missionId,
                evidence = evidence
            )

            val response = missionApiService.completeMission(request)

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

---

## 📋 Checklist de Implementación

- [ ] Crear todas las interfaces ApiService
- [ ] Crear todos los DTOs
- [ ] Modificar NetworkModule.kt con nueva URL
- [ ] Actualizar MyFirebaseMessagingService.kt
- [ ] Crear Repository para lógica de negocio
- [ ] Actualizar AuthManager si es necesario
- [ ] Añadir permisos en AndroidManifest.xml
- [ ] Compilar: `./gradlew clean assembleDebug`
- [ ] Testear login con Postman primero
- [ ] Testear en emulador Android

---

## 🧪 Testing con Postman

Antes de compilar Android, prueba tu backend:

```
1. Login
POST http://localhost:4002/api/users/login
Body: {"email": "test@example.com", "password": "password123"}

2. Obtener misiones (usar token del login)
GET http://localhost:4002/api/missions/1
Header: Authorization: Bearer [accessToken]

3. Completar misión
POST http://localhost:4002/api/missions/complete
Header: Authorization: Bearer [accessToken]
Body: {"userId": 1, "missionId": 1}
```

---

**¡Listo para adaptar tu Android a Habby! 🌱**

