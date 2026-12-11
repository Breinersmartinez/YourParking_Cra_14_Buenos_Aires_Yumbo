-- Roles y esquema de la base; corre una vez por ambiente, como dueño de la base, con el esquema vacío (D42(6)).
-- migrador es dueño de parqueadero y solo lo usa Flyway; app lee, inserta y actualiza, pero no borra ni cambia tablas (D42(3), RN-10).
-- Las claves no van aquí: se ponen después con psql, con \password en Docker y ALTER ROLE … WITH PASSWORD en Neon (docs/DEPLOYMENT.md, Base de datos; D46).
-- app inserta en las columnas IDENTITY sin USAGE en las secuencias: lo probó CA4 en PostgreSQL 18 (D43(1)).

CREATE ROLE migrador LOGIN;
CREATE ROLE app LOGIN;

-- En Neon el dueño de la base no es superusuario: sin SET sobre migrador no puede crearle el esquema (D43(12)).
GRANT migrador TO CURRENT_USER WITH SET TRUE;

CREATE SCHEMA parqueadero AUTHORIZATION migrador;
GRANT USAGE ON SCHEMA parqueadero TO app;

-- Privilegios por omisión: cada tabla que cree una migración los hereda, sin GRANT en las migraciones (D43(1)).
ALTER DEFAULT PRIVILEGES FOR ROLE migrador IN SCHEMA parqueadero GRANT SELECT, INSERT, UPDATE ON TABLES TO app;
