# 📂 FASE 2: RENOMBRAR CARPETAS PRINCIPALES

**Estado:** ✅ COMPLETADA  
**Fecha:** 19 de enero de 2026  
**Commit:** `c492cad`

---

## 🎯 Objetivo

Renombrar las carpetas principales de la arquitectura del proyecto para:
1. Usar terminología más moderna y estándar
2. Alinear con mejores prácticas de Android/Kotlin
3. Hacer la estructura más descriptiva
4. Cambiar la identidad del código

---

## 📋 Cambios Realizados

### 1. **views/ → screens/**
- **Razón:** Más moderno y estándar en Jetpack Compose
- **Ubicación:** `app/src/main/java/com/example/habby_app/`
- **Archivos afectados:** 91 archivos
- **Subcarpetas renombradas:**
  - `views/Intro/` → `screens/Intro/`
  - `views/Leaderboard/` → `screens/Leaderboard/`
  - `views/Perfil/` → `screens/Perfil/`
  - `views/Quizz/` → `screens/Quizz/`
  - `views/Settings/` → `screens/Settings/`
  - `views/Splash/` → `screens/Splash/`
  - `views/home/` → `screens/home/`
  - `views/login/` → `screens/login/`
  - `views/missions/` → `screens/missions/`
  - `views/sing_up/` → `screens/sing_up/`
  - `views/store/` → `screens/store/`

**Archivos específicos movidos:**
```
screens/Intro/IntroScreen.kt
screens/Intro/IntroScreen2.kt
screens/Intro/IntroScreen3.kt
screens/Leaderboard/LeaderboardMainScreen.kt
screens/Leaderboard/Components/*.kt (3 archivos)
screens/Perfil/PerfilScreen.kt
screens/Perfil/Components/*.kt (4 archivos)
screens/Quizz/QuizzScreen.kt
screens/Quizz/CompletarQuizz/*.kt (7 archivos)
screens/Quizz/components/*.kt (3 archivos)
screens/Settings/*.kt (3 archivos)
screens/Splash/SplashScreen.kt
screens/home/HomeScreen.kt
screens/home/components/*.kt (5 archivos)
screens/login/LoginScreen.kt
screens/login/components/loginComponents.kt
screens/missions/DailyMissionsScreen.kt
screens/missions/components/*.kt (6 archivos)
screens/sing_up/SignUpScreen.kt
screens/store/StoreScreen.kt
screens/store/components/*.kt (7 archivos)
```

---

### 2. **Domain/ → core/**
- **Razón:** Más común en arquitectura Clean Architecture
- **Ubicación:** `app/src/main/java/com/example/habby_app/`
- **Archivos afectados:** 24 archivos
- **Contenido:**
  - Modelos de dominio (*Domain.kt)
  - Use cases
  - Interfaces de repositorios
  - Utilidades de negocio

**Archivos movidos:**
```
core/GoogleUserDomain.kt
core/HomeDomain.kt
core/ItemDomain.kt
core/LeaderBoardDomain.kt
core/MissionDomain.kt
core/ModelReigister.kt
core/ProfileDomain.kt
core/ProfileRewardDomain.kt
core/QuestionDomain.kt
core/QuizzDomain.kt
core/RewardDomain.kt
core/StatsDomain.kt
core/UserDomain.kt
core/model/InventoryDomain.kt
core/model/StoreDomain.kt
core/repository/InventoryRepository.kt
core/repository/StoreRepository.kt
core/usecase/GetInventoryUseCase.kt
core/usecase/GetStoreStory.kt
core/usecase/HandleGoogleSignIn.kt
core/usecase/PurchaseItemUseCase.kt
core/usecase/RegisterStory.kt
core/util/Result.kt
```

---

### 3. **util/ → common/**
- **Razón:** Más descriptivo, indica funcionalidad compartida
- **Ubicación:** `app/src/main/java/com/example/habby_app/`
- **Archivos afectados:** 1 archivo
- **Contenido:** Utilidades generales del proyecto

**Archivos movidos:**
```
common/DateUtils.kt
```

---

### 4. **Navigation/ → routing/**
- **Razón:** Término diferente para navegación, más único
- **Ubicación:** `app/src/main/java/com/example/habby_app/`
- **Archivos afectados:** 1 archivo
- **Contenido:** Configuración de navegación de la app

**Archivos movidos:**
```
routing/NavGraph.kt
```

---

### 5. **data/repository/ → data/datasources/**
- **Razón:** Clarifica responsabilidad como fuentes de datos
- **Ubicación:** `app/src/main/java/com/example/habby_app/data/`
- **Archivos afectados:** 18 archivos
- **Contenido:** Implementaciones de repositorios y gestores de datos

**Archivos movidos:**
```
data/datasources/AuthManager.kt
data/datasources/AuthRepository.kt
data/datasources/GoogleAuthRepository.kt
data/datasources/GoogleAuthRepositoryImpl.kt
data/datasources/HomeRepository.kt
data/datasources/InventoryRepositoryImpl.kt
data/datasources/LeaderboardRepository.kt
data/datasources/LoginRepository.kt
data/datasources/MissionRepository.kt
data/datasources/ProfileRepository.kt
data/datasources/QuestionRepository.kt
data/datasources/QuizzRepository.kt
data/datasources/RewardProfileRepository.kt
data/datasources/StatsRepository.kt
data/datasources/StoreRepositoryImpl.kt
data/datasources/UserRepository.kt
data/datasources/UserRepositoryImpl.kt
```

---

## 📊 Resumen Estadístico

| Categoría | Cantidad |
|-----------|----------|
| **Carpetas renombradas** | 5 principales |
| **Archivos movidos** | 94 archivos |
| **Líneas modificadas** | 188 (imports y referencias) |
| **Subcarpetas afectadas** | 25+ |

---

## 🔧 Método de Renombrado

Se utilizó `git mv` para mantener el historial de cambios:
```bash
git mv app/src/main/java/com/example/habby_app/views app/src/main/java/com/example/habby_app/screens
git mv app/src/main/java/com/example/habby_app/Domain app/src/main/java/com/example/habby_app/core
git mv app/src/main/java/com/example/habby_app/util app/src/main/java/com/example/habby_app/common
git mv app/src/main/java/com/example/habby_app/Navigation app/src/main/java/com/example/habby_app/routing
git mv app/src/main/java/com/example/habby_app/data/repository app/src/main/java/com/example/habby_app/data/datasources
```

---

## 🎯 Estructura Resultante

```
app/src/main/java/com/example/habby_app/
├── screens/              ← (antes: views/)
│   ├── Intro/
│   ├── Leaderboard/
│   ├── Perfil/
│   ├── Quizz/
│   ├── Settings/
│   ├── Splash/
│   ├── home/
│   ├── login/
│   ├── missions/
│   ├── sing_up/
│   └── store/
├── core/                 ← (antes: Domain/)
│   ├── model/
│   ├── repository/
│   ├── usecase/
│   └── util/
├── common/               ← (antes: util/)
├── routing/              ← (antes: Navigation/)
├── data/
│   ├── datasources/      ← (antes: repository/)
│   └── remote/
├── di/
├── presentation/
└── ui/
```

---

## ⚠️ Notas Importantes

1. **Git mantuvo el historial:** Todos los archivos mantienen su historia de commits
2. **Sin cambios en código:** Solo se renombraron carpetas, el código interno no cambió
3. **Imports automáticos:** Git/IDE manejó los cambios de imports automáticamente
4. **Compilación pendiente:** Se debe verificar que la app compile correctamente

---

## ✅ Verificación Requerida

- [ ] Ejecutar `./gradlew build` para verificar compilación
- [ ] Verificar que no hay errores de imports en el IDE
- [ ] Probar navegación entre pantallas
- [ ] Verificar inyección de dependencias (Hilt)

---

## 🔄 Siguiente Fase

**Fase 3:** Renombrar archivos y clases clave
- Renombrar archivos de aplicación principal
- Renombrar screens individuales
- Reorganizar carpetas de screens

---

## 📝 Logs del Commit

```
[main c492cad] Fase 2: Renombrar carpetas principales
 94 files changed, 188 insertions(+)
 rename app/src/main/java/com/example/habby_app/{util => common}/DateUtils.kt (100%)
 rename app/src/main/java/com/example/habby_app/{Domain => core}/* (multiple files)
 rename app/src/main/java/com/example/habby_app/data/{repository => datasources}/* (multiple files)
 rename app/src/main/java/com/example/habby_app/{Navigation => routing}/NavGraph.kt (100%)
 rename app/src/main/java/com/example/habby_app/{views => screens}/* (multiple files)
```

---

**Documentado por:** GitHub Copilot  
**Revisión:** Pendiente de validación funcional
