package materiasapp.grafo.impl;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import materiasapp.grafo.*; 
import materiasapp.grafo.excepciones.InvalidEdgeException;
import materiasapp.grafo.excepciones.InvalidVertexException;
import materiasapp.materia.Estado;
import materiasapp.materia.Materia;


/**
 * Implementación de {@link GraphD} con listas de adyacencia sobre {@code LinkedHashSet},
 * y un índice de código a vértice que garantiza que no haya materias repetidas.
 * Las decisiones de diseño están en {@code docs/Decisiones.md}.
 */
public class GrafoD implements GraphD {
    //Atributos de instancia
    private Set<Vertex> vertices;
    private Set<Edge> arcos;
    private Map<String, Vertex> materias; //Índice código -> vértice

    //Constructor
    /** Crea un grafo vacío. */
    public GrafoD(){
        vertices = new LinkedHashSet<>();
        arcos = new LinkedHashSet<>();
        materias = new HashMap<>();
    }

    //Metodos
    public Iterable<Vertex> vertices(){
        return vertices;
    }

    public Iterable<Edge> edges(){
        return arcos;
    }

    public Iterable<Edge> incidentEdges(Vertex v){
        Vertice vertice = checkVertex(v);
        return vertice.getArcosI();
    }

    public Iterable<Edge> succesorEdges(Vertex v){
        Vertice vertice = checkVertex(v);
        return vertice.getArcosS();
    }

    public Vertex opposite(Vertex v, Edge e){
        Vertice vertice = checkVertex(v);
        Arco arco = checkEdge(e);
        Vertex opuesto;
        //Asumiendo por implementación que un arco siempre tiene sus extremos
        if(vertice == arco.getVerticeO()){
            opuesto = arco.getVerticeD();
        }
        else if (vertice == arco.getVerticeD()){
            opuesto = arco.getVerticeO();
        }
            else{
                throw new InvalidEdgeException("El arco no corresponde al vértice");
            }

        return opuesto;
    }

    public Vertex [] endVertices(Edge e){
        Arco arco = checkEdge(e);
        Vertex[] lista = new Vertex[2];
        lista[0] = arco.getVerticeO();
        lista[1] = arco.getVerticeD();  
        return lista;
    }

    public boolean areAdjacent(Vertex v,Vertex w){
        Vertice verticeV = checkVertex(v);
        Vertice verticeW = checkVertex(w);
        boolean aux = false;
        
        // En grafos dirigidos no alcanza con que dos vértices compartan arco. w es adyacente a v
        // si el arco es v -> w. Entonces:
        // Tomo los arcosS de v, y si w es uno de los extremos de alguno de dichos arcos, 
        // w será adyacente de v
        for(Edge a : verticeV.getArcosS()){
            if(opposite(v, a) == verticeW){
                aux = true;
                break;
            }
        }
        return aux;
    }

    public Materia replace(Vertex v, Materia x){
        if(x == null){
            throw new IllegalArgumentException("La materia pasada es nula");
        }
        Vertice vertice = checkVertex(v);
        Materia aux = vertice.element();
        Vertex verticeX = materias.get(x.getCodigo());
        if(verticeX != null && verticeX != vertice){
            throw new IllegalArgumentException("La materia " + x.getNombre() + " pertenece a otro vértice");
        }
        vertice.setElement(x);
        materias.remove(aux.getCodigo());
        materias.put(x.getCodigo(), vertice);
        return aux;
    }

    public Estado replace(Edge e, Estado x){
        Arco arco = checkEdge(e);
        Estado aux = arco.element();
        //SetElement ya verifica x válido
        arco.setElement(x);
        return aux;
    }

    public Vertex insertVertex(Materia x){
        //El constructor de Vertice se encarga de verificar x != null
        Vertice vertice = new Vertice(x);
        //Si hay una materia con el mismo codigo, es porque la materia ya está en el grafo
        if(materias.containsKey(x.getCodigo())){
            throw new IllegalArgumentException("La materia " + x.getNombre() + " con código " + x.getCodigo() + " ya existe en el grafo");
        }
        vertices.add(vertice);
        materias.put(x.getCodigo(), vertice);
        return vertice;
    }
    public Edge insertEdge(Vertex v, Vertex w, Estado e){
        Vertice verticeO = checkVertex(v);
        Vertice verticeD = checkVertex(w);

        //No puede haber más de un arco entre dos materias
        if(areAdjacent(verticeO, verticeD)){
            throw new IllegalArgumentException("Ya existe una correlatividad entre estas materias");
        }
        //Y mucho menos bucles, ya que no tiene sentido que una materia A dependa de B, y luego B dependa de A
        //Tampoco que A dependa de A (un lazo)
        if(hayCamino(verticeD, verticeO)){
            throw new IllegalArgumentException("No se puede crear un ciclo, ni un lazo en el grafo");
        }

        //Estado se verifica en el constructor de Arco
        Arco arco = new Arco(e, verticeO, verticeD);

        //Agrego el arco a la lista general, a los sucesores de v y a los incidentes de w
        arcos.add(arco);
        verticeO.getArcosS().add(arco);
        verticeD.getArcosI().add(arco);

        return arco;
    }

    public Estado removeEdge(Edge e){
        Arco arco = checkEdge(e);
        Estado elem = arco.element();

        //Elimino el arco de la lista general, si existe.
        if(!arcos.remove(arco)){
            throw new InvalidEdgeException("El arco no pertenece al grafo");
        }

        //Obtengo el vertice origen del arco, y lo elimino de su lista de arcos sucesores
        Vertice verticeO = (Vertice)arco.getVerticeO(); 
        verticeO.getArcosS().remove(arco);
        
        //Hago lo mismo respectivamente con el vertice destino y su lista de arcos incidentes
        Vertice verticeD = (Vertice)arco.getVerticeD();
        verticeD.getArcosI().remove(arco);

        return elem;
    }

    public Materia removeVertex(Vertex v){
        Vertice vertice = checkVertex(v);
        Materia elem = vertice.element();

        //Elimino todos los arcos que nacen de v
        while(!vertice.getArcosS().isEmpty()){
            Iterator<Edge> it = vertice.getArcosS().iterator();
            removeEdge(it.next());
        }

        //Elimino todos los arcos que terminan en v
        while(!vertice.getArcosI().isEmpty()){
            Iterator<Edge> it = vertice.getArcosI().iterator();
            removeEdge(it.next());
        }
        
        //Elimino el vertice de la lista general
        materias.remove(elem.getCodigo());
        vertices.remove(vertice);

        return elem;
    }

    //Métodos auxiliares
    /**
     * Verifica que el vértice no sea nulo, se pueda castear a Vertice, y que pertenezca al grafo
     * @param v Vertice a comprobar
     * @return Vertice clase que implementa Vertex
     */
    private Vertice checkVertex(Vertex v) throws InvalidVertexException{
        if(v == null || !(v instanceof Vertice)){
            throw new InvalidVertexException("El objeto debe ser un Vertice no nulo");
        }
        if(!vertices.contains(v)){
            throw new InvalidVertexException("El vértice no pertenece al grafo");
        }
        Vertice vertice = (Vertice)v;
        return vertice;
    }
    /**
     * Verifica que el Arco no sea nulo, que se pueda castear a Edge, y que pertenezca al grafo
     * @param e Arco a comprobar
     * @return Arco clase que implementa Edge
     */
    private Arco checkEdge(Edge e) throws InvalidEdgeException{
        if(e == null || !(e instanceof Arco)){
            throw new InvalidEdgeException("El objeto debe ser un Arco no nulo");
        }
        if(!arcos.contains(e)){
            throw new InvalidEdgeException("El arco no pertenece al grafo");
        }
        Arco arco = (Arco)e;
        return arco;
    }
    
    private boolean hayCamino(Vertex origen, Vertex destino){
        Set<Vertex> visitados = new LinkedHashSet<>();
        return hayCaminoAux(origen, destino, visitados);
    }
    
    private boolean hayCaminoAux(Vertex origen, Vertex destino, Set<Vertex> visitados){
        //Si origen == destino, hallé el camino
        boolean hay = origen == destino;

        //Caso contrario, recorro recursivamente el grafo hasta hallar un camino o recorrerlo por completo
        if(!hay){
            //Visito a origen para evitar bucles (aunque no debería haberlos)
            visitados.add(origen);
            //Recorro todos los vecinos de origen hasta encontrar un camino o haber recorrido todo el grafo
            for(Edge e : succesorEdges(origen)){
                Vertex opuesto = opposite(origen, e);
                if(!visitados.contains(opuesto)){
                    hay = hayCaminoAux(opuesto, destino, visitados);
                    //Si ya hallé un camino, rompo para que no se pise el valor de hay
                    if(hay){
                        break;
                    }
                }
            }
        }
        return hay;
    }
}
