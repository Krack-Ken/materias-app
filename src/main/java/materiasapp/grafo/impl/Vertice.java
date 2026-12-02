package materiasapp.grafo.impl;

import java.util.Set;
import java.util.LinkedHashSet;
import materiasapp.grafo.Vertex;
import materiasapp.materia.Materia;
import materiasapp.grafo.Edge;

/**
 * Implementación interna de {@link Vertex}. Guarda una {@link Materia} y los arcos que
 * salen de ella y que llegan a ella. Solo debe modificarlo {@link GrafoD}.
 */
public class Vertice implements Vertex {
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
    public Vertice(Materia elemento){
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
    public void setElement(Materia elemento){
        if(elemento == null){
            throw new IllegalArgumentException("La materia no puede ser nula");
        }
        this.elemento = elemento;
    }

    /**
     * Devuelve el conjunto interno de arcos que llegan al vértice (no una copia).
     * @return Los arcos incidentes.
     */
    public Set<Edge> getArcosI(){
        return arcosI;
    }

    /**
     * Devuelve el conjunto interno de arcos que salen del vértice (no una copia).
     * @return Los arcos sucesores.
     */
    public Set<Edge> getArcosS(){
        return arcosS;
    }
    
}