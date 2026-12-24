# Plan del cuaderno digital, API (I4, BSM-32)

**Estado:** v0.2 · 2026-12-24 · aprobado en el punto de control 1 (CA4 y CA5) con D62 · plan de [`04-cuaderno-api.md`](./04-cuaderno-api.md) v0.2
**Depende de:** [`04-cuaderno-api.md`](./04-cuaderno-api.md) v0.2, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.52 (RF-05, RF-09, RF-10, RF-27, RF-38, RN-02, RN-07, RN-09 a RN-11, RN-14 a RN-17, RNF-16, RNF-23 a RNF-28, D55, D57 a D62, CD-04, CD-05, CD-14, CD-17, CD-22 a CD-24, CD-29) y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-32, y deja su commit a nombre del dueño, sin firma. Tras el «apruebo», la sesión sigue sin parar, salvo una desviación, una duda de negocio o una comprobación que falle.

## Boceto

No hay: BSM-32 no tiene pantalla. El boceto del cuaderno va antes de la spec de BSM-33 y lo revisa quien cobra (D58(14)).

## Aprobaciones que pide este plan (CA5)

El dueño aprobó las dos el 2026-12-24, tal como están abajo.

**1. La migración `V9__umbral_de_atraso.sql`:**

```sql
-- Umbral N de RF-38 (D58(6)): una deuda de N días o menos es POR_COBRAR y una de más, ATRASADO. Solo es una
-- etiqueta: no cambia el cargo ni agrega recargo. Con valor 5, la versión anterior no la lee y sigue trabajando.
ALTER TABLE NEGOCIO ADD COLUMN UMBRAL_ATRASO smallint NOT NULL DEFAULT 5;
ALTER TABLE NEGOCIO ADD CONSTRAINT CK_NEGOCIO_UMBRAL_ATRASO CHECK (UMBRAL_ATRASO BETWEEN 1 AND 30);
```

Solo suma una columna con valor: una release basta, y el jar de `develop` arranca sobre ella (`00-cd-heroku.md`, 4.4).

**2. Sin módulo nuevo y la fila del `OPERATOR` sin cambios.** El cuaderno es `CARGOS:VER` y lo recaudado `PAGOS:VER`, que el `OPERATOR` ya tiene (D58(9)). `SecurityConfig` no cambia.

Ninguna dependencia nueva, ningún borrado, nada en `.github/workflows/` ni en el frontend. Contar consultas en la prueba usa las estadísticas de Hibernate, que ya vienen con Spring Data JPA.

## Supuestos que este plan da por ciertos

- El cálculo vive en el dominio de la cuenta (`Cuaderno`, sin Spring ni JPA) y reutiliza `EstadoDeCuenta`, `GeneradorDeCargos` y `SeriePrecios`; `LibroDeCuenta` lee de una vez y genera lo omitido de todos los clientes.
- Proyectar los ciclos futuros usa el mismo `ciclosDesde` del generador, para que el día de pago siga anclado (RN-17, CD-11).
- Lo recaudado se calcula en el dominio con los pagos válidos del mes; el nombre de quien recibió es el de hoy (D59(3)).
- Datos ficticios: «Marta», «Julián», «Hermanos Ruiz», «Familia Mora».

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la del cierre de BSM-31: `clean verify` con 214 pruebas en verde, `lint` con 0 errores y 7 avisos, y `build` de 489,99 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida y probar el dominio del cuaderno y de lo recaudado | `Cuaderno`, `Recaudado` y sus pruebas en `cuenta/dominio` | Los tres comandos con sus cifras antes y después. CA6 sin Spring: CD-04, CD-05, CD-14 (los dos meses siguientes `ADELANTADO`), CD-17, CD-23, CD-24 (el 12, 14, 15 y 20-nov con N = 5) y los casos borde, con el cliente de motos de días 9 y 20 (D62(8)); ArchUnit en verde |
| 2 | Abrir la API: `V9`, leer el umbral, generar lo omitido de todos con consultas fijas, `GET /api/cuaderno` y `GET /api/pagos/recaudado` | Migración, rutas y repositorios | MockMvc (CA7): `ADMIN` y `OPERATOR` leen; `400` del mes; `401` en la barrida; dos aperturas a la vez no duplican; las consultas son las mismas con 3 y con 30 clientes |
| 3 | Comprobar en PostgreSQL 18 | El registro de CA8 | `V9` corre sobre `V8`; el jar de `develop` arranca sobre `V9` y lee la cuenta; `app` no borra; el cuaderno responde con datos ficticios |
| 4 | Comprobar CA1 a CA11: `API.md`, `DICCIONARIO_DATOS.md` (con `UMBRAL_ATRASO` y la nota de BSM-31: anular no cambia las columnas de última modificación), `EXPLICACION_SISTEMA.md` (en 900 palabras), la búsqueda de RNF-28 y la de datos reales; el texto del PR | Documentos al día y el informe de CA | Cada criterio con su valor; la spec en 900 palabras; `git status` limpio |

## El paso más riesgoso

El paso 1. Si `ADELANTADO` no sigue el mismo orden y el mismo precio que tendrán los cargos al generarse, el cuaderno dice adelantado un mes que después sale parcial. Se prueba con CD-14 y con un precio programado; si falla, el paso se detiene.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | Una celda de dos motos con días distintos sale mal agregada | La prueba de dos motos, una pagada |
| 2 | Generar para todos hace una consulta por cliente | La prueba que cuenta consultas con 3 y con 30 clientes |
| 2 | Dos aperturas a la vez duplican o fallan | La prueba de dos peticiones simultáneas |
| 3 | El jar de `develop` no arranca con la columna nueva | El arranque sobre `V9` |

## Qué se entrega al final

- `V9`, `GET /api/cuaderno` y `GET /api/pagos/recaudado`, en `feat/BSM_32_CUADERNO_API`, con un commit por paso.
- `API.md`, `DICCIONARIO_DATOS.md`, `EXPLICACION_SISTEMA.md` y `decisiones.md` al día, y el PR hacia `develop`.

## Pasos hechos

- [x] 1. Línea base y dominio del cuaderno y de lo recaudado
  > Línea base: 214 pruebas, 0 `[WARNING]`, jar de 65.549.712 bytes, `lint` con 0 errores y 7 avisos, `build` de 489,99 kB. Tras el paso: 231 pruebas (15 de `CuadernoTest`, 2 de `RecaudadoTest`), 0 `[WARNING]`; ArchUnit en verde.
  > `GeneradorDeCargos.cicloEn` da el ciclo de un mes; el cuaderno lo usa para proyectar los adelantados con los mismos días que generará el generador.
- [x] 2. Abrir la API: `V9`, el umbral, generar para todos y las dos rutas
  > 239 pruebas, 0 `[WARNING]`, jar de 65.566.464 bytes; `lint` y `build` sin cambios. `CuadernoApiTest` (7) cubre CA7: `ADMIN` y `OPERATOR` leen, `ADELANTADO` y celdas vacías, sin fecha de inicio, cuatro aperturas a la vez dejan 3 cargos, el `400` del mes y CD-23; la barrida suma las dos rutas con `401`.
  > Las consultas se cuentan con las estadísticas de Hibernate, encendidas solo durante la apertura medida: con 3 y con 30 clientes son las mismas.
- [x] 3. Comprobar en PostgreSQL 18
  > El jar de develop (`1ee6bdd`) deja la base en V8 con un cliente que pagó de más; la rama aplica V9 (umbral 5), y el cuaderno sale con enero `ADELANTADO` y la otra fila `ATRASADO`, genera los 3 cargos que faltaban y otra apertura no suma ninguno. Lo recaudado de septiembre da $125.000; `2024-12` da `400`. `app` no borra (`permission denied for table cargo`) y el umbral 31 choca con `CK_NEGOCIO_UMBRAL_ATRASO`. Develop arranca después sobre V9, lee el mismo saldo y edita la Configuración sin tocar el umbral; 0 líneas con `ERROR` en los dos registros.
- [x] 4. Comprobar CA1 a CA11 y poner al día los documentos
  > CA1 a CA11 se cumplen: spec de 899 palabras; CA6 en `CuadernoTest` (15) y `RecaudadoTest` (2); CA7 en `CuadernoApiTest` (7) y la barrida; CA8 en el paso 3; CA9 con 239 pruebas, `lint` con 0 errores y 7 avisos y `build` de 489,99 kB. `API.md` suma la sección del cuaderno y lo recaudado; `DICCIONARIO_DATOS.md`, `UMBRAL_ATRASO` y la nota de BSM-31 sobre las columnas de última modificación; `EXPLICACION_SISTEMA.md` v0.14 queda en 899 palabras. Búsquedas de RNF-28 y de datos reales sin hallazgos.
- [x] Validación: la primera sesión dio «sirve con reservas» y se corrigió en `2c2bbb8`; la segunda, «sirve». Tras las correcciones: 241 pruebas (16 de `CuadernoTest`, 3 de `RecaudadoTest`), 0 `[WARNING]`.
