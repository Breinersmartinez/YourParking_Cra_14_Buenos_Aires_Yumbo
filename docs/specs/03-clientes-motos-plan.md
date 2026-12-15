# Plan de Clientes y motos (I3, BSM-20)

**Estado:** v0.1 · 2026-12-14 · plan de [`03-clientes-motos.md`](./03-clientes-motos.md) v0.2 · rama `feat/BSM_20_CLIENTES_Y_MOTOS` · ningún paso hecho
**Depende de:** [`03-clientes-motos.md`](./03-clientes-motos.md) v0.2, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.39 (RF-01 a RF-04, RN-01, RN-02, RN-10, RN-14, RN-15, RN-20, RNF-16, RNF-23, RNF-26 a RNF-28, D1, D2, D43, D48(1), D50(9), D51(2) y D53), [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4, y el boceto aprobado el 2026-12-14 con dos ajustes.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-20. Después, la sesión propone el commit y el dueño lo corre: `feat(backend)` en los pasos 2 y 3, `refactor(backend)` en el 4 (quita código de backend y frontend), `feat(frontend)` en el 5 y `docs(docs)` en el 7; el 6 solo agrega correcciones, si las hay, en su propio commit. Las pruebas de cada paso van en el mismo paso. Si un paso choca con algo que la spec no dice, se detiene y pregunta; un plan no afloja un criterio de la spec sin cambiar la spec (lección de BSM-17). La IA no se conecta a Neon, Heroku ni Vercel.

## Supuestos que este plan da por ciertos

- BSM-20 es todo CRUD en capas simples (RNF-23, D32): no trae `cuenta/`, dominio puro ni ArchUnit, que llegan con los precios en BSM-21. No hace falta ninguna dependencia nueva.
- `SecurityConfig` no cambia: las rutas nuevas quedan bajo `anyRequest().authenticated()` y el permiso lo pone `@PreAuthorize`. Si el paso 1 encuentra que hace falta tocarlo, antes se releen RNF-13 a RNF-19 y se pide aprobación.
- Las pruebas corren Flyway sobre H2 en modo PostgreSQL con `ddl-auto=validate`. Lo que `V3` necesite y H2 no haga igual (fechas, `CHECK` con lista, `UNIQUE` compuesto, llaves foráneas) lo descubre el paso 1 antes de escribirla.
- «Hoy» sale del `Clock` de `America/Bogota` de `FiltrosConfig` (RN-14). Las pruebas que dependen de la fecha fijan el reloj en el 2026-12-14 de Bogotá, nunca leen la fecha del equipo.
- Datos ficticios, que no se parecen a los reales: los alias, placas y descripciones del boceto (`Don Arcadio`, `ABC12D`, `Boxer roja`…) y celulares con el 555 (`3105550142`, `3165550111`).
- Entorno local de cada comprobación: PostgreSQL desechable propia (otro nombre de contenedor y otro puerto, `db/roles.sql`, claves ficticias que no se muestran), el jar en el 8080 y `ng serve` en el 4200. Al terminar, cada proceso se detiene por su PID y el contenedor se borra con su volumen. Nunca `./run.sh stop`, `make down` ni `docker compose down`.

## Línea base

Se mide en el paso 1. La última conocida es la del cierre de BSM-19 (2026-12-13): `clean verify` con 57 pruebas, 0 fallos y 0 `[WARNING]`; `lint` con 0 errores y 9 avisos; `build` de 411,54 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo | Aprobación del dueño |
|---|------|-------------|---------------------------|----------------------|
| 1 | Medir el punto de partida sin cambiar nada: los tres comandos y el tamaño del jar; la lista de cada archivo, prueba y documento que nombra `Vehicle`, `Subscription`, `/api/vehicles`, `/api/subscriptions` o la página de Vehículos; en H2 modo PostgreSQL, con una prueba temporal en `src/test` que se borra al terminar, si una tabla con `date`, `CHECK (TIPO IN (…))`, `UNIQUE (ID_MOTO, DESDE)` y llave foránea se comporta como en PostgreSQL; cómo da hoy `ManejoDeErrores` un `400` con campo cuando la regla no es de Bean Validation (la fecha pasada del cambio de plan) y un `409` (`ConflictoException`); cómo enumera las rutas la prueba de 401 | Cifras, la lista de lo que sale en el paso 4 y los hallazgos, en `decisiones.md` | Las cifras de la línea base, o la diferencia explicada; `git status --short` limpio salvo los documentos de la rama. Queda anotado si H2 se comporta como PostgreSQL con las cuatro restricciones y por dónde saldrá el `400` de la fecha pasada; si algo no encaja con la spec, se pregunta antes del paso 2 | Ninguna |
| 2 | Crear las tablas y sus entidades: `V3__clientes_y_motos.sql` (`CLIENTE`, `MOTO` y `PLAN_MOTO` según 4.1 de la spec, con la auditoría de `Auditable`), las entidades `Cliente`, `Moto` y `PlanMoto` y sus repositorios, sin endpoints | Datos según 4.1 | `clean verify` en verde con `validate`. Prueba de integración: la base rechaza un `TIPO` fuera de la lista, dos planes de la misma moto en la misma fecha y una moto sin cliente. En una PostgreSQL desechable: el jar nuevo arranca con `V1` a `V3`; como `app`, `INSERT`, `SELECT` y `UPDATE` pasan y `DELETE` da «permission denied» (RN-10); el jar de `main` en `1886d82`, el que está en Heroku y al que volvería un rollback, arranca con la base ya migrada y su `GET /api/vehicles` responde (4.4, CA10) | **Sí:** la sesión muestra el contenido de `V3__clientes_y_motos.sql` antes de escribirlo |
| 3 | Abrir la API: `Modulo.CLIENTES` y su fila del `OPERATOR` en `Permisos` (`VER`, `CREAR`, `ACTUALIZAR`; D53(2)); `ClienteService`, `MotoService`, `ClienteController` y `MotoController` con las rutas de 4.3; DTO con `@Valid` en `dto/clienteDTO/` y `dto/motoDTO/`; la placa normalizada; la placa repetida, la fecha de otro cambio, la moto para un cliente de baja y la baja repetida como `ConflictoException` (`409`); la fecha pasada del cambio de plan como `400` con el campo `desde` | API según 4.2 y 4.3 | MockMvc, con el reloj fijo: CA6 (el `ADMIN` crea un cliente con 2 motos, una sin placa, y otro con 2 sin placa; el `GET` trae el plan vigente y no un cambio futuro); CA7 (el `OPERATOR` crea y edita, y recibe `403` al cambiar un plan y en cada baja); CA8 (seis `400` con su campo y cuatro `409`); `abc 12d` se guarda `ABC12D`; la placa de una moto de baja se reutiliza; la baja de la última moto deja activo al cliente. La prueba de 401 de todas las rutas cubre cada ruta nueva sin excepciones nuevas, también con cuerpo inválido; `PermisosTest` cubre `CLIENTES` en los dos roles. `@RequestBody` sin `@Valid`: vacío | **Sí:** la sesión muestra el cambio de `Modulo` y `Permisos` antes de escribirlo |
| 4 | Quitar lo que reemplaza BSM-20 (D53(10)): `Vehicle`, `Subscription`, sus enum, DTO, repositorios, servicios y controladores; en el frontend, la página de Vehículos, su ruta, su entrada del menú, su ícono si queda sin uso, y los modelos y métodos de `api.service.ts` de vehículos y abonos. Las tablas `VEHICULO` y `ABONO` no se tocan: las borra BSM-22 | Código sin `Vehicle` ni `Subscription` | `git grep` de `Vehicle`, `Subscription`, `/api/vehicles` y `/api/subscriptions` en `backend/src` y `frontend/src` sin resultados; `/api/vehicles` y `/api/subscriptions` dan 401 sin token y 404 con token (CA9); `clean verify` con `validate` en verde: quitar entidades no exige tablas nuevas; `lint` y `build` sin avisos nuevos, con el tamaño anotado | **Sí:** la sesión muestra la lista de archivos que borra, la del paso 1, antes de borrarlos |
| 5 | Construir la pantalla de Clientes según el boceto aprobado: `pages/clientes/` con la lista (pestañas Activos y De baja, búsqueda por alias o placa, cada moto con su plan en la misma línea), el alta en `/admin/clientes/nuevo` y el detalle en `/admin/clientes/{id}` (cambio de plan y bajas dentro de la tarjeta, solo para el `ADMIN`; la confirmación dice que por ahora no se puede deshacer); Usuarios pasa a `/admin/usuarios`; el menú queda Clientes, Tarifas, Usuarios y Configuración; `core/utils/format.ts` pasa a `shared/formato.ts`, sin `formatDateTime` y con `formatCurrency` sin decimales ni cifra sin valor | Pantalla según 4.4 | `lint` sin avisos nuevos y `build` sin aviso de presupuesto, con el tamaño anotado; `core/utils/` ya no existe; `git grep -n "core/utils"` sin resultados. Cada `400` se ve bajo su campo y el `409` junto a la placa, dentro del formulario | Ninguna |
| 6 | Recorrer la app en local contra PostgreSQL, con un `ADMIN` y un `OPERATOR` ficticios: crear un cliente con 2 motos (una sin placa), provocar un `400` y un `409`, cambiar un plan con fecha futura y con fecha pasada, dar de baja una moto y un cliente; entrar como `OPERATOR` y ver que no tiene cambio de plan ni bajas y que la API le da `403` si lo intenta | Capturas fuera del repositorio y el registro en `decisiones.md` | Capturas a 360 px con emulación de dispositivo y en escritorio, sin desborde (`scrollWidth` igual al ancho), comparadas con el boceto; la consola sin errores nuevos (los `NG0100` y `NG0955` de Usuarios ya conocidos se anotan aparte); Usuarios abre en `/admin/usuarios` | Ninguna |
| 7 | Comprobar CA1 a CA13, actualizar `API.md` (rutas nuevas, sin vehículos ni abonos), `DICCIONARIO_DATOS.md` (las tres tablas de `V3`), `EXPLICACION_SISTEMA.md` (Clientes, recortando otro tanto para seguir en 900 palabras) y lo que el paso 1 haya encontrado en `BACKEND.md` y `FRONTEND.md`; correr la búsqueda de RNF-28 sobre `backend/` y `frontend/` (D47) y la de datos reales sobre el diff; proponer el PR y el texto para `valida-resultado` | El informe de CA1 a CA13 en el PR y en `decisiones.md` | Cada CA con su evidencia; `git grep -nE '3[0-9]{9}'` en el diff solo con los celulares 555 de este plan; `wc -w` de `EXPLICACION_SISTEMA.md` en 900 o menos | `git push` y el PR los hace el dueño |

## Avance

- [ ] 1. Medir el punto de partida sin cambiar nada
- [ ] 2. Crear las tablas y sus entidades
- [ ] 3. Abrir la API
- [ ] 4. Quitar lo que reemplaza BSM-20
- [ ] 5. Construir la pantalla de Clientes
- [ ] 6. Recorrer la app en local
- [ ] 7. Comprobar los criterios y proponer el PR

## El paso más riesgoso

El 2, por `V3`. Una migración que llega a `main` ya no se edita (4.4), y es la primera que convive con tablas que la versión anterior sigue usando: si `V3` cambiara algo de `VEHICULO`, `TARIFA` o `ABONO`, o si el jar anterior no arrancara con la base migrada, un rollback de Heroku dejaría la API caída. Por eso `V3` solo crea tablas, el dueño ve su contenido antes de escribirla, y el paso 2 arranca en PostgreSQL el jar de `main` en `1886d82` sobre la base migrada. Si falla, no se sigue al paso 3: se corrige `V3` mientras todavía no está en `main`.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | H2 acepta lo que PostgreSQL rechaza (o al revés) y una prueba pasa por la razón equivocada | La prueba temporal da distinto que la PostgreSQL desechable del paso 2; se anota y se prueba la restricción en PostgreSQL |
| 2 | La entidad no coincide con la tabla (nombres, tipos, `date` contra `LocalDate`) | `validate` falla al arrancar el contexto en `clean verify` |
| 2 | `app` no recibe los permisos de las tablas nuevas | En la PostgreSQL desechable, el `INSERT` como `app` da «permission denied» |
| 3 | La validación corre antes que la autorización, y un `POST` inválido sin token da `400` y no `401` (como `register` en BSM-17) | La prueba de 401 con cuerpo inválido falla |
| 3 | «Hoy» sale del reloj del equipo y una prueba depende del día en que corre | La prueba de la fecha pasada o del plan vigente cambia de resultado con otro reloj fijo |
| 4 | Algo que sobrevive usa `Vehicle` o `Subscription` sin que el inventario lo viera (pruebas, `UsuariosDePrueba`, documentos) | `clean verify` o `build` fallan, o el `git grep` del paso 4 encuentra algo |
| 5 | A 360 px el plan vuelve a saltar de línea, o el error queda fuera de la vista | La captura del paso 6 lo muestra; se compara con el boceto |

## Qué se entrega al final

- La rama `feat/BSM_20_CLIENTES_Y_MOTOS` con los commits de la spec y de este plan, uno por cada paso de 2 a 5 (y el 6 si corrige algo) y uno de documentos en el 7, todos a nombre del dueño.
- `V3__clientes_y_motos.sql`, las entidades, servicios, controladores y DTO de clientes y motos, y la pantalla de Clientes con su alta y su detalle.
- Sin `Vehicle`, `Subscription` ni la página de Vehículos; las tablas `VEHICULO`, `TARIFA` y `ABONO` siguen hasta BSM-22.
- Las pruebas nuevas: integración de las tablas, CA6 a CA8 con MockMvc y reloj fijo, la prueba de 401 de todas las rutas y `PermisosTest` con `CLIENTES`.
- Un PR a `develop`, `feat(backend): clientes y motos BSM-20`, con la plantilla y el informe de CA1 a CA13.
- El texto para validar el resultado en una sesión nueva con `valida-resultado`.
