CREATE TABLE IF NOT EXISTS incidencia (
    codigo VARCHAR(12) PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    reportado_por VARCHAR(60) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    version INT NOT NULL
);
CREATE TABLE IF NOT EXISTS evento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    incidencia_codigo VARCHAR(12) NOT NULL,
    accion VARCHAR(24) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    actor VARCHAR(60) NOT NULL,
    CONSTRAINT fk_evento_incidencia FOREIGN KEY (incidencia_codigo) REFERENCES incidencia (codigo)
);
