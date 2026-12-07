package pe.gtics.mural;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface Publicaciones extends JpaRepository<Publicacion, Long> {
    @EntityGraph(attributePaths = "categoria")
    List<Publicacion> findByTituloContainingIgnoreCaseOrderByCodigoAsc(String titulo);

    @EntityGraph(attributePaths = "categoria")
    Optional<Publicacion> findByCodigo(String codigo);
}

interface Categorias extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByOrderByNombreAsc();
}
