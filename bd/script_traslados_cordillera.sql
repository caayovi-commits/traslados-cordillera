-- =====================================================================
-- Mudanzas Traslados Cordillera - Script de base de datos (MySQL 8)
-- Crea la base, las tablas y carga datos ficticios de prueba.
-- =====================================================================

DROP DATABASE IF EXISTS traslados_cordillera;
CREATE DATABASE traslados_cordillera CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE traslados_cordillera;

-- ---------------------------------------------------------------------
-- Entidad relacionada: un cliente puede tener muchos servicios (1:N)
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    rut       VARCHAR(10)  NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- ---------------------------------------------------------------------
-- Datos comunes a todos los servicios (clase abstracta Servicio)
-- ---------------------------------------------------------------------
CREATE TABLE servicio (
    codigo          CHAR(9)      NOT NULL,
    tipo            VARCHAR(20)  NOT NULL,
    rut_cliente     VARCHAR(10)  NOT NULL,
    fecha           DATE         NOT NULL,
    comuna_origen   VARCHAR(60)  NOT NULL,
    comuna_destino  VARCHAR(60)  NOT NULL,
    distancia_km    INT          NOT NULL,
    estado          VARCHAR(12)  NOT NULL DEFAULT 'AGENDADO',
    CONSTRAINT pk_servicio PRIMARY KEY (codigo),
    CONSTRAINT fk_servicio_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_servicio_tipo CHECK (tipo IN ('MUDANZA_RESIDENCIAL', 'FLETE', 'OBJETO_ESPECIAL')),
    CONSTRAINT ck_servicio_estado CHECK (estado IN ('AGENDADO', 'EN_RUTA', 'ENTREGADO', 'CERRADO')),
    CONSTRAINT ck_servicio_distancia CHECK (distancia_km BETWEEN 1 AND 800),
    CONSTRAINT ck_servicio_codigo CHECK (codigo REGEXP '^TC-(MU|FL|OE)[0-9]{4}$')
);

-- ---------------------------------------------------------------------
-- Datos propios de cada tipo (una tabla por subclase).
-- La PK es a la vez FK a servicio: relación 1:1 con la tabla común.
-- ---------------------------------------------------------------------
CREATE TABLE mudanza_residencial (
    codigo             CHAR(9)  NOT NULL,
    ambientes          INT      NOT NULL,
    embalaje_incluido  BOOLEAN  NOT NULL,
    CONSTRAINT pk_mudanza PRIMARY KEY (codigo),
    CONSTRAINT fk_mudanza_servicio FOREIGN KEY (codigo) REFERENCES servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_mudanza_ambientes CHECK (ambientes BETWEEN 1 AND 6)
);

CREATE TABLE flete (
    codigo     CHAR(9)  NOT NULL,
    peso_kg    INT      NOT NULL,
    ayudantes  INT      NOT NULL,
    CONSTRAINT pk_flete PRIMARY KEY (codigo),
    CONSTRAINT fk_flete_servicio FOREIGN KEY (codigo) REFERENCES servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_flete_peso CHECK (peso_kg BETWEEN 1 AND 1500),
    CONSTRAINT ck_flete_ayudantes CHECK (ayudantes BETWEEN 0 AND 3)
);

CREATE TABLE objeto_especial (
    codigo          CHAR(9)      NOT NULL,
    tipo_objeto     VARCHAR(15)  NOT NULL,
    pisos_escalera  INT          NOT NULL,
    CONSTRAINT pk_objeto PRIMARY KEY (codigo),
    CONSTRAINT fk_objeto_servicio FOREIGN KEY (codigo) REFERENCES servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_objeto_tipo CHECK (tipo_objeto IN ('Piano', 'Caja fuerte', 'Obra de arte')),
    CONSTRAINT ck_objeto_pisos CHECK (pisos_escalera BETWEEN 0 AND 10)
);

-- ---------------------------------------------------------------------
-- Datos ficticios de prueba (RUT con dígito verificador válido)
-- ---------------------------------------------------------------------
INSERT INTO cliente (rut, nombre, telefono) VALUES
    ('15234876-2', 'Camila Rojas Fuentes',    '912345678'),
    ('18765432-7', 'Diego Muñoz Herrera',     '987654321'),
    ('20111333-4', 'Valentina Soto Pizarro',  '956781234'),
    ('9876543-3',  'Transportes Andinos SpA', '223456789');

-- Camila tiene 3 servicios: se le aplica el 10 % de descuento (regla R4)
INSERT INTO servicio (codigo, tipo, rut_cliente, fecha, comuna_origen, comuna_destino, distancia_km, estado) VALUES
    ('TC-MU0001', 'MUDANZA_RESIDENCIAL', '15234876-2', '2026-12-15', 'Ñuñoa',            'Concepción',   500, 'AGENDADO'),
    ('TC-FL0001', 'FLETE',               '15234876-2', '2026-12-02', 'San Bernardo',     'Ñuñoa',         35, 'CERRADO'),
    ('TC-OE0001', 'OBJETO_ESPECIAL',     '15234876-2', '2026-12-16', 'Ñuñoa',            'Concepción',   500, 'AGENDADO'),
    ('TC-MU0002', 'MUDANZA_RESIDENCIAL', '18765432-7', '2026-12-10', 'Maipú',            'Rancagua',      90, 'EN_RUTA'),
    ('TC-FL0002', 'FLETE',               '9876543-3',  '2026-12-08', 'San Antonio',      'Quilicura',    115, 'ENTREGADO'),
    ('TC-OE0002', 'OBJETO_ESPECIAL',     '20111333-4', '2026-12-18', 'Santiago',         'Viña del Mar', 120, 'AGENDADO');

INSERT INTO mudanza_residencial (codigo, ambientes, embalaje_incluido) VALUES
    ('TC-MU0001', 4, TRUE),
    ('TC-MU0002', 3, FALSE);

INSERT INTO flete (codigo, peso_kg, ayudantes) VALUES
    ('TC-FL0001', 350, 1),
    ('TC-FL0002', 1200, 3);

INSERT INTO objeto_especial (codigo, tipo_objeto, pisos_escalera) VALUES
    ('TC-OE0001', 'Piano', 3),
    ('TC-OE0002', 'Obra de arte', 0);

-- Consulta de verificación
SELECT s.codigo, s.tipo, c.nombre AS cliente, s.estado
FROM servicio s JOIN cliente c ON c.rut = s.rut_cliente
ORDER BY s.codigo;
