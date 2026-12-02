package materiasapp.grafo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import materiasapp.materia.Estado;
import materiasapp.materia.Materia;
import materiasapp.grafo.impl.Vertice;
import materiasapp.grafo.impl.Arco;


public class ArcoTest {

    // Vértice suelto, sin grafo: Arco solo necesita que existan sus extremos
    private static Vertex vertice(String codigo) {
        return new Vertice(new Materia(codigo, "materia " + codigo, Estado.BLOQUEADA, 1, 1));
    }

    @Test
    void constructorValidoGuardaSusDatos() {
        Vertex o = vertice("MAT1");
        Vertex d = vertice("MAT2");

        Arco arco = new Arco(Estado.APROBADA, o, d);

        assertEquals(Estado.APROBADA, arco.element());
        assertSame(o, arco.getVerticeO());
        assertSame(d, arco.getVerticeD());
    }

    @Test
    void constructorRechazaEstadosInvalidos() {
        Vertex o = vertice("MAT1");
        Vertex d = vertice("MAT2");

        assertThrows(IllegalArgumentException.class, () -> new Arco(null, o, d));
        assertThrows(IllegalArgumentException.class, () -> new Arco(Estado.BLOQUEADA, o, d));
        assertThrows(IllegalArgumentException.class, () -> new Arco(Estado.HABILITADA, o, d));
        assertThrows(IllegalArgumentException.class, () -> new Arco(Estado.EN_CURSO, o, d));
    }

    @Test
    void constructorAceptaCursadaYAprobada() {
        Vertex o = vertice("MAT1");
        Vertex d = vertice("MAT2");

        assertDoesNotThrow(() -> new Arco(Estado.CURSADA, o, d));
        assertDoesNotThrow(() -> new Arco(Estado.APROBADA, o, d));
    }

    @Test
    void constructorConVerticeNuloLanzaExcepcion() {
        Vertex v = vertice("MAT1");

        assertThrows(IllegalArgumentException.class, () -> new Arco(Estado.APROBADA, null, v));
        assertThrows(IllegalArgumentException.class, () -> new Arco(Estado.APROBADA, v, null));
    }

    @Test
    void setElementValidoReemplazaLaCondicion() {
        Arco arco = new Arco(Estado.APROBADA, vertice("MAT1"), vertice("MAT2"));

        arco.setElement(Estado.CURSADA);

        assertEquals(Estado.CURSADA, arco.element());
    }

    @Test
    void setElementInvalidoNoPisaElValorAnterior() {
        Arco arco = new Arco(Estado.APROBADA, vertice("MAT1"), vertice("MAT2"));

        assertThrows(IllegalArgumentException.class, () -> arco.setElement(null));
        assertThrows(IllegalArgumentException.class, () -> arco.setElement(Estado.HABILITADA));

        assertEquals(Estado.APROBADA, arco.element());
    }

    @Test
    void setVerticeONuloLanzaExcepcionYConservaElAnterior() {
        Vertex o = vertice("MAT1");
        Arco arco = new Arco(Estado.APROBADA, o, vertice("MAT2"));

        assertThrows(IllegalArgumentException.class, () -> arco.setVerticeO(null));

        assertSame(o, arco.getVerticeO());
    }

    @Test
    void setVerticeDNuloLanzaExcepcionYConservaElAnterior() {
        Vertex d = vertice("MAT2");
        Arco arco = new Arco(Estado.APROBADA, vertice("MAT1"), d);

        assertThrows(IllegalArgumentException.class, () -> arco.setVerticeD(null));

        assertSame(d, arco.getVerticeD());
    }

    @Test
    void settersDeVerticeReemplazanElExtremo() {
        Arco arco = new Arco(Estado.APROBADA, vertice("MAT1"), vertice("MAT2"));
        Vertex nuevoO = vertice("MAT3");
        Vertex nuevoD = vertice("MAT4");

        arco.setVerticeO(nuevoO);
        arco.setVerticeD(nuevoD);

        assertSame(nuevoO, arco.getVerticeO());
        assertSame(nuevoD, arco.getVerticeD());
    }
}