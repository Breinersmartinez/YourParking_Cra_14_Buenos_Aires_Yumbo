# Boceto de BSM-30: registrar un pago

HTML estático con datos ficticios, hecho para que el dueño lo apruebe antes de programar las pantallas (CA4 de [`04-pagos.md`](../../specs/04-pagos.md)). No es código de la aplicación. Hoy es el 20 nov 2026; dos motos con mensualidad de $25.000, una paga el 9 y la otra el 20.

- `pago.html`: detalle del cliente con la tarjeta «Cuenta» y la ventana «Registrar pago». Estados con `?estado=`:
  - `debe` (por omisión): seis mensualidades, pagadas, en parte y sin pagar, y dos pagos;
  - `ventana`, `transferencia`, `error400`, `error409` y `sinpersona` (con `&rol=operador`, como el `OPERATOR`): la ventana abierta;
  - `registrado`: después de guardar, con saldo a favor y el aviso «Pago registrado»;
  - `nuevo`: una mensualidad y ningún pago;
  - `largo`: nombre de 40 letras, canal de 40 y nota de 200.
- La ventana entra desde abajo a 360 px y con fundido en escritorio, en 200 ms (A7). `?quieto` apaga las animaciones para capturar; `?theme=light` cambia al tema claro.
- `capturas/`: 26 capturas a 360 px y en escritorio; ninguna desborda a 360 px.

Para verlo basta abrir `pago.html` en el navegador; la fuente se descarga de Google Fonts.
