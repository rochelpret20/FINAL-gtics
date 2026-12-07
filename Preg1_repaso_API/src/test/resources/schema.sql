CREATE TABLE IF NOT EXISTS generos (
    idgenero INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS plataformas (
    idplataforma INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS editoras (
    ideditora INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS distribuidoras (
    iddistribuidora INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50)
);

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
);
