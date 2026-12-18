-- Base de datos TecnoFix para MySQL 8.
-- Ejecuta el script completo para crear el esquema de reparaciones.

DROP DATABASE IF EXISTS tecnofix;
CREATE DATABASE tecnofix CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tecnofix;

CREATE TABLE tipo_equipo (
    id_tipo      INT         NOT NULL,
    descripcion  VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipo_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    id_cliente INT          NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(120) NOT NULL,
    telefono   VARCHAR(30)  NOT NULL DEFAULT '',
    correo     VARCHAR(120) NOT NULL DEFAULT '',
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente)
);

CREATE TABLE reparacion (
    id                  INT           NOT NULL AUTO_INCREMENT,
    codigo              VARCHAR(20)   NULL,
    id_tipo             INT           NOT NULL,
    id_cliente          INT           NOT NULL,
    marca               VARCHAR(60)   NOT NULL,
    modelo              VARCHAR(80)   NOT NULL,
    descripcion_falla   VARCHAR(500)  NOT NULL,
    estado              VARCHAR(30)   NOT NULL,
    pulgadas_pantalla   DECIMAL(4,1)  NULL,
    estado_bateria      VARCHAR(20)   NULL,
    potencia_fuente     INT           NULL,
    tipo_gabinete       VARCHAR(60)   NULL,
    CONSTRAINT pk_reparacion PRIMARY KEY (id),
    CONSTRAINT uq_reparacion_codigo UNIQUE (codigo),
    CONSTRAINT fk_reparacion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipo (id_tipo),
    CONSTRAINT fk_reparacion_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
    CONSTRAINT ck_reparacion_estado CHECK (estado IN ('Recibido', 'En reparación', 'Finalizado')),
    CONSTRAINT ck_reparacion_pantalla CHECK (pulgadas_pantalla BETWEEN 11 AND 18),
    CONSTRAINT ck_reparacion_bateria CHECK (estado_bateria IN ('Buena', 'Regular', 'Mala')),
    CONSTRAINT ck_reparacion_fuente CHECK (potencia_fuente BETWEEN 200 AND 1500)
);

INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (1, 'Notebook');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (2, 'PC de escritorio');
