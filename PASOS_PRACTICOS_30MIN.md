# 🚀 Pasos Prácticos: Adaptar Android a Habby en 30 Minutos

Guía rápida para hacer los cambios necesarios.

---

## ⏱️ Timeline

- **Paso 1-2:** 5 minutos (Modificar NetworkModule)
- **Paso 3-5:** 10 minutos (Crear ApiServices y DTOs)
- **Paso 6-7:** 10 minutos (Actualizar Firebase)
- **Paso 8:** 5 minutos (Compilar y testear)

---

## 🔧 Paso 1: Modificar NetworkModule.kt

1. Abre: `app/src/main/java/com/example/habitree_app/di/NetworkModule.kt`
2. Busca la línea:
   ```kotlin
   .baseUrl("https://18.216.73.22/")
   ```
3. Reemplaza por:
   ```kotlin
   .baseUrl("http://localhost:4002/")
   ```
4. **Guarda el archivo** (Ctrl+S)

✅ **HECHO**

---

## 🔧 Paso 2: Agregar servicios Habby a NetworkModule.kt

Añade estas líneas al final de la clase `NetworkModule`:

```kotlin
// Servicios Habby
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
fun provideHabbyLeaderboardApiService(retrofit: Retrofit): HabbyLeaderboardApiService {
    return retrofit.create(HabbyLeaderboardApiService::class.java)
}
```

✅ **HECHO**

---

## 🔧 Paso 3: Crear HabbyLoginApiService.kt

1. Click derecho en carpeta: `app/src/main/java/com/example/habitree_app/data/remote/api/`
2. New > Kotlin File/Class
3. Nombre: `HabbyLoginApiService`
4. Pega este contenido:

```kotlin
package com.example.habitree_app.data.remote.api

import com.example.habitree_app.data.remote.dto.HabbyLoginRequest
import com.example.habitree_app.data.remote.dto.HabbyLoginResponse
import com.example.habitree_app.data.remote.dto.RefreshTokenRequest
import com.example.habitree_app.data.remote.dto.RefreshTokenResponse
import com.example.habitree_app.data.remote.dto.SaveFCMTokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface HabbyLoginApiService {
    @POST("api/users/login")
    suspend fun login(@Body request: HabbyLoginRequest): Response<HabbyLoginResponse>

    @POST("api/users/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<RefreshTokenResponse>

    @POST("api/users/save-fcm-token")
    suspend fun saveFCMToken(@Body request: SaveFCMTokenRequest): Response<Unit>
}
```

✅ **HECHO**

---

## 🔧 Paso 4: Crear HabbyMissionApiService.kt

1. Click derecho en carpeta: `app/src/main/java/com/example/habitree_app/data/remote/api/`
2. New > Kotlin File/Class
3. Nombre: `HabbyMissionApiService`
4. Pega:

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

interface HabbyMissionApiService {
    @GET("api/missions/{userId}")
    suspend fun getMissions(@Path("userId") userId: Int): Response<List<HabbyMission>>

    @POST("api/missions/complete")
    suspend fun completeMission(@Body request: CompleteMissionRequest): Response<Unit>

    @POST("api/missions/submit-evidence")
    suspend fun submitEvidence(@Body request: SubmitEvidenceRequest): Response<SubmitEvidenceResponse>
}
```

✅ **HECHO**

---

## 🔧 Paso 5: Crear DTOs

Crea esta carpeta y archivos:

### 5.1 HabbyLoginRequest.kt

```kotlin
package com.example.habitree_app.data.remote.dto

data class HabbyLoginRequest(
    val email: String,
    val password: String
)
```

### 5.2 HabbyLoginResponse.kt

```kotlin
package com.example.habitree_app.data.remote.dto

data class HabbyLoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: HabbyUserData
)

data class HabbyUserData(
    val id: Int,
    val email: String,
    val name: String,
    val role: String,
    val coins: Int = 0,
    val level: Int = 1
)
```

### 5.3 RefreshTokenRequest.kt

```kotlin
package com.example.habitree_app.data.remote.dto

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int
)
```

### 5.4 SaveFCMTokenRequest.kt

```kotlin
package com.example.habitree_app.data.remote.dto

data class SaveFCMTokenRequest(
    val fcmToken: String
)
```

### 5.5 HabbyMission.kt

```kotlin
package com.example.habitree_app.data.remote.dto

data class HabbyMission(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val rewardCoins: Int,
    val rewardCoupon: String? = null,
    val status: String,
    val evidenceRequired: Boolean
)

data class CompleteMissionRequest(
    val userId: Int,
    val missionId: Int,
    val evidence: String? = null
)

data class SubmitEvidenceRequest(
    val missionId: Int,
    val userId: Int,
    val photoBase64: String
)

data class SubmitEvidenceResponse(
    val success: Boolean,
    val message: String,
    val evidenceId: Int? = null,
    val status: String
)
```

✅ **HECHO**

---

## 🔧 Paso 6: Actualizar MyFirebaseMessagingService.kt

1. Abre: `app/src/main/java/com/example/habitree_app/MyFirebaseMessagingService.kt`
2. Reemplaza todo con:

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

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM", "Mensaje recibido: ${remoteMessage.notification?.body}")
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Nuevo token: $token")
        
        // Guardar en backend
        CoroutineScope(Dispatchers.IO).launch {
            try {
                habbyLoginApiService.saveFCMToken(SaveFCMTokenRequest(token))
                Log.d("FCM", "Token guardado en backend")
            } catch (e: Exception) {
                Log.e("FCM", "Error", e)
            }
        }

        // Suscribirse a topic
        FirebaseMessaging.getInstance().subscribeToTopic("general")
    }
}
```

✅ **HECHO**

---

## 🔧 Paso 7: Importar las nuevas clases en NetworkModule.kt

En la sección de imports, agrega:

```kotlin
import com.example.habitree_app.data.remote.api.HabbyLoginApiService
import com.example.habitree_app.data.remote.api.HabbyMissionApiService
import com.example.habitree_app.data.remote.api.HabbyShopApiService
import com.example.habitree_app.data.remote.api.HabbyLeaderboardApiService
```

✅ **HECHO**

---

## 🔧 Paso 8: Compilar y Testear

### 8.1 Compilar

En terminal (en la carpeta del proyecto):

```bash
./gradlew clean assembleDebug
```

Espera a que termine sin errores.

### 8.2 Testear con Postman

1. Abre Postman
2. Test endpoint de login primero:

```
POST http://localhost:4002/api/users/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123"
}
```

Debe retornar:
```json
{
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "user": {
    "id": 1,
    "email": "test@example.com",
    "name": "Test User",
    "role": "user",
    "coins": 100,
    "level": 5
  }
}
```

### 8.3 Instalar en Emulador

```bash
./gradlew installDebug
```

### 8.4 Abrir App y Probar Login

1. Emulador Android
2. Abre la app Habby
3. Intenta login
4. Verifica Logcat para ver logs de Retrofit y Firebase

✅ **¡LISTO!**

---

## ⚠️ Errores Comunes

| Error | Solución |
|-------|----------|
| `Connection refused` | Backend no está corriendo. Ejecuta: `npm start` en habby-web |
| `Unresolved reference` | Faltan imports. Verifica que todos los DTOs existan |
| `Network error` en emulador | Usa `http://10.0.2.2:4002/` en lugar de localhost |
| `401 Unauthorized` en login | Credenciales incorrectas. Verifica BD |
| `Cannot find symbol` | Asegúrate que los archivos están en carpeta `dto` |

---

## 📝 URLs por Ambiente

| Ambiente | URL |
|----------|-----|
| **Desarrollo (emulador)** | `http://10.0.2.2:4002/` |
| **Desarrollo (dispositivo)** | `http://[tu-ip]:4002/` |
| **Producción** | `https://api.habby.com/` |

---

## ✅ Checklist Final

- [ ] Cambié URL en NetworkModule.kt
- [ ] Agregué servicios en NetworkModule.kt
- [ ] Creé HabbyLoginApiService.kt
- [ ] Creé HabbyMissionApiService.kt
- [ ] Creé todos los DTOs
- [ ] Actualicé MyFirebaseMessagingService.kt
- [ ] Compilé sin errores
- [ ] Testeé login en Postman
- [ ] Instalé en emulador
- [ ] Probé login en app

---

## 🎯 Próximos Pasos

Una vez compilado:

1. Crear más ApiServices (Shop, Leaderboard, Quizzes)
2. Crear Repositories para cada dominio
3. Crear ViewModels para cada pantalla
4. Actualizar UI (Composables) para usar nuevos endpoints
5. Testear flujo completo de misiones + fotos

---

**¡30 minutos y tu Android estará conectado a Habby Control Center! 🌱**

