# Boceto de BSM-28: tarjeta Cuenta y tarjeta «Inicio en la app»

HTML estático con datos ficticios, hecho para que el dueño lo apruebe antes de programar las pantallas (CA4 de [`04-cargos-y-saldo.md`](../../specs/04-cargos-y-saldo.md)). No es código de la aplicación.

- `cuenta.html`: detalle del cliente con la tarjeta «Cuenta». Estados con `?estado=`: `con` (por omisión), `vacio`, `sinfecha` y `largo`; con `&rol=operador` se ve como el `OPERATOR`.
- `config.html`: Configuración con la tarjeta «Inicio en la app» y su campo «Usar la app desde el». Estados con `?estado=`: `vacio` (por omisión), `puesta`, `guardado` y `error`.
- `?theme=light` cambia al tema claro.
- `capturas/`: las 14 capturas a 360 px y en escritorio.

Para verlo basta abrir `cuenta.html` en el navegador; la fuente se descarga de Google Fonts.
