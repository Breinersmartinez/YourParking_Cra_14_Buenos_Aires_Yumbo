# Plan de acceso y seguridad mínima de I1

**Estado:** v0.1 · 2026-12-11 · plan de [`01-acceso-seguridad.md`](./01-acceso-seguridad.md) v0.1 · rama `feat/BSM_17_ACCESO_Y_SEGURIDAD` · ningún paso hecho
**Depende de:** [`01-acceso-seguridad.md`](./01-acceso-seguridad.md) v0.1, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.34 (RF-24, RF-32, RNF-11, RNF-13 a RNF-19, RN-20, CS-01 a CS-08, D21, D22 y D48) y [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) (fila de I1).

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-17. Después, la sesión propone el commit y el dueño lo corre: `feat(backend)` o `feat(frontend)` en los pasos 2 a 6, y `docs(docs)` en el 7. Antes de tocar `SecurityConfig` se vuelven a leer RNF-13 a RNF-19. Si un paso choca con algo que la spec no dice, se detiene y pregunta. La IA no se conecta a Neon, Heroku ni Vercel: lo que haya que mirar ahí, lo corre el dueño con los comandos que le pasa la sesión.

## Supuestos que este plan da por ciertos

- Las pruebas de integración usan MockMvc con H2 y las migraciones de siempre. Los tokens se firman con `JwtService` y la llave ficticia de `src/test`, sin `spring-security-test`, para no sumar dependencias.
- El limitador recibe un `Clock` inyectado, para probar la ventana sin esperar un minuto. El vencimiento del JWT no es una fecha de negocio. En la prueba, el token vencido se firma con la misma llave y una fecha pasada.
- En producción solo hay usuarios `ADMIN` y `OPERATOR` (D44(7)). El dueño lo confirma antes de la release, con la consulta de «Después de fusionar».
- El diff pasa de las 400 líneas sin pruebas que pide `CONTRIBUTING.md` (regla 3). El dueño pidió un solo PR; por eso los commits van por paso, para revisarlo de a uno.

## Línea base

Se mide en el paso 1. La última conocida es de BSM-16 (2026-12-11, sobre `14035be`): `clean verify` con 1 prueba, 0 fallos y 0 `[WARNING]`; `lint` con 0 errores y 12 avisos; `build` de 392,82 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo | Aprobación del dueño |
|---|------|-------------|---------------------------|----------------------|
| 1 | Medir el punto de partida sin cambiar nada: los tres comandos; lo que responde hoy una ruta protegida sin token y con token vencido (una prueba MockMvc en el espacio temporal, que no se versiona); cómo maneja `ForwardedHeaderFilter` `X-Forwarded-For` en el `spring-web` del padre 3.5.16 (el código fuente del jar de `~/.m2` o una prueba en el espacio temporal); y la lista de endpoints con su regla actual | Cifras e inventario en `decisiones.md` | Las cifras de la línea base, o la diferencia explicada; `git status --short` solo con los documentos de esta rama. Queda anotado si sin token da 403 (como dice el inventario) y si el filtro oculta la cabecera y qué entrada pone en `getRemoteAddr()`. Si el filtro hace otra cosa, 4.3 de la spec se corrige antes del paso 4 | Ninguna |
| 2 | Cerrar el login y la entrada: `spring-boot-starter-validation` sin versión; `authenticationEntryPoint` con 401; filtro JWT que descarta tokens vencidos, mal firmados o de desactivados (y en ruta pública sigue sin sesión); login fallido con 401 «Credenciales inválidas»; `JWT_VENCIMIENTO_HORAS` (12 por omisión); comentario de CSRF con D21; `@Valid` y anotaciones en los DTO de entrada; un `@RestControllerAdvice` con 400 por campo, sin traza; `sort` fuera de la lista da 400; las `RuntimeException` de los archivos tocados pasan a excepciones con su código | Login y entrada según 4.1 y 4.6 | Pruebas MockMvc: sin token, 401 en un endpoint de cada controlador; RNF-11 (clave incorrecta, token vencido, usuario desactivado con token, los tres 401); el token viejo en el login se ignora; CS-05; CS-06 (login con `' OR '1'='1' --` da 401; `GET /api/vehicles/{placa}` con ese texto no trae filas; un nombre con ese texto se guarda tal cual y `USUARIO` conserva sus filas); CS-07 (`?sort=password,asc` da 400); un DTO inválido da 400 con el campo. Unitaria: los casos del filtro JWT. `grep -rn '@RequestBody' backend/src/main \| grep -v '@Valid'` vacío; 0 `[WARNING]` nuevos y desaparece «Failed to set up a Bean Validation provider»; se anota el tamaño del jar | Una, para la dependencia: la sesión muestra el bloque de `pom.xml` antes de escribirlo |
| 3 | Reducir los roles y poner el punto de verificación: `Role` con `ADMIN` y `OPERATOR`; un componente con `puede(módulo, acción)` y la tabla de D48(1), que usan todos los `@PreAuthorize`; las rutas sin regla (`VehicleController`, `GET /api/users/{idCard}`) la reciben; `register` pide `usuarios:CREAR` y guarda el rol pedido; el perfil propio (`/me` y el `PUT` propio) sigue abierto al dueño del perfil; sale la regla `hasRole("ADMIN")` de `SecurityConfig.java:60` | Permisos según 4.2 | Unitaria: cada celda de la tabla (módulos × acciones × los dos roles; `ADMIN` siempre sí). MockMvc: `OPERATOR` recibe 403 en `PUT /api/rates/{id}` y en `register`; `ADMIN` pasa en los dos; `register` con `OPERATOR` guarda `OPERATOR`; `OPERATOR` lee `/me` y recibe 403 en `GET /api/users`. `grep -rnE 'hasRole\|hasAnyRole' backend/src/main` solo en el punto de verificación; `grep -rnE 'SUPERVISOR\|VIGILANTE' backend/src/main` vacío | Ninguna: no cambia el esquema (D48(4)) |
| 4 | Agregar el límite de intentos: un filtro solo para `POST /api/auth/login` que va antes de `ForwardedHeaderFilter` (según el paso 1), con la IP de la última entrada de `X-Forwarded-For` o de la conexión, una ventana de 1 minuto, `LOGIN_INTENTOS_POR_MINUTO` (5 por omisión), 429 con `Retry-After` y un mensaje en español, y un tope de 10.000 IP | Límite según 4.3 | Unitarias: la IP (sin cabecera, con una entrada, con varias, con espacios), la ventana (5 fallidos pasan y el sexto da 429; al minuto se abre otra vez, con `Clock` fijo), `Retry-After` con los segundos que faltan, y el tope (la IP número 10.001 saca a la más vieja). MockMvc con `forward-headers-strategy=framework` activa: CS-01 (el sexto da 429 aun con la clave correcta; un login correcto desde otra IP pasa) y CS-02 (cambiando la primera entrada de `X-Forwarded-For`, con la última fija, se limita igual) | Ninguna: sin dependencia (RNF-26) |
| 5 | Ajustar CORS, cabeceras y superficie: `CORS_ORIGENES` obligatoria; métodos y cabeceras explícitos, expone `Retry-After`, sin credenciales, y salen los cinco `@CrossOrigin`; `server.forward-headers-strategy=framework`; HSTS de 1 año sin `includeSubDomains`; `application-prod.properties` según 4.7; sale `hibernate.dialect`; `run.sh`, el compose y `.env.example` reciben `CORS_ORIGENES` (y los nombres de las otras dos variables, solo en `.env.example`) | CORS, cabeceras y perfil `prod` según 4.4, 4.5 y 4.7 | MockMvc: CS-03 (con `X-Forwarded-Proto: https` salen HSTS y `nosniff`); CS-04 (`OPTIONS` desde un origen no listado, sin `Access-Control-Allow-Origin`; desde el listado, permitido y sin `Access-Control-Allow-Credentials`); CS-08 con `@ActiveProfiles("prod")` (`/swagger-ui.html` y `/v3/api-docs` dan 404, `/actuator/prometheus` 401 o 404, `/actuator/health` solo `{"status":"UP"}`). `grep -rn '@CrossOrigin' backend/src/main` vacío. Sin `.env`: `env -i PATH="$PATH" HOME="$HOME" docker compose --env-file /dev/null config -q` nombra `CORS_ORIGENES`; `bash -n run.sh` da 0. El dueño levanta la base con `POSTGRES_PORT=5434 make up SVC=db` y la API con `run.sh`, y entra desde `localhost:4200` | Una, para el compose y `run.sh`: la sesión muestra el contenido antes de escribirlo |
| 6 | Ajustar el frontend: el interceptor no manda el token a `/api/auth/login` y, ante un 401, borra la sesión y lleva a `/login`; los roles quedan en `ADMIN` y `OPERATOR` (`enums.ts`, `auth.service.ts`, `badge.component.ts`); el login muestra el 401 y el 429 con los segundos de `Retry-After`; vuelve «Nuevo usuario» en Usuarios con `register` y rol a elegir, visible solo para `ADMIN`; `frontend/vercel.json` con `nosniff`, `Referrer-Policy` y la CSP de 4.5, con el hash del script del tema | Frontend según 4.2, 4.5 y 4.8 | `lint` sin avisos nuevos y `build` sin aviso de presupuesto, con el tamaño anotado; `grep -rnE 'SUPERVISOR\|VIGILANTE' frontend/src` vacío; el hash de la CSP coincide con el del script (se recalcula con `openssl dgst -sha256 -binary \| base64`). Capturas a 360 px con emulación de dispositivo y en escritorio: el login con el mensaje de 401 y el de 429, y «Nuevo usuario» abierto, contra la API local del paso 5 | Ninguna |
| 7 | Comprobar CA4 a CA11, actualizar `API.md`, `DEPLOYMENT.md` (variables nuevas, CORS y perfil `prod`) y la sección de seguridad de `EXPLICACION_SISTEMA.md`; correr la búsqueda de RNF-28 sobre `backend/` y `frontend/` (D47); proponer el PR y el texto para `valida-resultado` | El informe de CA4 a CA11 en el PR y en `decisiones.md` | Cada CA con su evidencia; `EXPLICACION_SISTEMA.md` en 900 palabras o menos (D38, D40); los comandos para CA10, listos para que el dueño los corra en la vista previa y, tras la release, en Heroku | `git push` y el PR los hace el dueño |

## Avance

- [ ] 1. Medir el punto de partida sin cambiar nada
- [ ] 2. Cerrar el login y la entrada
- [ ] 3. Reducir los roles y poner el punto de verificación
- [ ] 4. Agregar el límite de intentos
- [ ] 5. Ajustar CORS, cabeceras y superficie
- [ ] 6. Ajustar el frontend
- [ ] 7. Comprobar los criterios y proponer el PR

## El paso más riesgoso

El 4, por dónde se lee la IP. Si el limitador corre después de `ForwardedHeaderFilter`, ya no ve `X-Forwarded-For` y toma de `getRemoteAddr()` la entrada que el cliente controla, o la del router de Heroku. En el primer caso, cambiar la cabecera esquiva el límite; en el segundo, todos los clientes cuentan como uno y la familia queda bloqueada por un extraño. Las dos fallas pasan inadvertidas con una prueba sin la estrategia activa. Por eso el paso 1 mira el comportamiento real del filtro, y CS-02 corre con `framework` encendida. Si no se puede ordenar el limitador antes de ese filtro, el paso se detiene y se pregunta antes de cambiar la estrategia de RNF-17.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 2 | El 401 del punto de entrada tapa los 400 de validación o los 404 de rutas inexistentes, porque `/error` no es pública | Una prueba de DTO inválido o de CS-08 da 401; se deja pública `/error` |
| 2 | Las propiedades de `src/test` no incluyen `JWT_VENCIMIENTO_HORAS` ni `CORS_ORIGENES` y el contexto no arranca | `contextLoads` falla con «Could not resolve placeholder» |
| 3 | Una expresión de `@PreAuthorize` mal escrita deja pasar a todos | La prueba del 403 del `OPERATOR` sale en verde por la razón equivocada; por eso se prueba también que el `ADMIN` pasa |
| 4 | Los contadores se comparten entre pruebas y una prueba bloquea a la siguiente | Fallos que dependen del orden; cada prueba usa su propia IP o limpia el limitador |
| 5 | Con el perfil `prod`, Swagger da 401 en lugar de 404 porque la ruta ya no es pública | CS-08 falla; las rutas de Swagger se quedan en `permitAll` y el 404 lo da springdoc apagado |
| 5 | Falta `CORS_ORIGENES` en Heroku y la versión no arranca | El CD no promueve la versión y lo dice; el dueño pone la variable antes de la release |
| 6 | La CSP bloquea los estilos que Angular inserta en línea o el script del tema | La consola del navegador de la vista previa muestra «Refused to…»; se ajusta `style-src` y se vuelve a calcular el hash |

## Después de fusionar (pasos del dueño, fuera de los 7)

- Antes de la release, en la consola SQL de Neon: `SELECT ROL, count(*) FROM parqueadero.USUARIO GROUP BY ROL;`. Tiene que mostrar solo `ADMIN` y `OPERATOR`; si aparece otro rol, se detiene y se pregunta (D48(4)).
- Antes de la release, en el panel de Heroku: `SPRING_PROFILES_ACTIVE=prod` y `CORS_ORIGENES` con el dominio de producción de Vercel (D48(3), D48(5)).
- Después de la release: los comandos de CA10 en Heroku (HSTS, `nosniff`, CS-08 y el preflight de CS-04) y el login desde producción.

## Qué se entrega al final

- La rama `feat/BSM_17_ACCESO_Y_SEGURIDAD` con un commit de spec, uno de plan, uno por cada paso de 2 a 6 y uno de documentos en el 7, todos a nombre del dueño.
- Las pruebas nuevas: unitarias (filtro JWT, punto de verificación, limitador, IP) y de integración con MockMvc (401, 403, RNF-11, CS-01 a CS-08).
- Un PR a `develop`, `feat(backend): acceso y seguridad minima BSM-17`, con la plantilla y el informe de CA4 a CA11.
- El texto para validar el resultado en una sesión nueva con `valida-resultado`.
