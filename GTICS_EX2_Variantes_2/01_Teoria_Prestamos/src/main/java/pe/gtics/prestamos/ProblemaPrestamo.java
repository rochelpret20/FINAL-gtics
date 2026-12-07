package pe.gtics.prestamos;

import org.springframework.http.HttpStatus;

class ProblemaPrestamo extends RuntimeException {
    final HttpStatus estado;
    final String campo;

    ProblemaPrestamo(HttpStatus estado, String campo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.campo = campo;
    }
}
