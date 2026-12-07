package pe.gtics.mural;

import org.springframework.http.HttpStatus;

class ProblemaPost extends RuntimeException {
    final HttpStatus estado;
    final String campo;

    ProblemaPost(HttpStatus estado, String campo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.campo = campo;
    }
}
