package modelo.graph;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import modelo.graph.exceptions.*;
import modelo.materia.*;

/**
 * Grafo dirigido de materias y correlativas.
 * <p>
 * Cada vértice guarda una {@link Materia} y cada arco A → B guarda el {@link Estado}
 * (CURSADA o APROBADA) que debe cumplir A para desbloquear B. El grafo no admite lazos,
 * ciclos ni arcos duplicados, y no puede haber dos materias con el mismo código o nombre.
 * <p>
 * Usa lista de adyacencia sobre {@code LinkedHashSet} e índices de códigos y nombres a vértice.
 * Las decisiones de diseño están en {@code docs/Decisiones.md}.
 */
public class Graph{
    //Atributos de instancia
    private Set<Edge> arcos;
    private Map<String, Vertex> codigoMaterias; //Índice código -> vértice
    private Map<String, Vertex> nombreMaterias;

    //Constructor
    /** Crea un grafo vacío */
    public Graph(){
        arcos = new LinkedHashSet<>();
        codigoMaterias = new HashMap<>();
        nombreMaterias = new HashMap<>();
    }

    //==================== MÉTODOS BÁSICOS ====================

    /**
     * Devuelve los vértices del grafo. Es una vista del grafo y no una copia:
     * quien lo recorra no debe modificarlo.
     * @return Los vértices del grafo.
     */
    public Iterable<Vertex> vertices(){
        return codigoMaterias.values();
    }
    /**
    * Devuelve los arcos del grafo, en orden de inserción. Es el conjunto interno y no una copia:
    * quien lo recorra no debe modificarlo.
    * @return Los arcos del grafo.
    */
    public Iterable<Edge> edges(){
        return arcos;
    } 

    /**
     * Devuelve los arcos que llegan a un vértice, es decir, las correlativas de su materia.
     * @param v Un vértice.
     * @return Los arcos que llegan a v.
     * @throws InvalidVertexException si el vértice es inválido.
     */
    public Iterable<Edge> incidentEdges(Vertex v){
        Vertex vertice = checkVertex(v);
        return vertice.getArcosI();
    }

    /**
     * Devuelve los arcos que salen de un vértice, es decir, las materias que su materia desbloquea.
     * @param v Un vértice.
     * @return Los arcos que salen de v.
     * @throws InvalidVertexException si el vértice es inválido.
     */
    public Iterable<Edge> succesorEdges(Vertex v){
        Vertex vertice = checkVertex(v);
        return vertice.getArcosS();
    }
    /**
     * Devuelve el otro extremo de un arco respecto de un vértice.
     * @param v Uno de los extremos del arco.
     * @param e Un arco.
     * @return El extremo de e que no es v.
     * @throws InvalidVertexException si el vértice es inválido.
     * @throws InvalidEdgeException si el arco es inválido o si v no es uno de sus extremos.
     */
    public Vertex opposite(Vertex v, Edge e){
        Vertex vertice = checkVertex(v);
        Edge arco = checkEdge(e);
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

    /**
     * Devuelve los extremos de un arco, con el origen en la posición 0 y el destino en la 1.
     * @param e Un arco.
     * @return Un arreglo de 2 elementos con el origen y el destino de e.
     * @throws InvalidEdgeException si el arco es inválido.
     */
    public Vertex [] endVertices(Edge e){
        Edge arco = checkEdge(e);
        Vertex[] lista = new Vertex[2];
        lista[0] = arco.getVerticeO();
        lista[1] = arco.getVerticeD();  
        return lista;
    }

    /**
     * Indica si existe un arco de v a w. Respeta la dirección: si el arco va de w a v, devuelve falso.
     * @param v Vértice de origen.
     * @param w Vértice de destino.
     * @return Verdadero si existe un arco de v a w, falso en caso contrario.
     * @throws InvalidVertexException si alguno de los vértices es inválido.
     */
    public boolean areAdjacent(Vertex v,Vertex w){
        //importante que el orden sea v -> w
        return findEdge(v, w) != null;
    }

    /**
     * Reemplaza el estado de un arco.
     * @param e Un arco.
     * @param x El nuevo estado: CURSADA o APROBADA.
     * @return El estado anterior del arco.
     * @throws InvalidEdgeException si el arco es inválido.
     * @throws IllegalArgumentException si el estado es nulo o no es CURSADA ni APROBADA.
     */
    public Estado replace(Edge e, Estado x){
        Edge arco = checkEdge(e);
        Estado aux = arco.element();
        //SetElement ya verifica x válido
        arco.setElement(x);
        return aux;
    }

    /**
     * Busca el vértice de la materia con el código dado. El código se normaliza igual que en
     * {@link Materia} (sin espacios y en mayúsculas), así que no importa cómo lo escriba el usuario.
     * @param codigo Código de la materia a buscar.
     * @return El vértice de la materia con ese código.
     * @throws IllegalArgumentException si el código es nulo o está en blanco.
     * @throws VertexNotFoundException si no existe una materia con ese código.
     */
    //La verificación de findVertex debe coincidir con la de checkCodigo de Materia
    public Vertex findVertex(String codigo){
        if(codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El código no puede ser nulo o vacío");
        }
        //transformo todos los caracteres a mayúscula para que no haya problemas al comparar
        //y elimino los espacios en blanco por la misma razón     
        String aux = codigo.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        Vertex v = codigoMaterias.get(aux);
        if(v == null){
            throw new VertexNotFoundException("No se halló una materia con el código " + aux);
        }   
        return v;
    }
    /**
     * Busca el arco que va del vértice v al vértice w.
     * @param v Vértice de origen.
     * @param w Vértice de destino.
     * @return El arco de v a w, o {@code null} si no existe.
     * @throws InvalidVertexException si alguno de los vértices es inválido.
     */
    public Edge findEdge(Vertex v, Vertex w){
        checkVertex(v);
        checkVertex(w);
        Edge correlativa = null;
        for(Edge e : this.succesorEdges(v)){
            if(this.opposite(v, e) == w){
                correlativa = e;
                break;
            }
        }
        return correlativa;
    }

    //==================== MÉTODOS COMPLEJOS ====================

    /**
     * Reemplaza la materia de un vértice, conservando sus arcos.
     * Pensado para corregir una materia mal cargada; no para sustituirla por otra distinta,
     * ya que heredaría las correlatividades de la anterior.
     * @param v Un vértice.
     * @param x La nueva materia.
     * @return La materia anterior del vértice.
     * @throws InvalidVertexException si el vértice es inválido.
     * @throws IllegalArgumentException si la materia es nula o su código o nombre ya pertenecen a otro vértice.
     */
    public Materia replace(Vertex v, Materia x){
        if(x == null){
            throw new IllegalArgumentException("La materia pasada es nula");
        }

        Vertex vertice = checkVertex(v);
        Materia aux = vertice.element();

        Vertex verticeX = codigoMaterias.get(x.getCodigo());
        if(verticeX != null && verticeX != vertice){
            throw new IllegalArgumentException("La materia " + x.getNombre() + " pertenece a otro vértice");
        }

        String normalizado = normalizarNombre(x.getNombre());
        verticeX = nombreMaterias.get(normalizado);
        if(verticeX != null && verticeX != vertice){
            throw new IllegalArgumentException("La materia " + x.getNombre() + " pertenece a otro vértice");
        }

        vertice.setElement(x);
        codigoMaterias.remove(aux.getCodigo());
        codigoMaterias.put(x.getCodigo(), vertice);
        nombreMaterias.remove(normalizarNombre(aux.getNombre()));
        nombreMaterias.put(normalizado, vertice);        
        return aux;
    }

    /**
     * Inserta un vértice con una materia.
     * @param x La materia del nuevo vértice.
     * @return El vértice insertado.
     * @throws IllegalArgumentException si la materia es nula o si ya existe otra con el mismo código o nombre.
     */
    public Vertex insertVertex(Materia x){
        //El constructor de Vertex se encarga de verificar x != null
        Vertex vertice = new Vertex(x);

        //Si hay una materia con el mismo codigo, es porque la materia ya está en el grafo
        if(codigoMaterias.containsKey(x.getCodigo())){
            throw new IllegalArgumentException("La materia " + x.getNombre() + " con código " + x.getCodigo() + " ya existe en el grafo");
        }
        //Si hay una materia con el mismo nombre, igual
        String normalizado = normalizarNombre(x.getNombre());
        if(nombreMaterias.containsKey(normalizado)){
            throw new IllegalArgumentException("La materia " + x.getNombre() + " con código " + x.getCodigo() + " ya existe en el grafo");
        }

        nombreMaterias.put(normalizado, vertice);
        codigoMaterias.put(x.getCodigo(), vertice);
        return vertice;
    }

    /**
     * Inserta un arco de un vértice v a un vértice w, con el estado que v debe cumplir
     * para desbloquear w.
     * @param v Vértice de origen.
     * @param w Vértice de destino.
     * @param e Estado del arco: CURSADA o APROBADA.
     * @return El arco insertado.
     * @throws InvalidVertexException si alguno de los vértices es inválido.
     * @throws IllegalArgumentException si el estado es nulo o no es CURSADA ni APROBADA, si ya
     *         existe un arco de v a w, o si el arco crearía un ciclo (incluido un lazo).
     */
    public Edge insertEdge(Vertex v, Vertex w, Estado e){
        Vertex verticeO = checkVertex(v);
        Vertex verticeD = checkVertex(w);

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
        Edge arco = new Edge(e, verticeO, verticeD);

        //Agrego el arco a la lista general, a los sucesores de v y a los incidentes de w
        arcos.add(arco);
        verticeO.getArcosS().add(arco);
        verticeD.getArcosI().add(arco);

        return arco;
    }
    
    /**
     * Elimina un arco.
     * @param e Un arco.
     * @return El estado que tenía el arco.
     * @throws InvalidEdgeException si el arco es inválido.
     */
    public Estado removeEdge(Edge e){
        Edge arco = checkEdge(e);
        Estado elem = arco.element();

        //Elimino el arco de la lista general, si existe.
        if(!arcos.remove(arco)){
            throw new InvalidEdgeException("El arco no pertenece al grafo");
        }

        //Obtengo el vertice origen del arco, y lo elimino de su lista de arcos sucesores
        Vertex verticeO = arco.getVerticeO(); 
        verticeO.getArcosS().remove(arco);
        
        //Hago lo mismo respectivamente con el vertice destino y su lista de arcos incidentes
        Vertex verticeD = arco.getVerticeD();
        verticeD.getArcosI().remove(arco);

        return elem;
    }

    /**
     * Elimina un vértice junto con todos los arcos que salen de él y que llegan a él, y libera su código y nombre.
     * @param v Un vértice.
     * @return La materia que tenía el vértice.
     * @throws InvalidVertexException si el vértice es inválido.
     */
    public Materia removeVertex(Vertex v){
        Vertex vertice = checkVertex(v);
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
        codigoMaterias.remove(elem.getCodigo());
        nombreMaterias.remove(normalizarNombre(elem.getNombre()));

        return elem;
    }

    //==================== MÉTODOS AUXILIARES ====================

    /**
     * Verifica que el vértice no sea nulo, y que pertenezca al grafo
     * @param v Vertice a comprobar
     * @return v
     */
    private Vertex checkVertex(Vertex v) throws InvalidVertexException{
        if(v == null){
            throw new InvalidVertexException("El vertice no puede ser nulo");
        }
        String codigo = v.element().getCodigo();
        if(codigoMaterias.get(codigo) != v){
            throw new InvalidVertexException("El vértice no pertenece al grafo");
        }
        return v;
    }
    /**
     * Verifica que el Arco no sea nulo, y que pertenezca al grafo
     * @param e Arco a comprobar
     * @return e
     */
    private Edge checkEdge(Edge e) throws InvalidEdgeException{
        if(e == null){
            throw new InvalidEdgeException("El arco no puede ser nulo");
        }
        if(!arcos.contains(e)){
            throw new InvalidEdgeException("El arco no pertenece al grafo");
        }
        return e;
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
    private String normalizarNombre(String nombre){
        String normalizado = Normalizer.normalize(nombre, Normalizer.Form.NFD);
        normalizado = normalizado.trim();
        normalizado = normalizado.replaceAll("\\p{M}", "");
        normalizado = normalizado.replaceAll("\\s+", " ");
        normalizado = normalizado.toUpperCase(Locale.ROOT);
        return normalizado;
    }
}