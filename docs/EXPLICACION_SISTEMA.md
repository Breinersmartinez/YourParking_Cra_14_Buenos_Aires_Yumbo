# YourParking_Cra_14_Buenos_Aires_Yumbo — el sistema en una página

> Versión 0.2 · 2026-12-08 · Cumple RNF-26 (explicable en una página). Si el sistema cambia, se actualiza en el mismo incremento.

## 1. Para qué sirve
Reemplaza el cuaderno del parqueadero de motos (patio de una casa en Yumbo, 25–30 motos). El cuaderno funciona porque se anota en el momento; lo que cuesta es calcular a mano cuánto debe cada cliente y acordarse de abrir cada mes. La app conserva la lógica del cuaderno y quita el cálculo y el olvido.

## 2. Quién la usa
- **Administrador:** define precios, ve quién debe, anula errores, registra pagos.
- **Operador (segunda persona de la familia):** pantalla mínima para registrar pagos y consultar saldos.
- **Clientes y visitantes:** no entran. Solo ven la página pública (nombre, tarifas, formas de pago, ubicación).

## 3. Cómo se maneja el dinero (la idea central)
Cada cliente tiene una **cuenta** con dos columnas:
- **Cargos** = lo que debe. Mensual: un cargo por mes, en su día de pago (el día que entró). Por días y visitantes: un cargo por uso.
- **Pagos** = lo que entregó. Cada pago cubre primero el cargo más antiguo.
- **Saldo** = cargos válidos − pagos válidos. Positivo debe; negativo tiene saldo a favor.

Reglas que lo hacen confiable:
1. Pagar tarde es normal: se muestra «por cobrar» o «atrasado», sin recargo, y no mueve el día de pago.
2. Cada cargo guarda el precio que tenía al generarse; cambiar precios no altera el pasado.
3. Nada se borra: se **anula con motivo**, y queda quién y cuándo.
4. Cada pago guarda quién lo **registró** y quién lo **recibió**.
5. Efectivo o transferencia es solo un dato: la app no cobra por sí sola.
6. Dinero en pesos enteros; fechas de negocio en hora de Bogotá.
7. Los cargos se generan al abrir la app, sin duplicarse nunca (la base lo impide).

## 4. Qué se ve en pantalla
| Pantalla | Para qué |
|---|---|
| Cuaderno digital | Clientes por mes con su estado; la más usada |
| Registrar pago | Máximo 3 toques |
| Deudores y comprobante | Quién debe y recibo en PDF |
| Días y visitantes | Cobro rápido por noche, día o 24 h |
| Configuración | Precios, nombre y contacto del negocio |
| Página pública | Tarifas (salen de los mismos precios) y contacto |

## 5. Cómo está construido (3 piezas)
```
Navegador ──► Frontend (Vercel): las pantallas
    │
    └───────► Backend (Heroku): las cuentas
                  │
                  ▼
              Base de datos (Neon): los datos
```
- **Tres piezas:** las pantallas (frontend), el programa que hace las cuentas (backend) y la base de datos, cada una en un servicio de internet (Vercel, Heroku, Neon).
- **Las reglas del dinero** van aparte y se prueban sin base de datos (RNF-23).
- **Sin pasarela de pagos ni inteligencia artificial.**

## 6. Dónde viven los datos y cómo se publica
- **Datos:** en Neon, en un esquema propio: un apartado de la base solo para el parqueadero.
- **Dos llaves:** «migrador» construye y cambia las tablas; «app», la del día a día, lee, anota y corrige, pero no puede borrar. Aunque el programa falle, la base no deja borrar.
- **Las tablas se crean solas** al arrancar: Flyway, un programa con la lista numerada de cambios de la base, aplica en orden los que falten, sin repetir.
- **Publicar el backend es automático** cuando un cambio se aprueba y pasan las pruebas automáticas (programas que revisan el sistema). Si la nueva versión no responde en 4 minutos, vuelve sola la anterior (eso es el rollback) y avisa.

## 7. Seguridad y resistencia (solo lo necesario)
- Cada usuario entra con su clave, que se guarda cifrada; la sesión vence sola y 5 intentos fallidos en un minuto obligan a esperar.
- Dos roles; los permisos los revisa el servidor, no basta esconder botones.
- En producción solo queda abierta la página técnica que dice si el servidor vive; todo dato que entra se revisa.
- Sin claves ni datos reales en el código.
- Si el servidor duerme (plan económico), la app avisa «Despertando el servidor…».
- Copia semanal de la base, con restauración probada antes del piloto. Si la app falla, queda el cuaderno.

## 8. Cómo se pone en marcha
**Hoy funcionan los cimientos (I0):** las tres piezas en internet, la base con sus dos llaves y la publicación automática con vuelta atrás, ya probada. Lo demás llega desde I1.

Pasos pequeños (I0 a I10), cada uno con pruebas. Piloto **en paralelo con el cuaderno**, solo mensualidades (hasta I6); con **dos cierres de mes seguidos sin diferencias** se deja el cuaderno. Después: días y visitantes (I7), informes (I8), permisos editables (I9), mejoras (I10).

## 9. Reglas para no complicarlo ni romperlo
- **Nada sin motivo:** ninguna protección, capa ni dependencia sin un requisito o caso que la pida; si una pieza no cabe en esta página, se simplifica (D34, R25).
- **Un cambio en la base no puede romper la versión anterior,** porque volver atrás devuelve el programa y no los datos. Quitar o renombrar va en dos publicaciones: primero lo nuevo; cuando funciona, se quita lo viejo.
- **El código explica el porqué** de cada regla y no tiene piezas sobrantes (RNF-27, RNF-28).

## 10. Dónde está el detalle
En `docs/`: `PLANIFICACION.md` (alcance y costos) · `ANALISIS_REQUISITOS.md` (reglas y casos) · `PLAN_DESARROLLO.md` (incrementos) · `specs/00-arquitectura.md` (piezas) · `DEPLOYMENT.md` (base y publicación).
