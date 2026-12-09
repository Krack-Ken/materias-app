package modelo.graph;

import java.util.Set;
import java.util.LinkedHashSet;

import modelo.materia.Materia;

/**
 * Vértice del grafo. Guarda una {@link Materia} y los arcos que salen de ella y que llegan a ella.
 * Solo {@link Graph} puede crearlo y modificarlo.
 */
public class Vertex{
    //Atributos de instancia
    private Materia elemento;
    private Set<Edge> arcosI;
    private Set<Edge> arcosS;

    //Constructor
    /**
     * Crea un vértice con una materia y sin arcos.
     * @param elemento Materia del vértice.
     * @throws IllegalArgumentException si la materia es nula.
     */
    Vertex(Materia elemento){
        this.setElement(elemento);
        this.arcosI = new LinkedHashSet<>();
        this.arcosS = new LinkedHashSet<>();
    }

    //Métodos
    /**
     * Devuelve la materia del vértice.
     * @return La materia almacenada.
     */
    public Materia element(){
        return elemento;
    }

    /**
     * Reemplaza la materia del vértice.
     * @param elemento Nueva materia.
     * @throws IllegalArgumentException si la materia es nula.
     */
    void setElement(Materia elemento){
        if(elemento == null){
            throw new IllegalArgumentException("La materia no puede ser nula");
        }
        this.elemento = elemento;
    }

    /**
     * Devuelve el conjunto interno de arcos que llegan al vértice (no una copia).
     * @return Los arcos incidentes.
     */
    Set<Edge> getArcosI(){
        return arcosI;
    }

    /**
     * Devuelve el conjunto interno de arcos que salen del vértice (no una copia).
     * @return Los arcos sucesores.
     */
    Set<Edge> getArcosS(){
        return arcosS;
    }
    
}