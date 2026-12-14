-- Configuración del negocio (RF-37): una sola fila que el ADMIN edita y la página pública lee.
-- El CHECK garantiza la fila única (D50(4)). El nombre público inicial puede estar en el repositorio (D41);
-- el WhatsApp y la dirección los pone el ADMIN en la pantalla (D29). Los permisos de app llegan por db/roles.sql (D43(1)).
CREATE TABLE NEGOCIO (
    ID integer NOT NULL CHECK (ID = 1),
    NOMBRE varchar(80) NOT NULL,
    WHATSAPP varchar(10),
    DIRECCION varchar(160),
    CREADO_POR varchar(255),
    FECHA_CREACION timestamp(6),
    ULTIMA_MODIFICACION_POR varchar(255),
    ULTIMA_MODIFICACION_DATE timestamp(6),
    PRIMARY KEY (ID)
);

INSERT INTO NEGOCIO (ID, NOMBRE) VALUES (1, 'YourParking_Cra_14_Buenos_Aires_Yumbo');
