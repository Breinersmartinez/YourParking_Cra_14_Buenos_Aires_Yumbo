# Esquemas y roles de la base: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** borrador v0.2 · 2026-11-23 · spec de I0 · rama `feat/BSM_02_ESQUEMAS_Y_ROLES_BD` · nombre del esquema y de las variables marcados como propuestas
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.26 y [`00-arquitectura.md`](./00-arquitectura.md) v0.4.

## 1. Resumen

Bases separadas, el mismo esquema `parqueadero` y dos roles: `migrador`, dueño del esquema, solo para Flyway, y `app`, que no borra ni cambia tablas. Así la base, y no solo el código, impide borrar (RN-10, D42).

## 2. Objetivos

- **EB1.** Aun con un error o una inyección, la base rechaza `DELETE`, `TRUNCATE` y DDL de `app` (RN-10, RNF-16, D42(3)).
- **EB2.** Todo cambio de esquema es una migración versionada (R5, RNF-25, D42(5)).
- **EB3.** Los dos ambientes se crean con los mismos pasos (D42(1), D42(2)).
- **EB4.** Ninguna contraseña en el repositorio (RNF-06, D42(6)).

## 3. Fuera de alcance

Rol de solo lectura (el respaldo es P11), seguridad por filas, copiar datos actuales (D42(4)), Testcontainers, `.github/workflows/` y las tablas de cliente, moto, cargo y pago (I3 e I4).

## 4. Diseño

### 4.1 Ambientes y roles

Desarrollo: PostgreSQL 17 en Docker o una rama de Neon, con datos ficticios. Producción: la rama principal de Neon, desde cero (D42(1), D42(4)). Igual esquema, `parqueadero` (E14), e iguales roles (D42(2)).

```
migrador ── dueño ──► esquema parqueadero (tablas, secuencias)
                          ▲
app ── SELECT, INSERT, UPDATE; sin DELETE, TRUNCATE ni DDL
```

- Solo Flyway se conecta como `migrador` (D42(3)).
- `app` recibe `USAGE` en el esquema y en las secuencias (las llaves `IDENTITY` las usan) y `SELECT`, `INSERT` y `UPDATE` en las tablas, como privilegios por omisión del migrador: cada tabla nueva los hereda y las migraciones quedan en DDL simple, que corre también en H2 (E1).
- Se crean por SQL: la consola de Neon mete en `neon_superuser` los roles que crea ([Neon, acceso a la base](https://neon.com/docs/manage/database-access)) (D42(6)).
- `public` queda sin tablas; desde PostgreSQL 15, `PUBLIC` no puede crear en él (E2).

### 4.2 Cómo se crean (una vez por ambiente)

1. El administrador de la base ejecuta `db/roles.sql`: roles con `LOGIN` sin contraseña, esquema y privilegios de 4.1. En Docker corre en el primer arranque (`docker-entrypoint-initdb.d`).
2. En `psql`, `\password migrador` y `\password app`: la clave viaja cifrada y no queda en el historial; va a `.env` o a Heroku (D42(6)).

### 4.3 Migraciones

- Flyway (`flyway-core` y `flyway-database-postgresql`, con aprobación) corre al arrancar con `spring.flyway.user` y `spring.flyway.password` del migrador; luego Spring abre el pool con `app` (D42(5)).
- `V1` crea las tablas que quedan tras la poda, sin línea base (D42(4), que corrige D39(4)).
- `spring.flyway.default-schema` y `hibernate.default_schema` valen `parqueadero`, sin variable (E3); `ddl-auto=validate` (E4).
- Las pruebas corren las mismas migraciones en H2; sintaxis solo de PostgreSQL se decide cuando aparezca (E5).

### 4.4 Variables de entorno

| Variable (Heroku y `.env`; E15) | Valor |
|---|---|
| `URL_DB` | Conexión directa (en Neon, sin `-pooler`) |
| `USER_NAME`, `PASSWORD_DB` | `app` y su clave |
| `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR` | `migrador` y su clave |

Una sola URL: Neon pide conexión directa para migrar ([Neon, connection pooling](https://neon.com/docs/connect/connection-pooling)) y un dyno con un pool pequeño no necesita pooler (E6; D39(6)). `docker-compose.yml` no trae claves por omisión: sin `.env` falla y lo dice (RNF-06, E7).

### 4.5 Orden dentro de I0

1. Poda (D7, D33).
2. Fuera los `DELETE` físicos que sobreviven: el usuario se desactiva con `ACTIVO`; vehículos, tarifas, suscripciones y pagos pierden su `DELETE` (I3 e I4 traen la anulación; RN-10, D42(7)).
3. Flyway, `V1` y `db/roles.sql`, probados en Docker y en una rama de prueba de Neon.
4. Con aprobación: borrar las tablas viejas de `public` en producción y crear los roles (E8); `db/parking_management.sql` pasa a `docs/legado/` (E9).

## 5. Casos borde

- **La app intenta un `DELETE`:** `permission denied` (RN-10).
- **Hibernate borra al cambiar colecciones** (`@ManyToMany`, `@ElementCollection`, `orphanRemoval`): no se usan; una relación que cambia se guarda como filas con estado (E10). Hoy solo `Level`, que sale en la poda.
- **`app` modifica `flyway_schema_history`:** Flyway falla al validar en el siguiente arranque; se acepta (RNF-26, E11).
- **Falla una migración:** se revierte y la API no arranca; queda el cuaderno (RNF-05).
- **Rama de Neon de desarrollo:** copia las claves de producción; se cambian antes de usarla (D42(1)).
- **Volumen de Docker viejo:** se vacía con `make clean`.
- **Neon no deja crear el esquema a nombre de `migrador`:** PostgreSQL 16 exige poder actuar como ese rol; el script se lo permite al dueño de la base (E12).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada objetivo, mecanismo y caso borde cita su requisito, decisión o propuesta.
- **CA2.** Sin claves, hosts ni datos reales; no contradice el análisis v0.26, la spec de arquitectura ni `AGENTS.md`.
- **CA3.** Una página (RNF-26); cada `E(n)` se confirma o descarta antes de programar.

Al programar en I0:

- **CA4.** En Docker y en la rama de prueba, `app` recibe `permission denied` en `DELETE`, `TRUNCATE` y `CREATE TABLE`, y puede `SELECT`, `INSERT` y `UPDATE`.
- **CA5.** `\dn+` muestra `parqueadero` con dueño `migrador`; `public`, sin tablas; `\du`, sin roles nuevos en `neon_superuser`.
- **CA6.** Desde una base vacía, Flyway aplica `V1` y Hibernate valida; otro arranque no cambia nada.
- **CA7.** `./mvnw -B verify` en verde con las migraciones en H2; el código no tiene claves ni `delete` en servicios o repositorios.
- **CA8.** La sección «Base de datos» de `docs/DEPLOYMENT.md` trae 4.2 y 4.4, y el dueño la sigue solo en una rama de Neon (RNF-26, E13).

## 7. Decisiones

Tomadas: D42, del dueño (2026-11-23), que corrige D39(4); siguen D34 y D39(6). Propuestas de la IA sin confirmar: E1 a E15.
