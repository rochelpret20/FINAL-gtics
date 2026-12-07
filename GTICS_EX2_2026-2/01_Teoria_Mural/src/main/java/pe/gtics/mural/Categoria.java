package pe.gtics.mural;

import jakarta.persistence.*;

@Entity
class Categoria {
    @Id Long id;
    @Column(nullable = false, length = 60) String nombre;

    protected Categoria() {}

    // La vista Thymeleaf lee estas propiedades.
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}
