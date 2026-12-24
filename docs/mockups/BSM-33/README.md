# Boceto de BSM-33: el cuaderno en pantalla

HTML estático con datos ficticios, para que quien cobra lo revise antes de escribir la spec (D58(14)). No es código de la aplicación. Hoy es el 20 nov 2026; la app se usa desde el 1 jun 2026, la mensualidad es de $25.000 y una deuda pasa a «Atrasado» después de 5 días. Los datos salen de `GET /api/cuaderno` y `GET /api/pagos/recaudado` (BSM-32).

- `cuaderno.html`: la página que abre `/admin`. Arriba, cuánto deben y lo recibido en el mes por persona; debajo, cada cliente por su día de pago.
  - En escritorio, la cuadrícula: una columna por mes, el mes en curso marcado (con «Vence el 28» en gris si el día de pago aún no llega), y al final lo que debe con su atraso y el botón «Pagar». Con muchos meses, la cuadrícula se desliza de lado y el nombre queda fijo.
  - A 360 px, un mes a la vez con flechas (`?mes=2026-10` elige otro); `?vista=cuadricula` muestra en cambio la cuadrícula deslizable, para comparar.
  - En la lista de un mes, cada cliente dice cómo va ese mes con su atraso (el de esa mensualidad, no el de toda la cuenta), «Vence el 28» si su día de pago de ese mes aún no llega, o «Sin mensualidad este mes». Debajo, su día de pago y lo que debe en total.
  - Estados con `?estado=`: `cuaderno` (por omisión); `pago`, la ventana del pago abierta desde la fila; `pagado`, después de guardar: la fila resalta su fondo una vez (A6) y sale el aviso «Pago registrado» (A8), y con `&sinaviso` sin el aviso; `sin-inicio`, sin la fecha «Usar la app desde el»; `vacio`; `cargando`; `error`; `largo`, un nombre de 40 letras, tres días de pago, $1.000.000 de deuda y tres meses adelantados.
  - `?solo=deben` deja solo a los que deben; `?rol=operador`, como el `OPERATOR` (ve el cuaderno, paga y no tiene Configuración).
- `config.html`: Configuración con la tarjeta nueva «Atraso», donde el `ADMIN` cambia los días (de 1 a 30). Estados `umbral-error` y `umbral-guardado`.
- La ventana entra desde abajo a 360 px y con fundido en escritorio (A7). `?quieto` apaga las animaciones para capturar; `?theme=light` cambia al tema claro.
- `capturas/`: 38 capturas a 360 px y en escritorio; ninguna desborda la página.

Para verlo basta abrir `cuaderno.html` en el navegador; la fuente se descarga de Google Fonts.
