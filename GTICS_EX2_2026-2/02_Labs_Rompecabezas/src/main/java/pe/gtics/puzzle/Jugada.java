package pe.gtics.puzzle;

import jakarta.persistence.*;

@Entity
class Jugada {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) Partida partida;
    @Column(nullable = false) int numero;
    @Column(nullable = false) int origen;
    @Column(nullable = false) int destino;

    protected Jugada() {}
}
