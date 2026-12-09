package modelo.graph.exceptions;

public class InvalidVertexException extends RuntimeException {
    public InvalidVertexException(String mensaje) {
        super(mensaje);
    }
}
