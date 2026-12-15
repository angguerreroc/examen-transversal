CREATE DATABASE IF NOT EXISTS cineclub_retro
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cineclub_retro;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    rol VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE IF NOT EXISTS titulo_arriendo (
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

CREATE TABLE IF NOT EXISTS formato_estandar (
    id_titulo INT PRIMARY KEY,
    formato ENUM('DVD', 'BLU_RAY') NOT NULL,
    estreno_reciente BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_estandar_titulo
        FOREIGN KEY (id_titulo) REFERENCES titulo_arriendo(id_titulo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS edicion_coleccionista (
    id_titulo INT PRIMARY KEY,
    tipo_edicion ENUM('STEELBOOK', 'EDICION_EXTENDIDA', 'BOX_SET') NOT NULL,
    material_extra BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_coleccionista_titulo
        FOREIGN KEY (id_titulo) REFERENCES titulo_arriendo(id_titulo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS catalogo_pelicula (
    id_pelicula INT AUTO_INCREMENT PRIMARY KEY,
    nombre_pelicula VARCHAR(120) NOT NULL UNIQUE,
    anio_estreno INT NOT NULL DEFAULT 2000,
    tipo_sugerido VARCHAR(20) NOT NULL,
    detalle_sugerido VARCHAR(120) NOT NULL,
    stock_disponible INT NOT NULL DEFAULT 2
);

-- =========================================================================
-- DATOS INICIALES (SEED DATA) PARA PRUEBAS EN CUALQUIER EQUIPO
-- =========================================================================

INSERT IGNORE INTO usuario (username, password, rol)
VALUES
    ('admin', 'admin123', 'ADMIN'),
    ('operador', 'operador123', 'OPERADOR');

INSERT IGNORE INTO socio (id_socio, rut, nombre_completo, telefono)
VALUES
    (1, '16458923-4', 'Angel Guerrero', '912345678'),
    (2, '17894512-0', 'Osvaldo Cañete', '987654321');

INSERT IGNORE INTO catalogo_pelicula (nombre_pelicula, anio_estreno, tipo_sugerido, detalle_sugerido, stock_disponible)
VALUES
    ('MI POBRE ANGELITO', 1990, 'ESTANDAR', 'DVD', 3),
    ('MATRIX', 1999, 'COLECCIONISTA', 'EDICION_EXTENDIDA', 2),
    ('VOLVER AL FUTURO', 1985, 'ESTANDAR', 'DVD', 2),
    ('CAZAFANTASMAS', 1984, 'ESTANDAR', 'DVD', 2),
    ('JURASSIC PARK', 1993, 'COLECCIONISTA', 'STEELBOOK', 2);