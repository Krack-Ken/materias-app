package materiasapp.grafo.impl;

import materiasapp.grafo.Vertex;
import java.util.Set;
import java.util.LinkedHashSet;
import materiasapp.materia.Materia;
import materiasapp.grafo.Edge;

public class Vertice implements Vertex {
    //Atributos de instancia
    private Materia elemento;
    private Set<Edge> arcosI;
    private Set<Edge> arcosS;

    //Constructor
    public Vertice(Materia elemento){
        this.setElement(elemento);
        this.arcosI = new LinkedHashSet<>();
        this.arcosS = new LinkedHashSet<>();
    }

    //Metodos
    public Materia element(){
        return elemento;
    }
    public void setElement(Materia elemento){
        if(elemento == null){
            throw new IllegalArgumentException("La materia no puede ser nula");
        }
        this.elemento = elemento;
    }
    public Set<Edge> getArcosI(){
        return arcosI;
    }
    public Set<Edge> getArcosS(){
        return arcosS;
    }
    
}
