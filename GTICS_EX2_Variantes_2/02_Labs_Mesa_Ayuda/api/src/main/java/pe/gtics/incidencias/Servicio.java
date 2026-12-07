package pe.gtics.incidencias;

import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static pe.gtics.incidencias.Datos.*;
import static org.springframework.http.HttpStatus.*;

@Service
class Servicio {
    private static final String CAMPOS =
        "SELECT codigo, titulo, descripcion, reportado_por, estado, version FROM incidencia";
    private final JdbcClient db;
    Servicio(JdbcClient db) { this.db = db; }

    List<Incidencia> listar(Estado estado) {
        if (estado == null) {
            return db.sql(CAMPOS + " ORDER BY codigo").query(Incidencia.class).list();
        }
        return db.sql(CAMPOS + " WHERE estado = ? ORDER BY codigo")
            .param(estado.name()).query(Incidencia.class).list();
    }

    Incidencia ver(String codigo) {
        return buscar(codigo, false);
    }

    @Transactional
    Incidencia crear(Alta datos, String actor) {
        try {
            db.sql("""
                INSERT INTO incidencia(codigo, titulo, descripcion, reportado_por, estado, version)
                VALUES (?, ?, ?, ?, 'ABIERTA', 0)
                """).param(datos.codigo()).param(datos.titulo().strip())
                .param(datos.descripcion().strip()).param(datos.reportadoPor()).update();
        } catch (DuplicateKeyException e) {
            throw problema(CONFLICT, "El código ya existe");
        }
        guardarEvento(datos.codigo(), "CREACION", Estado.ABIERTA, actor);
        return buscar(datos.codigo(), false);
    }

    @Transactional
    Incidencia cambiar(String codigo, Cambio cambio, String actor) {
        Incidencia actual = buscar(codigo, true);
        if (actual.version() != cambio.version()) {
            throw problema(CONFLICT, "La incidencia cambió. Actualiza la lista.");
        }
        boolean legal = switch (actual.estado()) {
            case ABIERTA -> cambio.estado() == Estado.EN_ATENCION;
            case EN_ATENCION -> cambio.estado() == Estado.RESUELTA;
            case RESUELTA -> false;
        };
        if (!legal) throw problema(CONFLICT, "Transición de estado inválida");
        db.sql("UPDATE incidencia SET estado = ?, version = version + 1 WHERE codigo = ?")
            .param(cambio.estado().name()).param(codigo).update();
        guardarEvento(codigo, "CAMBIO_ESTADO", cambio.estado(), actor);
        return buscar(codigo, false);
    }

    List<Evento> historial(String codigo) {
        ver(codigo);
        return db.sql("SELECT accion, estado, actor FROM evento WHERE incidencia_codigo = ? ORDER BY id")
            .param(codigo).query(Evento.class).list();
    }

    private Incidencia buscar(String codigo, boolean bloquear) {
        String sql = CAMPOS + " WHERE codigo = ?" + (bloquear ? " FOR UPDATE" : "");
        return db.sql(sql).param(codigo).query(Incidencia.class).optional()
            .orElseThrow(() -> problema(NOT_FOUND, "Incidencia inexistente"));
    }

    private void guardarEvento(String codigo, String accion, Estado estado, String actor) {
        db.sql("INSERT INTO evento(incidencia_codigo, accion, estado, actor) VALUES (?, ?, ?, ?)")
            .param(codigo).param(accion).param(estado.name()).param(actor).update();
    }

    private ResponseStatusException problema(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}
