# Plan del cuaderno digital, pantalla (I4, BSM-33)

**Estado:** v0.2 · 2026-12-24 · aprobado en el punto de control 1 (CA4 y CA5) con D63 · plan de [`04-cuaderno-pantalla.md`](./04-cuaderno-pantalla.md) v0.2
**Depende de:** [`04-cuaderno-pantalla.md`](./04-cuaderno-pantalla.md) v0.2, [`04-cuaderno-api.md`](./04-cuaderno-api.md) v0.3, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.53 (RF-06, RF-09, RF-10, RF-27, RF-38, RN-11, RN-17, RNF-16, RNF-21 a RNF-23, RNF-26 a RNF-28, D50(5), D58, D60, D62, D63, CD-29, Anexo C: A6 a A8) y el boceto [`docs/mockups/BSM-33/`](../mockups/BSM-33/README.md).

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-33, y deja su commit a nombre del dueño, sin firma. Tras el «apruebo», la sesión sigue sin parar, salvo una desviación, una duda de negocio o una comprobación que falle.

## Boceto

`docs/mockups/BSM-33/`, con las respuestas del dueño (D63) y revisado por quien cobra sin cambios (D58(14)): `cuaderno.html` con sus estados y `config.html` con la tarjeta «Atraso»; 38 capturas a 360 px y en escritorio, oscuro y claro, sin desborde.

## Aprobaciones que pide este plan (CA5)

El dueño aprobó las tres el 2026-12-24, tal como están abajo.

**1. Dos rutas nuevas, en `CuentaController`, junto a las de «Usar la app desde el»:**

- `GET /api/negocio/umbral-atraso`, con `CONFIGURACION:VER`: `{ "umbral": 5 }`.
- `PUT /api/negocio/umbral-atraso`, con `CONFIGURACION:ACTUALIZAR`: recibe `{ "umbral": 8 }` con `@Valid` (entero obligatorio, de 1 a 30) y responde igual; si no, `400` con el campo `umbral`.

**2. Sin migración:** la columna `UMBRAL_ATRASO` y su `CHECK` de 1 a 30 llegaron con `V9`.

**3. Sin módulo nuevo y la fila del `OPERATOR` sin cambios.** El cuaderno es `CARGOS:VER`, el pago `PAGOS:CREAR` y lo recaudado `PAGOS:VER`, que ya tiene; el umbral es `CONFIGURACION`, que no tiene (D50(5), D58(9)). `SecurityConfig` no cambia.

Ninguna dependencia nueva, ningún borrado y nada en `.github/workflows/`. El ícono del menú es un SVG más en `shared/icons/icons.ts`, como los otros.

## Supuestos que este plan da por ciertos

- La pantalla usa `GET /api/cuaderno` y `GET /api/pagos/recaudado` de BSM-32; cambia qué clientes salen (D63(11)) y el umbral es nuevo. En el paso 2 se vio que «De baja» y «Vence el 28» pedían dos datos más, `fechaBaja` y `vence`, que la spec de BSM-32 deja sumar (4.4).
- La ventana del pago es `app-registrar-pago` de BSM-30, sin cambios; el aviso es `app-aviso-breve` y el resaltado de la fila, CSS que `prefers-reduced-motion` apaga (RNF-22).
- El umbral se lee y se guarda en `LibroDeCuenta` con los repositorios de la cuenta, como la fecha de inicio.
- Datos ficticios: «Marta», «Julián», «Hermanos Ruiz», «Familia Mora», «Luz Dary».

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la del cierre de BSM-32: `clean verify` con 241 pruebas y 0 `[WARNING]`, `lint` con 0 errores y 7 avisos, y `build` de 489,99 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida, aplicar D63(11) en `Cuaderno` y abrir las rutas del umbral | La regla de qué clientes salen, las dos rutas, el DTO con `@Valid` y sus pruebas | Los tres comandos antes y después. CA6: en `CuadernoTest`, quien pasó a por días sin saldo no sale y con deuda o a favor sí; con MockMvc, el `ADMIN` lee y cambia el umbral y el cuaderno responde con el nuevo; el `OPERATOR` recibe `403`; 0, 31 y vacío dan `400` con `umbral`; la barrida suma las dos rutas con `401` |
| 2 | Abrir la página del cuaderno: ruta `/admin/cuaderno`, `/admin` hacia ella (cambia el comentario D44(6)), «Cuaderno» primero en el menú, los modelos y `ApiService`, las tarjetas, el filtro, la cuadrícula, la lista por mes y los estados | `pages/cuaderno/` y los cambios de rutas y menú | `lint` y `build`; con `scripts/entorno-prueba.sh`, la página muestra los datos que da la API, sin desborde a 360 px |
| 3 | Pagar desde la fila | «Pagar» con `app-registrar-pago`, A6 y A8 | Pagar una fila cambia su mes y lo recibido sin recargar la página; el nombre abre el detalle |
| 4 | Poner la tarjeta «Atraso» en Configuración | La tarjeta, con su error bajo el campo | Guardar 8 cambia «Atrasado: más de 8 días» en el cuaderno; 31 muestra «Escriba un número de días de 1 a 30.» |
| 5 | Tomar las capturas y hacer el recorrido | Las capturas de CA7, fuera del repositorio, y el registro de CA8 | Los estados del boceto, a 360 px y en escritorio, oscuro y claro, con y sin `--operador`, sin desborde; el recorrido de CA8 |
| 6 | Comprobar CA1 a CA11: `API.md`, `EXPLICACION_SISTEMA.md` (en 900 palabras), la búsqueda de RNF-28 y la de datos reales; el texto del PR | Documentos al día y el informe de CA | Cada criterio con su valor; la spec en 900 palabras; `git status` limpio |

## El paso más riesgoso

El paso 2. La cuadrícula con la columna del nombre fija y muchos meses es lo que más fácil desborda a 360 px y en escritorio; el boceto ya lo resolvió (`position: relative` en el contenedor y columnas de 64 px), y el estado `largo` lo prueba. Si desborda, el paso se detiene.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 2 | La página desborda a 360 px con un nombre largo | La captura del estado largo |
| 2 | `/admin` sigue abriendo clientes para el `OPERATOR` | El recorrido con `--operador` |
| 3 | Tras pagar, lo recibido no cambia porque solo se actualiza la fila | El recorrido de CA8 |
| 4 | El `OPERATOR` ve la tarjeta y recibe `403` al guardar | La captura de Configuración, que el `OPERATOR` no abre |

## Qué se entrega al final

- Las rutas del umbral, la página del cuaderno en `/admin` y la tarjeta «Atraso», en `feat/BSM_33_CUADERNO_PANTALLA`, con un commit por paso.
- `API.md`, `EXPLICACION_SISTEMA.md` y `decisiones.md` al día, y el PR hacia `develop`.

## Pasos hechos

- [x] 1. Línea base, D63(11) y rutas del umbral
  > Línea base: 241 pruebas, `lint` con 0 errores y 7 avisos, `build` de 489,99 kB; sus 130 `[WARNING]` fueron de JaCoCo, porque se editaron fuentes mientras corría. Tras el paso: 243 pruebas, 0 `[WARNING]`, jar de 65.569.403 bytes; `CuadernoTest` (17) prueba D63(11) y `CuadernoApiTest` (8), el umbral con los dos roles, 0, 31, nulo y vacío; la barrida suma las dos rutas.
- [x] 2. Página del cuaderno
  > 244 pruebas, 0 `[WARNING]`, jar de 65.570.959 bytes; `lint` con 0 errores y 7 avisos; `build` de 493,79 kB más 14,05 kB del cuaderno, que llega en su propio archivo porque con él el paquete inicial pasaba los 500 kB del presupuesto (506,05 kB). La API suma `fechaBaja` en la fila y `vence` en la celda, calculado en `Cuaderno` con los ciclos del generador (`CuadernoTest`, 18). Con `entorno-prueba.sh` y ocho clientes ficticios, la página muestra lo que da la API, sin desborde a 360 px ni en escritorio.
  > OJO: en la cuadrícula, «Vence» va solo en el mes en curso (D63(9)); la primera versión lo mostraba también en enero.
- [x] 3. Pagar desde la fila (en el mismo commit del paso 2: el pago vive en el mismo componente)
  > Recorrido con clics como `ADMIN` y como `OPERATOR`: la ventana trae lo que debe ($10.000, $25.000, $50.000); al guardar, la fila resalta, sale «Pago registrado», el mes pasa a «Pagó», «Deben» baja y lo recibido de quien lo recibió sube, sin recargar. El nombre abre el detalle; a 360 px, las flechas llegan de noviembre a enero y la última se apaga.
- [x] 4. Tarjeta «Atraso» en Configuración
  > 244 pruebas, 0 `[WARNING]`, el jar igual (65.570.959 bytes); `lint` con 0 errores y 7 avisos; `build` de 496,61 kB, sin aviso. Recorrido con clics como `ADMIN`: carga 5; con 8, «Guardado.», la ayuda dice «Hasta 8 días… desde el día 9» y el cuaderno, «Atrasado: más de 8 días»; con 31 y con «cinco», «Escriba un número de días de 1 a 30.» bajo el campo, sin desborde a 360 px. Quedó otra vez en 5.
- [x] 5. Capturas y recorrido
  > Con `capturas.mjs` sobre una base nueva: «sin inicio» (el `ADMIN` con el enlace a Configuración, el `OPERATOR` con «Pídale al administrador»), «vacío» y, con nueve clientes ficticios, uno de 43 letras, la cuadrícula y la lista del mes; oscuro y claro, con y sin `--operador`, a 360 px y en escritorio: 24 capturas, ninguna con desborde. El `OPERATOR` que abre `/admin/configuracion` cae en el cuaderno. CA8 con clics: al entrar, `/admin` abre el cuaderno; el `ADMIN` paga $25.000 a Óscar y el `OPERATOR` $25.000 a Hermanos Ruiz: el mes pasa a «Pagó», «Deben» baja de $310.000/6 a $285.000/5 y a $260.000/4, y lo recibido de quien lo recibió sube, sin recargar; consola sin errores.
  > «Cargando» y «Error» no salen en `capturas.mjs`, que espera a que la página termine y necesita la API para entrar.
- [x] 6. CA1 a CA11 y documentos
  > CA1 a CA3: la spec cita en cada viñeta y queda en 898 palabras, ahora con `fechaBaja` y `vence`. CA4 y CA5: D63 y D58(14) el 2026-12-24. CA6: `CuadernoTest` (18) y `CuadernoApiTest` (8). CA7 y CA8: paso 5, sin «Cargando» ni «Error» en captura. CA9: 244 pruebas, 0 `[WARNING]`; `lint` con 0 errores; `build` de 496,61 kB. CA10: búsquedas de RNF-28 y de datos reales en el diff sin hallazgos; las líneas de más de 120 caracteres de `AccesoYEntradaTest` ya estaban en `develop`. CA11: `API.md` con las rutas del umbral, `fechaBaja`, `vence` y D63(10) y D63(11); `EXPLICACION_SISTEMA.md` v0.15 en 899 palabras. `DICCIONARIO_DATOS.md` no cambia: no hay migración.
  > Primera validación: «sirve con reservas». CA7 suma «Cargando» y «Error» con un guion de clics (12 capturas sin desborde); «Solo los que deben» sin nadie que deba dice «Nadie debe por ahora.»; la spec queda en 899 palabras y la de la API en 900.
  > Segunda validación: «sirve con reservas», solo por variantes de CA7. Se suman 40 capturas sin desborde (pago, pagado, filtro y umbral en los dos anchos y los dos temas) y el caso borde 5.4: 40 letras, tres días y $1.800.000.
