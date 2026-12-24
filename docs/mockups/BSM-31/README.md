# Boceto de BSM-31: anular y estado de cuenta

HTML estático con datos ficticios, hecho para que el dueño lo apruebe antes de programar las pantallas (CA4 de [`04-anulaciones.md`](../../specs/04-anulaciones.md)). No es código de la aplicación. Hoy es el 20 nov 2026; dos motos con mensualidad de $25.000, una paga el 9 y la otra el 20, y los mismos datos del boceto de BSM-30.

- `anular.html`: detalle del cliente con la tarjeta «Cuenta». Estados con `?estado=`:
  - `cuenta` (por omisión): «Anular» en cada mensualidad y cada pago, y quién registró cada pago; con `&rol=operador`, como el `OPERATOR`, sin «Anular»;
  - `mensualidad` y `pago`: la ventana abierta; `error400`, sin motivo; `error409`, «Ya está anulado.»;
  - `pago-anulado` y `mensualidad-anulada`: después de anular, con el aviso y la sección «Anulado»; con `&sinaviso`, la página completa;
  - `largo`: nombre de 40 letras y motivo de 200; con `&sinventana`, la página completa.
- La ventana entra desde abajo a 360 px y con fundido en escritorio, en 200 ms (A7). `?quieto` apaga las animaciones para capturar; `?theme=light` cambia al tema claro.
- `capturas/`: 34 capturas a 360 px y en escritorio; ninguna desborda a 360 px.

Para verlo basta abrir `anular.html` en el navegador; la fuente se descarga de Google Fonts.
