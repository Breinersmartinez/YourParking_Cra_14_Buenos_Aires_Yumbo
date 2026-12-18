# YourParking: parqueadero familiar de motos

App web para administrar un parqueadero de motos que es el patio de una casa en Yumbo, Colombia (25 a 30 motos). Clientes: vecinos con mensualidad por adelantado (hoy $25.000 COP; su día de pago es el día de ingreso), clientes que pagan por días ($6.000 por día; el cliente actual conserva $3.000) y visitantes (noche $3.000, día $3.000, 24 h o por días $6.000 por día). Hoy se lleva en un cuaderno y la app lo reemplaza.

Partió de un sistema genérico de parqueaderos; se adapta por incrementos. Reglas de negocio (RN-xx), requisitos (RF-xx, RNF-xx) y casos dorados (CD-xx): `docs/ANALISIS_REQUISITOS.md`. Orden de trabajo: `docs/PLAN_DESARROLLO.md`.

## Stack

- `backend/`: Java 17, Spring Boot 3.5.15, Spring Security con JWT, Spring Data JPA, PostgreSQL (pruebas con H2).
- `frontend/`: Angular 19, TypeScript, Tailwind CSS 3, RxJS.
- Inicio de sesión propio (JWT con vencimiento, contraseñas con BCrypt). Permisos: matriz rol × módulo × acción en la base de la app. Informes PDF: JasperReports.
- Base local: `make up SVC=db`. Despliegue: backend en Heroku (dyno Eco o Basic; el subárbol `backend/` se despliega solo cuando el CI de `main` sale en verde), frontend en Vercel, PostgreSQL en Neon. Nada debe depender de si el dyno es Eco o Basic.

## Comandos

- Backend (en `backend/`): `./mvnw -B verify` compila y prueba; `./mvnw spring-boot:run` ejecuta.
- Frontend (en `frontend/`): `npm run lint` y `npm run build`. Aún no hay pruebas del frontend: `npm test` vuelve con la primera.
- Para probar en local: `scripts/entorno-prueba.sh` (`levantar` y `detener`) y `scripts/capturas.mjs`. No se escriben guiones nuevos para eso.

## Reglas que no se rompen

- Dinero en pesos colombianos enteros con `BigDecimal`; nunca `float` ni `double`. Se muestra `$25.000`, sin decimales.
- Toda fecha de negocio ("hoy", "mes", "día de pago") se calcula en `America/Bogota`; el servidor puede estar en UTC. No uses `LocalDate.now()` sin zona ni reloj inyectable.
- Cargos y pagos no se borran: se anulan con motivo, usuario y fecha.
- Saldo del cliente = cargos válidos − pagos válidos. El pago cubre primero el cargo más antiguo. El estado de un mes (pagado, parcial, debe, adelantado) se calcula; nunca se escribe a mano.
- Cada cargo guarda el precio vigente al generarse; cambiar un precio no cambia cargos anteriores. Un plan por días puede tener precio propio, editable con fecha de vigencia.
- Un pago guarda quién lo registró (usuario con login) y quién lo recibió (persona de la familia, lista configurable); no son lo mismo.
- Método de pago: efectivo o transferencia; en una transferencia, canal opcional (Nequi, Bancolombia, otro). Solo registro, sin pasarela.
- Toda autorización se verifica en el backend contra la matriz de permisos; ocultar un botón no cuenta. `ADMIN` siempre tiene todos los permisos. `ELIMINAR` significa anular o desactivar.
- Los PDF salen de JasperReports con los objetos que calculan los servicios; el informe nunca recalcula saldos con SQL propio.
- Acceso a datos solo con Spring Data o consultas con parámetros con nombre; nunca concatenes texto en SQL ni JPQL. Todo DTO de entrada lleva `@Valid`.
- Una migración deja la base de modo que la versión anterior arranca y trabaja, porque el rollback de Heroku no devuelve la base: renombrar, quitar o volver obligatorio va en dos releases, y la segunda se fusiona cuando la primera ya está en verde en Heroku; un valor nuevo se escribe una release después del código que lo lee; una migración en `main` no se borra ni se edita: se deshace con otra (`docs/specs/00-cd-heroku.md`, 4.4).
- Seguridad: antes de tocar `SecurityConfig` lee RNF-13 a RNF-19. La API no usa cookies (CSRF desactivado a propósito; si propones una cookie, activa CSRF antes), la IP del cliente es la última entrada de `X-Forwarded-For` y en producción Swagger y `actuator` (salvo `health`) están apagados.
- Landing y diseño: antes de tocar `frontend/src/app/landing/` o los estilos lee RF-35 a RF-37, RNF-21, RNF-22 y el Anexo C del análisis. Las tarifas salen del endpoint público; nunca escribas un precio en el frontend.
- El dyno de Heroku puede dormir: ninguna regla depende de una tarea programada a hora exacta. Los cargos se generan al abrir la app, calculando todo lo omitido hasta hoy y sin duplicar.
- Pagar tarde no mueve el día de pago: el siguiente vencimiento sigue en el mismo día del mes. El atraso se muestra, sin recargo.
- La placa es opcional y el cliente no lleva cédula (D53(9)). Un cliente puede tener varias motos.
- Una regla de cobro nueva o cambiada empieza como caso en el Anexo A del análisis y como prueba; después se programa.
- Sencillez (RNF-26): ninguna protección, capa o dependencia sin un caso (CD-xx, CS-xx) o requisito que la justifique. Cada incremento deja una explicación de una página.

## Convenciones

- Interfaz y mensajes en español; se usa en celular y en computador (probar a 360 px y en escritorio).
- Los identificadores existentes mezclan español e inglés: respeta el estilo del archivo y no renombres en masa.
- Backend: módulos de CRUD con `controller` → `service` → `repository`; el módulo de cuenta (cargos, pagos, saldo, precios) usa dominio → casos de uso → adaptadores y su dominio no importa Spring, JPA ni Jackson (RNF-23); no crees capas ni interfaces sin uso. DTOs de los CRUD en `dto/<modulo>DTO/` y los de cuenta en `cuenta/adaptadores/`; no lances `RuntimeException` genérica. Frontend: `src/app/pages/<nombre>/`, `src/app/shared/ui/`, `src/app/core/services/`.
- Comentarios (RNF-27): en español, explican el porqué y citan la regla (`RN-xx`) y el caso que la prueba (`CD-xx`); no repitas lo que el código ya dice. Cada clase del módulo de cuenta lleva un encabezado de 2 a 4 líneas: qué hace, qué regla aplica, qué no hace. Sin código comentado ni historial. Si cambias una regla, cambia su comentario en el mismo commit. Ejemplo: `// RN-17: pagar tarde no mueve el día de pago; el siguiente ciclo sigue anclado al día de ingreso (CD-19).`
- Estilo (RNF-28): el código se lee como escrito por quien conoce el negocio y respeta el estilo del archivo. Nada "por si acaso" (clases, métodos, DTO o componentes sin uso); sin comentarios que repitan el código, sin banners ni emojis, sin nombres genéricos (`Helper`, `Utils`, `Manager`) ni datos de ejemplo como `John Doe` o `Lorem`; reutiliza `shared/ui`. No escribas marcas de herramienta en código ni comentarios. Limpia al tocar un archivo, no en masa.

## Restricciones

- No leas, imprimas ni subas `.env`, `backend/.env` ni `backend/parking-management-api.env`. Ninguna llave, clave de firma del JWT ni contraseña en código ni en documentos.
- `data/` y los datos reales del negocio (nombres y placas de clientes, WhatsApp y Nequi, dirección) no se leen, no se versionan y no se copian a código, pruebas ni documentos: usa datos ficticios. Esos datos viven en la Configuración del negocio (RF-37). El nombre del repositorio no cuenta como dirección (D41).
- Pide aprobación antes de borrar archivos o módulos, instalar dependencias, tocar `.github/workflows/`, cambiar el esquema de la base de datos o hacer `git push`.
- Una rama por funcionalidad, con el nombre `<tipo>/BSM_<NN>_<NOMBRE>` (por ejemplo `feat/BSM_03_CLIENTES_Y_MOTOS`), a partir de `develop`, y un PR por rama con título `tipo(alcance): resumen BSM-NN` (letras sin tilde, números y guion). No hagas commit directo en `main` ni en `develop`. Flujo completo: `CONTRIBUTING.md`.
- Fuera de alcance de la v1: reservas, incidentes, pisos, zonas y espacios asignados, Mercado Pago, chatbot, portal de clientes, otros vehículos. No agregues un LLM dentro del producto.

## Cómo trabajamos

- Bucle: explorar, planear, ejecutar un paso, verificar. Sin plan no se ejecuta; sin verificar no se hace commit. Una tarea por sesión; la revisión la hace una sesión nueva.
- Antes de dar algo por terminado: `./mvnw -B verify`, `npm run lint` y `npm run build` en verde.
- Si dos piezas resultan incoherentes, corrige este archivo o la spec y regenera; no parches la pieza.
- Si una duda de negocio no se responde con los documentos, pregunta. Lo que decidas sin preguntar, dilo al final.
