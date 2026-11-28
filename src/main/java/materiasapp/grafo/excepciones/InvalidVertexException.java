package materiasapp.grafo.excepciones;

public class InvalidVertexException extends RuntimeException {
    public InvalidVertexException(String mensaje) {
        super(mensaje);
    }
}
