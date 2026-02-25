# 🔐 Guía de Administración de Roles y Permisos (Habby)

---

## 📌 Resumen del Sistema de Roles

La aplicación Habby utiliza un sistema de **Control de Acceso Basado en Roles (RBAC)** implementado en MariaDB. Los roles definen qué permisos tiene cada usuario en el sistema.

### Tablas Principales
1. **`rol`** - Define los roles disponibles
2. **`privilege`** - Define los permisos/privilegios
3. **`rolPrivilege`** - Mapea roles a privilegios (relación muchos-a-muchos)
4. **`user`** - Cada usuario tiene un `IDRol` asignado

---

## 🏗️ Estructura Actual de Roles

```sql
-- Ver roles disponibles
SELECT IDRol, rol, deleted FROM rol;
```

**Resultado esperado:**
| IDRol | rol | deleted |
|-------|-----|---------|
| 1 | user | 0 |
| 2 | moderator | 0 |
| 3 | admin | 0 |

---

## 👤 Crear un Nuevo Rol

### Paso 1: Insertar el rol en tabla `rol`

```sql
INSERT INTO rol (rol, deleted)
VALUES ('superadmin', 0);

-- Verificar que se creó
SELECT LAST_INSERT_ID() AS new_role_id;  -- Anotá este ID
```

---

## 🔑 Sistema de Privilegios

### Ver privilegios existentes

```sql
SELECT IDPrivilege, rol, deleted FROM privilege;
```

### Crear nuevos privilegios

```sql
-- Privilegios comunes en Habby
INSERT INTO privilege (rol, deleted) VALUES ('user.create', 0);
INSERT INTO privilege (rol, deleted) VALUES ('user.edit', 0);
INSERT INTO privilege (rol, deleted) VALUES ('user.delete', 0);
INSERT INTO privilege (rol, deleted) VALUES ('mission.create', 0);
INSERT INTO privilege (rol, deleted) VALUES ('mission.edit', 0);
INSERT INTO privilege (rol, deleted) VALUES ('mission.delete', 0);
INSERT INTO privilege (rol, deleted) VALUES ('quiz.create', 0);
INSERT INTO privilege (rol, deleted) VALUES ('quiz.edit', 0);
INSERT INTO privilege (rol, deleted) VALUES ('reward.manage', 0);
INSERT INTO privilege (rol, deleted) VALUES ('user.ban', 0);
INSERT INTO privilege (rol, deleted) VALUES ('system.config', 0);
```

---

## 🔗 Asignar Privilegios a un Rol

### Paso 1: Ver relación rol-privilegio

```sql
SELECT rp.IDRolPrivilege, r.rol, p.rol as privilegio
FROM rolPrivilege rp
JOIN rol r ON rp.IDRol = r.IDRol
JOIN privilege p ON rp.IDPrivilege = p.IDPrivilege
ORDER BY r.rol;
```

### Paso 2: Asignar un privilegio a un rol

```sql
-- Primero, obtén los IDs
SELECT IDRol FROM rol WHERE rol = 'admin';  -- Ej: 3
SELECT IDPrivilege FROM privilege WHERE rol = 'user.create';  -- Ej: 1

-- Luego, asignar en tabla rolPrivilege
INSERT INTO rolPrivilege (IDRol, IDPrivilege)
VALUES (3, 1);  -- Admin puede crear usuarios

-- O para múltiples privilegios:
INSERT INTO rolPrivilege (IDRol, IDPrivilege) VALUES
(3, 1),  -- user.create
(3, 2),  -- user.edit
(3, 3),  -- user.delete
(3, 4),  -- mission.create
(3, 11); -- system.config
```

---

## 👨‍💼 Crear Usuario Admin

### Paso 1: Generar hash bcrypt para contraseña

**En Node.js (terminal):**
```bash
node -e "
const bcrypt = require('bcrypt');
bcrypt.hash('admin_password_123', 10).then(hash => {
  console.log('Hash bcrypt para copiar:');
  console.log(hash);
});
"
```

**Ejemplo de output:**
```
Hash bcrypt para copiar:
$2b$10$CzP8XL9.q3LqK8mP2R9FJeZ5L6K7M8N9O0P1Q2R3S4T5U6V7W8X9Y
```

### Paso 2: Crear el usuario admin en la BD

```sql
-- Obtener el IDRol de admin
SELECT @admin_role_id := IDRol FROM rol WHERE rol = 'admin';

-- Insertar usuario admin
INSERT INTO user (email, password, IDRol, deleted)
VALUES (
  'admin@habitree.com',
  '$2b$10$CzP8XL9.q3LqK8mP2R9FJeZ5L6K7M8N9O0P1Q2R3S4T5U6V7W8X9Y',  -- Hash
  @admin_role_id,
  0
);

-- Verificar que se creó
SELECT IDUser, email, IDRol FROM user WHERE email = 'admin@habitree.com';
```

---

## 🔄 Cambiar Rol de un Usuario Existente

```sql
-- Obtener IDRol del nuevo rol
SELECT @new_role_id := IDRol FROM rol WHERE rol = 'moderator';

-- Actualizar usuario
UPDATE user
SET IDRol = @new_role_id
WHERE email = 'usuario@example.com';

-- Verificar cambio
SELECT IDUser, email, IDRol FROM user WHERE email = 'usuario@example.com';
```

---

## 🚫 Desactivar un Rol

```sql
-- NO eliminar el rol (causa problemas con FKs)
-- En su lugar, marcar como eliminado:

UPDATE rol
SET deleted = 1
WHERE rol = 'old_role';

-- Los usuarios con ese rol seguirán teniendo acceso
-- pero no se pueden asignar nuevos usuarios a ese rol
```

---

## 📊 Ver Estructura Completa de un Rol

```sql
-- Obtener todos los detalles de un rol específico
SELECT 
  r.IDRol,
  r.rol AS role_name,
  p.IDPrivilege,
  p.rol AS privilege_name
FROM rol r
LEFT JOIN rolPrivilege rp ON r.IDRol = rp.IDRol
LEFT JOIN privilege p ON rp.IDPrivilege = p.IDPrivilege
WHERE r.rol = 'admin'
ORDER BY p.rol;
```

---

## 🧑‍🤝‍🧑 Ver Todos los Usuarios y sus Roles

```sql
SELECT 
  u.IDUser,
  u.email,
  r.rol AS user_role,
  u.deleted
FROM user u
JOIN rol r ON u.IDRol = r.IDRol
WHERE u.deleted = 0
ORDER BY r.rol, u.email;
```

---

## ✅ Checklist: Configurar Admin en Nueva BD (3.151.237.193)

- [ ] Conectar a `mysql -h 3.151.237.193 -u habbyadmin -p habby`
- [ ] Verificar que rol `admin` existe: `SELECT * FROM rol WHERE rol='admin';`
- [ ] Generar hash bcrypt para contraseña admin
- [ ] Insertar usuario admin en tabla `user`
- [ ] Verificar que usuario admin se creó: `SELECT * FROM user WHERE email='admin@habitree.com';`
- [ ] Asignar privilegios a rol admin (si es necesario)
- [ ] Test de login en app con usuario admin
- [ ] Documentar credenciales admin de forma segura

---

## 🔍 Diagnóstico: Verificar Permisos de un Usuario

```sql
-- Ver todos los privilegios que tiene un usuario
SELECT 
  u.IDUser,
  u.email,
  r.rol AS user_role,
  p.rol AS privilege
FROM user u
JOIN rol r ON u.IDRol = r.IDRol
LEFT JOIN rolPrivilege rp ON r.IDRol = rp.IDRol
LEFT JOIN privilege p ON rp.IDPrivilege = p.IDPrivilege
WHERE u.email = 'admin@habitree.com'
ORDER BY p.rol;
```

---

## 🎯 Casos de Uso Comunes

### Caso 1: Promover usuario a moderador
```sql
UPDATE user
SET IDRol = (SELECT IDRol FROM rol WHERE rol = 'moderator')
WHERE IDUser = 5;
```

### Caso 2: Revocar permisos temporalmente
```sql
-- Opción A: Cambiar rol a "user"
UPDATE user SET IDRol = 1 WHERE IDUser = 5;

-- Opción B: Marcar usuario como eliminado (suspender)
UPDATE user SET deleted = 1 WHERE IDUser = 5;

-- Reactivar: UPDATE user SET deleted = 0 WHERE IDUser = 5;
```

### Caso 3: Crear rol "content_creator"
```sql
-- Insertar rol
INSERT INTO rol (rol, deleted) VALUES ('content_creator', 0);
SELECT @creator_role := LAST_INSERT_ID();

-- Asignar privilegios
INSERT INTO rolPrivilege (IDRol, IDPrivilege) VALUES
(@creator_role, (SELECT IDPrivilege FROM privilege WHERE rol='mission.create')),
(@creator_role, (SELECT IDPrivilege FROM privilege WHERE rol='mission.edit')),
(@creator_role, (SELECT IDPrivilege FROM privilege WHERE rol='quiz.create'));
```

---

## 🔐 Recomendaciones de Seguridad

1. **Contraseñas:**
   - Usar bcrypt con salt cost ≥ 10
   - Contraseñas mínimo 12 caracteres (números, mayúsculas, símbolos)
   - NO guardar contraseñas en plain text

2. **Permisos:**
   - Principio de menor privilegio: dar solo lo necesario
   - Admin debe ser rarísimo (máximo 2-3 usuarios)
   - Moderators para tareas específicas

3. **Auditoría:**
   - Registrar cambios de roles en log
   - Monitorear cambios de permisos
   - Revisar accesos admin regularmente

4. **Rotación:**
   - Cambiar contraseñas admin cada 90 días
   - Desactivar cuentas no usadas
   - Revisar roles trimestralmente

---

## 📖 SQL Rápido (Template)

```sql
-- Crear rol + privilegios + usuario admin
-- Ejecutar en orden

USE habby;

-- 1. Verificar rol admin existe
INSERT IGNORE INTO rol (IDRol, rol, deleted) VALUES (3, 'admin', 0);

-- 2. Crear privilegios básicos
INSERT IGNORE INTO privilege (rol, deleted) VALUES ('user.create', 0);
INSERT IGNORE INTO privilege (rol, deleted) VALUES ('user.edit', 0);
INSERT IGNORE INTO privilege (rol, deleted) VALUES ('system.config', 0);

-- 3. Asignar privilegios a admin (si no existen)
INSERT IGNORE INTO rolPrivilege (IDRol, IDPrivilege) 
SELECT 3, IDPrivilege FROM privilege WHERE rol IN ('user.create', 'user.edit', 'system.config');

-- 4. Crear usuario admin (reemplaza hash y email)
INSERT INTO user (email, password, IDRol, deleted) VALUES 
('admin@habitree.com', '$2b$10$REEMPLAZA_CON_HASH_BCRYPT', 3, 0);

-- 5. Verificar
SELECT * FROM user WHERE email = 'admin@habitree.com';
```

---

**Última actualización:** 15 de diciembre de 2025  
**Estado:** Documentación para BD Habby (3.151.237.193)
