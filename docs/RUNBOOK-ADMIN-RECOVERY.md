# Runbook — Recuperación de Acceso Administrador (Contingencia)

Este documento describe el procedimiento operativo controlado para recuperar el acceso administrativo en **Arco & Metal Mecánica ERP** cuando se pierde la contraseña del administrador o todas las cuentas con rol `ADMINISTRATOR` quedan bloqueadas o desactivadas.

> **Principio de seguridad:** No existe ningún endpoint HTTP público de recuperación ni envío automático de correo/SMS. La recuperación requiere acceso físico o SSH autorizado al servidor o a PostgreSQL.

---

## Opción 1 (Recomendada) — Comando CLI de Recuperación de Spring Boot

El backend incluye `AdminRecoveryRunner`, el cual **solo se activa** cuando se pasa explícitamente la propiedad `--arco.recovery.reset-admin-email=<correo>`. En arranques normales del servidor o en pruebas automatizadas este runner no se carga ni se ejecuta.

### Qué realiza el comando
1. Localiza la cuenta por correo electrónico.
2. Garantiza que tenga el rol `ADMINISTRATOR` y estado `ACTIVE`.
3. Reinicia `failed_login_attempts = 0`.
4. Genera una contraseña temporal criptográficamente segura (12 caracteres), guarda únicamente su hash BCrypt y activa `must_change_password = true`.
5. Incrementa `token_version` para revocar todas las sesiones previas.
6. Imprime la contraseña temporal **una única vez** en la consola y finaliza el proceso (sin levantar el servidor web).

### Ejecución en entorno de desarrollo (Maven)
```bash
cd arcobackend
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.main.web-application-type=none --spring.docker.compose.file=../compose.yml --arco.recovery.reset-admin-email=admin@arcoymetal.com.sv"
```

### Ejecución en entorno de producción (JAR empaquetado)
```bash
java -jar arcobackend.jar \
  --spring.main.web-application-type=none \
  --arco.recovery.reset-admin-email=admin@arcoymetal.com.sv
```

### Pasos posteriores obligatorios
1. Inicia sesión en la aplicación web con el correo recuperado y la contraseña temporal impresa en consola.
2. El sistema redirigirá obligatoriamente a `/change-password` para establecer una contraseña personal definitiva.
3. Limpia el historial de terminal si corresponde.

---

## Opción 2 (Respaldo) — Recuperación Directa en PostgreSQL (`psql`)

Si no es posible ejecutar el JAR/Maven, se puede recuperar la cuenta directamente en la base de datos:

1. **Generar un hash BCrypt offline** (por ejemplo con `htpasswd` o Python `bcrypt`):
   ```bash
   htpasswd -bnBC 10 "" "TempAdmin2026!" | tr -d ':\n'
   ```
2. **Conectarse a PostgreSQL** (ejemplo con Docker Compose local):
   ```bash
   docker compose -f compose.yml exec postgres psql -U arcoymetal -d arcoymetal
   ```
3. **Ejecutar la actualización atómica**:
   ```sql
   BEGIN;

   UPDATE users
   SET password_hash = '<PEGAR_HASH_BCRYPT_AQUI>',
       status = 'ACTIVE',
       must_change_password = TRUE,
       failed_login_attempts = 0,
       token_version = token_version + 1,
       updated_at = NOW()
   WHERE LOWER(email) = LOWER('admin@arcoymetal.com.sv');

   INSERT INTO user_roles (user_id, role)
   SELECT id, 'ADMINISTRATOR'
   FROM users
   WHERE LOWER(email) = LOWER('admin@arcoymetal.com.sv')
   ON CONFLICT DO NOTHING;

   COMMIT;
   ```
4. Iniciar sesión con la contraseña temporal y completar el cambio obligatorio en `/change-password`.

---

## Arranque Inicial en Base de Datos Limpia (Bootstrap CLI)

Cuando se despliega el sistema por primera vez sobre una base de datos vacía (sin ningún `ADMINISTRATOR` activo), ejecuta el proceso CLI de arranque inicial una sola vez:

```bash
java -jar arcobackend.jar \
  --spring.profiles.active=prod \
  --spring.main.web-application-type=none \
  --arco.bootstrap.init-admin=true \
  --arco.bootstrap.admin-email=admin@arcoymetal.com.sv \
  --arco.bootstrap.admin-first-name=Administrador \
  --arco.bootstrap.admin-last-name=Principal \
  --arco.bootstrap.admin-dui=000000001 \
  --arco.bootstrap.admin-phone=70000000 \
  --arco.bootstrap.admin-district-id=SA3402
```

- Es **idempotente**: si ya existe al menos un `ADMINISTRATOR` activo en la base de datos, no modifica ni crea registros.
- Imprime la contraseña temporal una sola vez en `stdout` y exige el cambio obligatorio (`mustChangePassword = true`) en el primer inicio de sesión.
- Requiere en `prod` las variables de entorno `ARCO_JWT_SECRET` (mínimo 32 bytes, distinto del secreto de desarrollo) y `ARCO_CORS_ALLOWED_ORIGINS` (sin `localhost`).
