package modelo.graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import modelo.materia.Estado;
import modelo.materia.Materia;

public class VertexTest {

    private static Materia materia(String codigo) {
        return new Materia(codigo, "materia " + codigo, Estado.BLOQUEADA, 1, 1);
    }

    @Test
    void constructorGuardaLaMateriaYArrancaSinArcos() {
        Materia m = materia("MAT1");

        Vertex v = new Vertex(m);

        assertSame(m, v.element());
        assertNotNull(v.getArcosI());
        assertNotNull(v.getArcosS());
        assertTrue(v.getArcosI().isEmpty());
        assertTrue(v.getArcosS().isEmpty());
    }

    @Test
    void constructorConMateriaNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Vertex(null));
    }

    @Test
    void setElementReemplazaLaMateria() {
        Vertex v = new Vertex(materia("MAT1"));
        Materia nueva = materia("MAT2");

        v.setElement(nueva);

        assertSame(nueva, v.element());
    }

    @Test
    void setElementNuloLanzaExcepcionYConservaLaMateria() {
        Materia original = materia("MAT1");
        Vertex v = new Vertex(original);

        assertThrows(IllegalArgumentException.class, () -> v.setElement(null));

        assertSame(original, v.element());
    }

    @Test
    void losConjuntosDeArcosEntrantesYSalientesSonDistintos() {
        Vertex v = new Vertex(materia("MAT1"));

        assertNotSame(v.getArcosI(), v.getArcosS());
    }
}