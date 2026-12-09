package modelo.graph.exceptions;

public class InvalidEdgeException extends RuntimeException {
    public InvalidEdgeException(String mensaje) {
        super(mensaje);
    }
}

