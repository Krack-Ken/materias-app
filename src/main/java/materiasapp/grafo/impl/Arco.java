package materiasapp.grafo.impl;

import materiasapp.grafo.Edge;
import materiasapp.grafo.Vertex;
import materiasapp.materia.Estado;

/**
 * Implementación interna de {@link Edge}. Un arco A → B representa que cursar o aprobar A
 * desbloquea B: guarda el {@link Estado} que debe cumplir A, y solo admite CURSADA o APROBADA.
 */
public class Arco implements Edge {
    //Atributos de instancia
    private Estado elemento; //Condición que la materia de verticeO debe cumplir para desbloquear la materia de verticeD
    private Vertex verticeO; //Materia A
    private Vertex verticeD; //Materia B

    //Constructor
    /**
     * Crea un arco desde un vértice de origen a uno de destino.
     * @param elemento Condición de desbloqueo: CURSADA o APROBADA.
     * @param verticeO Vértice de origen.
     * @param verticeD Vértice de destino.
     * @throws IllegalArgumentException si el estado es nulo o no es CURSADA/APROBADA, o si algún vértice es nulo.
     */
    public Arco(Estado elemento, Vertex verticeO, Vertex verticeD){
        //Uso setters para validar los parámetros sin reescribir código
        this.setElement(elemento);
        this.setVerticeO(verticeO);
        this.setVerticeD(verticeD);
    }

    //Métodos
    /**
     * Devuelve la condición de desbloqueo del arco.
     * @return El estado que debe cumplir la materia de origen.
     */
    public Estado element(){
        return elemento;
    }

    /**
     * Reemplaza la condición de desbloqueo del arco.
     * @param elemento Nuevo estado: CURSADA o APROBADA.
     * @throws IllegalArgumentException si el estado es nulo o no es CURSADA/APROBADA.
     */
    public void setElement(Estado elemento){
        if(elemento == null){
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }    
        //Un arco contiene la condición que la materia cumple para desbloquear su sucesor
        //Por lo tanto, solo puede ser APROBADA o CURSADA
        switch (elemento) {
            case APROBADA, CURSADA -> this.elemento = elemento; 
            default ->throw new IllegalArgumentException("El estado no es válido, debe ser APROBADA o CURSADA");
        }
    }

    /**
     * Devuelve el vértice de origen del arco.
     * @return El vértice de origen.
     */
    public Vertex getVerticeO(){
        return verticeO;
    }

    /**
     * Reemplaza el vértice de origen del arco.
     * @param verticeO Nuevo vértice de origen.
     * @throws IllegalArgumentException si el vértice es nulo.
     */
    public void setVerticeO(Vertex verticeO){
        if(verticeO == null){
            throw new IllegalArgumentException("El vértice no puede ser nulo");
        }
        this.verticeO = verticeO;
    }

    /**
     * Devuelve el vértice de destino del arco.
     * @return El vértice de destino.
     */
    public Vertex getVerticeD(){
        return verticeD;
    }

    /**
     * Reemplaza el vértice de destino del arco.
     * @param verticeD Nuevo vértice de destino.
     * @throws IllegalArgumentException si el vértice es nulo.
     */
    public void setVerticeD(Vertex verticeD){
        if(verticeD == null){
            throw new IllegalArgumentException("El vértice no puede ser nulo");
        }
        this.verticeD = verticeD;
    }
    
}