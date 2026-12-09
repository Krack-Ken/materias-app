package modelo.graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import modelo.materia.Estado;
import modelo.materia.Materia;

public class EdgeTest {

    // Vértice suelto, sin grafo: Edge solo necesita que existan sus extremos
    private static Vertex vertice(String codigo) {
        return new Vertex(new Materia(codigo, "materia " + codigo, Estado.BLOQUEADA, 1, 1));
    }

    @Test
    void constructorValidoGuardaSusDatos() {
        Vertex o = vertice("MAT1");
        Vertex d = vertice("MAT2");

        Edge edge = new Edge(Estado.APROBADA, o, d);

        assertEquals(Estado.APROBADA, edge.element());
        assertSame(o, edge.getVerticeO());
        assertSame(d, edge.getVerticeD());
    }

    @Test
    void constructorRechazaEstadosInvalidos() {
        Vertex o = vertice("MAT1");
        Vertex d = vertice("MAT2");

        assertThrows(IllegalArgumentException.class, () -> new Edge(null, o, d));
        assertThrows(IllegalArgumentException.class, () -> new Edge(Estado.BLOQUEADA, o, d));
        assertThrows(IllegalArgumentException.class, () -> new Edge(Estado.HABILITADA, o, d));
        assertThrows(IllegalArgumentException.class, () -> new Edge(Estado.EN_CURSO, o, d));
    }

    @Test
    void constructorAceptaCursadaYAprobada() {
        Vertex o = vertice("MAT1");
        Vertex d = vertice("MAT2");

        assertDoesNotThrow(() -> new Edge(Estado.CURSADA, o, d));
        assertDoesNotThrow(() -> new Edge(Estado.APROBADA, o, d));
    }

    @Test
    void constructorConVerticeNuloLanzaExcepcion() {
        Vertex v = vertice("MAT1");

        assertThrows(IllegalArgumentException.class, () -> new Edge(Estado.APROBADA, null, v));
        assertThrows(IllegalArgumentException.class, () -> new Edge(Estado.APROBADA, v, null));
    }

    @Test
    void setElementValidoReemplazaLaCondicion() {
        Edge edge = new Edge(Estado.APROBADA, vertice("MAT1"), vertice("MAT2"));

        edge.setElement(Estado.CURSADA);

        assertEquals(Estado.CURSADA, edge.element());
    }

    @Test
    void setElementInvalidoNoPisaElValorAnterior() {
        Edge edge = new Edge(Estado.APROBADA, vertice("MAT1"), vertice("MAT2"));

        assertThrows(IllegalArgumentException.class, () -> edge.setElement(null));
        assertThrows(IllegalArgumentException.class, () -> edge.setElement(Estado.HABILITADA));

        assertEquals(Estado.APROBADA, edge.element());
    }

    @Test
    void setVerticeONuloLanzaExcepcionYConservaElAnterior() {
        Vertex o = vertice("MAT1");
        Edge edge = new Edge(Estado.APROBADA, o, vertice("MAT2"));

        assertThrows(IllegalArgumentException.class, () -> edge.setVerticeO(null));

        assertSame(o, edge.getVerticeO());
    }

    @Test
    void setVerticeDNuloLanzaExcepcionYConservaElAnterior() {
        Vertex d = vertice("MAT2");
        Edge edge = new Edge(Estado.APROBADA, vertice("MAT1"), d);

        assertThrows(IllegalArgumentException.class, () -> edge.setVerticeD(null));

        assertSame(d, edge.getVerticeD());
    }

    @Test
    void settersDeVerticeReemplazanElExtremo() {
        Edge edge = new Edge(Estado.APROBADA, vertice("MAT1"), vertice("MAT2"));
        Vertex nuevoO = vertice("MAT3");
        Vertex nuevoD = vertice("MAT4");

        edge.setVerticeO(nuevoO);
        edge.setVerticeD(nuevoD);

        assertSame(nuevoO, edge.getVerticeO());
        assertSame(nuevoD, edge.getVerticeD());
    }
}