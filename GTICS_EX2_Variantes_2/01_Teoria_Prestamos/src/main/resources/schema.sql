CREATE TABLE IF NOT EXISTS equipo (
    codigo VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    disponibles INT NOT NULL,
    CHECK (disponibles >= 0)
);
CREATE TABLE IF NOT EXISTS prestamo (
    codigo VARCHAR(12) PRIMARY KEY,
    responsable VARCHAR(80) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    cantidad INT NOT NULL,
    devuelto BIT(1) NOT NULL,
    equipo_codigo VARCHAR(12) NOT NULL,
    CHECK (cantidad > 0),
    CONSTRAINT fk_prestamo_equipo FOREIGN KEY (equipo_codigo) REFERENCES equipo(codigo)
);
