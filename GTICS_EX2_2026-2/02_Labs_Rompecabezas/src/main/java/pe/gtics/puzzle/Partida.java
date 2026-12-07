package pe.gtics.puzzle;

import jakarta.persistence.*;

@Entity
class Partida {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(nullable = false, length = 128) String propietario;
    @Column(nullable = false) int lado;
    @Column(nullable = false, length = 120) String tablero;
    @Column(nullable = false) int movimientos;
    @Column(nullable = false) boolean resuelta;
    @Version @Column(nullable = false) Long version;

    protected Partida() {}
}
