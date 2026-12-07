package pe.gtics.mural;

import jakarta.persistence.*;

@Entity
class Publicacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(nullable = false, length = 12, unique = true) String codigo;
    @Column(nullable = false, length = 100) String titulo;
    @Column(nullable = false, length = 500) String mensaje;
    @Column(nullable = false, length = 60) String autor;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) Categoria categoria;

    protected Publicacion() {}
}
