-- Umbral N de RF-38 (D58(6)): una deuda de N días o menos es POR_COBRAR y una de más, ATRASADO. Solo es una
-- etiqueta: no cambia el cargo ni agrega recargo. Con valor 5, la versión anterior no la lee y sigue trabajando.
ALTER TABLE NEGOCIO ADD COLUMN UMBRAL_ATRASO smallint NOT NULL DEFAULT 5;
ALTER TABLE NEGOCIO ADD CONSTRAINT CK_NEGOCIO_UMBRAL_ATRASO CHECK (UMBRAL_ATRASO BETWEEN 1 AND 30);
