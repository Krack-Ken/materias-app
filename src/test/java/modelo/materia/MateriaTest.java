package modelo.materia;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MateriaTest {

    // Materia válida: cada test pisa solo el dato que le interesa
    private static Materia materia(String codigo, String nombre, Estado estado, Integer anio, Integer cuatrimestre) {
        return new Materia(codigo, nombre, estado, anio, cuatrimestre);
    }

    // ---------- Constructor y getters ----------

    @Test
    void constructorGuardaLosDatos() {
        Materia m = materia("MAT1", "ANÁLISIS", Estado.APROBADA, 2, 1);

        assertEquals("MAT1", m.getCodigo());
        assertEquals("ANÁLISIS", m.getNombre());
        assertEquals(Estado.APROBADA, m.getEstado());
        assertEquals(2, m.getAnio());
        assertEquals(1, m.getCuatrimestre());
    }

    // ---------- Normalización ----------

    @Test
    void codigoSeNormalizaSinEspaciosYEnMayusculas() {
        Materia m = materia(" mat 1 ", "Análisis", Estado.BLOQUEADA, null, null);
        assertEquals("MAT1", m.getCodigo());
    }

    @Test
    void nombreSeNormalizaRecortadoConEspaciosSimplesYEnMayusculas() {
        Materia m = materia("MAT1", "  Análisis    Matemático  1 ", Estado.BLOQUEADA, null, null);
        assertEquals("ANÁLISIS MATEMÁTICO 1", m.getNombre()); // las tildes se conservan
    }

    // ---------- Código y nombre inválidos ----------

    @Test
    void codigoNuloOEnBlancoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia(null, "Análisis", Estado.BLOQUEADA, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> materia("   ", "Análisis", Estado.BLOQUEADA, null, null));
    }

    @Test
    void nombreNuloOEnBlancoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", null, Estado.BLOQUEADA, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "   ", Estado.BLOQUEADA, null, null));
    }

    // ---------- Estado ----------

    @Test
    void estadoNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", null, null, null));
    }

    @Test
    void setEstadoCambiaElEstadoYNoToCaLoQueIdentificaALaMateria() {
        Materia m = materia("MAT1", "Análisis", Estado.HABILITADA, 1, 1);

        m.setEstado(Estado.CURSADA);

        assertEquals(Estado.CURSADA, m.getEstado());
        assertEquals("MAT1", m.getCodigo());
        assertEquals("ANÁLISIS", m.getNombre());
    }

    @Test
    void setEstadoNuloLanzaExcepcionYConservaElEstado() {
        Materia m = materia("MAT1", "Análisis", Estado.HABILITADA, 1, 1);

        assertThrows(IllegalArgumentException.class, () -> m.setEstado(null));

        assertEquals(Estado.HABILITADA, m.getEstado());
    }

    // ---------- Año (1 a 10, o nulo) ----------

    @Test
    void anioFueraDeRangoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 11, null));
    }

    @Test
    void anioEnLosLimitesYNuloSeAcepta() {
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 1, null));
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 10, null));
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, null));
    }

    // ---------- Cuatrimestre (mayor o igual a 1, sin tope, o nulo) ----------

    @Test
    void cuatrimestreMenorAUnoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, 0));
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, -1));
    }

    @Test
    void cuatrimestreSinTopeYNuloSeAceptan() {
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, 1));
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, 99));
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, null));
    }
}