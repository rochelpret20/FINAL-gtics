package pe.gtics.prestamos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.LockModeType;
import jakarta.persistence.ManyToOne;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

@Entity
class Equipo {
    @Id @Column(length = 12) String codigo;
    @Column(nullable = false, length = 80) String nombre;
    @Column(nullable = false) int disponibles;
    protected Equipo() {}
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getDisponibles() { return disponibles; }
    public void retirar(int cantidad) { disponibles -= cantidad; }
    public void reponer(int cantidad) { disponibles += cantidad; }
}

@Entity
class Prestamo {
    @Id @Column(length = 12) String codigo;
    @Column(nullable = false, length = 80) String responsable;
    @Column(nullable = false, length = 120) String correo;
    @Column(nullable = false) int cantidad;
    @Column(nullable = false) boolean devuelto;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) Equipo equipo;
    protected Prestamo() {}
}

interface Equipos extends JpaRepository<Equipo, String> {
    List<Equipo> findAllByOrderByNombreAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Equipo e where e.codigo = :codigo")
    Optional<Equipo> bloquear(String codigo);
}

interface Prestamos extends JpaRepository<Prestamo, String> {
    @EntityGraph(attributePaths = "equipo")
    List<Prestamo> findAllByOrderByCodigoAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prestamo p where p.codigo = :codigo")
    Optional<Prestamo> bloquear(String codigo);
}
