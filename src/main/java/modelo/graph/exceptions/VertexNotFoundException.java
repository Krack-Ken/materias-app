package modelo.graph.exceptions;

public class VertexNotFoundException extends RuntimeException {
    public VertexNotFoundException(String mensaje) {
        super(mensaje);
    }
    
}
