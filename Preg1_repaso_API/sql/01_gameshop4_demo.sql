-- Esquema reducido para practicar la pregunta 1.
CREATE DATABASE IF NOT EXISTS gameshop4_demo CHARACTER SET utf8mb4;
USE gameshop4_demo;

CREATE TABLE IF NOT EXISTS generos (
    idgenero INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS plataformas (
    idplataforma INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS editoras (
    ideditora INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS distribuidoras (
    iddistribuidora INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS juegos (
    idjuego INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50),
    descripcion VARCHAR(448),
    precio DOUBLE,
    image VARCHAR(400),
    idgenero INT,
    idplataforma INT,
    ideditora INT,
    iddistribuidora INT,
    FOREIGN KEY (idgenero) REFERENCES generos (idgenero),
    FOREIGN KEY (idplataforma) REFERENCES plataformas (idplataforma),
    FOREIGN KEY (ideditora) REFERENCES editoras (ideditora),
    FOREIGN KEY (iddistribuidora) REFERENCES distribuidoras (iddistribuidora)
) ENGINE=InnoDB;

INSERT IGNORE INTO generos (idgenero, nombre) VALUES (1, 'Aventura'), (2, 'Estrategia');
INSERT IGNORE INTO plataformas (idplataforma, nombre) VALUES (1, 'PC'), (2, 'Consola');
INSERT IGNORE INTO editoras (ideditora, nombre) VALUES (1, 'Estudio Azul'), (2, 'Estudio Sur');
INSERT IGNORE INTO distribuidoras (iddistribuidora, nombre) VALUES (1, 'Costa Digital'), (2, 'Sierra Digital');

INSERT IGNORE INTO juegos
    (idjuego, nombre, descripcion, precio, image, idgenero, idplataforma, ideditora, iddistribuidora)
VALUES
    (1, 'Ciudad Nube', 'Juego de exploración', 59.90, 'ciudad-nube.png', 1, 1, 1, 1),
    (2, 'Valle Antiguo', 'Registro histórico sin editora', 42.50, 'valle-antiguo.png', 2, 2, NULL, 2);

CREATE USER IF NOT EXISTS 'gameshop_practica'@'localhost' IDENTIFIED BY 'gameshop_local_practica';
GRANT SELECT, INSERT, UPDATE ON gameshop4_demo.* TO 'gameshop_practica'@'localhost';
