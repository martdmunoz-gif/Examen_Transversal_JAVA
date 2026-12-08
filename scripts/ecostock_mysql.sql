-- =====================================================================
-- EcoStock - Base de datos (MySQL 8)
-- Crea la base de datos ecostock, sus tablas y datos iniciales.
-- =====================================================================

DROP DATABASE IF EXISTS ecostock;
CREATE DATABASE ecostock CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE ecostock;

-- Catálogo de tipos de alimento
CREATE TABLE tipo_alimento (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_alimento PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_alimento_descripcion UNIQUE (descripcion)
);

-- Locales de la sede (entidad relacionada, C4)
CREATE TABLE local_concesion (
    id        INT          NOT NULL AUTO_INCREMENT,
    rut       VARCHAR(12)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    pabellon  INT          NOT NULL,
    correo    VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_local_concesion PRIMARY KEY (id),
    CONSTRAINT uq_local_concesion_rut UNIQUE (rut),
    CONSTRAINT ck_local_concesion_pabellon CHECK (pabellon BETWEEN 1 AND 10)
);

-- Lotes de alimentos rescatados (tabla única para los dos tipos).
-- tipo_dieta y requiere_calentado se usan solo para platos preparados;
-- categoria y dias_margen se usan solo para productos envasados.
CREATE TABLE alimento_rescatado (
    id                  INT          NOT NULL AUTO_INCREMENT,
    id_tipo             INT          NOT NULL,
    id_local            INT          NOT NULL,
    codigo              CHAR(8)      NOT NULL,
    nombre              VARCHAR(60)  NOT NULL,
    precio_base         INT          NOT NULL,
    cantidad            INT          NOT NULL,
    horas_restantes     INT          NOT NULL,
    estado              VARCHAR(20)  NOT NULL,
    tipo_dieta          VARCHAR(20)  NULL,
    requiere_calentado  BOOLEAN      NULL,
    categoria           VARCHAR(20)  NULL,
    dias_margen         INT          NULL,
    CONSTRAINT pk_alimento_rescatado PRIMARY KEY (id),
    CONSTRAINT uq_alimento_rescatado_codigo UNIQUE (codigo),
    CONSTRAINT fk_alimento_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_alimento (id_tipo),
    CONSTRAINT fk_alimento_local FOREIGN KEY (id_local) REFERENCES local_concesion (id),
    CONSTRAINT ck_alimento_precio CHECK (precio_base BETWEEN 500 AND 15000),
    CONSTRAINT ck_alimento_cantidad CHECK (cantidad BETWEEN 1 AND 50),
    CONSTRAINT ck_alimento_horas CHECK (horas_restantes BETWEEN 1 AND 12),
    CONSTRAINT ck_alimento_dias CHECK (dias_margen BETWEEN 0 AND 5)
);

-- Datos iniciales
INSERT INTO tipo_alimento (id_tipo, descripcion) VALUES (1, 'Plato preparado');
INSERT INTO tipo_alimento (id_tipo, descripcion) VALUES (2, 'Producto envasado');

INSERT INTO local_concesion (rut, nombre, pabellon, correo)
VALUES ('76.543.210-K', 'Casino Central', 1, 'casino.central@duocuc.cl');
INSERT INTO local_concesion (rut, nombre, pabellon, correo)
VALUES ('77.123.456-7', 'Cafetería Patio Norte', 4, 'cafeteria.norte@duocuc.cl');
