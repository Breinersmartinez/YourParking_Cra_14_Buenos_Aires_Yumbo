# Boceto de BSM-34: pago inicial en el alta

HTML estático con datos ficticios, para que el dueño lo apruebe antes de programar (CA4 de [`04-pago-inicial.md`](../../specs/04-pago-inicial.md)). No es código de la aplicación. Hoy es el 20 nov 2026 y la mensualidad vale $25.000 (CD-18). Muestra las opciones recomendadas de las dudas del punto de control 1.

- `alta.html`: «Nuevo cliente» con la sección «Primer pago». Estados con `?estado=`:
  - `pago` (por omisión): una moto mensual, la casilla marcada, $25.000 sugeridos y «Marta» recordada;
  - `dosmotos`: dos motos mensuales, $50.000 sugeridos;
  - `transferencia`: con el canal;
  - `sinpago`: la casilla sin marcar, el alta como hoy;
  - `pordias`: una moto por días, sin la sección;
  - `sinfecha` y `sinpersona` (con `&rol=operador`, como el `OPERATOR`): los avisos;
  - `error`: monto 0, con el error bajo el campo;
  - `largo`: nombre de 40 letras, canal de 40 y nota de 200;
  - `registrado`: el detalle del cliente con el primer mes pagado y el aviso «Cliente y pago registrados».
- `?quieto` apaga las animaciones para capturar; `?theme=light` cambia al tema claro.
- `capturas/`: 28 capturas a 360 px y en escritorio; ninguna desborda.

Para verlo basta abrir `alta.html` en el navegador; la fuente se descarga de Google Fonts.
