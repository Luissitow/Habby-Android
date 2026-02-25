# 📂 FASE 3: RENOMBRAR ARCHIVOS Y CLASES CLAVE (Parte 1)

**Estado:** ✅ COMPLETADA (Navegación y Screens)  
**Fecha:** 19 de enero de 2026  
**Commit:** `1b5bd21`

---

## 🎯 Objetivo

Renombrar archivos de navegación y reorganizar completamente la estructura de pantallas (screens) para:
1. Usar terminología más moderna y profesional
2. Agrupar funcionalidades relacionadas
3. Mejorar la organización del código
4. Cambiar la identidad del proyecto

---

## 📋 Cambios Realizados

### 1. **Archivo de Navegación**

| Anterior | Nuevo | Razón |
|----------|-------|-------|
| `routing/NavGraph.kt` | `routing/AppRouter.kt` | Nombre más descriptivo y único |

---

### 2. **Reorganización Completa de Screens**

#### 🚀 **Splash → Launch**
- **Carpeta:** `Splash/` → `launch/`
- **Archivo:** `SplashScreen.kt` → `LaunchScreen.kt`
- **Razón:** Terminología diferente, más moderna
- **Archivos afectados:** 1

```
screens/launch/
└── LaunchScreen.kt
```

---

#### 👋 **Intro → Onboarding**
- **Carpeta:** `Intro/` → `onboarding/`
- **Razón:** Término más profesional y estándar en la industria
- **Archivos afectados:** 3

```
screens/onboarding/
├── IntroScreen.kt
├── IntroScreen2.kt
└── IntroScreen3.kt
```

---

#### 🔐 **Login + SignUp → Auth (Unificado)**
- **Carpeta nueva:** `auth/` (agrupa toda la autenticación)
- **Cambios:**
  - `sing_up/SignUpScreen.kt` → `auth/RegistrationScreen.kt`
  - `login/LoginScreen.kt` → `auth/SignInScreen.kt`
  - `login/components/` → `auth/components/`
- **Razón:** Corrige typo "sing_up", unifica autenticación en un solo lugar
- **Archivos afectados:** 2 screens + 1 carpeta de componentes

```
screens/auth/
├── RegistrationScreen.kt
├── SignInScreen.kt
└── components/
    └── loginComponents.kt
```

---

#### 🏠 **Home → Dashboard**
- **Carpeta:** `home/` → `dashboard/`
- **Archivo:** `HomeScreen.kt` → `DashboardScreen.kt`
- **Razón:** Nombre más corporativo y profesional
- **Archivos afectados:** 1 screen + 5 componentes

```
screens/dashboard/
├── DashboardScreen.kt
└── components/
    ├── BarProgress.kt
    ├── BottomNavBar.kt
    ├── BottomNavBar.kt.new
    ├── HomeMission.kt
    └── TopNavBar.kt
```

---

#### 👤 **Perfil → Profile**
- **Carpeta:** `Perfil/` → `profile/`
- **Archivo:** `PerfilScreen.kt` → `ProfileScreen.kt`
- **Razón:** Inglés consistente en todo el proyecto
- **Archivos afectados:** 1 screen + 4 componentes

```
screens/profile/
├── ProfileScreen.kt
└── Components/
    ├── MainInfo.kt
    ├── Selector.kt
    ├── StatsInfo.kt
    └── TopBarProfile.kt
```

---

#### ✅ **Missions → Tasks**
- **Carpeta:** `missions/` → `tasks/`
- **Archivo:** `DailyMissionsScreen.kt` → `DailyTasksScreen.kt`
- **Razón:** Cambio de concepto de "misiones" a "tareas"
- **Archivos afectados:** 1 screen + 6 componentes

```
screens/tasks/
├── DailyTasksScreen.kt
└── components/
    ├── BottomNavigationBar.kt
    ├── CardSection.kt
    ├── DailyMissionComponent.kt
    ├── RefreshMissions.kt
    ├── SkeletonLoader.kt
    └── TopNavigationBar.kt
```

---

#### 🎯 **Quizz → Challenges**
- **Carpeta:** `Quizz/` → `challenges/`
- **Razón:** Concepto completamente diferente
- **Archivos afectados:** 2 screens + 10 componentes

```
screens/challenges/
├── QuizzScreen.kt
├── CompletarQuizz/
│   ├── CompletarQuizzScreen.kt
│   └── Components/
│       ├── DonutProgreesar.kt
│       ├── FinalScoreScreen.kt
│       ├── NavigationButtons.kt
│       ├── OptionComponent.kt
│       ├── ProgressIndicator.kt
│       └── QuestionComponent.kt
└── components/
    ├── BackGroundImageQuizzes.kt
    ├── ChekPointModal.kt
    └── QuizzCheckPoint.kt
```

---

#### 🛍️ **Store → Marketplace**
- **Carpeta:** `store/` → `marketplace/`
- **Archivo:** `StoreScreen.kt` → `MarketScreen.kt`
- **Razón:** Término más único y distintivo
- **Archivos afectados:** 1 screen + 7 componentes

```
screens/marketplace/
├── MarketScreen.kt
└── components/
    ├── ButtonTabs.kt
    ├── InventoryCard.kt
    ├── InventoryEmpty.kt
    ├── InventoryTab.kt
    ├── ItemCard.kt
    ├── PurchaseDialogs.kt
    └── StoreContent.kt
```

---

#### 🏆 **Leaderboard → Rankings**
- **Carpeta:** `Leaderboard/` → `rankings/`
- **Razón:** Sinónimo diferente
- **Archivos afectados:** 1 screen + 3 componentes

```
screens/rankings/
├── LeaderboardMainScreen.kt
└── Components/
    ├── ListComponent.kt
    ├── PodiumComponent.kt
    └── SpacerComponent.kt
```

---

#### ⚙️ **Settings → Preferences**
- **Carpeta:** `Settings/` → `preferences/`
- **Razón:** Término alternativo
- **Archivos afectados:** 3 screens

```
screens/preferences/
├── PersonalInformationEditScreen.kt
├── SecurityPrivacyScreen.kt
└── SettingsScreen.kt
```

---

## 📊 Resumen Estadístico

| Categoría | Cantidad |
|-----------|----------|
| **Archivos renombrados** | 52 archivos |
| **Carpetas eliminadas** | 3 (vacías: Splash, login, sing_up) |
| **Nuevas carpetas** | 2 (auth, launch) |
| **Carpetas renombradas** | 8 |
| **Screens principales afectados** | 11 |

---

## 🎯 Estructura Final de Screens

```
screens/
├── auth/                    ← Nuevo (agrupa autenticación)
│   ├── RegistrationScreen.kt
│   ├── SignInScreen.kt
│   └── components/
├── challenges/              ← Antes: Quizz/
│   ├── QuizzScreen.kt
│   ├── CompletarQuizz/
│   └── components/
├── dashboard/               ← Antes: home/
│   ├── DashboardScreen.kt
│   └── components/
├── launch/                  ← Nuevo (antes: Splash/)
│   └── LaunchScreen.kt
├── marketplace/             ← Antes: store/
│   ├── MarketScreen.kt
│   └── components/
├── onboarding/              ← Antes: Intro/
│   ├── IntroScreen.kt
│   ├── IntroScreen2.kt
│   └── IntroScreen3.kt
├── preferences/             ← Antes: Settings/
│   ├── PersonalInformationEditScreen.kt
│   ├── SecurityPrivacyScreen.kt
│   └── SettingsScreen.kt
├── profile/                 ← Antes: Perfil/
│   ├── ProfileScreen.kt
│   └── Components/
├── rankings/                ← Antes: Leaderboard/
│   ├── LeaderboardMainScreen.kt
│   └── Components/
└── tasks/                   ← Antes: missions/
    ├── DailyTasksScreen.kt
    └── components/
```

---

## 🔧 Método de Renombrado

Se utilizó `git mv` para preservar el historial:
```bash
git mv routing/NavGraph.kt routing/AppRouter.kt
git mv screens/Intro screens/onboarding
git mv screens/sing_up/SignUpScreen.kt screens/auth/RegistrationScreen.kt
git mv screens/login/LoginScreen.kt screens/auth/SignInScreen.kt
git mv screens/home screens/dashboard
git mv screens/dashboard/HomeScreen.kt screens/dashboard/DashboardScreen.kt
git mv screens/Perfil screens/profile
git mv screens/profile/PerfilScreen.kt screens/profile/ProfileScreen.kt
git mv screens/missions screens/tasks
git mv screens/tasks/DailyMissionsScreen.kt screens/tasks/DailyTasksScreen.kt
git mv screens/Quizz screens/challenges
git mv screens/store screens/marketplace
git mv screens/marketplace/StoreScreen.kt screens/marketplace/MarketScreen.kt
git mv screens/Leaderboard screens/rankings
git mv screens/Settings screens/preferences
```

---

## ⚠️ Notas Importantes

1. **Carpetas vacías eliminadas:** Splash, login, sing_up (sin código)
2. **Nueva organización:** auth/ agrupa login y registro
3. **Nombres más descriptivos:** Dashboard, Marketplace, Rankings
4. **Inglés consistente:** profile en lugar de Perfil
5. **Cambios conceptuales:** Tasks (tareas) en lugar de Missions, Challenges en lugar de Quizz

---

## ✅ Verificación Requerida

- [ ] Actualizar imports en todos los archivos que referencien estas screens
- [ ] Actualizar rutas de navegación en `AppRouter.kt`
- [ ] Verificar inyección de dependencias
- [ ] Probar navegación entre todas las pantallas
- [ ] Ejecutar `./gradlew build`

---

## 🔄 Próximos Pasos

**Fase 3 - Parte 2:** Renombrar archivos de aplicación principal
- `habbyApplication.kt` → `MomentumApp.kt`
- `MainActivity.kt` → `CoreActivity.kt`
- `MyFirebaseMessagingService.kt` → `PushNotificationHandler.kt`

---

## 📝 Logs del Commit

```
[main 1b5bd21] Fase 3: Renombrar archivos de navegación y screens
 52 files changed, 0 insertions(+), 0 deletions(-)
 rename routing/{NavGraph.kt => AppRouter.kt} (100%)
 rename screens/* (multiple files)
```

---

**Documentado por:** GitHub Copilot  
**Revisión:** Pendiente de actualizar imports y rutas de navegación
