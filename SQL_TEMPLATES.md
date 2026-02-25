# 🗄️ SQL Templates - Habby (3.151.237.193)

Estos son los comandos SQL listos para copiar-pegar. Úsalos en MySQL Workbench o con `mysql` en terminal.

---

## 📋 Template 1: Verificación Inicial de BD

```sql
-- Conectar a la BD (en terminal):
-- mysql -h 3.151.237.193 -u habbyadmin -p

USE habby;

-- 1. Contar registros en tablas principales
SELECT 'Usuarios' AS tabla, COUNT(*) AS cantidad FROM user WHERE deleted = 0
UNION ALL
SELECT 'Árboles', COUNT(*) FROM tree
UNION ALL
SELECT 'Misiones', COUNT(*) FROM mission WHERE available = 1
UNION ALL
SELECT 'Quizzes', COUNT(*) FROM quiz WHERE available = 1
UNION ALL
SELECT 'Rankings', COUNT(*) FROM ranking
UNION ALL
SELECT 'Ligas', COUNT(*) FROM Leagues;

-- 2. Ver estructura de tablas clave
DESCRIBE user;
DESCRIBE rol;
DESCRIBE privilege;

-- 3. Verificar triggers
SHOW TRIGGERS;

-- 4. Verificar procedures
SHOW PROCEDURE STATUS WHERE Db = 'habby';
```

---

## 👨‍💼 Template 2: Crear Usuario Admin (Paso a Paso)

**Primero, generar hash en Node.js:**

```bash
node -e "
const bcrypt = require('bcrypt');
const password = 'TuContraseñaAdminSegura123!';
bcrypt.hash(password, 10).then(hash => {
  console.log('=== COPIA ESTE HASH ===');
  console.log(hash);
  console.log('=======================');
});
"
```

**Luego, ejecutar en MySQL (reemplazar hash y email):**

```sql
USE habby;

-- 1. Verificar que rol admin existe
SELECT IDRol FROM rol WHERE rol = 'admin';
-- Si no existe, crear:
-- INSERT INTO rol (rol, deleted) VALUES ('admin', 0);

-- 2. Obtener IDRol de admin
SET @admin_role_id = (SELECT IDRol FROM rol WHERE rol = 'admin');

-- 3. Insertar usuario admin
-- ⚠️ REEMPLAZA [HASH_BCRYPT_AQUI] CON EL HASH GENERADO ARRIBA
INSERT INTO user (email, password, IDRol, deleted)
VALUES (
  'admin@habitree.com',
  '[HASH_BCRYPT_AQUI]',  -- Ejemplo: $2b$10$...
  @admin_role_id,
  0
);

-- 4. Verificar que se creó
SELECT IDUser, email, IDRol, deleted FROM user WHERE email = 'admin@habitree.com';
```

---

## 🔄 Template 3: Cambiar Rol de Usuario Existente

```sql
USE habby;

-- Cambiar usuario a role MODERATOR
UPDATE user
SET IDRol = (SELECT IDRol FROM rol WHERE rol = 'moderator')
WHERE email = 'usuario@example.com';

-- Cambiar usuario a role ADMIN
UPDATE user
SET IDRol = (SELECT IDRol FROM rol WHERE rol = 'admin')
WHERE email = 'usuario@example.com';

-- Cambiar usuario a role USER (revertir)
UPDATE user
SET IDRol = (SELECT IDRol FROM rol WHERE rol = 'user')
WHERE email = 'usuario@example.com';

-- Verificar cambio
SELECT IDUser, email, IDRol FROM user WHERE email = 'usuario@example.com';
```

---

## 🚫 Template 4: Suspender/Reactivar Usuario

```sql
USE habby;

-- SUSPENDER usuario (marcar como deleted)
UPDATE user
SET deleted = 1
WHERE email = 'usuario@example.com';

-- REACTIVAR usuario
UPDATE user
SET deleted = 0
WHERE email = 'usuario@example.com';

-- Ver usuarios suspendidos
SELECT IDUser, email, IDRol FROM user WHERE deleted = 1;

-- Ver usuarios activos
SELECT IDUser, email, IDRol FROM user WHERE deleted = 0 ORDER BY email;
```

---

## 📊 Template 5: Ver Todos los Usuarios y sus Roles

```sql
USE habby;

SELECT 
  u.IDUser,
  u.email,
  r.rol AS role_name,
  CASE WHEN u.deleted = 0 THEN 'Activo' ELSE 'Suspendido' END AS status,
  t.IDTree AS has_tree,
  (SELECT COUNT(*) FROM userMission um WHERE um.IDUser = u.IDUser) AS missions_completed
FROM user u
JOIN rol r ON u.IDRol = r.IDRol
LEFT JOIN tree t ON u.IDUser = t.IDUser
WHERE u.deleted = 0
ORDER BY r.rol, u.email;
```

---

## 🏆 Template 6: Ver Ranking/Leaderboard

```sql
USE habby;

-- Top 10 usuarios por ranking
SELECT 
  ROW_NUMBER() OVER (ORDER BY ran.ID_league, ran.ID_tree DESC) AS rank,
  u.IDUser,
  u.email,
  t.level,
  ran.ID_league,
  l.nombre AS league_name
FROM user u
JOIN tree t ON u.IDUser = t.IDUser
LEFT JOIN ranking ran ON t.IDTree = ran.ID_tree
LEFT JOIN Leagues l ON ran.ID_league = l.IDLeague
WHERE u.deleted = 0
ORDER BY ran.ID_league, ran.ID_tree DESC
LIMIT 10;
```

---

## 💰 Template 7: Dar Monedas a un Usuario

```sql
USE habby;

-- Ver balance actual
SELECT IDUser, email FROM user WHERE email = 'usuario@example.com';

-- Actualizar coins (si existe columna coins en user)
UPDATE user
SET coins = coins + 1000  -- Sumar 1000 monedas
WHERE email = 'usuario@example.com';

-- O si las coins están en otra tabla:
-- UPDATE tree SET coins = coins + 1000 WHERE IDUser = [ID_AQUI];

-- Verificar
SELECT IDUser, email, coins FROM user WHERE email = 'usuario@example.com';
```

---

## 🎯 Template 8: Ver Privilegios de un Usuario

```sql
USE habby;

-- Ver todos los privilegios que tiene un usuario específico
SELECT 
  u.IDUser,
  u.email,
  r.rol AS user_role,
  p.IDPrivilege,
  p.rol AS privilege_name
FROM user u
JOIN rol r ON u.IDRol = r.IDRol
LEFT JOIN rolPrivilege rp ON r.IDRol = rp.IDRol
LEFT JOIN privilege p ON rp.IDPrivilege = p.IDPrivilege
WHERE u.email = 'admin@habitree.com'
ORDER BY p.rol;

-- Si no tiene privilegios asignados, verás NULLs en permission columns
```

---

## ➕ Template 9: Crear Rol Personalizado

```sql
USE habby;

-- 1. Insertar nuevo rol
INSERT INTO rol (rol, deleted)
VALUES ('content_creator', 0);

-- 2. Obtener el IDRol asignado
SELECT @creator_role_id := IDRol FROM rol WHERE rol = 'content_creator';

-- 3. Asignar privilegios a este rol
INSERT INTO rolPrivilege (IDRol, IDPrivilege)
SELECT @creator_role_id, IDPrivilege 
FROM privilege 
WHERE rol IN ('mission.create', 'mission.edit', 'quiz.create');

-- 4. Verificar que se creó
SELECT * FROM rol WHERE rol = 'content_creator';
SELECT * FROM rolPrivilege 
JOIN privilege ON rolPrivilege.IDPrivilege = privilege.IDPrivilege
WHERE rolPrivilege.IDRol = @creator_role_id;
```

---

## 🗑️ Template 10: Limpiar/Resetear Datos (⚠️ DESTRUCTIVO)

```sql
USE habby;

-- ⚠️ ADVERTENCIA: Estos comandos eliminan datos de forma PERMANENTE
-- Hacer backup ANTES de ejecutar

-- OPCIÓN 1: Eliminar todos los usuarios (excepto admin)
-- DELETE FROM user WHERE email != 'admin@habitree.com';

-- OPCIÓN 2: Eliminar misiones completadas de usuario
-- DELETE FROM userMission WHERE IDUser = [ID_AQUI];

-- OPCIÓN 3: Resetear progreso de usuario (tree level = 1)
-- UPDATE tree SET level = 1 WHERE IDUser = [ID_AQUI];

-- OPCIÓN 4: Hacer backup antes de cualquier operación
-- mysqldump -h 3.151.237.193 -u habbyadmin -p habby > backup_habby_$(date +%Y%m%d_%H%M%S).sql
```

---

## 📈 Template 11: Analytics - Estadísticas Generales

```sql
USE habby;

-- Usuarios por rol
SELECT 
  r.rol AS role_name,
  COUNT(u.IDUser) AS user_count
FROM user u
JOIN rol r ON u.IDRol = r.IDRol
WHERE u.deleted = 0
GROUP BY r.rol;

-- Progreso promedio (nivel del árbol)
SELECT 
  AVG(t.level) AS avg_level,
  MIN(t.level) AS min_level,
  MAX(t.level) AS max_level,
  COUNT(t.IDTree) AS total_trees
FROM tree t
JOIN user u ON t.IDUser = u.IDUser
WHERE u.deleted = 0;

-- Misiones completadas por usuario
SELECT 
  u.email,
  COUNT(um.IDUserMission) AS missions_completed
FROM user u
LEFT JOIN userMission um ON u.IDUser = um.IDUser
WHERE u.deleted = 0
GROUP BY u.IDUser, u.email
ORDER BY missions_completed DESC
LIMIT 10;

-- Quizzes completados
SELECT 
  u.email,
  COUNT(uq.IDUserQuiz) AS quizzes_completed
FROM user u
LEFT JOIN userQuiz uq ON u.IDUser = uq.IDUser
WHERE u.deleted = 0
GROUP BY u.IDUser, u.email
ORDER BY quizzes_completed DESC
LIMIT 10;
```

---

## 🔐 Template 12: Audit - Ver Cambios Recientes

```sql
USE habby;

-- Ver usuarios creados recientemente (requiere fecha en tabla)
-- Si la tabla user tiene columna 'created_at':
SELECT IDUser, email, IDRol, created_at 
FROM user 
WHERE deleted = 0
ORDER BY created_at DESC
LIMIT 10;

-- Ver tokens activos
SELECT 
  rt.id,
  rt.userId,
  u.email,
  rt.expiresAt,
  CASE 
    WHEN rt.expiresAt > NOW() THEN 'Válido'
    ELSE 'Expirado'
  END AS status
FROM refresh_tokens rt
JOIN user u ON rt.userId = u.IDUser
ORDER BY rt.expiresAt DESC
LIMIT 20;

-- Ver triggers activos (para debugging)
SHOW TRIGGERS;

-- Ver estado de procedures
SHOW PROCEDURE STATUS WHERE Db = 'habby';
```

---

## 💾 Template 13: Backup y Restore

```bash
# BACKUP de la BD completa
mysqldump -h 3.151.237.193 -u habbyadmin -p habby > backup_habby_$(date +%Y%m%d_%H%M%S).sql

# BACKUP de tabla específica
mysqldump -h 3.151.237.193 -u habbyadmin -p habby user > backup_habby_users_$(date +%Y%m%d_%H%M%S).sql

# RESTORE completo
mysql -h 3.151.237.193 -u habbyadmin -p habby < backup_habby_20251215_143000.sql

# RESTORE de tabla específica
mysql -h 3.151.237.193 -u habbyadmin -p habby < backup_habby_users_20251215_143000.sql
```

---

## 🧪 Template 14: Test de Conectividad

```sql
-- Ejecutar para verificar que BD está funcionando

USE habby;

-- Test 1: Conectividad simple
SELECT 1 AS connection_test;

-- Test 2: Ver usuario actual
SELECT USER() AS current_user;

-- Test 3: Ver BD actual
SELECT DATABASE() AS current_database;

-- Test 4: Contar registros
SELECT COUNT(*) AS total_users FROM user;

-- Test 5: Ver últimas 5 operaciones (si hay log)
SELECT * FROM user ORDER BY IDUser DESC LIMIT 5;

-- Si todo retorna datos sin errores → Conexión OK ✅
```

---

## 🔑 Template 15: Cambiar Contraseña Admin

```bash
# 1. Generar nuevo hash
node -e "
const bcrypt = require('bcrypt');
bcrypt.hash('NEW_PASSWORD_123', 10).then(hash => {
  console.log('Nuevo hash:');
  console.log(hash);
});
"

# 2. Copiar el hash generado
# 3. Ejecutar en MySQL:
```

```sql
USE habby;

UPDATE user
SET password = '[NUEVO_HASH_AQUI]'
WHERE email = 'admin@habitree.com';

-- Verificar cambio
SELECT IDUser, email, password FROM user WHERE email = 'admin@habitree.com';
```

---

## 📌 Notas Importantes

1. **Siempre hacer backup antes de cambios importantes**
   ```bash
   mysqldump -h 3.151.237.193 -u habbyadmin -p habby > backup_antes_de_cambios.sql
   ```

2. **No eliminar filas, marcar como deleted**
   ```sql
   UPDATE user SET deleted = 1 WHERE ...;  -- Mejor que DELETE
   ```

3. **Verificar FK (Foreign Keys) antes de DELETE**
   ```sql
   SHOW CREATE TABLE user\G  -- Ver constraints
   ```

4. **Usar transacciones para cambios múltiples**
   ```sql
   START TRANSACTION;
   -- múltiples UPDATE/INSERT
   COMMIT;  -- O ROLLBACK si hay error
   ```

5. **Los hashes bcrypt siempre empiezan con `$2b$10$`**
   - Si tu hash no tiene esto, fue generado incorrectamente

---

**Última actualización:** 15 de diciembre de 2025  
**BD:** habby (3.151.237.193)  
**User:** habbyadmin
