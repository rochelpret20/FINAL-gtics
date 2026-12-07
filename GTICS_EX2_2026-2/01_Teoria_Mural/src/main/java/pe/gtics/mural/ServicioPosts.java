package pe.gtics.mural;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.HttpStatus.*;

@Service
class ServicioPosts {
    private final Publicaciones posts;
    private final Categorias categorias;

    ServicioPosts(Publicaciones posts, Categorias categorias) {
        this.posts = posts;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    List<PostVista> listar(String titulo) {
        return posts.findByTituloContainingIgnoreCaseOrderByCodigoAsc(titulo)
            .stream().map(this::vista).toList();
    }

    @Transactional(readOnly = true)
    PostVista obtener(String codigo) {
        if (codigo == null || !codigo.matches("[A-Z0-9]{4,12}")) {
            throw new ProblemaPost(BAD_REQUEST, "codigo", "Indica un código válido");
        }
        return vista(buscar(codigo));
    }

    @Transactional
    PostVista crear(DatosPost datos, String autor) {
        Publicacion nueva = new Publicacion();
        nueva.codigo = datos.codigo();
        nueva.autor = autor;
        llenar(nueva, datos);
        try {
            return vista(posts.saveAndFlush(nueva));
        } catch (DataIntegrityViolationException e) {
            throw new ProblemaPost(CONFLICT, "codigo", "Ya existe una publicación con ese código");
        }
    }

    @Transactional
    PostVista reemplazar(String codigo, DatosPost datos) {
        if (!codigo.equals(datos.codigo())) {
            throw new ProblemaPost(BAD_REQUEST, "codigo", "El código debe coincidir con el de la ruta");
        }
        Publicacion existente = buscar(codigo);
        llenar(existente, datos);
        return vista(existente);
    }

    private Publicacion buscar(String codigo) {
        return posts.findByCodigo(codigo)
            .orElseThrow(() -> new ProblemaPost(NOT_FOUND, "codigo", "Publicación inexistente"));
    }

    private void llenar(Publicacion post, DatosPost datos) {
        post.categoria = categorias.findById(datos.categoriaId())
            .orElseThrow(() -> new ProblemaPost(BAD_REQUEST, "categoriaId", "La categoría no existe"));
        post.titulo = datos.titulo().strip();
        post.mensaje = datos.mensaje().strip();
    }

    private PostVista vista(Publicacion post) {
        // Con el acceso por campo, el getter también funciona si la relación es un proxy JPA.
        return new PostVista(post.codigo, post.titulo, post.mensaje, post.autor,
            post.categoria.getNombre());
    }
}
