package aplicacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import modelo.graph.exceptions.EdgeNotFoundException;
import modelo.graph.exceptions.VertexNotFoundException;
import modelo.materia.Estado;
import modelo.materia.Materia;

public class PlanDeEstudioTest {

    private PlanDeEstudio plan;

    @BeforeEach
    void preparar() {
        plan = new PlanDeEstudio();
    }

    // ==================== Auxiliares ====================

    // Agrega materias sin estado (quedan HABILITADA) y con nombre "materia <código>", así nunca se repite
    private void agregar(String... codigos) {
        for (String codigo : codigos) {
            plan.agregarMateria(codigo, "materia " + codigo, null, 1, 1);
        }
    }

    private Estado estado(String codigo) {
        return plan.obtenerMateria(codigo).getEstado();
    }

    // MAT1 -> MAT2 -> MAT3: cada correlatividad exige APROBADA y las tres materias quedan aprobadas
    private void cadenaAprobada() {
        agregar("MAT1", "MAT2", "MAT3");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        plan.agregarCorrelatividad("MAT2", "MAT3", Estado.APROBADA);
        plan.cambiarEstado("MAT1", Estado.APROBADA);
        plan.cambiarEstado("MAT2", Estado.APROBADA);
        plan.cambiarEstado("MAT3", Estado.APROBADA);
    }

    // ==================== materias y obtenerMateria ====================

    @Test
    void materiasDevuelveUnConjuntoVacioSiNoHayMaterias() {
        assertTrue(plan.materias().isEmpty());
    }

    @Test
    void materiasDevuelveTodasLasMaterias() {
        agregar("MAT1", "MAT2", "MAT3");

        assertEquals(3, plan.materias().size());
        assertTrue(plan.materias().contains(plan.obtenerMateria("MAT1")));
        assertTrue(plan.materias().contains(plan.obtenerMateria("MAT2")));
        assertTrue(plan.materias().contains(plan.obtenerMateria("MAT3")));
    }

    @Test
    void materiasDevuelveUnConjuntoNuevoQueNoAfectaAlPlan() {
        agregar("MAT1", "MAT2");

        plan.materias().clear();

        assertEquals(2, plan.materias().size());
    }

    @Test
    void obtenerMateriaAceptaElCodigoEnCualquierForma() {
        agregar("MAT1");
        assertSame(plan.obtenerMateria("MAT1"), plan.obtenerMateria(" mat 1 "));
    }

    @Test
    void obtenerMateriaInexistenteLanzaExcepcion() {
        assertThrows(VertexNotFoundException.class, () -> plan.obtenerMateria("MAT99"));
    }

    // ==================== agregarMateria ====================

    @Test
    void agregarMateriaGuardaLosDatosNormalizados() {
        plan.agregarMateria(" mat 1 ", "  Análisis   Matemático ", Estado.CURSADA, 2, 1);

        Materia m = plan.obtenerMateria("MAT1");
        assertEquals("MAT1", m.getCodigo());
        assertEquals("ANÁLISIS MATEMÁTICO", m.getNombre());
        assertEquals(Estado.CURSADA, m.getEstado());
        assertEquals(2, m.getAnio());
        assertEquals(1, m.getCuatrimestre());
    }

    @Test
    void agregarMateriaSinEstadoQuedaHabilitada() {
        plan.agregarMateria("MAT1", "materia 1", null, null, null);
        assertEquals(Estado.HABILITADA, estado("MAT1"));
    }

    @Test
    void agregarMateriaConservaElEstadoQueEligioElUsuario() {
        plan.agregarMateria("MAT1", "materia 1", Estado.APROBADA, 1, 1);
        plan.agregarMateria("MAT2", "materia 2", Estado.CURSADA, 1, 1);
        plan.agregarMateria("MAT3", "materia 3", Estado.EN_CURSO, 1, 1);

        assertEquals(Estado.APROBADA, estado("MAT1"));
        assertEquals(Estado.CURSADA, estado("MAT2"));
        assertEquals(Estado.EN_CURSO, estado("MAT3"));
    }

    @Test
    void agregarMateriaRechazaLosEstadosQueSoloCalculaElPrograma() {
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT1", "materia 1", Estado.BLOQUEADA, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT1", "materia 1", Estado.HABILITADA, 1, 1));
    }

    @Test
    void agregarMateriaRechazadaNoDejaNadaAMedias() {
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT1", "materia 1", Estado.BLOQUEADA, 1, 1));

        // Si el intento fallido hubiera insertado algo, el código estaría ocupado
        assertDoesNotThrow(() -> plan.agregarMateria("MAT1", "materia 1", null, 1, 1));
    }

    @Test
    void agregarMateriaConCodigoRepetidoLanzaExcepcion() {
        agregar("MAT1");

        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT1", "otro nombre", null, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("mat 1", "otro nombre", null, 1, 1)); // mismo código, otra forma
    }

    @Test
    void agregarMateriaConNombreRepetidoLanzaExcepcion() {
        agregar("MAT1");

        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT9", "MATERIA   mat1", null, 1, 1));
    }

    @Test
    void agregarMateriaConDatosInvalidosLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria(null, "materia 1", null, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("   ", "materia 1", null, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT1", null, null, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT1", "materia 1", null, 0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarMateria("MAT1", "materia 1", null, 1, 0));
    }

    // ==================== modificarMateria ====================

    @Test
    void modificarMateriaCambiaLosDatosYConservaElEstado() {
        plan.agregarMateria("MAT1", "materia 1", Estado.APROBADA, 1, 1);

        plan.modificarMateria("MAT1", "MAT9", "Nombre nuevo", 2, 3);

        Materia m = plan.obtenerMateria("MAT9");
        assertEquals("NOMBRE NUEVO", m.getNombre());
        assertEquals(Estado.APROBADA, m.getEstado());
        assertEquals(2, m.getAnio());
        assertEquals(3, m.getCuatrimestre());
        assertThrows(VertexNotFoundException.class, () -> plan.obtenerMateria("MAT1")); // el código viejo ya no existe
    }

    @Test
    void modificarMateriaPuedeQuitarElAnioYElCuatrimestre() {
        agregar("MAT1");

        plan.modificarMateria("MAT1", "MAT1", "materia 1", null, null);

        assertNull(plan.obtenerMateria("MAT1").getAnio());
        assertNull(plan.obtenerMateria("MAT1").getCuatrimestre());
    }

    @Test
    void modificarMateriaConservaSusCorrelativas() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        plan.modificarMateria("MAT2", "MAT9", "nombre nuevo", 1, 1);

        assertEquals(Estado.BLOQUEADA, estado("MAT9"));
        assertDoesNotThrow(() -> plan.eliminarCorrelatividad("MAT1", "MAT9")); // la correlatividad seguía ahí
    }

    @Test
    void modificarMateriaConCodigoDeOtraLanzaExcepcion() {
        agregar("MAT1", "MAT2");

        assertThrows(IllegalArgumentException.class,
                () -> plan.modificarMateria("MAT1", "MAT2", "nombre nuevo", 1, 1));
        assertEquals("MAT1", plan.obtenerMateria("MAT1").getCodigo()); // no se modificó
    }

    @Test
    void modificarMateriaConNombreDeOtraLanzaExcepcion() {
        agregar("MAT1", "MAT2");

        assertThrows(IllegalArgumentException.class,
                () -> plan.modificarMateria("MAT1", "MAT1", "materia mat2", 1, 1));
        assertEquals("MATERIA MAT1", plan.obtenerMateria("MAT1").getNombre()); // no se modificó
    }

    @Test
    void modificarMateriaConDatosInvalidosLanzaExcepcionYNoCambiaNada() {
        agregar("MAT1");

        assertThrows(IllegalArgumentException.class,
                () -> plan.modificarMateria("MAT1", "MAT1", null, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> plan.modificarMateria("MAT1", "MAT1", "nombre nuevo", 11, 1));

        assertEquals("MATERIA MAT1", plan.obtenerMateria("MAT1").getNombre());
    }

    @Test
    void modificarMateriaInexistenteLanzaExcepcion() {
        assertThrows(VertexNotFoundException.class,
                () -> plan.modificarMateria("MAT99", "MAT1", "nombre", 1, 1));
    }

    // ==================== agregarCorrelatividad: validaciones ====================

    @Test
    void agregarCorrelatividadValidaNoLanzaExcepcion() {
        agregar("MAT1", "MAT2", "MAT3");

        assertDoesNotThrow(() -> plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA));
        assertDoesNotThrow(() -> plan.agregarCorrelatividad("MAT2", "MAT3", Estado.CURSADA));
    }

    @Test
    void agregarCorrelatividadAceptaLosCodigosEnCualquierForma() {
        agregar("MAT1", "MAT2");
        assertDoesNotThrow(() -> plan.agregarCorrelatividad(" mat 1 ", "mat2", Estado.APROBADA));
    }

    @Test
    void agregarCorrelatividadConMateriaInexistenteLanzaExcepcion() {
        agregar("MAT1", "MAT2");

        assertThrows(VertexNotFoundException.class,
                () -> plan.agregarCorrelatividad("MAT99", "MAT2", Estado.APROBADA));
        assertThrows(VertexNotFoundException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT99", Estado.APROBADA));
    }

    @Test
    void agregarCorrelatividadFallidaNoDejaNadaAMedias() {
        agregar("MAT1");
        assertThrows(VertexNotFoundException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT9", Estado.APROBADA));

        // Creada la materia que faltaba, la misma correlatividad tiene que poder agregarse
        // (si el intento fallido hubiera dejado algo, saltaría un duplicado)
        agregar("MAT9");
        assertDoesNotThrow(() -> plan.agregarCorrelatividad("MAT1", "MAT9", Estado.APROBADA));
    }

    @Test
    void agregarCorrelatividadDuplicadaLanzaExcepcion() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT2", Estado.CURSADA));
    }

    @Test
    void agregarCorrelatividadDeUnaMateriaConsigoMismaLanzaExcepcion() {
        agregar("MAT1");
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT1", Estado.APROBADA));
    }

    @Test
    void agregarCorrelatividadQueCierraUnCicloLanzaExcepcion() {
        agregar("MAT1", "MAT2", "MAT3");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        plan.agregarCorrelatividad("MAT2", "MAT3", Estado.APROBADA);

        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT2", "MAT1", Estado.APROBADA)); // ciclo directo
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT3", "MAT1", Estado.APROBADA)); // ciclo indirecto
    }

    @Test
    void agregarCorrelatividadConRequisitoInvalidoLanzaExcepcion() {
        agregar("MAT1", "MAT2");

        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT2", null));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT2", Estado.BLOQUEADA));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT2", Estado.HABILITADA));
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarCorrelatividad("MAT1", "MAT2", Estado.EN_CURSO));
    }

    // ==================== agregarCorrelatividad: estados ====================

    @Test
    void agregarCorrelatividadSinCumplirBloqueaALaHija() {
        agregar("MAT1", "MAT2");

        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        assertEquals(Estado.HABILITADA, estado("MAT1"));
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void agregarCorrelatividadYaCumplidaNoBloqueaALaHija() {
        plan.agregarMateria("MAT1", "materia 1", Estado.APROBADA, 1, 1);
        agregar("MAT2");

        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        assertEquals(Estado.HABILITADA, estado("MAT2"));
    }

    @Test
    void unRequisitoCursadaLoCumpleUnaMateriaCursadaOAprobadaPeroNoUnaEnCurso() {
        plan.agregarMateria("MAT1", "materia 1", Estado.CURSADA, 1, 1);
        plan.agregarMateria("MAT2", "materia 2", Estado.APROBADA, 1, 1);
        plan.agregarMateria("MAT3", "materia 3", Estado.EN_CURSO, 1, 1);
        agregar("MAT4", "MAT5", "MAT6");

        plan.agregarCorrelatividad("MAT1", "MAT4", Estado.CURSADA);
        plan.agregarCorrelatividad("MAT2", "MAT5", Estado.CURSADA);
        plan.agregarCorrelatividad("MAT3", "MAT6", Estado.CURSADA);

        assertEquals(Estado.HABILITADA, estado("MAT4"));
        assertEquals(Estado.HABILITADA, estado("MAT5"));
        assertEquals(Estado.BLOQUEADA, estado("MAT6"));
    }

    @Test
    void agregarCorrelatividadBloqueaEnCascadaALasQueDependenDeLaHija() {
        agregar("MAT1");
        plan.agregarMateria("MAT2", "materia 2", Estado.APROBADA, 1, 1);
        plan.agregarMateria("MAT3", "materia 3", Estado.APROBADA, 1, 1);
        plan.agregarCorrelatividad("MAT2", "MAT3", Estado.APROBADA);
        assertEquals(Estado.APROBADA, estado("MAT3")); // MAT2 aprobada cumple: no se bloquea

        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA); // MAT1 no está aprobada

        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
        assertEquals(Estado.BLOQUEADA, estado("MAT3")); // no es vecina de MAT1, pero se bloquea igual
    }

    // ==================== eliminarCorrelatividad ====================

    @Test
    void eliminarCorrelatividadHabilitaALaHija() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));

        plan.eliminarCorrelatividad("MAT1", "MAT2");

        assertEquals(Estado.HABILITADA, estado("MAT2"));
    }

    @Test
    void eliminarUnaCorrelatividadNoHabilitaSiQuedanOtrasPendientes() {
        agregar("MAT1", "MAT2", "MAT3");
        plan.agregarCorrelatividad("MAT1", "MAT3", Estado.APROBADA);
        plan.agregarCorrelatividad("MAT2", "MAT3", Estado.APROBADA);

        plan.eliminarCorrelatividad("MAT1", "MAT3");

        assertEquals(Estado.BLOQUEADA, estado("MAT3")); // todavía falta MAT2
    }

    @Test
    void eliminarCorrelatividadLiberaLaCorrelatividad() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        plan.eliminarCorrelatividad("MAT1", "MAT2");

        assertDoesNotThrow(() -> plan.agregarCorrelatividad("MAT1", "MAT2", Estado.CURSADA));
    }

    @Test
    void eliminarCorrelatividadInexistenteLanzaExcepcion() {
        agregar("MAT1", "MAT2");
        assertThrows(EdgeNotFoundException.class,
                () -> plan.eliminarCorrelatividad("MAT1", "MAT2"));
    }

    @Test
    void eliminarCorrelatividadRespetaLaDireccion() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        assertThrows(EdgeNotFoundException.class,
                () -> plan.eliminarCorrelatividad("MAT2", "MAT1"));
    }

    @Test
    void eliminarCorrelatividadConMateriaInexistenteLanzaExcepcion() {
        agregar("MAT1");
        assertThrows(VertexNotFoundException.class,
                () -> plan.eliminarCorrelatividad("MAT1", "MAT99"));
        assertThrows(VertexNotFoundException.class,
                () -> plan.eliminarCorrelatividad("MAT99", "MAT1"));
    }

    // ==================== modificarRequisito ====================

    @Test
    void modificarRequisitoMasExigenteBloqueaALaHija() {
        plan.agregarMateria("MAT1", "materia 1", Estado.CURSADA, 1, 1);
        agregar("MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.CURSADA);
        assertEquals(Estado.HABILITADA, estado("MAT2"));

        plan.modificarRequisito("MAT1", "MAT2", Estado.APROBADA);

        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void modificarRequisitoMasSuaveHabilitaALaHija() {
        plan.agregarMateria("MAT1", "materia 1", Estado.CURSADA, 1, 1);
        agregar("MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));

        plan.modificarRequisito("MAT1", "MAT2", Estado.CURSADA);

        assertEquals(Estado.HABILITADA, estado("MAT2"));
    }

    @Test
    void modificarRequisitoInvalidoLanzaExcepcionYNoCambiaNada() {
        plan.agregarMateria("MAT1", "materia 1", Estado.CURSADA, 1, 1);
        agregar("MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.CURSADA);

        assertThrows(IllegalArgumentException.class,
                () -> plan.modificarRequisito("MAT1", "MAT2", null));
        assertThrows(IllegalArgumentException.class,
                () -> plan.modificarRequisito("MAT1", "MAT2", Estado.HABILITADA));

        assertEquals(Estado.HABILITADA, estado("MAT2")); // el requisito sigue siendo CURSADA
    }

    @Test
    void modificarRequisitoDeUnaCorrelatividadInexistenteLanzaExcepcion() {
        agregar("MAT1", "MAT2");
        assertThrows(EdgeNotFoundException.class,
                () -> plan.modificarRequisito("MAT1", "MAT2", Estado.CURSADA));
    }

    @Test
    void modificarRequisitoConMateriaInexistenteLanzaExcepcion() {
        agregar("MAT1");
        assertThrows(VertexNotFoundException.class,
                () -> plan.modificarRequisito("MAT1", "MAT99", Estado.CURSADA));
    }

    // ==================== eliminarMateria ====================

    @Test
    void eliminarMateriaLaSacaDelPlan() {
        agregar("MAT1", "MAT2");

        plan.eliminarMateria("MAT1");

        assertThrows(VertexNotFoundException.class, () -> plan.obtenerMateria("MAT1"));
        assertEquals(1, plan.materias().size());
    }

    @Test
    void eliminarMateriaLiberaSuCodigoYSuNombre() {
        agregar("MAT1");

        plan.eliminarMateria("MAT1");

        assertDoesNotThrow(() -> agregar("MAT1"));
    }

    @Test
    void eliminarMateriaEliminaTodasSusCorrelatividades() {
        agregar("MAT1", "MAT2", "MAT3");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        plan.agregarCorrelatividad("MAT2", "MAT3", Estado.APROBADA);

        plan.eliminarMateria("MAT2");
        agregar("MAT2"); // vuelve a existir, pero sin ninguna correlatividad

        assertThrows(EdgeNotFoundException.class, () -> plan.eliminarCorrelatividad("MAT1", "MAT2"));
        assertThrows(EdgeNotFoundException.class, () -> plan.eliminarCorrelatividad("MAT2", "MAT3"));
    }

    @Test
    void eliminarMateriaHabilitaALasQueDesbloqueaba() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));

        plan.eliminarMateria("MAT1");

        assertEquals(Estado.HABILITADA, estado("MAT2"));
    }

    @Test
    void eliminarMateriaInexistenteLanzaExcepcion() {
        assertThrows(VertexNotFoundException.class, () -> plan.eliminarMateria("MAT99"));
    }

    // ==================== cambiarEstado ====================

    @Test
    void cambiarEstadoMarcaLaMateria() {
        agregar("MAT1");

        plan.cambiarEstado("MAT1", Estado.CURSADA);
        assertEquals(Estado.CURSADA, estado("MAT1"));

        plan.cambiarEstado("MAT1", Estado.APROBADA);
        assertEquals(Estado.APROBADA, estado("MAT1"));

        plan.cambiarEstado("MAT1", Estado.EN_CURSO);
        assertEquals(Estado.EN_CURSO, estado("MAT1"));
    }

    @Test
    void cambiarEstadoAprobadaHabilitaALasQueDependenDeEllaConRequisitoAprobada() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        plan.cambiarEstado("MAT1", Estado.APROBADA);

        assertEquals(Estado.HABILITADA, estado("MAT2"));
    }

    @Test
    void cambiarEstadoCursadaNoHabilitaUnaCorrelatividadQueExigeAprobada() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        plan.cambiarEstado("MAT1", Estado.CURSADA);

        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void cambiarEstadoCursadaHabilitaUnaCorrelatividadQueExigeCursada() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.CURSADA);
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));

        plan.cambiarEstado("MAT1", Estado.CURSADA);

        assertEquals(Estado.HABILITADA, estado("MAT2"));
    }

    @Test
    void cambiarEstadoEnCursoNoHabilitaANadie() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.CURSADA);

        plan.cambiarEstado("MAT1", Estado.EN_CURSO);

        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void cambiarEstadoDeUnaMateriaConCorrelativasPendientesLanzaExcepcion() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        assertThrows(IllegalArgumentException.class,
                () -> plan.cambiarEstado("MAT2", Estado.APROBADA));

        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void cambiarEstadoRechazaLosEstadosQueSoloCalculaElPrograma() {
        agregar("MAT1");
        plan.cambiarEstado("MAT1", Estado.CURSADA);

        assertThrows(IllegalArgumentException.class,
                () -> plan.cambiarEstado("MAT1", Estado.BLOQUEADA));
        assertThrows(IllegalArgumentException.class,
                () -> plan.cambiarEstado("MAT1", Estado.HABILITADA));

        assertEquals(Estado.CURSADA, estado("MAT1"));
    }

    @Test
    void cambiarEstadoAlQueYaTieneNoHaceNada() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        assertDoesNotThrow(() -> plan.cambiarEstado("MAT1", Estado.HABILITADA));
        assertDoesNotThrow(() -> plan.cambiarEstado("MAT2", Estado.BLOQUEADA));

        assertEquals(Estado.HABILITADA, estado("MAT1"));
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void bajarElEstadoDeUnaMateriaBloqueaEnCascadaALasQueDependen() {
        cadenaAprobada();

        plan.cambiarEstado("MAT1", Estado.CURSADA); // las otras exigen que MAT1 esté aprobada

        assertEquals(Estado.CURSADA, estado("MAT1"));
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
        assertEquals(Estado.BLOQUEADA, estado("MAT3")); // no depende de MAT1 directamente
    }

    @Test
    void lasMarcasPerdidasEnUnaCascadaNoSeRecuperanSolas() {
        cadenaAprobada();
        plan.cambiarEstado("MAT1", Estado.CURSADA);

        plan.cambiarEstado("MAT1", Estado.APROBADA);

        assertEquals(Estado.APROBADA, estado("MAT1"));
        assertEquals(Estado.HABILITADA, estado("MAT2")); // vuelve a poder cursarse, pero ya no está aprobada
        assertEquals(Estado.BLOQUEADA, estado("MAT3")); // MAT2 todavía no está aprobada
    }

    @Test
    void cambiarEstadoNuloQuitaLaMarcaYDejaLaMateriaHabilitada() {
        agregar("MAT1");
        plan.cambiarEstado("MAT1", Estado.APROBADA);

        plan.cambiarEstado("MAT1", null);

        assertEquals(Estado.HABILITADA, estado("MAT1"));
    }

    @Test
    void cambiarEstadoNuloBloqueaALasQueDependianDeLaMarca() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        plan.cambiarEstado("MAT1", Estado.APROBADA);
        plan.cambiarEstado("MAT2", Estado.CURSADA);

        plan.cambiarEstado("MAT1", null);

        assertEquals(Estado.HABILITADA, estado("MAT1"));
        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void cambiarEstadoNuloEnUnaMateriaBloqueadaLaDejaBloqueada() {
        agregar("MAT1", "MAT2");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);

        plan.cambiarEstado("MAT2", null);

        assertEquals(Estado.BLOQUEADA, estado("MAT2"));
    }

    @Test
    void cambiarEstadoDeUnaMateriaInexistenteLanzaExcepcion() {
        assertThrows(VertexNotFoundException.class,
                () -> plan.cambiarEstado("MAT99", Estado.APROBADA));
    }

    // ==================== Varias correlativas ====================

    @Test
    void unaMateriaConVariasCorrelativasSoloSeHabilitaCuandoSeCumplenTodas() {
        agregar("MAT1", "MAT2", "MAT3", "MAT4");
        plan.agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA);
        plan.agregarCorrelatividad("MAT1", "MAT3", Estado.APROBADA);
        plan.agregarCorrelatividad("MAT2", "MAT4", Estado.APROBADA);
        plan.agregarCorrelatividad("MAT3", "MAT4", Estado.APROBADA);

        plan.cambiarEstado("MAT1", Estado.APROBADA);
        assertEquals(Estado.HABILITADA, estado("MAT2"));
        assertEquals(Estado.HABILITADA, estado("MAT3"));
        assertEquals(Estado.BLOQUEADA, estado("MAT4"));

        plan.cambiarEstado("MAT2", Estado.APROBADA);
        assertEquals(Estado.BLOQUEADA, estado("MAT4")); // falta MAT3

        plan.cambiarEstado("MAT3", Estado.APROBADA);
        assertEquals(Estado.HABILITADA, estado("MAT4"));
    }
}