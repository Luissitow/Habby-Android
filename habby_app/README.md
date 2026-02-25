# 🌱 Habby Android App

**Aplicación móvil de gamificación de hábitos sustentables con sistema de recompensas**

Plataforma de economía verde que incentiva hábitos ecológicos mediante misiones validadas, quizzes educativos y recompensas monetarias reales (cupones de descuento).

---

## 📱 ¿Qué es Habby?

**Habby** es una aplicación móvil Android donde:
- 👤 **Usuarios** completan misiones ecológicas diarias (reciclar, ahorrar agua, usar transporte público)
- 📸 **Evidencia fotográfica** (en desarrollo) - prueban que hicieron la misión
- 💡 **Quizzes educativos** sobre sustentabilidad con recompensas
- 🎟️ **Cupones monetarios** se liberan al completar misiones
- 🏆 **Sistema de gamificación**: niveles de árbol, puntos, ligas, leaderboard
- 🛍️ **Tienda virtual** con items de boost y power-ups
- 🔐 **Autenticación** con email/password o Google Sign-In

---

## 🏗️ Arquitectura del Proyecto

### **Estructura Actual (Híbrida)**

```
app/src/main/java/com/example/habitree_app/
├── 📱 MainActivity.kt                      # Punto de entrada, Firebase setup
├── 🔔 MyFirebaseMessagingService.kt       # Notificaciones push FCM
├── 🚀 habbyApplication.kt                 # Application class con @HiltAndroidApp
│
├── 🎨 views/                              # UI Layer (Jetpack Compose)
│   ├── Splash/                           # Pantalla de carga inicial
│   ├── Intro/                            # Onboarding (3 screens)
│   ├── login/                            # Login con email o Google
│   ├── sing_up/                          # Registro de usuarios
│   ├── home/                             # Dashboard principal + árbol
│   │   └── components/                   # TopNavBar, BottomNavBar, ProgressBar
│   ├── missions/                         # Misiones diarias
│   │   └── components/                   # Cards, Skeletons, Refresh
│   ├── Quizz/                           # Quizzes + CompletarQuizz
│   │   └── CompletarQuizz/Components/   # Preguntas, score, navegación
│   ├── store/                           # Tienda + Inventario
│   │   └── components/                   # Tabs, Cards, Dialogs
│   ├── Leaderboard/                     # Ranking global
│   ├── Perfil/                          # Perfil de usuario
│   │   └── Components/                   # Stats, MainInfo, TopBar
│   └── Settings/                        # Ajustes y edición de perfil
│
├── 🧠 presentation/ViewModel/            # ViewModels (UI State Logic)
│   ├── AuthViewModel.kt                 # Sesión y autenticación
│   ├── LoginViewModel.kt                # Login y Google Sign-In
│   ├── RegistrationViewModel.kt         # Registro de usuarios
│   ├── HomeViewModel.kt                 # Dashboard y árbol
│   ├── MissionViewModel.kt              # Misiones diarias
│   ├── QuizzViewModel.kt                # Lista de quizzes
│   ├── QuestionViewModel.kt             # Preguntas del quiz
│   ├── StoreViewModel.kt                # Tienda
│   ├── InventoryViewModel.kt            # Inventario del usuario
│   ├── LeaderboardViewModel.kt          # Ranking
│   ├── ProfileViewModel.kt              # Perfil y edición
│   ├── RewardProfileViewModel.kt        # Recompensas/cupones
│   ├── StatsViewModel.kt                # Estadísticas
│   └── SettingsViewModel.kt             # Ajustes
│
├── 📊 data/                              # Data Layer
│   ├── repository/                       # Repositorios (implementaciones)
│   │   ├── AuthManager.kt               # ⭐ Gestión de tokens JWT y sesión
│   │   ├── LoginRepository.kt           # Login y refresh token
│   │   ├── AuthRepository.kt            # Registro
│   │   ├── HomeRepository.kt            # Datos del home
│   │   ├── MissionRepository.kt         # Misiones
│   │   ├── QuizzRepository.kt           # Quizzes
│   │   ├── QuestionRepository.kt        # Preguntas
│   │   ├── StoreRepositoryImpl.kt       # Tienda
│   │   ├── InventoryRepositoryImpl.kt   # Inventario
│   │   ├── LeaderboardRepository.kt     # Ranking
│   │   ├── ProfileRepository.kt         # Perfil
│   │   ├── RewardProfileRepository.kt   # Cupones
│   │   ├── StatsRepository.kt           # Estadísticas
│   │   ├── UserRepository.kt            # Usuario actual
│   │   ├── GoogleAuthRepository.kt      # Google Sign-In
│   │   └── GoogleAuthRepositoryImpl.kt  
│   │
│   └── remote/                          # Capa de red
│       ├── AuthInterceptor.kt          # ⭐ Interceptor para JWT + refresh automático
│       ├── api/                        # Interfaces Retrofit
│       │   ├── ApiService.kt           # POST /api/users/signup
│       │   ├── LoginApiService.kt      # POST /api/users/login, /login/google
│       │   ├── HomeApiService.kt       # GET /api/users/stats, activeitem
│       │   ├── MissionApiService.kt    # GET /api/missions/{userId}
│       │   ├── QuizzService.kt         # GET /api/quizzes/user/{userId}
│       │   ├── QuestionApiService.kt   # GET /api/quizzes/{quizId}/questions
│       │   ├── StoreApiService.kt      # GET /api/shop/{idUser}
│       │   ├── InventoryApiService.kt  # GET /api/users/inventory/{idUser}
│       │   ├── LeaderboardService.kt   # GET /api/users/leaderboard
│       │   ├── PerfilApiService.kt     # PUT /api/users/edit/{id}
│       │   ├── StatsApiService.kt      # Estadísticas
│       │   └── ProfileRewardApiService.kt  # Cupones
│       │
│       └── dto/                        # Data Transfer Objects (Request/Response)
│           ├── LoginRequest.kt
│           ├── LoginResponse.kt
│           ├── RefreshTokenRequest.kt
│           ├── MissionResponse.kt
│           ├── CompleteMissionRequest.kt
│           ├── QuizzResponse.kt
│           ├── QuestionResponse.kt
│           ├── StoreResponseDto.kt
│           ├── PurchaseItemRequest.kt
│           └── ... (50+ DTOs)
│
├── 🎯 Domain/                            # Domain Layer (Business Logic)
│   ├── model/                           # Modelos de dominio limpios
│   │   ├── InventoryDomain.kt
│   │   └── StoreDomain.kt
│   ├── repository/                      # Interfaces de repositorios
│   │   ├── InventoryRepository.kt
│   │   ├── StoreRepository.kt
│   │   ├── UserRepository.kt
│   │   └── PurchaseResult.kt
│   ├── usecase/                        # Casos de uso
│   │   ├── RegisterStory.kt            # Registro de usuario
│   │   ├── GetInventoryUseCase.kt      # Obtener inventario
│   │   ├── GetStoreStory.kt            # Obtener tienda
│   │   ├── PurchaseItemUseCase.kt      # Comprar item
│   │   └── HandleGoogleSignIn.kt       # Login con Google
│   │
│   └── *.kt (Domain Models)            # Entidades del negocio
│       ├── UserDomain.kt               # Usuario
│       ├── MissionDomain.kt            # Misión
│       ├── QuizzDomain.kt              # Quiz
│       ├── HomeDomain.kt               # Stats del home
│       ├── ProfileDomain.kt            # Perfil
│       ├── LeaderBoardDomain.kt        # Ranking
│       └── ...
│
├── 💉 di/                               # Dependency Injection (Hilt)
│   ├── NetworkModule.kt                # ⭐ Retrofit, OkHttp, API Services
│   ├── RepositoryModule.kt             # Provee repositorios
│   ├── GoogleAuthModule.kt             # Google Sign-In config
│   └── AppModuleRegister.kt            # Registro y casos de uso
│
├── 🧰 util/                            # Utilidades
│   └── DateUtils.kt                    # Formateo de fechas
│
├── 🎨 ui/theme/                        # Tema de Compose
│   ├── Color.kt
│   ├── Theme.kt
│   └── Type.kt
│
└── 🧭 Navigation/
    └── NavGraph.kt                     # ⭐ Navegación completa de la app
```

### **Patrón Arquitectónico Actual**

**Híbrido entre Clean Architecture y MVVM:**
- ✅ **UI Layer**: Composables reactivos (StateFlow)
- ✅ **Presentation Layer**: ViewModels con Hilt
- ✅ **Data Layer**: Repositorios + DTOs
- ⚠️ **Domain Layer**: Parcialmente implementado (algunos UseCases, falta más separación)
- ✅ **DI**: Hilt completo con módulos bien estructurados

**Áreas de mejora identificadas:**
1. Falta separación completa entre Data y Domain (mappers inconsistentes)
2. ViewModels tienen algo de lógica de negocio (debería estar en UseCases)
3. Algunos repositorios llaman directamente APIs sin UseCases intermedios
4. Falta manejo de errores consistente (Result pattern)
5. Testing: No hay tests unitarios ni de integración

---

## 🚀 Características Implementadas

### **Autenticación y Sesión**
- ✅ Login con email/password
- ✅ Google Sign-In (OAuth 2.0)
- ✅ Registro de nuevos usuarios
- ✅ JWT Access Token (15min) + Refresh Token (30 días)
- ✅ Refresh automático de tokens con `AuthInterceptor`
- ✅ Persistencia de sesión con `SharedPreferences`
- ✅ StateFlow para observar estado de sesión

### **Gamificación**
- ✅ Sistema de árbol (15 niveles con diferentes imágenes)
- ✅ Monedas virtuales (coins)
- ✅ Experiencia (XP)
- ✅ Niveles y progreso
- ✅ Ligas: Plata, Oro, Diamante, Elite
- ✅ Leaderboard global con rankings

### **Misiones**
- ✅ Misiones diarias personalizadas por usuario
- ✅ Completar misiones (POST a API)
- ✅ Recompensas automáticas (coins + XP)
- ✅ Refresh manual de misiones
- ✅ Skeleton loader mientras carga
- ⏳ Subida de fotos de evidencia (próximamente)

### **Quizzes Educativos**
- ✅ Lista de quizzes disponibles
- ✅ Sistema de preguntas múltiples opciones
- ✅ Navegación entre preguntas
- ✅ Puntuación final
- ✅ Checkpoints de progreso
- ✅ Recompensas por completar

### **Tienda e Inventario**
- ✅ Tienda con items (boosts, power-ups)
- ✅ Compra de items con monedas
- ✅ Inventario personal
- ✅ Usar items desde inventario
- ✅ Diálogos de confirmación de compra
- ✅ Validación de fondos suficientes

### **Perfil y Configuración**
- ✅ Ver estadísticas del usuario
- ✅ Editar información personal
- ✅ Cambiar contraseña
- ✅ Ver cupones de recompensa
- ✅ Configuraciones de privacidad

### **Notificaciones Push**
- ✅ Firebase Cloud Messaging (FCM)
- ✅ Suscripción al topic "general"
- ✅ Manejo de notificaciones en primer plano
- ✅ Token FCM persistente

### **UI/UX**
- ✅ Jetpack Compose 100%
- ✅ Material Design 3
- ✅ Onboarding de 3 pantallas
- ✅ Splash screen animado
- ✅ Bottom Navigation Bar
- ✅ Skeleton loaders
- ✅ Dialogs de confirmación
- ✅ Imágenes de recursos optimizadas

---

## 📡 Integración con Backend (API REST)

### **Base URL**
```
https://18.216.73.22/
```

⚠️ **IMPORTANTE SEGURIDAD**: El código actual desactiva la validación SSL (trustAllCerts) en `NetworkModule.kt`. Esto es **INSEGURO** en producción. Debe removerse al migrar a un servidor con certificado TLS válido.

### **Endpoints Principales**

#### **Autenticación**
```
POST /api/users/signup                 - Registro
POST /api/users/login                  - Login email/password
POST /api/users/login/google           - Login con Google
POST /api/users/refresh-token          - Renovar access token
```

#### **Usuario**
```
GET  /api/users/stats/{userId}         - Stats del home (árbol, nivel, coins)
GET  /api/users/activeitem/{userId}    - Item activo del usuario
POST /api/users/useitem                - Usar item del inventario
PUT  /api/users/edit/{id}              - Editar perfil
PATCH /api/users/changepasswd/{id}     - Cambiar contraseña
GET  /api/users/inventory/{idUser}     - Inventario del usuario
GET  /api/users/leaderboard            - Ranking global
```

#### **Misiones**
```
GET  /api/missions/{userId}            - Misiones disponibles
POST /api/missions/complete            - Completar misión
```

#### **Quizzes**
```
GET  /api/quizzes/user/{userId}        - Quizzes disponibles
GET  /api/quizzes/{quizId}/questions   - Preguntas de un quiz
POST /api/quizzes/complete             - Completar quiz
```

#### **Tienda**
```
GET  /api/shop/{idUser}                - Items disponibles
POST /api/shop/buy                     - Comprar item
```

#### **Recompensas**
```
GET  /api/users/{userId}/rewards       - Cupones del usuario
```

### **Autenticación JWT**

El `AuthInterceptor` automáticamente:
1. Añade `Authorization: Bearer {access_token}` a todas las requests
2. Detecta errores 401 (Unauthorized)
3. Llama a `refresh-token` automáticamente
4. Reintenta la request original con el nuevo token
5. Cierra sesión si el refresh token también expiró

**Tokens almacenados en `SharedPreferences`:**
- `access_token` (15 min)
- `refresh_token` (30 días)
- `refresh_token_expires` (timestamp)
- `user_data` (JSON del usuario)

---

## 🔧 Tecnologías y Dependencias

### **Core**
- **Kotlin**: 2.0.21
- **Jetpack Compose**: BOM 2024.09.00
- **Material Design 3**: androidx.compose.material3
- **Kotlin Coroutines**: Flow, StateFlow, suspend functions

### **Arquitectura**
- **Hilt (Dagger)**: 2.48 - Inyección de dependencias
- **Lifecycle ViewModel**: 2.9.4
- **Navigation Compose**: Para navegación entre pantallas

### **Networking**
- **Retrofit**: 2.9.0 - Cliente HTTP
- **Gson**: Serialización JSON
- **OkHttp**: 4.12.0 - Logging interceptor
- **Coil**: 2.5.0 - Carga de imágenes

### **Firebase**
- **Firebase BoM**: 34.3.0
- **Firebase Messaging** (FCM) - Push notifications
- **Firebase Analytics** - Tracking de eventos

### **Autenticación**
- **Google Sign-In**: play-services-auth 21.4.0
- **Credentials API**: 1.5.0
- **GoogleID**: 1.0.0
- **BCrypt**: 0.4 - Hashing de contraseñas

### **UI**
- **ConstraintLayout Compose**: 1.1.0
- **Material Icons Extended**: 1.6.0

### **Build**
- **AGP (Android Gradle Plugin)**: 8.12.3
- **Compile SDK**: 36
- **Min SDK**: 33
- **Target SDK**: 34

---

## ⚙️ Configuración del Proyecto

### **1. Prerrequisitos**

- Android Studio Ladybug o superior
- JDK 11+
- Cuenta Firebase (para FCM y Google Sign-In)
- Cuenta Google Cloud (para OAuth)
- Acceso al backend (API REST)

### **2. Archivos de Configuración**

#### **a) `keystore.properties` (Raíz del proyecto)**

```properties
storeFile=app/keystore/habby_key.jks
storePassword=TU_PASSWORD_KEYSTORE
keyAlias=habby_key
keyPassword=TU_PASSWORD_KEY
```

#### **b) `google-services.json` (app/)**

Descargar desde Firebase Console:
1. Firebase Console → Configuración del proyecto
2. Descargar `google-services.json`
3. Colocar en `app/google-services.json`

**Actualmente configurado para:**
- Project ID: `habbybyzyber`
- Package: `com.example.habby_app`
- Storage: `habbybyzyber.firebasestorage.app`

#### **c) `app/src/main/res/values/strings.xml`**

```xml
<resources>
    <string name="app_name">Habby</string>
    <string name="web_client_id">TU_WEB_CLIENT_ID_DE_GOOGLE.apps.googleusercontent.com</string>
</resources>
```

El `web_client_id` se obtiene de Google Cloud Console → Credenciales → Cliente OAuth 2.0 web.

#### **d) `NetworkModule.kt` - Base URL**

Actualizar la URL del backend en `di/NetworkModule.kt`:

```kotlin
fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://TU_SERVIDOR.COM/")  // ⚠️ CAMBIAR AQUÍ
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
}
```

### **3. Instalación**

```bash
# Clonar repositorio
git clone https://github.com/tu-usuario/habby-android.git
cd habby-android

# Abrir en Android Studio
# File → Open → Seleccionar carpeta habby_app

# Sincronizar Gradle
# Build → Make Project

# Conectar dispositivo o emulador
# Run → Run 'app'
```

### **4. Keystore para Release**

Para generar un nuevo keystore:

```bash
keytool -genkeypair -v -keystore app/keystore/habby_key.jks \
  -alias habby_key -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass TU_PASSWORD -keypass TU_PASSWORD
```

---

## 🔐 Seguridad

### **Implementado**
- ✅ JWT Access Token + Refresh Token
- ✅ Tokens almacenados en SharedPreferences encriptado
- ✅ BCrypt para hash de contraseñas
- ✅ HTTPS para todas las comunicaciones
- ✅ Google Sign-In seguro con OAuth 2.0
- ✅ Refresh automático de tokens expirados
- ✅ ProGuard/R8 en builds de release

### **Vulnerabilidades Actuales**
- ⚠️ **SSL Trust All**: NetworkModule desactiva validación de certificados SSL
- ⚠️ **Hardcoded Base URL**: IP hardcodeada en NetworkModule
- ⚠️ **API Key visible**: google-services.json en repositorio (debería estar en .gitignore)
- ⚠️ **No ofuscación de logs**: Logs de desarrollo visibles en producción

### **Recomendaciones**
1. Remover `trustAllCerts` y usar certificado SSL válido
2. Mover Base URL a `BuildConfig` o archivo de configuración
3. Añadir `google-services.json` a `.gitignore`
4. Implementar ProGuard rules para ofuscar código
5. Añadir rate limiting en el backend
6. Implementar certificado pinning

---

## 🧪 Testing

### **Estado Actual**
- ❌ No hay tests unitarios
- ❌ No hay tests de integración
- ❌ No hay tests de UI (Compose)

### **Testing Recomendado**
```kotlin
// Unit Tests (JUnit)
- ViewModels con coroutines test
- Repositorios con mock de API
- UseCases con lógica de negocio

// UI Tests (Espresso/Compose Testing)
- Flujos de login/registro
- Navegación entre pantallas
- Interacciones de usuario
```

---

## 📦 Build y Deployment

### **Debug Build**
```bash
./gradlew assembleDebug
# APK en: app/build/outputs/apk/debug/app-debug.apk
```

### **Release Build (AAB para Play Store)**
```bash
./gradlew bundleRelease
# AAB en: app/build/outputs/bundle/release/app-release.aab
```

### **Configuración de Release**

El `build.gradle.kts` ya tiene configurado:
- ✅ Minificación (R8)
- ✅ Reducción de recursos
- ✅ ProGuard optimizado
- ✅ Firma automática con keystore

```kotlin
buildTypes {
    release {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
        signingConfig = signingConfigs.getByName("habbyConfig")
    }
}
```

---

## 🗂️ Estructura de Navegación

### **Rutas Principales**

```kotlin
sealed class Screen(val route: String) {
    object Splash : Screen("splash")              // Splash inicial
    object Login : Screen("login")                // Login
    object Signup : Screen("signup")              // Registro
    
    object Intro1 : Screen("intro1")              // Onboarding 1
    object Intro2 : Screen("intro2")              // Onboarding 2
    object Intro3 : Screen("intro3")              // Onboarding 3
    
    object RouteHome : Screen("route_home")       // Home (Dashboard)
    object RouteMission : Screen("route_mission") // Misiones
    object RouteQuizzes : Screen("route_quizzes") // Quizzes
    object RouteShop : Screen("route_shop")       // Tienda
    object RouteLeaderboard : Screen("route_leaderboard") // Ranking
    
    object Settings : Screen("settings")          // Ajustes
    object SettingsEditInfo : Screen("settings_edit_info")
    object SettingsSecurity : Screen("settings_security")
    
    object CompletarQuizz : Screen("completar_quizz/{quizId}")
    object FinalScore : Screen("finalscore/{quizId}")
}
```

### **Flujo de Navegación**

```
Splash → [Verificar sesión]
   ↓ (sesión válida)          ↓ (sin sesión)
   Home                       Login/Intro
                                ↓
                              Signup
                                ↓
                              Intro1 → Intro2 → Intro3
                                ↓
                              Home (Bottom Nav)
```

**Bottom Navigation:**
- Home (Dashboard con árbol)
- Misiones
- Quizzes
- Tienda
- Leaderboard

---

## 🎨 Recursos y Assets

### **Imágenes Principales**
- **Árboles**: `tree1.png` - `tree14.png` (14 niveles)
- **Planetas**: `planet1.png` - `planet17.png` (fondo decorativo)
- **Medallas**: `medalgold.png`, `medalcooper.png`, `silvermedal.png`
- **Iconos navbar**: `navbariconhome.png`, etc.
- **Onboarding**: `onboardingimage.png`, `onboardingimage2.png`, `onboardingimage3.png`
- **Fondos**: `fondo.png`, `fondohabbyhgome.png`, `fondoeditarperfil.png`

### **Optimización de Imágenes**

Scripts disponibles:
```powershell
# Analizar tamaño de imágenes
.\analyze_images.ps1

# Optimizar imágenes automáticamente
.\optimize_images.ps1
```

---

## 🐛 Problemas Conocidos

### **1. Package Name Inconsistente**
- **Problema**: El código usa `com.example.habitree_app` pero debería ser `com.example.habby_app`
- **Impacto**: Confusión en el proyecto, dificulta la búsqueda de archivos
- **Solución**: Refactorizar package name (parte de la reestructuración)

### **2. Nombres Antiguos (habi3/habitree)**
- **Problema**: Referencias antiguas en README y scripts
- **Archivos afectados**: 
  - `README.md` (líneas 122, 128-129, 247, 335, 368, 513, 519-520, 529)
  - `simple_analyze.ps1`, `optimize_images.ps1`, `analyze_images.ps1`
- **Solución**: Buscar y reemplazar global

### **3. SSL Certificate Validation Disabled**
- **Problema**: `trustAllCerts` en NetworkModule
- **Impacto**: Vulnerable a ataques MITM
- **Solución**: Usar certificado SSL válido en el servidor

### **4. Logging en Producción**
- **Problema**: `Log.d()` y `Log.e()` en código de producción
- **Impacto**: Información sensible en logcat
- **Solución**: Usar `BuildConfig.DEBUG` para logs condicionales

### **5. Hardcoded Base URL**
- **Problema**: IP hardcodeada en NetworkModule
- **Impacto**: Difícil cambiar entre entornos
- **Solución**: Usar BuildConfig o flavors

---

## 🔄 Migración del Backend

### **Configuración Actual (Javi3)**
```
Base URL: https://18.216.73.22/
DB Host: 18.216.73.22
DB Name: javi3
```

### **Nueva Configuración (Habby - Zyber)**
```
Base URL: https://3.151.237.193/  (o dominio con SSL)
DB Host: 3.151.237.193
DB Name: habby
DB User: habbyadmin
```

### **Pasos para Migración**

1. **Actualizar NetworkModule.kt**
```kotlin
.baseUrl("https://3.151.237.193/")  // Nueva IP
```

2. **Actualizar certificados SSL**
```kotlin
// Remover este bloque completo:
val trustAllCerts = arrayOf<TrustManager>(...)
sslContext.init(null, trustAllCerts, ...)
.hostnameVerifier { _, _ -> true }
```

3. **Actualizar Firebase**
- Crear nuevo proyecto: `habbybyzyber` (ya creado)
- Descargar nuevo `google-services.json`
- Actualizar `web_client_id` en strings.xml

4. **Actualizar Google Sign-In**
- Crear nuevas credenciales OAuth en Google Cloud
- Añadir SHA-1 del nuevo keystore

5. **Testing**
- Verificar login
- Verificar refresh token
- Verificar notificaciones FCM
- Verificar Google Sign-In

---

## 📝 Roadmap de Reestructuración

### **Fase 1: Limpieza y Renombrado**
- [ ] Renombrar package de `habitree_app` a `habby_app`
- [ ] Buscar y reemplazar "habi3" y "habitree" por "habby"
- [ ] Actualizar AndroidManifest.xml
- [ ] Actualizar google-services.json
- [ ] Actualizar strings.xml

### **Fase 2: Arquitectura MVVM Clean**
- [ ] Crear estructura completa de Domain Layer
- [ ] Implementar UseCases para toda la lógica de negocio
- [ ] Crear Mappers entre Data ↔ Domain
- [ ] Implementar Result<T> pattern para manejo de errores
- [ ] Refactorizar ViewModels (solo UI State)

### **Fase 3: Optimización**
- [ ] Implementar Paging 3 para listas grandes
- [ ] Optimizar carga de imágenes con Coil
- [ ] Implementar caché local (Room o DataStore)
- [ ] LazyColumn con keys para mejor performance
- [ ] Reducir recomposiciones innecesarias

### **Fase 4: Testing**
- [ ] Unit tests para UseCases
- [ ] Unit tests para ViewModels
- [ ] Unit tests para Repositorios (con mocks)
- [ ] UI tests con Compose Testing
- [ ] Integration tests

### **Fase 5: Seguridad**
- [ ] Remover trustAllCerts
- [ ] Implementar certificate pinning
- [ ] Ofuscar logs en producción
- [ ] Mover configuraciones a BuildConfig
- [ ] Implementar biometrics para login

### **Fase 6: Features**
- [ ] Subida de fotos de evidencia (AWS S3)
- [ ] Notificaciones locales programadas
- [ ] Modo offline con Room
- [ ] Animaciones avanzadas
- [ ] Dark mode

---

## 👥 Equipo

**Zyber Company** - Desarrollo y mantenimiento

---

## 📄 Licencia

MIT License

---

## 📞 Contacto

- **Email**: zybercompanymx@gmail.com
- **GitHub**: [@zybercompany](https://github.com/zybercompany)

---

## 🔗 Enlaces Relacionados

- **Backend (Node.js)**: [Repositorio Backend](https://github.com/zybercompany/habby-web)
- **Panel Admin Web**: Dashboard de administración
- **API Documentation**: Ver backend README.md

---

**🌱 Habby - Cambiando el mundo, un hábito a la vez**
