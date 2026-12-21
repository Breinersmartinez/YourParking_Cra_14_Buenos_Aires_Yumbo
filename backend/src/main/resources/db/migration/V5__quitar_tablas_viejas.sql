-- Quita las tablas del sistema genérico (V1) que BSM-20 y BSM-21 dejaron sin uso (D53(1), D53(10)).
-- El jar de la release anterior ya no las nombra; el de antes de BSM-20 todavía lee TARIFA, por eso esta migración
-- se fusiona solo con esa release en verde en Heroku (specs/00-cd-heroku.md, 4.4).
-- Sin CASCADE: si algo más dependiera de ellas, la migración falla en lugar de borrar de más.
-- ABONO apunta a VEHICULO y a USUARIO; VEHICULO, a USUARIO, que se queda. Por eso ABONO va primero.

DROP TABLE ABONO;
DROP TABLE VEHICULO;
DROP TABLE TARIFA;
