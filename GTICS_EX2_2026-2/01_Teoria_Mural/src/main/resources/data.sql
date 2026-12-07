INSERT IGNORE INTO categoria (id, nombre) VALUES (1, 'Laboratorios'), (2, 'Anuncios');
INSERT IGNORE INTO publicacion (codigo, titulo, mensaje, autor, categoria_id)
VALUES ('AV01', 'Horario de equipos', 'El laboratorio abre a las 08:00.', 'moderador', 1),
       ('AV02', 'Recordatorio de entregas', 'Revisa las fechas del aula virtual.', 'moderador', 2);
