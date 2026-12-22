# Plan de Receptores y canales (I4, BSM-29)

**Estado:** v0.3 · 2026-12-22 · los cinco pasos hechos, falta la validación en sesión nueva · plan de [`04-receptores-y-canales.md`](./04-receptores-y-canales.md) v0.2; el dueño aprobó el boceto con un cambio de texto (CA4) y las tres aprobaciones de abajo (CA5).
**Depende de:** [`04-receptores-y-canales.md`](./04-receptores-y-canales.md) v0.2, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.49 (RF-27, RF-28, RN-10, RN-12, RNF-13 a RNF-19, RNF-23, RNF-26 a RNF-28, D14, D19, D29, D58, D59) y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-29, y deja su commit a nombre del dueño, sin firma. Tras el «apruebo», la sesión sigue sin parar, salvo una desviación, una duda de negocio o una comprobación que falle.

## Boceto (CA4)

Está en [`docs/mockups/BSM-29/`](../mockups/BSM-29/), con datos ficticios y capturas en `capturas/`: las dos tarjetas en Configuración con la lista, vacía, cambiando un nombre, con el `409` y el `400` bajo el campo y con nombres largos, a 360 px y en escritorio, en tema oscuro y claro. Ninguna captura desborda a 360 px. El dueño lo aprobó el 2026-12-22 con un cambio: junto a la persona desactivada dice «Ya no recibe pagos» y no hay nota bajo la lista; las capturas con ese texto se repitieron.

## Aprobaciones que pide este plan (CA5)

**1. `V7__receptores_y_canales.sql`.** Es el bloque de 4.1 de la spec, sin cambios: dos tablas nuevas y dos filas en la segunda. El jar anterior arranca y trabaja, porque no lee esas tablas y `validate` solo revisa lo que sus entidades nombran. Las filas sembradas son de una tabla nueva, así que no aplica la regla de «escribir un valor nuevo una release después del código que lo lee». `db/roles.sql` no cambia: los privilegios por omisión dan a `app` `SELECT`, `INSERT` y `UPDATE` sobre toda tabla nueva, sin `DELETE` (D43(1)).

**2. `RECEPTORES` y `METODOS_PAGO` en `Modulo`, y la fila del `OPERATOR` en `Permisos`.** El `OPERATOR` recibe `VER` en los dos módulos y nada más (D58(9)). `SecurityConfig` no cambia: leí RNF-13 a RNF-19, y las rutas nuevas caen en `anyRequest().authenticated()` con `@PreAuthorize`, sin cookies, CORS ni cabeceras nuevas.

**3. Los textos nuevos**, los únicos que escriben los pasos 3 y 4:
- «Quién recibe el dinero».
- «Personas de la familia que reciben pagos. No necesitan entrar a la app.»
- «Todavía no hay nadie en la lista.»
- «Agregar persona» y, junto a la persona desactivada, «Ya no recibe pagos».
- «Canales de transferencia».
- «Por dónde llegan las transferencias. Al registrar un pago, elegirlo es opcional.»
- «Agregar canal» y «Desactivado».
- Botones: «Agregar», «Cambiar nombre», «Desactivar», «Activar», «Guardar» y «Cancelar». Etiqueta: «Nombre».
- Errores bajo el campo: «Escriba el nombre.» y «El nombre va hasta 40 letras.» (`400`), y «Ya está en la lista.» (`409`).
- Arriba de la tarjeta:
  - «No existe esa persona.» y «No existe ese canal.» (`404`).
  - Un `403` reutiliza «Solo el administrador puede cambiar la configuración del negocio.».

Ninguna dependencia nueva, ningún borrado y nada en `.github/workflows/`. Una sola release: nada se renombra, se quita ni se vuelve obligatorio.

## Supuestos que este plan da por ciertos

- Las dos listas son CRUD en capas: `model/receptor` y `model/canal`, `repository`, `service`, `controller` y `dto/receptorDTO` y `dto/canalDTO`, como `Cliente` (RNF-23). No hay interfaz común para las dos listas: son dos clases pequeñas iguales, y una abstracción para dos usos no la pide ningún caso (RNF-26).
- La auditoría sale de `@CreatedBy` y `@LastModifiedBy`, como en las demás tablas; las filas sembradas la dejan nula, como la fila inicial de `NEGOCIO`.
- Los repetidos los compara el servicio sin distinguir mayúsculas y con el nombre recortado. No hay `UNIQUE` en la base: un solo `ADMIN` escribe y RNF-26 no pide más (D59(5)).
- Datos ficticios: «Marta», «Julián», «Rosa».

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la del cierre de BSM-36: `clean verify` con 168 pruebas en verde, `lint` con 0 errores y 7 avisos, y `build` de 460,95 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida y crear las tablas con sus entidades: `V7` aprobada, `Receptor`, `CanalTransferencia` y sus repositorios, sin endpoints | Datos según 4.1 | Los tres comandos con sus cifras antes y después. Prueba de tabla (CA6): Flyway sobre H2 con `validate`; nombre nulo o de 41 letras rechazado; Nequi y Bancolombia sembrados y activos |
| 2 | Abrir la API: los dos módulos y la fila del `OPERATOR`, los dos servicios y los dos controladores de 4.3 | Las 10 rutas | MockMvc (CA7, CA8) en las dos listas: agregar (`201`), renombrar, desactivar y activar, también dos veces; `409` «Ya está en la lista.» con `campos.nombre`, también con otra mayúscula y contra uno desactivado; renombrar a sí mismo con otra mayúscula pasa; `400` sin nombre, con solo espacios y con 41 letras; `404`; el orden; el `OPERATOR` lee y recibe `403` en las cuatro escrituras. `PermisosTest` y la barrida de `401` con las rutas nuevas |
| 3 | Construir las dos tarjetas de Configuración según el boceto aprobado, y devolver a `/admin` al que no es `ADMIN` | `configuracion.component.ts`, la guarda de la ruta y el servicio de la API | `lint` y `build` en verde, con el tamaño del `build` contra el del paso 1; el `400` y el `409` salen bajo su campo; solo los textos aprobados |
| 4 | Recorrer en local contra PostgreSQL con un `ADMIN` y un `OPERATOR` ficticios y comprobar `V7` | Capturas y el registro de CA9 | A 360 px y en escritorio, en oscuro y claro: agregar, renombrar, desactivar y activar en pantalla; el `400` y el `409` bajo el campo; el `OPERATOR` que abre `/admin/configuracion` vuelve a `/admin`. `V7` corre sobre `V6` en PostgreSQL 18; el jar de `develop` arranca contra esa base; `app` no puede borrar en las dos tablas |
| 5 | Comprobar CA1 a CA12: `API.md`, `DICCIONARIO_DATOS.md`, `EXPLICACION_SISTEMA.md` (en 900 palabras con D40, línea `> Versión` incluida), la búsqueda de RNF-28 (D47) y la de datos reales sobre el diff; el texto del PR | Documentos al día y el informe de CA | Cada criterio con su valor; la spec en 900 palabras con D40; `git status` limpio |

## El paso más riesgoso

El paso 2, con los repetidos sin distinguir mayúsculas. «Julián» y «JULIÁN» tienen que chocar en H2 y en PostgreSQL. La consulta derivada `existsByNombreIgnoreCase` usa `upper()` en las dos bases, y la tilde depende de la intercalación. Se prueba con MockMvc sobre H2 y se repite contra PostgreSQL en el paso 4. Si las dos bases difieren, el paso se detiene y la comparación pasa a Java, sobre la lista completa, que es corta.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|---|---|---|
| 1 | Un `boolean` con `DEFAULT TRUE` que H2 y PostgreSQL leen distinto | La prueba de tabla falla en la siembra |
| 2 | Una ruta nueva sin `@PreAuthorize` | La barrida de `401` y el `403` del `OPERATOR` fallan |
| 3 | La guarda que saca al `OPERATOR` también saca al `ADMIN` en la recarga, antes de leer el rol | El recorrido del paso 4 cae en `/admin` como `ADMIN` |
| 4 | El jar anterior no arranca contra `V7` | El registro de arranque no llega a `Started` |

## Pasos hechos

- [x] 1. Tablas y entidades
  > Línea base: el árbol de `develop` (`e646697`) es idéntico al validado en BSM-36, con 168 pruebas, `lint` 0 errores y 7 avisos, y `build` de 460,95 kB. `V7` copiada del bloque aprobado; `Receptor`, `CanalTransferencia` y sus repositorios. `ReceptoresYCanalesTablaTest` (3): guarda activa con auditoría, la base rechaza nulo y 41 letras en las dos tablas, y Nequi y Bancolombia vienen sembrados. `clean verify`: 171 pruebas, 0 fallos.
- [x] 2. API
  > `RECEPTORES` y `METODOS_PAGO` en `Modulo`, con `VER` para el `OPERATOR`. Servicios y controladores de `/api/receptores` y `/api/canales`, con 10 rutas. `ReceptoresYCanalesApiTest` (7) sobre las dos listas: agregar con `201` y el nombre recortado, renombrar, desactivar y activar dos veces; el `409` «Ya está en la lista.» con `campos.nombre`, también con otra mayúscula, contra uno desactivado y con «JULIÁN» contra «Julián»; renombrar a sí mismo pasa; el `400` con los dos mensajes; el `404`; el orden; un canal nuevo junto a los sembrados; el `OPERATOR` con `403` en las cuatro escrituras. `PermisosTest` y la barrida de `401`, de 37 rutas o más, con las nuevas. `clean verify`: 178 pruebas, 0 fallos, 0 `[WARNING]`.
- [x] 3. Pantalla
  > `ListaDelPagoComponent` en `pages/configuracion/`: una tarjeta por lista, con los textos aprobados que le pasa Configuración. Agregar, cambiar el nombre en la misma fila, desactivar y activar; el `400` y el `409` van bajo su campo y el resto arriba. `adminGuard` devuelve a `/admin` a quien no es `ADMIN` y lee el rol de `localStorage` sin esperar nada. `lint`: 0 errores y los 7 avisos de la línea base. `build`: 468,33 kB iniciales, 7,38 kB más que en el paso 1. `clean verify`: 178 pruebas, 0 `[WARNING]`.
- [x] 4. Recorrido y `V7` en PostgreSQL
  > PostgreSQL 18 desechable: el jar de `develop` (`e646697`, sacado con `git archive`) lleva la base vacía a `V6` y arranca. El jar nuevo aplica `V7` y arranca. El jar de `develop` arranca sobre `V7`: Flyway avisa que la versión 7 es más nueva que la última que conoce y sigue. `Nequi:true,Bancolombia:true` sembrados; `app` inserta y actualiza; `DELETE` da «permission denied» en las dos tablas. Por la API contra PostgreSQL, «JULIÁN» y «nequi» dan `409`. En pantalla, como `ADMIN`, a 360 px y en escritorio, en oscuro y claro: agregar, cambiar el nombre, desactivar y activar; «Ya no recibe pagos» junto a la persona desactivada; activos primero; «Ya está en la lista.» (`409`) y «Escriba el nombre.» (`400`) bajo el campo. Sin desborde; en la consola, solo el aviso del navegador por esas dos respuestas. El `OPERATOR` que abre `/admin/configuracion` queda en `/admin/clientes`.
- [x] 5. CA1 a CA12 y documentos
  > CA1 y CA2: cada viñeta y caso borde cita su requisito o decisión; en el diff solo hay nombres ficticios («Marta», «Julián», «Rosa», «Daviplata»), sin placas, teléfonos ni direcciones. CA3: la spec mide 668 palabras con D40. CA4 y CA5: aprobados por el dueño el 2026-12-22 (D59). CA6: `ReceptoresYCanalesTablaTest` (3). CA7 y CA8: `ReceptoresYCanalesApiTest` (7), `PermisosTest` y la barrida de `401`. CA9: paso 4. CA10: `clean verify` con 178 pruebas y 0 `[WARNING]` (paso 3, el código no cambió después), `lint` con 0 errores y 7 avisos de la línea base, `build` de 468,33 kB; pantalla del paso 4. CA11: la búsqueda de D47 sobre los 25 archivos del diff en `backend/src` y `frontend/src` solo encuentra falsos positivos («método», «puede todo», `GENERATED BY DEFAULT`, `AuthorityUtils`). CA12: `API.md` (las 10 rutas y la línea de permisos del `OPERATOR`, a la que también le faltaba `cargos:VER` de BSM-28), `DICCIONARIO_DATOS.md` (`RECEPTOR`, `CANAL_TRANSFERENCIA` y `V7`) y `EXPLICACION_SISTEMA.md` v0.11, 899 palabras con D40, línea `> Versión` incluida.
