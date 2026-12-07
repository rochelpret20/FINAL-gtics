INSERT INTO generos (idgenero, nombre) VALUES (1, 'Aventura'), (2, 'Estrategia');
INSERT INTO plataformas (idplataforma, nombre) VALUES (1, 'PC'), (2, 'Consola');
INSERT INTO editoras (ideditora, nombre) VALUES (1, 'Estudio Azul'), (2, 'Estudio Sur');
INSERT INTO distribuidoras (iddistribuidora, nombre) VALUES (1, 'Costa Digital'), (2, 'Sierra Digital');

INSERT INTO juegos
    (idjuego, nombre, descripcion, precio, image, idgenero, idplataforma, ideditora, iddistribuidora)
VALUES
    (1, 'Ciudad Nube', 'Juego de exploración', 59.90, 'ciudad-nube.png', 1, 1, 1, 1),
    (2, 'Valle Antiguo', 'Registro histórico sin editora', 42.50, 'valle-antiguo.png', 2, 2, NULL, 2);
ALTER TABLE juegos ALTER COLUMN idjuego RESTART WITH 3;
