package pe.gtics.prestamos;

import java.util.List;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.http.HttpStatus.*;

@Service
class ServicioPrestamos {
    private final Equipos equipos;
    private final Prestamos prestamos;
    private final EntityManager em;

    ServicioPrestamos(Equipos equipos, Prestamos prestamos, EntityManager em) {
        this.equipos = equipos;
        this.prestamos = prestamos;
        this.em = em;
    }

    @Transactional(readOnly = true)
    List<Datos.Inventario> inventario() {
        return equipos.findAllByOrderByNombreAsc().stream()
            .map(e -> new Datos.Inventario(e.getCodigo(), e.getNombre(), e.getDisponibles())).toList();
    }

    @Transactional(readOnly = true)
    List<Datos.Vista> listar(String estado) {
        if (!List.of("", "ACTIVO", "DEVUELTO").contains(estado)) {
            throw new ProblemaPrestamo(BAD_REQUEST, "estado", "Estado inválido");
        }
        return prestamos.findAllByOrderByCodigoAsc().stream()
            .map(this::vista)
            .filter(p -> estado.isEmpty() || p.estado().equals(estado)).toList();
    }

    @Transactional(readOnly = true)
    Datos.Vista detalle(String codigo) {
        return vista(prestamos.findById(codigo).orElseThrow(this::noExiste));
    }

    @Transactional
    Datos.Vista prestar(Datos.Alta datos) {
        Equipo equipo = equipoBloqueado(datos.equipoCodigo());
        if (prestamos.existsById(datos.codigo())) {
            throw new ProblemaPrestamo(CONFLICT, "codigo", "Código de préstamo repetido");
        }
        if (equipo.getDisponibles() < datos.cantidad()) {
            throw new ProblemaPrestamo(CONFLICT, "cantidad", "Stock insuficiente");
        }
        Prestamo nuevo = new Prestamo();
        nuevo.codigo = datos.codigo();
        nuevo.responsable = datos.responsable().strip();
        nuevo.correo = datos.correo();
        nuevo.equipo = equipo;
        nuevo.cantidad = datos.cantidad();
        equipo.retirar(datos.cantidad());
        try {
            // persist fuerza un INSERT para una entidad nueva con ID asignado por el cliente.
            em.persist(nuevo);
            prestamos.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ProblemaPrestamo(CONFLICT, "codigo", "Código de préstamo repetido");
        }
        return vista(nuevo);
    }

    @Transactional
    Datos.Vista editar(String codigo, Datos.Edicion datos) {
        Prestamo p = activo(codigo);
        p.responsable = datos.responsable().strip();
        p.correo = datos.correo();
        return vista(p);
    }

    @Transactional
    Datos.Vista devolver(String codigo) {
        Prestamo p = activo(codigo);
        Equipo equipo = equipoBloqueado(p.equipo.getCodigo());
        equipo.reponer(p.cantidad);
        p.devuelto = true;
        return vista(p);
    }

    private Prestamo activo(String codigo) {
        Prestamo p = prestamos.bloquear(codigo).orElseThrow(this::noExiste);
        if (p.devuelto) throw new ProblemaPrestamo(CONFLICT, "codigo", "El préstamo ya fue devuelto");
        return p;
    }

    private Equipo equipoBloqueado(String codigo) {
        return equipos.bloquear(codigo).orElseThrow(() ->
            new ProblemaPrestamo(BAD_REQUEST, "equipoCodigo", "Equipo inexistente"));
    }

    private Datos.Vista vista(Prestamo p) {
        return new Datos.Vista(p.codigo, p.responsable, p.equipo.getNombre(), p.cantidad,
            p.devuelto ? "DEVUELTO" : "ACTIVO");
    }

    private ProblemaPrestamo noExiste() {
        return new ProblemaPrestamo(NOT_FOUND, "codigo", "Préstamo inexistente");
    }
}
