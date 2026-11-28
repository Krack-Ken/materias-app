package materiasapp.grafo.impl;

import materiasapp.grafo.Edge;
import materiasapp.grafo.Vertex;
import materiasapp.materia.Estado;

//Un arco A->B representa que aprobar o cursar A, desbloquea B
public class Arco implements Edge {
    //Atributos de instancia
    private Estado elemento; //Condicion que la materia de verticeO debe cumplir para desbloquear la materia de verticeD
    private Vertex verticeO; //Materia A
    private Vertex verticeD; //Materia B

    //Constructor
    public Arco(Estado elemento, Vertex verticeO, Vertex verticeD){
        //Uso setters para validar los parametros sin reescribir código
        this.setElement(elemento);
        this.setVerticeO(verticeO);
        this.setVerticeD(verticeD);
    }

    //Metodos
    public Estado element(){
        return elemento;
    }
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
    public Vertex getVerticeO(){
        return verticeO;
    }
    public void setVerticeO(Vertex verticeO){
        if(verticeO == null){
            throw new IllegalArgumentException("El vértice no puede ser nulo");
        }
        this.verticeO = verticeO;
    }
    public Vertex getVerticeD(){
        return verticeD;
    }
    public void setVerticeD(Vertex verticeD){
        if(verticeD == null){
            throw new IllegalArgumentException("El vértice no puede ser nulo");
        }
        this.verticeD = verticeD;
    }
    
}
