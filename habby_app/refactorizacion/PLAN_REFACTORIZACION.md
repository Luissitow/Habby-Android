# 📋 PLAN DE REFACTORIZACIÓN - CAMBIO TOTAL DE IDENTIDAD DEL CÓDIGO

## Objetivo
Cambiar completamente la estructura, nombres, rutas y código interno del proyecto para crear una identidad totalmente nueva, manteniendo toda la funcionalidad actual.

---

## **FASE 1: CAMBIO DE PACKAGE NAME (Estructura Base)**

**Cambio:** `com.example.habby_app` → `io.tribu.momentum`

**Razón:** Cambiar completamente la identidad del paquete. "Momentum" representa impulso/progreso, totalmente diferente a "habby/habitree"

**Archivos a modificar:**
- `build.gradle.kts` (namespace y applicationId)
- `AndroidManifest.xml` (package)
- Todos los archivos `.kt` (declaraciones de package)
- Mover físicamente las carpetas en `src/main/java/` y `src/test/java/`

**Estado:** ⏸️ Pendiente (Se saltó por solicitud del usuario)

---

## **FASE 2: RENOMBRAR CARPETAS PRINCIPALES**

**Cambios de estructura:**

| Nombre Actual | Nuevo Nombre | Razón del Cambio |
|--------------|--------------|------------------|
| `views/` | `screens/` | Más moderno y estándar en Compose |
| `Domain/` | `core/` | Más común en arquitectura Clean |
| `util/` | `common/` | Más descriptivo |
| `data/repository/` | `data/datasources/` | Clarifica responsabilidad |
| `Navigation/` | `routing/` | Nombre diferente para navegación |

**Estado:** ✅ COMPLETADA  
**Commit:** `c492cad`  
**Archivos afectados:** 94 archivos

---

## **FASE 3: RENOMBRAR ARCHIVOS Y CLASES CLAVE**

### Archivos de aplicación:

| Actual | Nuevo | Ubicación |
|--------|-------|-----------|
| `habbyApplication.kt` | `MomentumApp.kt` | Raíz del package |
| `MainActivity.kt` | `CoreActivity.kt` | Raíz del package |
| `MyFirebaseMessagingService.kt` | `PushNotificationHandler.kt` | Raíz del package |

### Archivos de navegación:

| Actual | Nuevo |
|--------|-------|
| `NavGraph.kt` | `AppRouter.kt` |

### Screens (renombrar carpetas y archivos):

| Actual | Nuevo | Justificación |
|--------|-------|---------------|
| `Splash/SplashScreen.kt` | `launch/LaunchScreen.kt` | Diferente terminología |
| `Intro/` | `onboarding/` | Más profesional |
| `sing_up/SignUpScreen.kt` | `auth/RegistrationScreen.kt` | Corrige typo y agrupa auth |
| `login/LoginScreen.kt` | `auth/SignInScreen.kt` | Unifica autenticación |
| `home/HomeScreen.kt` | `dashboard/DashboardScreen.kt` | Nombre más corporativo |
| `Perfil/PerfilScreen.kt` | `profile/ProfileScreen.kt` | Inglés consistente |
| `missions/DailyMissionsScreen.kt` | `tasks/DailyTasksScreen.kt` | Cambio de concepto |
| `Quizz/` | `challenges/` | Concepto diferente |
| `store/StoreScreen.kt` | `marketplace/MarketScreen.kt` | Más único |
| `Leaderboard/` | `rankings/` | Sinónimo diferente |
| `Settings/` | `preferences/` | Término alternativo |

**Estado:** ⏳ Pendiente

---

## **FASE 4: RENOMBRAR DOMAIN MODELS**

| Actual | Nuevo | Razón |
|--------|-------|-------|
| `UserDomain.kt` | `AccountModel.kt` | Cambio de nomenclatura |
| `HomeDomain.kt` | `DashboardData.kt` | Matches new screen name |
| `ProfileDomain.kt` | `UserProfile.kt` | Más específico |
| `MissionDomain.kt` | `TaskModel.kt` | Matches new concept |
| `QuizzDomain.kt` | `ChallengeModel.kt` | Nuevo concepto |
| `ItemDomain.kt` | `ProductModel.kt` | Marketplace terminology |
| `RewardDomain.kt` | `AchievementModel.kt` | Diferente concepto |
| `LeaderBoardDomain.kt` | `RankingModel.kt` | Matches new name |
| `StatsDomain.kt` | `MetricsModel.kt` | Término alternativo |

**Estado:** ⏳ Pendiente

---

## **FASE 5: RENOMBRAR DATA LAYER**

### Repositories:

| Actual | Nuevo |
|--------|-------|
| `UserRepository` | `AccountDataSource` |
| `HomeRepository` | `DashboardDataSource` |
| `MissionRepository` | `TaskDataSource` |
| `QuizzRepository` | `ChallengeDataSource` |
| `ProfileRepository` | `UserDataSource` |
| `StoreRepository` | `MarketDataSource` |

### APIs (remote):

| Actual | Nuevo |
|--------|-------|
| `UserApi` | `AccountEndpoints` |
| `MissionApi` | `TaskEndpoints` |

- Agregar prefijo diferente a endpoints

**Estado:** ⏳ Pendiente

---

## **FASE 6: RENOMBRAR UTILITIES Y HELPERS**

| Actual | Nuevo |
|--------|-------|
| `DateUtils.kt` | `TimeFormatter.kt` |
| Cualquier `*Helper.kt` | `*Manager.kt` o `*Handler.kt` |
| `Constants.kt` | `AppConfig.kt` |

**Estado:** ⏳ Pendiente

---

## **FASE 7: CAMBIOS EN STRINGS Y RESOURCES**

- `app_name`: "Habby" → "Momentum"
- `Theme.habby_App` → `Theme.Momentum`
- Todos los string IDs con prefijos diferentes
- Nombres de recursos drawable/mipmap

**Estado:** ⏳ Pendiente

---

## **FASE 8: CAMBIOS EN CONFIGURACIÓN**

- **rootProject.name** en `settings.gradle.kts`: "habby_App" → "Momentum"
- **Keystore config**: "habbyConfig" → "momentumRelease"
- **Firebase package**: Regenerar `google-services.json` con nuevo package
- **Proguard rules**: Actualizar referencias

**Estado:** ⏳ Pendiente

---

## **ORDEN DE EJECUCIÓN:**

1. ✅ **Commit inicial** (respaldo) - COMPLETADO
2. ⏸️ **Fase 1**: Cambiar package name base - SALTADO
3. ✅ **Fase 2**: Renombrar carpetas principales - COMPLETADO
4. ⏳ **Fase 3**: Renombrar archivos de aplicación y screens
5. ⏳ **Fase 4**: Renombrar domain models
6. ⏳ **Fase 5**: Renombrar data layer
7. ⏳ **Fase 6**: Utilities
8. ⏳ **Fase 7**: Resources y strings
9. ⏳ **Fase 8**: Configuración final
10. ⏳ **Testing y verificación**

---

## ⚠️ **IMPORTANTE:**

- Cada fase puede requerir entre 50-100 cambios en archivos
- El IDE ayudará con refactoring automático
- La app debe compilar después de cada fase
- Estimado: **2-3 horas de trabajo**
- Cada fase se documenta en su propio README al completarse

---

## 📝 **DOCUMENTACIÓN DE FASES:**

- [Fase 1](./FASE_1_PACKAGE_NAME.md) - ⏸️ Saltado
- [Fase 2](./FASE_2_CARPETAS_PRINCIPALES.md) - ✅ Completada
- [Fase 3](./FASE_3_ARCHIVOS_CLASES.md) - Pendiente
- [Fase 4](./FASE_4_DOMAIN_MODELS.md) - Pendiente
- [Fase 5](./FASE_5_DATA_LAYER.md) - Pendiente
- [Fase 6](./FASE_6_UTILITIES.md) - Pendiente
- [Fase 7](./FASE_7_RESOURCES.md) - Pendiente
- [Fase 8](./FASE_8_CONFIGURACION.md) - Pendiente
