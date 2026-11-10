# YourParking: parqueadero familiar de motos

App web para administrar un parqueadero de motos que es el patio de una casa en Yumbo, Colombia (25 a 30 motos). Clientes: vecinos con mensualidad por adelantado (hoy $25.000 COP; su día de pago es el día de ingreso), clientes que pagan por días ($6.000 por día; el cliente actual conserva $3.000) y visitantes (noche $3.000, día $3.000, 24 h o por días $6.000 por día). Hoy se lleva en un cuaderno y la app lo reemplaza.

Partió de un sistema genérico de parqueaderos; se está adaptando por incrementos. Las reglas de negocio (RN-xx), los requisitos (RF-xx) y los casos dorados (CD-xx) están en `docs/ANALISIS_REQUISITOS.md`. El orden de trabajo está en `docs/PLAN_DESARROLLO.md`.

## Stack

- `backend/`: Java 17, Spring Boot 3.4.3, Spring Security con JWT, Spring Data JPA, PostgreSQL (pruebas con H2).
- `frontend/`: Angular 19, TypeScript, Tailwind CSS 3, RxJS.
- Inicio de sesión propio con Spring Security (JWT con vencimiento, contraseñas con BCrypt). Permisos: matriz rol × módulo × acción en la base de la app. Informes PDF: JasperReports.
- Base local: `make up SVC=db` (docker compose).
- Despliegue: backend en Heroku (dyno Eco o Basic, contenedor, `heroku.yml`), frontend en Vercel y base de datos PostgreSQL remota en Neon. Nada debe depender de si el dyno es Eco o Basic.

## Comandos

- Backend, compilar y probar: `cd backend && ./mvnw -B verify`
- Backend, ejecutar: `cd backend && ./mvnw spring-boot:run`
- Frontend, lint: `cd frontend && npm run lint`
- Frontend, build: `cd frontend && npm run build`
- Frontend, pruebas: `cd frontend && npm test -- --watch=false --browsers=ChromeHeadless` (por verificar en I0)

## Reglas que no se rompen

- Dinero en pesos colombianos enteros con `BigDecimal`; nunca `float` ni `double`. Se muestra `$25.000`, sin decimales.
- Toda fecha de negocio ("hoy", "mes", "día de pago") se calcula en `America/Bogota`; el servidor puede estar en UTC. No uses `LocalDate.now()` sin zona ni reloj inyectable.
- Cargos y pagos no se borran: se anulan con motivo, usuario y fecha.
- Saldo del cliente = cargos válidos − pagos válidos. El pago cubre primero el cargo más antiguo. El estado de un mes (pagado, parcial, debe, adelantado) se calcula; nunca se escribe a mano.
- Cada cargo guarda el precio vigente al generarse; cambiar un precio no cambia cargos anteriores. Un plan por días puede tener precio propio, editable con fecha de vigencia.
- Un pago guarda quién lo registró (usuario con login) y quién lo recibió (persona de la familia, lista configurable); no son lo mismo.
- Toda autorización se verifica en el backend contra la matriz de permisos; ocultar un botón no cuenta. El rol `ADMIN` siempre tiene todos los permisos. `ELIMINAR` significa anular o desactivar.
- Los PDF salen de JasperReports con los objetos que calculan los servicios; el informe nunca recalcula saldos con SQL propio.
- Método de pago: efectivo o transferencia; en una transferencia, canal opcional (Nequi, Bancolombia, otro). Solo registro, sin pasarela.
- Pagar tarde no mueve el día de pago: el siguiente vencimiento sigue en el mismo día del mes. El atraso se muestra, sin recargo.
- El dyno de Heroku puede dormir: ninguna regla depende de una tarea programada a hora exacta. Los cargos se generan al abrir la app, calculando todo lo omitido hasta hoy y sin duplicar.
- Placa y cédula son opcionales. Un cliente puede tener varias motos.
- Una regla de cobro nueva o cambiada empieza como caso en el Anexo A de `docs/ANALISIS_REQUISITOS.md` y como prueba; después se programa.

## Ramas y harness de IA

- El harness de IA (`AGENTS.md`, `CLAUDE.md`, `skills/`, `docs/ANALISIS_REQUISITOS.md` y `docs/PLAN_DESARROLLO.md`) vive solo en las ramas de desarrollo. No se mergea `develop` directo a `main`.
- `main` recibe únicamente el core de la aplicación. El release se arma con `scripts/prepare-release.sh`: parte de `main`, copia el core de la rama de desarrollo y elimina el harness.
- El check `Guard — Harness fuera de main` bloquea PRs a `main` que toquen esas rutas; debe estar marcado como requerido en la protección de `main`.
- `run.sh`, `scripts/` y `docs/DEPLOYMENT.md` son core/ops: sí van a `main`.

## Convenciones

- Interfaz y mensajes al usuario en español.
- Los identificadores existentes mezclan español e inglés: respeta el estilo del archivo que editas y no renombres en masa.
- Backend: `controller` → `service` → `repository`; DTOs en `dto/<modulo>DTO/`. En código nuevo no lances `RuntimeException` genérica.
- Frontend: páginas en `src/app/pages/<nombre>/`, piezas reutilizables en `src/app/shared/ui/`, servicios en `src/app/core/services/`.
- Interfaz responsiva: se usa en celular y en computador; probar a 360 px y en escritorio.

## Restricciones

- No leas, imprimas ni subas `.env`, `backend/.env` ni `backend/parking-management-api.env`. Ninguna llave en código ni en documentos; tampoco la clave de firma del JWT ni contraseñas, ni siquiera de prueba reales.
- `data/` tiene datos reales de clientes (nombres y placas): no lo leas, no lo versiones y no copies nombres reales a código, pruebas ni documentos. Usa nombres ficticios.
- Pide aprobación antes de borrar archivos o módulos, instalar dependencias, tocar `.github/workflows/`, cambiar el esquema de la base de datos o hacer `git push`.
- Una rama por incremento, a partir de `develop`. No hagas commit directo en `main` ni en `develop`.
- Fuera de alcance de la v1: reservas, incidentes, pisos, zonas y espacios asignados, Mercado Pago, chatbot, portal de clientes, otros vehículos. No agregues un LLM dentro del producto.

## Cómo trabajamos

- Bucle: explorar, planear, ejecutar un paso, verificar. Sin plan no se ejecuta; sin verificar no se hace commit.
- Una tarea por sesión. La revisión la hace una sesión nueva.
- Skills del bucle en `skills/`: `especifica-encargo`, `planea-trabajo`, `ejecuta-plan`, `valida-resultado`.
- Antes de dar algo por terminado: `./mvnw -B verify`, `npm run lint` y `npm run build` en verde.
- Si dos piezas resultan incoherentes, corrige este archivo o la spec y regenera; no parches la pieza.
- Si una duda de negocio no se responde con los documentos, pregunta. Lo que decidas sin preguntar, dilo al final.
