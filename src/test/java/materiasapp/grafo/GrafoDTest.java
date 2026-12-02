package materiasapp.grafo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import materiasapp.grafo.impl.GrafoD;
import materiasapp.grafo.excepciones.InvalidEdgeException;
import materiasapp.grafo.excepciones.InvalidVertexException;
import materiasapp.materia.Estado;
import materiasapp.materia.Materia;

public class GrafoDTest {

    private GrafoD g;
    private Vertex a;
    private Vertex b;
    private Vertex c;

    // Materia válida que solo varía en el código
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

    // Antes de cada test: un grafo nuevo con tres vértices sin arcos (MAT1, MAT2, MAT3)
    @BeforeEach
    void preparar() {
        g = new GrafoD();
        a = g.insertVertex(materia("MAT1"));
        b = g.insertVertex(materia("MAT2"));
        c = g.insertVertex(materia("MAT3"));
    }

    // ---------- insertEdge: arco válido ----------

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

    // ---------- insertEdge: reglas que rechazan ----------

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
    void verticeDeOtroGrafoLanzaExcepcion() {
        Vertex ajeno = new GrafoD().insertVertex(materia("MAT9"));
        assertThrows(InvalidVertexException.class,
                () -> g.insertEdge(a, ajeno, Estado.APROBADA));
    }

    // ---------- Índice código -> vértice (insertVertex) ----------

    @Test
    void codigoRepetidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(materia("MAT1")));
        assertEquals(3, contar(g.vertices())); // no se agregó nada
    }

    @Test
    void codigoRepetidoConOtraFormaLanzaExcepcion() {
        // "mat 1" se normaliza a "MAT1", que ya existe
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(materia("mat 1")));
    }

    @Test
    void insertarVerticeNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> g.insertVertex(null));
    }

    // ---------- removeVertex ----------

    @Test
    void removeVertexLiberaSuCodigo() {
        g.removeVertex(a);
        assertDoesNotThrow(() -> g.insertVertex(materia("MAT1")));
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

    // ---------- replace (vértice) ----------

    @Test
    void replaceConCodigoDeOtroVerticeLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> g.replace(a, materia("MAT2")));
        assertEquals("MAT1", a.element().getCodigo()); // no se modificó
    }

    @Test
    void replaceConElMismoCodigoSePermite() {
        // corregir el nombre de una materia mal cargada
        Materia corregida = new Materia("MAT1", "nombre corregido", Estado.BLOQUEADA, 1, 1);
        assertDoesNotThrow(() -> g.replace(a, corregida));
        assertEquals("nombre corregido", a.element().getNombre());
    }

    @Test
    void replaceLiberaElCodigoViejoYOcupaElNuevo() {
        g.replace(a, materia("MAT9"));

        assertDoesNotThrow(() -> g.insertVertex(materia("MAT1"))); // el viejo quedó libre
        assertThrows(IllegalArgumentException.class,
                () -> g.insertVertex(materia("MAT9"))); // el nuevo quedó ocupado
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
        assertThrows(IllegalArgumentException.class, () -> g.replace(a, null));
    }

    // ---------- replace (arco) ----------

    @Test
    void replaceDeArcoValidaElEstado() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);

        assertEquals(Estado.APROBADA, g.replace(e, Estado.CURSADA)); // devuelve el anterior
        assertEquals(Estado.CURSADA, e.element());
        assertThrows(IllegalArgumentException.class, () -> g.replace(e, Estado.HABILITADA));
        assertEquals(Estado.CURSADA, e.element()); // el inválido no pisó al válido
    }
    // ---------- vertices() e insertVertex ----------

    @Test
    void verticesSeDevuelvenEnOrdenDeInsercion() {
        Vertex[] esperados = {a, b, c};
        int i = 0;
        for (Vertex v : g.vertices()) {
            assertSame(esperados[i], v);
            i++;
        }
        assertEquals(3, i);
    }

    @Test
    void insertVertexDevuelveUnVerticeConLaMateria() {
        Materia m = materia("MAT7");

        Vertex v = g.insertVertex(m);

        assertSame(m, v.element());
        assertEquals(4, contar(g.vertices()));
    }

    // ---------- edges(), incidentEdges y succesorEdges ----------
    // Busca por identidad (la misma instancia), igual que usa el grafo
    private static boolean contiene(Iterable<Edge> coleccion, Edge buscado) {
       for (Edge e : coleccion) {
           if (e == buscado) {
               return true;
           }
       }
       return false;
    }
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
        Vertex ajeno = new GrafoD().insertVertex(materia("MAT9"));

        assertThrows(InvalidVertexException.class, () -> g.succesorEdges(null));
        assertThrows(InvalidVertexException.class, () -> g.incidentEdges(null));
        assertThrows(InvalidVertexException.class, () -> g.succesorEdges(ajeno));
        assertThrows(InvalidVertexException.class, () -> g.incidentEdges(ajeno));
    }

    // ---------- opposite ----------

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

    // ---------- endVertices ----------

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

    // ---------- areAdjacent ----------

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

    // ---------- removeEdge ----------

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

        GrafoD otro = new GrafoD();
        Vertex x = otro.insertVertex(materia("MAT8"));
        Vertex y = otro.insertVertex(materia("MAT9"));
        Edge ajeno = otro.insertEdge(x, y, Estado.APROBADA);

        assertThrows(InvalidEdgeException.class, () -> g.removeEdge(null));
        assertThrows(InvalidEdgeException.class, () -> g.removeEdge(eliminado));
        assertThrows(InvalidEdgeException.class, () -> g.removeEdge(ajeno));
    }

    // ---------- replace y removeVertex con argumentos inválidos ----------

    @Test
    void replaceDeArcoEliminadoLanzaExcepcion() {
        Edge e = g.insertEdge(a, b, Estado.APROBADA);
        g.removeEdge(e);

        assertThrows(InvalidEdgeException.class, () -> g.replace(e, Estado.CURSADA));
    }

    @Test
    void replaceConVerticeInvalidoLanzaExcepcion() {
        g.removeVertex(a);

        assertThrows(InvalidVertexException.class, () -> g.replace((Vertex) null, materia("MAT9")));
        assertThrows(InvalidVertexException.class, () -> g.replace(a, materia("MAT9"))); // ya eliminado
    }

    @Test
    void removeVertexDevuelveLaMateriaYLaSacaDelGrafo() {
        Materia m = a.element();

        assertSame(m, g.removeVertex(a));

        assertEquals(2, contar(g.vertices()));
    }

    @Test
    void insertEdgeConVerticeInvalidoLanzaExcepcion() {
        assertThrows(InvalidVertexException.class, () -> g.insertEdge(null, b, Estado.APROBADA));
        assertThrows(InvalidVertexException.class, () -> g.insertEdge(a, null, Estado.APROBADA));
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
}
