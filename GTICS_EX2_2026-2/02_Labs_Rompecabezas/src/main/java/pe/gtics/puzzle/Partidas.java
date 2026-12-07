package pe.gtics.puzzle;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface Partidas extends JpaRepository<Partida, Long> {
    Optional<Partida> findByIdAndPropietario(Long id, String propietario);
}

interface Jugadas extends JpaRepository<Jugada, Long> {
    List<Jugada> findByPartidaIdOrderByNumeroAsc(Long partidaId);
}
