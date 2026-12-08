CREATE DATABASE IF NOT EXISTS cineclub_retro
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cineclub_retro;

CREATE TABLE socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE titulo_arriendo (
    id_titulo INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(7) NOT NULL UNIQUE,
    nombre_pelicula VARCHAR(150) NOT NULL,
    dias_arriendo INT NOT NULL,
    estado ENUM('Reservado', 'Arrendado', 'En revision', 'Devuelto') NOT NULL DEFAULT 'Reservado',
    tipo_titulo ENUM('ESTANDAR', 'COLECCIONISTA') NOT NULL,
    id_socio INT NOT NULL,
    CONSTRAINT fk_titulo_socio
        FOREIGN KEY (id_socio) REFERENCES socio(id_socio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_dias_arriendo
        CHECK (dias_arriendo BETWEEN 1 AND 15),
    CONSTRAINT chk_codigo_formato
        CHECK (codigo REGEXP '^PEL-[0-9]{3}$')
);

CREATE TABLE formato_estandar (
    id_titulo INT PRIMARY KEY,
    formato ENUM('DVD', 'BLU_RAY') NOT NULL,
    estreno_reciente BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_estandar_titulo
        FOREIGN KEY (id_titulo) REFERENCES titulo_arriendo(id_titulo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE edicion_coleccionista (
    id_titulo INT PRIMARY KEY,
    tipo_edicion ENUM('STEELBOOK', 'EDICION_EXTENDIDA', 'BOX_SET') NOT NULL,
    material_extra BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_coleccionista_titulo
        FOREIGN KEY (id_titulo) REFERENCES titulo_arriendo(id_titulo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);