# 🗺️ Índice de Navegación - Documentación Habby

Bienvenido. Esta guía te ayuda a encontrar rápidamente el documento que necesitas.

---

## 📍 ¿Cuál es mi caso de uso?

### 🎯 "Necesito empezar la migración"
👉 **Ve a:** [`RESUMEN_EJECUTIVO.md`](RESUMEN_EJECUTIVO.md)
- Overview de qué es Habby
- Cambios principales (18.216.73.22 → 3.151.237.193)
- Checklist rápido de 3 acciones urgentes
- Links a documentos específicos

---

### 🔧 "Necesito instrucciones paso a paso"
👉 **Ve a:** [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md)
- Fase 1: Backend (Node.js + .env)
- Fase 2: Base de datos (MariaDB)
- Fase 3: Android (NetworkModule.kt)
- Fase 4: Verificaciones post-migración
- Plan de rollback

---

### 📱 "Necesito actualizar la app Android"
👉 **Ve a:** [`habby_app/README.md`](habby_app/README.md) - Sección "Checklist Rápido"
O: [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md) - Fase 3 (Android)

**Cambio clave:**
```kotlin
// En: app/src/main/java/com/example/habitree_app/di/NetworkModule.kt
.baseUrl("https://3.151.237.193/")  // Cambiar de https://18.216.73.22/
```

---

### 🗄️ "Necesito crear usuario admin"
👉 **Ve a:** [`SQL_TEMPLATES.md`](SQL_TEMPLATES.md) - Template 2

O: [`ROLES_AND_PERMISSIONS.md`](ROLES_AND_PERMISSIONS.md) - Sección "Crear Usuario Admin"

---

### 🔐 "Necesito entender el sistema de roles y permisos"
👉 **Ve a:** [`ROLES_AND_PERMISSIONS.md`](ROLES_AND_PERMISSIONS.md)
- Sistema RBAC (Control de Acceso por Roles)
- Cómo crear/asignar roles
- Privilegios
- SQL ready-to-use

---

### 📊 "Necesito comandos SQL específicos"
👉 **Ve a:** [`SQL_TEMPLATES.md`](SQL_TEMPLATES.md)
- 15 templates listos para copiar-pegar
- Crear admin, cambiar roles, backup, analytics, etc.

---

### 🎓 "Necesito entender la arquitectura de Habby"
👉 **Ve a:** [`habby_app/README.md`](habby_app/README.md)
- Sección "Arquitectura General del Sistema" (diagrama)
- Stack tecnológico completo
- Firebase, JWT, Database schema

---

### 🔍 "Necesito ver los endpoints API disponibles"
👉 **Ve a:** [`habby_app/README.md`](habby_app/README.md) - Sección "Endpoints de API Disponibles"

**Categorías:**
- Autenticación (login, signup, refresh)
- Usuarios y Perfil
- Misiones
- Quizzes
- Tienda y Recompensas
- Estadísticas

---

### ⚠️ "Algo salió mal, necesito rollback"
👉 **Ve a:** [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md) - Sección "Plan de Rollback"

O: [`RESUMEN_EJECUTIVO.md`](RESUMEN_EJECUTIVO.md) - Sección "Lo Que Falta"

---

## 📚 Referencia Rápida de Archivos

| Archivo | Propósito | Audiencia |
|---------|-----------|-----------|
| **RESUMEN_EJECUTIVO.md** | Overview ejecutivo, puntos clave | Managers, stakeholders |
| **MIGRATION_CHECKLIST.md** | Paso a paso detallado | DevOps, backend engineers |
| **habby_app/README.md** | Documentación del proyecto | Developers, architects |
| **ROLES_AND_PERMISSIONS.md** | Sistema de seguridad y admin | DBAs, system admins |
| **SQL_TEMPLATES.md** | Comandos SQL listos para usar | DBAs, anyone working with BD |
| **Este archivo** | Navegación y links | Everyone |

---

## 🚨 ACCIONES INMEDIATAS (Hoy)

1. **Android:**
   - Cambiar BASE_URL en `app/src/main/java/com/example/habitree_app/di/NetworkModule.kt`
   - De: `https://18.216.73.22/` → A: `https://3.151.237.193/`

2. **Backend:**
   - Actualizar `.env` con nuevas credenciales
   - DB_HOST, DB_USER, DB_NAME

3. **Database:**
   - Crear usuario admin con rol admin
   - Usar SQL Template 2 en [`SQL_TEMPLATES.md`](SQL_TEMPLATES.md)

---

## 🔗 Links por Tecnología

### Android / Kotlin
- [`habby_app/README.md`](habby_app/README.md) - Configuración Gradle, Firebase, Retrofit
- [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md) - Fase 3 (Android)

### Node.js / Backend
- [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md) - Fase 1 (Backend)
- [`habby_app/README.md`](habby_app/README.md) - Variables .env

### MariaDB / MySQL
- [`SQL_TEMPLATES.md`](SQL_TEMPLATES.md) - 15 comandos listos
- [`ROLES_AND_PERMISSIONS.md`](ROLES_AND_PERMISSIONS.md) - Admin setup
- [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md) - Fase 2 (BD)

### Firebase
- [`habby_app/README.md`](habby_app/README.md) - Firebase config, FCM setup
- [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md) - Test 3 (FCM)

### AWS EC2 / Nginx
- [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md) - Fase 1 (SSL/TLS setup)

---

## 📋 Pre-Migración Checklist

- [ ] Leer [`RESUMEN_EJECUTIVO.md`](RESUMEN_EJECUTIVO.md) (5 min)
- [ ] Hacer backup de BD actual (MySQL)
- [ ] Preparar nuevas credenciales (habby, habbyadmin)
- [ ] Generar hash bcrypt para admin password
- [ ] Tener Android Studio abierto
- [ ] Tener MySQL Workbench o terminal mysql ready

---

## 📅 Cronograma Recomendado

### Día 1: Preparación
- [ ] Revisar toda la documentación
- [ ] Hacer backups
- [ ] Preparar credenciales y hashes

### Día 2-3: Desarrollo
- [ ] Actualizar Android (NetworkModule.kt)
- [ ] Compilar APK/AAB
- [ ] Actualizar backend (.env)
- [ ] Crear usuario admin en BD

### Día 4-5: Testing
- [ ] Tests DB connectivity
- [ ] Tests API endpoints
- [ ] Tests login flow
- [ ] Tests FCM notifications

### Día 6-7: Deployment
- [ ] Publicar en Google Play (staged rollout)
- [ ] Monitorear logs
- [ ] Comunicar a usuarios

---

## 🆘 Troubleshooting

| Problema | Solución | Documento |
|----------|----------|-----------|
| App no conecta al servidor | Verificar BASE_URL en NetworkModule.kt | MIGRATION_CHECKLIST.md Fase 3 |
| BD no acepta conexiones | Verificar credenciales .env | MIGRATION_CHECKLIST.md Fase 1 |
| Login falla con 401 | Verificar hash contraseña admin | SQL_TEMPLATES.md Template 2 |
| FCM no recibe notificaciones | Verificar Firebase project ID | habby_app/README.md Firebase |
| Ranking no se actualiza | Ejecutar procedure RecalcularRankingsBatch | SQL_TEMPLATES.md Template 13 |

---

## 📞 Información del Proyecto

**Nombre:** Habby App  
**Tipo:** Mobile Gamification (Habit Tracker)  
**Universidad:** Tecnológico de Monterrey, Campus Querétaro  
**Equipo Original:** Javi3 (backend), Claudio (contribuidor)  
**Propietario Actual:** Zyber  
**Estado:** En migración AWS  

**Tecnologías:**
- Frontend: Android (Kotlin + Compose)
- Backend: Node.js + Express
- BD: MariaDB/MySQL
- Cloud: AWS EC2, S3, RDS
- Messaging: Firebase Cloud Messaging

---

## 📝 Notas Importantes

1. **Documentos están en Markdown** (.md)
   - Úsalos en VS Code, GitHub, o cualquier Markdown viewer

2. **Los comandos son para:**
   - Linux/Mac bash (SSH en EC2)
   - Windows PowerShell (algunas adaptaciones)
   - MySQL/MariaDB

3. **Todos los templates SQL están listos para copiar-pegar**
   - Solo reemplaza valores entre `[CORCHETES]`

4. **Mantén seguras las credenciales:**
   - Nunca commits con contraseñas
   - Usa .env locales
   - Rota keys regularmente

---

## ✅ Checklist Final

Antes de ir a producción:

- [ ] BASE_URL actualizado en Android
- [ ] .env actualizado en backend
- [ ] Usuario admin creado en BD
- [ ] Todos los tests pasados (DB, API, FCM)
- [ ] AAB publicado en Google Play
- [ ] Logs monitoreados por 24h
- [ ] Documentación completada

---

## 🎓 FAQ Rápido

**P: ¿Cuánto tiempo toma la migración?**  
R: 2-3 días completos (incluyendo testing y deployment)

**P: ¿Se pierden datos?**  
R: No, la BD se migra íntegra. Solo cambian las credenciales.

**P: ¿Qué pasa si algo falla?**  
R: Hay plan de rollback en [`MIGRATION_CHECKLIST.md`](MIGRATION_CHECKLIST.md)

**P: ¿Necesito cambiar Firebase?**  
R: No, es el mismo proyecto (habbybyzyber) en ambas cuentas

**P: ¿Los usuarios ven algo?**  
R: Sí, cuando actualicen app en Google Play Store

**P: ¿Se pierden notificaciones?**  
R: No, Firebase FCM se sincroniza automáticamente

---

**Última actualización:** 15 de diciembre de 2025  
**Versión:** 1.0  
**Estado:** Listo para migración  

🚀 **¡Comienza por el documento que necesites!**
