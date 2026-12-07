CREATE TABLE IF NOT EXISTS partida (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    propietario VARCHAR(128) NOT NULL,
    lado INT NOT NULL,
    tablero VARCHAR(120) NOT NULL,
    movimientos INT NOT NULL,
    resuelta BIT(1) NOT NULL,
    version BIGINT NOT NULL
);
CREATE TABLE IF NOT EXISTS jugada (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    partida_id BIGINT NOT NULL,
    numero INT NOT NULL,
    origen INT NOT NULL,
    destino INT NOT NULL,
    CONSTRAINT fk_jugada_partida FOREIGN KEY (partida_id) REFERENCES partida (id),
    CONSTRAINT uq_jugada_orden UNIQUE (partida_id, numero)
);
