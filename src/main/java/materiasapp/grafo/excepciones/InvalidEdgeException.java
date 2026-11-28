package materiasapp.grafo.excepciones;

public class InvalidEdgeException extends RuntimeException {
    public InvalidEdgeException(String mensaje) {
        super(mensaje);
    }
}

