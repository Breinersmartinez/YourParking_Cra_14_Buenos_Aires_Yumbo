# Esquemas y roles de la base: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.5 · 2026-12-08 · spec de I0 · claves en Neon y CA8 corregidos tras ejecutarla (D46, BSM-06)
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.32 y [`00-arquitectura.md`](./00-arquitectura.md) v0.4.

## 1. Resumen

Bases separadas, el mismo esquema `parqueadero` (D43(14)) y dos roles: `migrador`, dueño del esquema, solo para Flyway, y `app`, que no borra ni cambia tablas. Así la base, y no solo el código, impide borrar (RN-10, D42).

## 2. Objetivos

- **EB1.** Aun con un error o una inyección, la base rechaza `DELETE`, `TRUNCATE` y DDL de `app` (RN-10, RNF-16, D42(3)).
- **EB2.** Todo cambio de esquema es una migración versionada (R5, RNF-25, D42(5)).
- **EB3.** Los dos ambientes se crean con los mismos pasos (D42(1), D42(2)).
- **EB4.** Ninguna contraseña en el repositorio (RNF-06, D42(6)).

## 3. Fuera de alcance

Rol de solo lectura (el respaldo es P11), seguridad por filas, copiar datos actuales (D42(4)), Testcontainers, `.github/workflows/` y las tablas de cliente, moto, cargo y pago (I3 e I4).

## 4. Diseño

### 4.1 Ambientes y roles

Desarrollo: PostgreSQL 18 en Docker o una rama de Neon, con datos ficticios. Producción: la rama principal de Neon, desde cero (D42(1), D42(4)). Igual esquema e iguales roles (D42(2)).

```
migrador ── dueño ──► esquema parqueadero (tablas, secuencias)
                          ▲
app ── SELECT, INSERT, UPDATE; sin DELETE, TRUNCATE ni DDL
```

- Solo Flyway se conecta como `migrador` (D42(3)).
- `app` recibe `USAGE` en el esquema y `SELECT`, `INSERT` y `UPDATE` en las tablas como privilegios por omisión del migrador: cada tabla nueva los hereda y las migraciones, en DDL simple, corren también en H2; `USAGE` en las secuencias, según CA4 (D43(1)).
- Roles por SQL: la consola de Neon mete los suyos en `neon_superuser` ([Neon](https://neon.com/docs/manage/database-access)) (D42(6)).
- `public` queda sin tablas y sin revocar nada: desde PostgreSQL 15, versión que CA5 comprueba, `PUBLIC` no puede crear en él (D43(2)).

### 4.2 Cómo se crean (una vez por ambiente)

1. El administrador ejecuta `db/roles.sql`: roles con `LOGIN` sin contraseña, esquema y privilegios de 4.1 (D42(6)). En Docker lo corre `docker-entrypoint-initdb.d`, en lugar de `db/parking_management.sql` (D43(16)).
2. Las claves de `.env` o Heroku se ponen en `psql`: `\password` en Docker; en Neon, que solo acepta la clave en claro, `ALTER ROLE … WITH PASSWORD` (D42(6), D46).

### 4.3 Migraciones

- Flyway (`flyway-core` y `flyway-database-postgresql`, con aprobación) corre al arrancar con `spring.flyway.user` y `spring.flyway.password` del migrador; luego Spring abre el pool con `app` (D42(5)).
- `V1` crea las tablas que quedan tras la poda, sin línea base (D42(4), que corrige D39(4)).
- `spring.flyway.default-schema` y `hibernate.default_schema` valen `parqueadero`, sin variable (D43(3)); `ddl-auto=validate` (D43(4)).
- Las pruebas corren las mismas migraciones en H2; sintaxis solo de PostgreSQL se decide cuando aparezca (D43(5)).

### 4.4 Variables de entorno

| Variable (Heroku y `.env`; D43(15)) | Valor |
|---|---|
| `URL_DB` | Conexión directa (en Neon, sin `-pooler`) |
| `USER_NAME`, `PASSWORD_DB` | `app` y su clave |
| `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR` | `migrador` y su clave |

Una sola URL, porque Neon pide conexión directa para migrar ([Neon](https://neon.com/docs/connect/connection-pooling)); el pool se fija al medir (D43(6), D39(6)). `docker-compose.yml` no trae claves por omisión: sin `.env` falla y lo dice (RNF-06, D43(7)).

### 4.5 Orden dentro de I0

1. Poda (D7, D33).
2. Fuera los `DELETE` físicos que sobreviven; el usuario se desactiva con `ACTIVO` y la anulación llega en I3 e I4 (RN-10, D42(7)).
3. Flyway, `V1` y `db/roles.sql`, probados en Docker y en una rama de prueba de Neon (D42(1), D43(1), D43(2), D43(12)).
4. Con aprobación: borrar las tablas viejas de `public` en producción y crear los roles (D43(8)); `db/parking_management.sql` pasa a `docs/legado/` (D43(9)).

## 5. Casos borde

- **La app intenta un `DELETE`:** `permission denied` (RN-10).
- **Hibernate borra al cambiar colecciones** (`@ManyToMany`, `@ElementCollection`, `orphanRemoval`): no se usan; una relación que cambia se guarda como filas con estado (D43(10)).
- **`app` modifica `flyway_schema_history`:** Flyway falla al validar en el siguiente arranque; se acepta (RNF-26, D43(11)).
- **Falla una migración:** se revierte y la API no arranca; queda el cuaderno (RNF-05).
- **Rama de Neon de desarrollo:** copia roles y claves de producción; sin `db/roles.sql`, las claves se cambian con `ALTER ROLE … WITH PASSWORD` (D43(17), D46).
- **Volumen de Docker viejo:** `db/roles.sql` solo corre con el volumen vacío; se vacía con `make clean` (D43(16)).
- **Neon no deja crear el esquema a nombre de `migrador`:** PostgreSQL 16 exige poder actuar como ese rol; el script se lo concede al dueño de la base con `SET` (D43(12)).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada objetivo, mecanismo y caso borde cita su requisito o decisión.
- **CA2.** Sin claves, hosts ni datos reales; no contradice el análisis v0.32, la spec de arquitectura ni `AGENTS.md`.
- **CA3.** Una página (RNF-26).

Al programar en I0:

- **CA4.** En Docker y en la rama de prueba, `app` recibe `permission denied` en `DELETE`, `TRUNCATE` y `CREATE TABLE`, y puede `SELECT`, `INSERT` y `UPDATE`. `db/roles.sql` concede `USAGE` en las secuencias solo si, sin él, `app` no inserta en una columna `IDENTITY` en Docker (D43(1)).
- **CA5.** La rama de prueba de Neon es PostgreSQL 15 o más (D43(2)). `\dn+` muestra `parqueadero` con dueño `migrador`; `public`, sin tablas; `migrador` y `app`, fuera de `neon_superuser`.
- **CA6.** Desde una base vacía, Flyway aplica `V1` y Hibernate valida; otro arranque no cambia nada.
- **CA7.** `./mvnw -B verify` en verde con las migraciones en H2; el código no tiene claves ni `delete` en servicios o repositorios.
- **CA8.** La sección «Base de datos» de `docs/DEPLOYMENT.md` trae 4.2 y 4.4, y registra lo que se hizo en la rama de prueba y en producción (RNF-26, D43(13), D46).

## 7. Decisiones

Tomadas: D42 y D43, del dueño (2026-11-23); siguen D34 y D39(6).
