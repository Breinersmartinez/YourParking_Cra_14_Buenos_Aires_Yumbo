# Quitar las tablas viejas: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.1 · 2026-12-21 · spec de la tercera parte de I3 (BSM-22) · clientes y motos (BSM-20) y precios (BSM-21) ya están en `develop`; esta rama (`chore/BSM_22_QUITAR_TABLAS_VIEJAS`) no se fusiona hasta que su release esté en verde en Heroku y el dueño cuente las filas en Neon
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.45, [`03-clientes-motos.md`](./03-clientes-motos.md), [`03-precios-tarifas.md`](./03-precios-tarifas.md) y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

## 1. Resumen

`VEHICULO`, `TARIFA` y `ABONO` son del sistema genérico (V1). Desde BSM-20 y BSM-21 ninguna entidad ni ruta las usa; siguen en la base solo para que la versión anterior arranque (4.4). Una migración nueva las quita.

## 2. Objetivos

- **QT1.** Dejar la base sin tablas que nadie usa (RNF-26, D53(1)).
- **QT2.** No perder datos reales: el conteo de filas va antes de fusionar (D53(1)).
- **QT3.** Que el rollback de Heroku siga sirviendo después de esta migración (4.4).

## 3. Fuera de alcance

`USUARIO`, su cédula `integer` y la columna `CONTRASEÑA` (I9, D53(8)); cargos y pagos (I4); mover o archivar datos viejos, salvo que el conteo lo pida.

## 4. Diseño

### 4.1 Orden de las dos releases

- **Release 1 (BSM-20 y BSM-21):** el código deja de leer las tres tablas y la migración no las toca (D53(1)). El jar de esa release es el que sirve de rollback.
- **Release 2 (BSM-22):** quita las tablas. Se fusiona solo cuando la release 1 está en verde en Heroku, porque el jar de hoy en producción todavía lee `TARIFA` y el rollback no devuelve la base (4.4, D53(1)).
- Con `V5` aplicada, el rollback llega al jar de la release 1 y no más atrás; ese jar no nombra las tablas.

### 4.2 `V5__quitar_tablas_viejas.sql`

- Tres `DROP TABLE` sin `CASCADE`, en este orden: `ABONO`, `VEHICULO`, `TARIFA`. `ABONO` tiene llaves hacia `USUARIO` y `VEHICULO`; `VEHICULO`, hacia `USUARIO`, que se queda (V1).
- Sin `CASCADE`: si algo más dependiera de ellas, la migración falla y no borra de más. Flyway la corre en una transacción.
- Corre como `migrador`, dueño del esquema. `app` no gana ni pierde privilegios y `db/roles.sql` no cambia: `app` sigue sin borrar ni alterar tablas (RN-10, D42(3)).
- No guarda copia ni mira el contenido: si las tablas tienen filas, el conteo previo del dueño lo detiene antes (4.3).
- `V1` a `V4` no se editan (4.4). Los comentarios de `V1`, `V3` y `V4` que dicen «siguen» quedan como historia.

### 4.3 Conteo previo en Neon

- El dueño cuenta las filas de las tres tablas en la rama de producción, con una consulta de solo lectura que la sesión le entrega; no se pegan filas, solo tres números.
- Cero en las tres: se sigue. Alguna con filas: se detiene BSM-22 y el dueño decide si esos datos se descartan, se exportan fuera del repositorio o se llevan a las tablas nuevas (D53(1)). Esos datos son del negocio y no entran en código, pruebas ni documentos.

### 4.4 Documentos

- `DICCIONARIO_DATOS.md`: salen las tres tablas, sus relaciones y la frase de «siguen en la base».
- `MODELO_DOMINIO.md`: se revisa que no presente `TARIFA` ni `ABONO` como parte del modelo vigente.
- `PLAN_DESARROLLO.md`: I3 pasa a terminada cuando BSM-22 está desplegada.
- `EXPLICACION_SISTEMA.md`, sin pasar de 900 palabras (RNF-26, RNF-27).

## 5. Casos borde

- **Fusionar antes de la release 1:** el jar de hoy falla al leer `TARIFA`; por eso el orden de 4.1 es una condición de la fusión (4.4).
- **Rollback después de `V5`:** vuelve al jar de la release 1, que arranca sin las tablas (4.1).
- **Una tabla con filas:** se detiene, no se borra (D53(1), RN-10).
- **Base nueva:** `V1` las crea y `V5` las quita: el resultado es el mismo que una base migrada de antes.
- **Riesgo:** una tabla quitada no vuelve con el rollback de Heroku. Lo cubren el conteo previo (4.3) y el orden de 4.1; no se agrega otra protección (RNF-26).

## 6. Criterios de aceptación (sí o no)

- **CA1.** Cada viñeta y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales; no contradice el análisis.
- **CA3.** Una página (D40).

Antes de programar:

- **CA4.** El dueño aprobó el contenido de `V5` y que `db/roles.sql` no cambia.

Al programar:

- **CA5.** PostgreSQL 18 desechable: `V1` a `V5` aplican; las tres tablas ya no existen; `USUARIO`, `CLIENTE`, `MOTO`, `PLAN_MOTO`, `PRECIO`, `PRECIO_PROPIO` y `NEGOCIO` siguen con sus filas.
- **CA6.** El jar de la release 1 (`develop` antes de esta rama) arranca contra la base con `V5`, y el inicio de sesión y `GET /api/clientes` responden `200` (4.1, 4.4).
- **CA7.** `app` sigue sin poder borrar ni alterar tablas (RN-10).
- **CA8.** `clean verify` en verde, sin avisos nuevos; `lint` y `build` sin cambios de cifras.
- **CA9.** Ninguna referencia a las tres tablas fuera de las migraciones viejas, el registro de decisiones y los documentos históricos.

Antes de fusionar:

- **CA10.** El dueño confirmó que la release 1 está en verde en Heroku y entregó el conteo de las tres tablas en Neon (4.1, 4.3).

## 7. Decisiones

Del dueño: D53(1) y D53(10); siguen D42, D43 y la regla (h) de `00-cd-heroku.md`, 4.4. De la IA: `decisiones.md`.
