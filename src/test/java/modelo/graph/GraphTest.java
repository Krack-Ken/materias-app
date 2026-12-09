package modelo.graph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import modelo.graph.exceptions.*;
import modelo.materia.Estado;
import modelo.materia.Materia;

public class GraphTest {

    private Graph g;
    private Vertex a;
    private Vertex b;
    private Vertex c;

    // Materia válida que solo varía en el código; el nombre es "MATERIA <código>", así que nunca se repite
    private static Materia materia(String codigo) {
        return new Materia(codigo, "materia " + codigo, Estado.BLOQUEADA, 1, 1);
    }

    private static int contar(Iterable<?> coleccion) {
        int n = 0;
        for (Object o : coleccion) {
            n++;
        }
        return n;
    }

    // Busca por identidad (la misma instancia), igual que usa el grafo
    private static boolean contiene(Iterable<?> coleccion, Object buscado) {
        for (Object o : coleccion) {
            if (o == buscado) {
                return true;
            }
        }
        return false;
    }

    // Antes de cada test: un grafo nuevo con tres vértices sin arcos (MAT1, MAT2, MAT3)
    @BeforeEach
    void preparar() {
        g = new Graph();
        a = g.insertVertex(materia("MAT1"));
        b = g.insertVertex(materia("MAT2"));
        c = g.insertVertex(materia("MAT3"));
    }

    // ==================== insertVertex y vertices ====================

    @Test
    void insertVertexDevuelveUnVerticeConLaMateria() {
        Materia m = materia("MAT7");

        Vertex v = g.insertVertex(m);

        assertSame(m, v.element());
        assertEquals(4, contar(g.vertices()));
    }

    @Test
    void verticesDevuelveTodosLosVertices() {
        assertEquals(3, contar(g.vertices()));
        assertTrue(contiene(g.vertices(), a));
        assertTrue(contiene(g.vertices(), b));
        assertTrue(contiene(g.vertices(), c));
    }

    @Test
    void insertarMateriaNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> g.insertVertex(null));
    }

    @Test
    void codigoRepetidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(new Materia("MAT1", "otro nombre", Estado.BLOQUEADA, 1, 1)));
        assertEquals(3, contar(g.vertices())); // no se agregó nada
    }

    @Test
    void codigoRepetidoConOtraFormaLanzaExcepcion() {
        // "mat 1" se normaliza a "MAT1", que ya existe
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(new Materia("mat 1", "otro nombre", Estado.BLOQUEADA, 1, 1)));
    }

    @Test
    void nombreRepetidoLanzaExcepcion() {
        // "materia mat1" se normaliza al mismo nombre que la materia MAT1
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(new Materia("MAT9", "materia mat1", Estado.BLOQUEADA, 1, 1)));
        assertEquals(3, contar(g.vertices()));
    }

    @Test
    void nombreRepetidoConOtrasTildesYEspaciosLanzaExcepcion() {
        g.insertVertex(new Materia("MAT8", "Análisis Matemático", Estado.BLOQUEADA, 1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(new Materia("MAT9", "  analisis   matematico ", Estado.BLOQUEADA, 1, 1)));
    }

    @Test
    void insertVertexRechazadoPorNombreNoDejaElCodigoOcupado() {
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(new Materia("MAT9", "materia mat1", Estado.BLOQUEADA, 1, 1)));

        // Si el intento fallido hubiera registrado el código, este insert lanzaría excepción
        assertDoesNotThrow(() -> g.insertVertex(new Materia("MAT9", "otro nombre", Estado.BLOQUEADA, 1, 1)));
    }

    // ==================== findVertex ====================

    @Test
    void findVertexEncuentraUnCodigoExistente() {
        assertSame(a, g.findVertex("MAT1"));
    }

    @Test
    void findVertexNormalizaElCodigoBuscado() {
        // misma normalización que Materia: sin espacios y en mayúsculas
        assertSame(a, g.findVertex(" mat 1 "));
    }

    @Test
    void findVertexConCodigoInexistenteLanzaExcepcion() {
        assertThrows(VertexNotFoundException.class, () -> g.findVertex("MAT99"));
    }

    @Test
    void findVertexConCodigoNuloOEnBlancoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> g.findVertex(null));
        assertThrows(IllegalArgumentException.class, () -> g.findVertex("   "));
    }

    @Test
    void findVertexNoEncuentraUnVerticeEliminado() {
        g.removeVertex(a);
        assertThrows(VertexNotFoundException.class, () -> g.findVertex("MAT1"));
    }

    @Test
    void findVertexSigueElCodigoTrasUnReplace() {
        g.replace(a, materia("MAT9"));

        assertSame(a, g.findVertex("MAT9"));
        assertThrows(VertexNotFoundException.class, () -> g.findVertex("MAT1"));
    }

    // ==================== removeVertex ====================

    @Test
    void removeVertexDevuelveLaMateriaYLaSacaDelGrafo() {
        Materia m = a.element();

        assertSame(m, g.removeVertex(a));

        assertEquals(2, contar(g.vertices()));
        assertFalse(contiene(g.vertices(), a));
    }

    @Test
    void removeVertexLiberaSuCodigoYSuNombre() {
        g.removeVertex(a);

        // misma materia (mismo código y mismo nombre) otra vez
        assertDoesNotThrow(() -> g.insertVertex(materia("MAT1")));
    }

    @Test
    void removeVertexLiberaUnNombreConTildes() {
        Vertex v = g.insertVertex(new Materia("MAT8", "Análisis Matemático", Estado.BLOQUEADA, 1, 1));

        g.removeVertex(v);

        assertDoesNotThrow(() ->
                g.insertVertex(new Materia("MAT9", "Análisis Matemático", Estado.BLOQUEADA, 1, 1)));
    }

    @Test
    void removeVertexEliminaTodosSusArcos() {
        g.insertEdge(a, b, Estado.APROBADA);
        g.insertEdge(b, c, Estado.APROBADA);

        g.removeVertex(b);

        assertEquals(0, contar(g.edges()));
        assertEquals(0, contar(g.succesorEdges(a)));
        assertEquals(0, contar(g.incidentEdges(c)));
    }

    @Test
    void verticeYaEliminadoLanzaExcepcion() {
        g.removeVertex(a);
        assertThrows(InvalidVertexException.class, () -> g.removeVertex(a));
    }

    @Test
    void verticeEliminadoSigueSiendoInvalidoAunqueSeReutiliceSuCodigo() {
        g.removeVertex(a);
        g.insertVertex(materia("MAT1")); // otro vértice con el mismo código

        assertThrows(InvalidVertexException.class, () -> g.removeVertex(a));
    }

    // ==================== replace (vértice) ====================

    @Test
    void replaceConCodigoDeOtroVerticeLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> g.replace(a, new Materia("MAT2", "nombre propio", Estado.BLOQUEADA, 1, 1)));
        assertEquals("MAT1", a.element().getCodigo()); // no se modificó
    }

    @Test
    void replaceConNombreDeOtroVerticeLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> g.replace(a, new Materia("MAT1", "materia mat2", Estado.BLOQUEADA, 1, 1)));
        assertEquals("MATERIA MAT1", a.element().getNombre()); // no se modificó
    }

    @Test
    void replaceConLasMismasClavesSePermite() {
        // corregir el año de una materia conservando código y nombre
        Materia corregida = new Materia("MAT1", "materia mat1", Estado.BLOQUEADA, 3, 2);

        assertDoesNotThrow(() -> g.replace(a, corregida));

        assertEquals(3, a.element().getAnio());
    }

    @Test
    void replaceConElMismoCodigoYOtroNombreSePermite() {
        Materia corregida = new Materia("MAT1", "nombre corregido", Estado.BLOQUEADA, 1, 1);

        assertDoesNotThrow(() -> g.replace(a, corregida));

        assertEquals("NOMBRE CORREGIDO", a.element().getNombre());
    }

    @Test
    void replaceLiberaElCodigoViejoYOcupaElNuevo() {
        g.replace(a, materia("MAT9"));

        assertDoesNotThrow(() -> g.insertVertex(materia("MAT1"))); // el viejo quedó libre
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(new Materia("MAT9", "otro nombre", Estado.BLOQUEADA, 1, 1))); // el nuevo, ocupado
    }

    @Test
    void replaceLiberaElNombreViejoYOcupaElNuevo() {
        g.replace(a, new Materia("MAT1", "nombre nuevo", Estado.BLOQUEADA, 1, 1));

        assertDoesNotThrow(() ->
                g.insertVertex(new Materia("MAT9", "materia mat1", Estado.BLOQUEADA, 1, 1))); // el viejo quedó libre
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(new Materia("MAT8", "nombre nuevo", Estado.BLOQUEADA, 1, 1))); // el nuevo, ocupado
    }

    @Test
    void replaceLiberaUnNombreViejoConTildes() {
        Vertex v = g.insertVertex(new Materia("MAT8", "Análisis Matemático", Estado.BLOQUEADA, 1, 1));

        g.replace(v, new Materia("MAT8", "Álgebra", Estado.BLOQUEADA, 1, 1));

        assertDoesNotThrow(() ->
                g.insertVertex(new Materia("MAT9", "Análisis Matemático", Estado.BLOQUEADA, 1, 1)));
    }

    @Test
    void replaceDevuelveLaMateriaAnterior() {
        Materia anterior = a.element();
        assertSame(anterior, g.replace(a, materia("MAT9")));
    }

    @Test
    void replaceConservaLosArcos() {
        g.insertEdge(a, b, Estado.APROBADA);

        g.replace(a, materia("MAT9"));

        assertTrue(g.areAdjacent(a, b));
        assertEquals("MAT9", a.element().getCodigo());
    }

    @Test
    void replaceConMateriaNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> g.replace(a, (Materia) null));
    }

    @Test
    void replaceConVerticeInvalidoLanzaExcepcion() {
        g.removeVertex(a);

        assertThrows(InvalidVertexException.class, () -> g.replace((Vertex) null, materia("MAT9")));
        assertThrows(InvalidVertexException.class, () -> g.replace(a, materia("MAT9"))); // ya eliminado
    }

    // ==================== replace (arco) ====================

    @Test
    void replaceDeArcoValidaElEstado() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        assertEquals(Estado.APROBADA, g.replace(e, Estado.CURSADA)); // devuelve el anterior
        assertEquals(Estado.CURSADA, e.element());
        assertThrows(IllegalArgumentException.class, () -> g.replace(e, Estado.HABILITADA));
        assertEquals(Estado.CURSADA, e.element()); // el inválido no pisó al válido
    }

    @Test
    void replaceDeArcoEliminadoLanzaExcepcion() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);
        g.removeEdge(e);

        assertThrows(InvalidEdgeException.class, () -> g.replace(e, Estado.CURSADA));
    }

    // ==================== insertEdge ====================

    @Test
    void arcoValidoSeInsertaEnLaDireccionCorrecta() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        assertEquals(Estado.APROBADA, e.element());
        assertTrue(g.areAdjacent(a, b));
        assertFalse(g.areAdjacent(b, a)); // el arco va de a a b, no al revés
    }

    @Test
    void arcoRedundanteSeAcepta() {
        // A -> C no cierra ningún ciclo aunque A ya llegue a C pasando por B
        g.insertEdge(a, b, Estado.APROBADA);
        g.insertEdge(b, c, Estado.APROBADA);
        assertDoesNotThrow(() -> g.insertEdge(a, c, Estado.APROBADA));
    }

    @Test
    void arcoDuplicadoLanzaExcepcion() {
        g.insertEdge(a, b, Estado.APROBADA);
        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(a, b, Estado.CURSADA));
    }

    @Test
    void lazoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(a, a, Estado.APROBADA));
    }

    @Test
    void cicloDirectoLanzaExcepcion() {
        g.insertEdge(a, b, Estado.APROBADA);
        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(b, a, Estado.APROBADA));
    }

    @Test
    void cicloIndirectoLanzaExcepcion() {
        g.insertEdge(a, b, Estado.APROBADA);
        g.insertEdge(b, c, Estado.APROBADA);
        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(c, a, Estado.APROBADA));
    }

    @Test
    void estadoInvalidoLanzaExcepcionYNoDejaNadaAMedias() {
        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(a, b, Estado.HABILITADA));
        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(a, b, null));

        assertFalse(g.areAdjacent(a, b));
        assertEquals(0, contar(g.edges()));
    }

    @Test
    void insertEdgeConVerticeDeOtroGrafoLanzaExcepcion() {
        Vertex ajeno = new Graph().insertVertex(materia("MAT9"));
        assertThrows(InvalidVertexException.class,
                () -> g.insertEdge(a, ajeno, Estado.APROBADA));
    }

    @Test
    void insertEdgeConVerticeNuloOEliminadoLanzaExcepcion() {
        g.removeVertex(c);

        assertThrows(InvalidVertexException.class, () -> g.insertEdge(null, b, Estado.APROBADA));
        assertThrows(InvalidVertexException.class, () -> g.insertEdge(a, null, Estado.APROBADA));
        assertThrows(InvalidVertexException.class, () -> g.insertEdge(a, c, Estado.APROBADA));
    }

    // ---------- Detección de ciclos en grafos más complejos ----------

    @Test
    void grafoEnRomboEsValidoPeroCerrarloLanzaExcepcion() {
        Vertex d = g.insertVertex(materia("MAT4"));

        // a -> b -> d y a -> c -> d: d se alcanza por dos caminos, no hay ciclo
        assertDoesNotThrow(() -> {
            g.insertEdge(a, b, Estado.APROBADA);
            g.insertEdge(a, c, Estado.APROBADA);
            g.insertEdge(b, d, Estado.APROBADA);
            g.insertEdge(c, d, Estado.APROBADA);
        });

        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(d, a, Estado.APROBADA));
    }

    @Test
    void cicloSeDetectaCuandoLaPrimeraRamaNoLlega() {
        Vertex d = g.insertVertex(materia("MAT4"));
        // Desde a se explora primero c (sin salida) y después b, que sí llega a d
        g.insertEdge(a, c, Estado.APROBADA);
        g.insertEdge(a, b, Estado.APROBADA);
        g.insertEdge(b, d, Estado.APROBADA);

        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(d, a, Estado.APROBADA));
    }

    @Test
    void cicloSeDetectaCuandoLaPrimeraRamaSiLlega() {
        Vertex d = g.insertVertex(materia("MAT4"));
        // Desde a se explora primero b, que llega a d, y después c (sin salida):
        // la segunda rama no debe borrar el resultado de la primera
        g.insertEdge(a, b, Estado.APROBADA);
        g.insertEdge(a, c, Estado.APROBADA);
        g.insertEdge(b, d, Estado.APROBADA);

        assertThrows(IllegalArgumentException.class,
                () -> g.insertEdge(d, a, Estado.APROBADA));
    }

    // ==================== edges, incidentEdges y succesorEdges ====================

    @Test
    void edgesDevuelveTodosLosArcos() {
        g.insertEdge(a, b, Estado.APROBADA);
        g.insertEdge(b, c, Estado.CURSADA);

        assertEquals(2, contar(g.edges()));
    }

    @Test
    void succesorEdgesSoloIncluyeLosQueSalen() {
        Edge e1 = g.insertEdge(a, b, Estado.APROBADA);
        Edge e2 = g.insertEdge(c, b, Estado.APROBADA);

        assertEquals(1, contar(g.succesorEdges(a)));
        assertTrue(contiene(g.succesorEdges(a), e1));
        assertFalse(contiene(g.succesorEdges(a), e2));
        assertEquals(0, contar(g.succesorEdges(b)));
    }

    @Test
    void incidentEdgesSoloIncluyeLosQueLlegan() {
        Edge e1 = g.insertEdge(a, b, Estado.APROBADA);
        Edge e2 = g.insertEdge(c, b, Estado.APROBADA);

        assertEquals(2, contar(g.incidentEdges(b)));
        assertTrue(contiene(g.incidentEdges(b), e1));
        assertTrue(contiene(g.incidentEdges(b), e2));
        assertEquals(0, contar(g.incidentEdges(a)));
    }

    @Test
    void consultaDeArcosConVerticeInvalidoLanzaExcepcion() {
        Vertex ajeno = new Graph().insertVertex(materia("MAT9"));

        assertThrows(InvalidVertexException.class, () -> g.succesorEdges(null));
        assertThrows(InvalidVertexException.class, () -> g.incidentEdges(null));
        assertThrows(InvalidVertexException.class, () -> g.succesorEdges(ajeno));
        assertThrows(InvalidVertexException.class, () -> g.incidentEdges(ajeno));
    }

    // ==================== opposite y endVertices ====================

    @Test
    void oppositeDevuelveElOtroExtremo() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        assertSame(b, g.opposite(a, e));
        assertSame(a, g.opposite(b, e));
    }

    @Test
    void oppositeConVerticeQueNoEsExtremoLanzaExcepcion() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        assertThrows(InvalidEdgeException.class, () -> g.opposite(c, e));
    }

    @Test
    void oppositeConArgumentosInvalidosLanzaExcepcion() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        assertThrows(InvalidVertexException.class, () -> g.opposite(null, e));
        assertThrows(InvalidEdgeException.class, () -> g.opposite(a, null));
    }

    @Test
    void endVerticesDevuelveOrigenEnLaPosicionCeroYDestinoEnLaUno() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        Vertex[] extremos = g.endVertices(e);

        assertEquals(2, extremos.length);
        assertSame(a, extremos[0]);
        assertSame(b, extremos[1]);
    }

    @Test
    void endVerticesConArcoInvalidoLanzaExcepcion() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);
        g.removeEdge(e);

        assertThrows(InvalidEdgeException.class, () -> g.endVertices(null));
        assertThrows(InvalidEdgeException.class, () -> g.endVertices(e)); // ya eliminado
    }

    // ==================== areAdjacent y findEdge ====================

    @Test
    void areAdjacentRespetaLaDireccion() {
        g.insertEdge(a, b, Estado.APROBADA);

        assertTrue(g.areAdjacent(a, b));
        assertFalse(g.areAdjacent(b, a));
        assertFalse(g.areAdjacent(a, c));
        assertFalse(g.areAdjacent(a, a));
    }

    @Test
    void areAdjacentConVerticeInvalidoLanzaExcepcion() {
        assertThrows(InvalidVertexException.class, () -> g.areAdjacent(null, b));
        assertThrows(InvalidVertexException.class, () -> g.areAdjacent(a, null));
    }

    @Test
    void findEdgeDevuelveElArcoQueVaDeUnVerticeAOtro() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);
        assertSame(e, g.findEdge(a, b));
    }

    @Test
    void findEdgeRespetaLaDireccion() {
        g.insertEdge(a, b, Estado.APROBADA);
        assertNull(g.findEdge(b, a));
    }

    @Test
    void findEdgeEligeElArcoCorrectoEntreVarios() {
        Edge ab = g.insertEdge(a, b, Estado.APROBADA);
        Edge ac = g.insertEdge(a, c, Estado.CURSADA);
        Edge bc = g.insertEdge(b, c, Estado.APROBADA);

        assertSame(ab, g.findEdge(a, b));
        assertSame(ac, g.findEdge(a, c));
        assertSame(bc, g.findEdge(b, c));
    }

    @Test
    void findEdgeSinArcoDevuelveNull() {
        assertNull(g.findEdge(a, b));
    }

    @Test
    void findEdgeNoEncuentraUnArcoEliminado() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);
        g.removeEdge(e);

        assertNull(g.findEdge(a, b));
    }

    @Test
    void findEdgeConVerticeInvalidoLanzaExcepcion() {
        Vertex ajeno = new Graph().insertVertex(materia("MAT9"));

        assertThrows(InvalidVertexException.class, () -> g.findEdge(null, b));
        assertThrows(InvalidVertexException.class, () -> g.findEdge(a, null));
        assertThrows(InvalidVertexException.class, () -> g.findEdge(a, ajeno));
    }

    // ==================== removeEdge ====================

    @Test
    void removeEdgeDevuelveElEstadoYLoSacaDeTodasPartes() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        assertEquals(Estado.APROBADA, g.removeEdge(e));

        assertEquals(0, contar(g.edges()));
        assertEquals(0, contar(g.succesorEdges(a)));
        assertEquals(0, contar(g.incidentEdges(b)));
        assertFalse(g.areAdjacent(a, b));
    }

    @Test
    void removeEdgeLiberaLaCorrelatividad() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);
        g.removeEdge(e);

        assertDoesNotThrow(() -> g.insertEdge(a, b, Estado.CURSADA));
    }

    @Test
    void removeEdgeConArcoInvalidoLanzaExcepcion() {
        Edge eliminado = g.insertEdge(a, b, Estado.APROBADA);
        g.removeEdge(eliminado);

        Graph otro = new Graph();
        Vertex x = otro.insertVertex(materia("MAT8"));
        Vertex y = otro.insertVertex(materia("MAT9"));
        Edge ajeno = otro.insertEdge(x, y, Estado.APROBADA);

        assertThrows(InvalidEdgeException.class, () -> g.removeEdge(null));
        assertThrows(InvalidEdgeException.class, () -> g.removeEdge(eliminado));
        assertThrows(InvalidEdgeException.class, () -> g.removeEdge(ajeno));
    }
}