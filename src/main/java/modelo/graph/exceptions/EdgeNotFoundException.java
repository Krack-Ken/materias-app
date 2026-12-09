package modelo.graph.exceptions;

public class EdgeNotFoundException extends RuntimeException {
    public EdgeNotFoundException(String mensaje) {
        super(mensaje);
    }
}
