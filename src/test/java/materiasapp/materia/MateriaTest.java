package materiasapp.materia;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MateriaTest {

    // Crea una materia válida para que cada test solo cambie el dato que le interesa
    private static Materia materia(String codigo, String nombre, Estado estado, Integer anio, Integer cuatrimestre) {
        return new Materia(codigo, nombre, estado, anio, cuatrimestre);
    }

    // ---------- Normalización ----------

    @Test
    void codigoSeNormalizaSinEspaciosYEnMayusculas() {
        Materia m = materia(" mat 1 ", "Análisis", Estado.BLOQUEADA, null, null);
        assertEquals("MAT1", m.getCodigo());
    }

    @Test
    void nombreSeNormalizaRecortadoYEnMinusculas() {
        Materia m = materia("MAT1", " Análisis Matemático 1 ", Estado.BLOQUEADA, null, null);
        assertEquals("análisis matemático 1", m.getNombre());
    }

    // ---------- Código y nombre inválidos ----------

    @Test
    void codigoNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia(null, "Análisis", Estado.BLOQUEADA, null, null));
    }

    @Test
    void codigoEnBlancoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("   ", "Análisis", Estado.BLOQUEADA, null, null));
    }

    @Test
    void nombreNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", null, Estado.BLOQUEADA, null, null));
    }

    @Test
    void nombreEnBlancoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "   ", Estado.BLOQUEADA, null, null));
    }

    // ---------- Estado ----------

    @Test
    void estadoNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", null, null, null));
    }

    // ---------- Rango del año (1 a 10, o nulo) ----------

    @Test
    void anioMenorAUnoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 0, null));
    }

    @Test
    void anioMayorADiezLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 11, null));
    }

    @Test
    void anioEnLosLimitesYNuloSeAcepta() {
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 1, null));
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, 10, null));
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, null));
    }

    @Test
    void setAnioTambienValidaElRango() {
        Materia m = materia("MAT1", "Análisis", Estado.BLOQUEADA, 1, null);
        assertThrows(IllegalArgumentException.class, () -> m.setAnio(0));
        assertEquals(1, m.getAnio()); // el valor inválido no pisó al válido
    }

    // ---------- Rango del cuatrimestre (mínimo 1, o nulo) ----------

    @Test
    void cuatrimestreMenorAUnoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, 0));
    }

    @Test
    void cuatrimestreUnoYNuloSeAceptan() {
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, 1));
        assertDoesNotThrow(() -> materia("MAT1", "Análisis", Estado.BLOQUEADA, null, null));
    }
    
    
}