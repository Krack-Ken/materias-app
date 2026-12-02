package materiasapp.grafo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import materiasapp.materia.Estado;
import materiasapp.materia.Materia;
import materiasapp.grafo.impl.Vertice;

public class VerticeTest {

    private static Materia materia(String codigo) {
        return new Materia(codigo, "materia " + codigo, Estado.BLOQUEADA, 1, 1);
    }

    @Test
    void constructorGuardaLaMateriaYArrancaSinArcos() {
        Materia m = materia("MAT1");

        Vertice v = new Vertice(m);

        assertSame(m, v.element());
        assertNotNull(v.getArcosI());
        assertNotNull(v.getArcosS());
        assertTrue(v.getArcosI().isEmpty());
        assertTrue(v.getArcosS().isEmpty());
    }

    @Test
    void constructorConMateriaNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Vertice(null));
    }

    @Test
    void setElementReemplazaLaMateria() {
        Vertice v = new Vertice(materia("MAT1"));
        Materia nueva = materia("MAT2");

        v.setElement(nueva);

        assertSame(nueva, v.element());
    }

    @Test
    void setElementNuloLanzaExcepcionYConservaLaMateria() {
        Materia original = materia("MAT1");
        Vertice v = new Vertice(original);

        assertThrows(IllegalArgumentException.class, () -> v.setElement(null));

        assertSame(original, v.element());
    }

    @Test
    void losConjuntosDeArcosEntrantesYSalientesSonDistintos() {
        Vertice v = new Vertice(materia("MAT1"));

        assertNotSame(v.getArcosI(), v.getArcosS());
    }
}