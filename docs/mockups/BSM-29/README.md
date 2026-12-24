# Boceto de BSM-29: quién recibe el dinero y canales de transferencia

HTML estático con datos ficticios, para que el dueño lo apruebe antes de programar la pantalla (CA4 de [`04-receptores-y-canales.md`](../../specs/04-receptores-y-canales.md)). No es código de la aplicación.

- `config.html`: Configuración con las tarjetas «Quién recibe el dinero» y «Canales de transferencia» bajo «Inicio en la app». Estados con `?estado=`: `lista` (por omisión), `vacio`, `editar`, `repetido` (`409`), `sinnombre` (`400`) y `largo`.
- `?theme=light` cambia al tema claro.
- `capturas/`: 11 capturas a 360 px y en escritorio.

Los estilos y el menú (`base.css`, `panel.css`, `shell.js`, `logo.js`) son copia de los del boceto de BSM-28. Para verlo basta abrir `config.html` en el navegador; la fuente se descarga de Google Fonts.
