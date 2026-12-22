# YourParking_Cra_14_Buenos_Aires_Yumbo — el sistema en una página

> Versión 0.9 · 2026-12-21 · Cumple RNF-26. Si el sistema cambia, se actualiza en el mismo incremento.

## 1. Para qué sirve
Reemplaza el cuaderno del parqueadero de motos (patio de una casa en Yumbo, 25–30 motos). Conserva su lógica y quita lo que cuesta: calcular a mano cuánto debe cada cliente y acordarse de abrir cada mes.

## 2. Quién la usa
- **Administrador:** define precios, ve quién debe, anula errores, registra pagos.
- **Operador (segunda persona de la familia):** registra clientes, motos y pagos y consulta saldos; cambiar o corregir un plan o un precio y dar de baja es del administrador.
- **Clientes y visitantes:** solo ven la página pública.

## 3. Cómo se maneja el dinero (la idea central)
Cada cliente tiene una **cuenta** con dos columnas:
- **Cargos** = lo que debe. Mensual: un cargo por mes, en su día de pago (el día que entró). Por días y visitantes: un cargo por uso.
- **Pagos** = lo que entregó. Cada pago cubre primero el cargo más antiguo.
- **Saldo** = cargos válidos − pagos válidos. Positivo debe; negativo tiene saldo a favor.

Reglas que lo hacen confiable:
1. Pagar tarde es normal: se muestra «por cobrar» o «atrasado», sin recargo, y no mueve el día de pago.
2. Cada cargo guarda el precio que tenía al generarse; un precio nuevo rige desde su fecha, sin alterar el pasado. Una moto por días puede tener precio propio.
3. Nada se borra: se **anula con motivo**, y queda quién y cuándo.
4. Cada pago guarda quién lo **registró** y quién lo **recibió**.
5. Efectivo o transferencia es solo un dato: la app no cobra por sí sola.
6. Dinero en pesos enteros; fechas de negocio en hora de Bogotá.
7. Los cargos se generan al abrir la app, sin duplicarse nunca (la base lo impide). Sin fecha de inicio no se genera ninguno.

## 4. Qué se ve en pantalla
| Pantalla | Para qué |
|---|---|
| Clientes | Cada cliente con sus motos, planes, cargos y saldo |
| Cuaderno digital | Clientes por mes con su estado; la más usada |
| Registrar pago | Máximo 3 toques |
| Deudores y comprobante | Quién debe y recibo en PDF |
| Días y visitantes | Cobro rápido por noche, día o 24 h |
| Tarifas | Precio de cada concepto, con su vigencia |
| Configuración | Nombre y contacto del negocio y fecha de inicio |
| Página pública | Contacto, dirección, formas de pago y tarifas |

## 5. Cómo está construido (3 piezas)
```
Navegador ──► Frontend (Vercel): las pantallas
    │
    └───────► Backend (Heroku): las cuentas
                  │
                  ▼
              Base de datos (Neon): los datos
```
- **Las reglas del dinero** van aparte y se prueban sin base de datos (RNF-23).
- **Sin pasarela de pagos ni inteligencia artificial en la app.**

## 6. Dónde viven los datos y cómo se publica
- **Datos:** en Neon, en un esquema propio, solo del parqueadero.
- **Dos llaves:** «migrador» construye y cambia las tablas; «app», la del día a día, lee, anota y corrige, pero no borra: aunque el programa falle, la base no lo deja.
- **Datos del negocio:** el nombre, el WhatsApp (también el Nequi) y la dirección viven en la base, nunca en el código. El administrador los cambia en Configuración; la página pública los lee sin entrar (RF-37).
- **Las tablas se crean solas** al arrancar, en orden y sin repetir (Flyway).
- **Publicar el backend es automático** cuando un cambio aprobado pasa las pruebas; si la versión nueva no responde en 4 minutos, vuelve sola la anterior y avisa.

## 7. Seguridad y resistencia
**Desde I1:**
- Cada usuario entra con su clave, guardada cifrada; la sesión vence a las 12 horas y 5 intentos fallidos en un minuto obligan a esperar.
- Dos roles, administrador y operador; el servidor revisa cada permiso.
- Solo la página del negocio llama al servidor; en producción solo queda abierta la página técnica que dice si vive, y todo dato que entra se revisa.
- Sin claves ni datos reales en el código.

**Desde I2:** si el servidor duerme, la página no salta y el ingreso avisa «Despertando el servidor…».

**Más adelante:** copia semanal de la base con restauración probada (I6). Si la app falla, queda el cuaderno.

## 8. Cómo se pone en marcha
**Hoy funcionan** los cimientos (I0), el acceso (I1), la página pública (I2) el registro de clientes, motos, planes y precios (I3) y los cargos con el saldo (I4, primera parte); todavía no hay pagos.

Pasos pequeños (I0 a I10), cada uno con pruebas. Piloto **en paralelo con el cuaderno**, solo mensualidades (hasta I6); con **dos cierres de mes seguidos sin diferencias** se deja el cuaderno. Después: días y visitantes (I7), informes (I8), permisos editables (I9), mejoras (I10).

## 9. Reglas para no complicarlo ni romperlo
- **Nada sin motivo:** ninguna protección, capa ni dependencia sin un requisito o caso que la pida; si una pieza no cabe en esta página, se simplifica (D34, R25).
- **Un cambio en la base no puede romper la versión anterior,** porque volver atrás devuelve el programa y no los datos. Quitar o renombrar va en dos publicaciones: primero lo nuevo, después lo viejo.
- **El código explica el porqué** de cada regla y no tiene piezas sobrantes (RNF-27, RNF-28).

## 10. Dónde está el detalle
En `docs/`: `PLANIFICACION.md` (alcance y costos) · `ANALISIS_REQUISITOS.md` (reglas y casos) · `PLAN_DESARROLLO.md` (incrementos) · `specs/00-arquitectura.md` (piezas) · `DEPLOYMENT.md` (base y publicación).
