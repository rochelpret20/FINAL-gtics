CREATE TABLE IF NOT EXISTS categoria (
    id BIGINT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS publicacion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(12) NOT NULL UNIQUE,
    titulo VARCHAR(100) NOT NULL,
    mensaje VARCHAR(500) NOT NULL,
    autor VARCHAR(60) NOT NULL,
    categoria_id BIGINT NOT NULL,
    CONSTRAINT fk_publicacion_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);
