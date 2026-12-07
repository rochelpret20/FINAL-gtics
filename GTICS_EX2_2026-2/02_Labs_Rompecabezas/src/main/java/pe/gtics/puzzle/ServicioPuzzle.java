package pe.gtics.puzzle;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

@Service
class ServicioPuzzle {
    private final Partidas partidas;
    private final Jugadas jugadas;

    ServicioPuzzle(Partidas partidas, Jugadas jugadas) {
        this.partidas = partidas;
        this.jugadas = jugadas;
    }

    record Vista(Long id, int lado, int[] tablero, int movimientos, boolean resuelta, long version) {}
    record Evento(int numero, int origen, int destino) {}

    @Transactional
    Vista crear(String propietario, int lado) {
        Partida p = new Partida();
        p.propietario = propietario;
        p.lado = lado;
        p.tablero = Tablero.codificar(Tablero.mezclar(lado));
        return vista(partidas.saveAndFlush(p));
    }

    @Transactional(readOnly = true)
    Vista obtener(Long id, String propietario) {
        return vista(buscar(id, propietario));
    }

    @Transactional
    Vista mover(Long id, String propietario, int origen, long version) {
        Partida p = buscar(id, propietario);
        if (p.version != version) throw error(CONFLICT, "Tablero desactualizado. Carga el estado actual.");
        if (p.resuelta) throw error(CONFLICT, "La partida ya terminó");

        int[] celdas = Tablero.leer(p.tablero);
        if (origen < 0 || origen >= celdas.length) throw error(BAD_REQUEST, "Casilla fuera del tablero");
        int blanco = Tablero.blanco(celdas);
        if (!Tablero.adyacentes(origen, blanco, p.lado)) throw error(CONFLICT, "La ficha debe tocar al espacio vacío");

        Tablero.mover(celdas, origen, blanco);
        p.tablero = Tablero.codificar(celdas);
        p.resuelta = Tablero.resuelto(celdas);
        p.movimientos++;
        // El UPDATE confirma la versión antes de insertar el evento, dentro de una transacción.
        partidas.saveAndFlush(p);

        Jugada j = new Jugada();
        j.partida = p;
        j.numero = p.movimientos;
        j.origen = origen;
        j.destino = blanco;
        jugadas.save(j);
        return vista(p);
    }

    @Transactional(readOnly = true)
    List<Evento> historial(Long id, String propietario) {
        buscar(id, propietario);
        return jugadas.findByPartidaIdOrderByNumeroAsc(id).stream()
            .map(j -> new Evento(j.numero, j.origen, j.destino)).toList();
    }

    private Partida buscar(Long id, String propietario) {
        return partidas.findByIdAndPropietario(id, propietario)
            .orElseThrow(() -> error(NOT_FOUND, "Partida inexistente para esta sesión"));
    }

    private Vista vista(Partida p) {
        return new Vista(p.id, p.lado, Tablero.leer(p.tablero),
            p.movimientos, p.resuelta, p.version);
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}
