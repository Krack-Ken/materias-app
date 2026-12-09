package aplicacion;

import java.util.LinkedHashSet;
import java.util.Set;

import modelo.graph.*;
import modelo.graph.exceptions.*;
import modelo.materia.*;

/**
 * Plan de estudios de una carrera: es la única puerta de entrada al plan. Permite agregar,
 * modificar y eliminar materias y correlatividades, marcar el avance del usuario y consultar las
 * materias. Después de cada cambio recalcula los estados que dependen de él, así ninguna materia
 * queda con un estado incoherente. Las materias se identifican por su código.
 */
public class PlanDeEstudio {
    //Atributo
    private final Graph grafo;
    
    //Constructor
    /** Crea un nuevo grafo vacío */
    public PlanDeEstudio(){
        grafo = new Graph();
    }

    //==================== MÉTODOS BÁSICOS ====================
    /**
     * Devuelve las materias del plan, en cualquier orden. El conjunto es nuevo, pero las materias
     * son las del plan: para cambiar el estado de una, usar {@link #cambiarEstado}.
     *
     * @return Las materias del plan, o un conjunto vacío si no hay ninguna.
     */
    public Set<Materia> materias(){
        Set<Materia> materias = new LinkedHashSet<>();
        for(Vertex v : grafo.vertices()){
            Materia m = v.element();
            materias.add(m); 
        }
        return materias; //Devuelve un conjunto vacío si no hay materias
    }
    /**
     * Devuelve la materia con el código dado. El código no necesita estar normalizado.
     *
     * @param codigo Código de la materia.
     * @return La materia.
     * @throws VertexNotFoundException si el código no pertenece a una materia.
     */
    public Materia obtenerMateria(String codigo){
        return grafo.findVertex(codigo).element();
    }
    /**
     * Agrega una materia al plan de estudios.
     * <p>
     * El estado es opcional: si es {@code null}, queda provisoriamente {@code HABILITADA} hasta que
     * se calcule según sus correlativas. Si se indica, solo puede ser {@code APROBADA}, {@code CURSADA}
     * o {@code EN_CURSO}: ya que {@code BLOQUEADA} y {@code HABILITADA} las calcula el programa.
     *
     * @param codigo Código de la materia.
     * @param nombre Nombre de la materia.
     * @param estado Estado inicial, o {@code null} para que se calcule.
     * @param anio Año al que pertenece, o {@code null} si no tiene uno definido.
     * @param cuatrimestre Cuatrimestre al que pertenece, o {@code null} si no tiene uno definido.
     * @throws IllegalArgumentException si el estado es {@code BLOQUEADA} o {@code HABILITADA}, si algún dato
     *         es inválido, o si ya existe una materia con ese código.
     */
    public void agregarMateria(String codigo, String nombre, Estado estado, Integer anio, Integer cuatrimestre){
        //Si el usuario no establece un estado, se le asigna temporalmente "habilitada"
        //luego, a medida que se le agregan correlativas el sistema lo recalcula
        if(estado == null){
            estado = Estado.HABILITADA;
        }
        else{
            //Aunque parezca contradictorio, se lanza error si el usuario por alguna razón puso 
            //el estado "habilitada" dado que por diseño no debería poder acceder al mismo
            if(estado == Estado.BLOQUEADA || estado == Estado.HABILITADA){
                throw new IllegalArgumentException("El estado debe ser: APROBADA, CURSADA, o EN_CURSO");
            }
        }
        Materia materia = new Materia(codigo, nombre, estado, anio, cuatrimestre);
        grafo.insertVertex(materia);
    }

    /**
     * Modifica los datos de una materia, conservando su estado y sus correlativas.
     * Los datos recibidos reemplazan a los actuales: código y nombre son obligatorios, y año y
     * cuatrimestre aceptan {@code null} para indicar que la materia no tiene ese dato.
     *
     * @param codigoActual Código de la materia a modificar.
     * @param codigoNuevo Nuevo código (puede ser el mismo).
     * @param nombre Nuevo nombre.
     * @param anio Nuevo año, o {@code null} si no tiene uno definido.
     * @param cuatrimestre Nuevo cuatrimestre, o {@code null} si no tiene uno definido.
     * @throws VertexNotFoundException si el código actual no pertenece a una materia.
     * @throws IllegalArgumentException si algún dato es inválido o si el código nuevo ya pertenece a otra materia.
     */
    public void modificarMateria(String codigoActual, String codigoNuevo, String nombre, Integer anio, Integer cuatrimestre){
        Vertex vertice = grafo.findVertex(codigoActual);        
        Materia materia = new Materia(codigoNuevo, nombre, vertice.element().getEstado(), anio, cuatrimestre);
        grafo.replace(vertice, materia);
    }

    //==================== MÉTODOS COMPLEJOS ====================

    /**
     * Agrega una correlatividad a una materia: cursar o aprobar la correlativa desbloquea la materia.
     * Por ejemplo, {@code agregarCorrelatividad("MAT1", "MAT2", Estado.APROBADA)} significa que MAT1
     * debe estar aprobada para habilitar MAT2.
     * Después de agregarla, recalcula el estado de la materia hija y el de las que dependen de ella:
     * si la correlativa no está cumplida, la hija pasa a {@code BLOQUEADA}.
     *
     * @param codigoPadre Código de la correlativa, la materia que hay que cursar o aprobar antes.
     * @param codigoHija Código de la materia que exige esa correlativa.
     * @param requisito Condición que debe cumplir la correlativa: CURSADA o APROBADA.
     * @throws VertexNotFoundException si alguno de los códigos no pertenece a una materia.
     * @throws IllegalArgumentException si el requisito no es CURSADA ni APROBADA, si la correlativa
     *         ya existe, o si crearía un ciclo (incluida una materia correlativa de sí misma).
     */
    public void agregarCorrelatividad(String codigoPadre, String codigoHija, Estado requisito){
        //InsertEdge se encarga que codigoPadre, codigoHija, y requisito sean válidos
        grafo.insertEdge(grafo.findVertex(codigoPadre), grafo.findVertex(codigoHija), requisito);
        recalcularEstado(grafo.findVertex(codigoHija));
    }
    
    /**
     * Elimina una materia del plan de estudios, junto con todas las correlativas que la involucran
     * (tanto las que exige como las que ella desbloquea). Su código queda libre para otra materia.
     * Después de eliminarla, recalcula el estado de las materias que ella desbloqueaba, que pueden quedar habilitadas.

     * @param codigoMateria Código de la materia a eliminar.
     * @throws VertexNotFoundException si el código no pertenece a una materia.
     */
    public void eliminarMateria(String codigoMateria){
        //findVertex se encarga de comprobar el código, y removeVertex tanto de la 
        // eliminación del vertice como de sus arcos
        Vertex materia = grafo.findVertex(codigoMateria);
        //Guardo las sucesoras antes de eliminar, porque después sus arcos ya no existen 
        //lo que me elimina la posibilidad de acceder a ellos
        Set<Vertex> sucesores = new LinkedHashSet<>();
        for(Edge arcosSucesores : grafo.succesorEdges(materia)){
            sucesores.add(grafo.opposite(materia, arcosSucesores));
        }
        grafo.removeVertex(materia);
        for(Vertex s : sucesores){
            recalcularEstado(s);
        }
    }

    /**
     * Elimina la correlatividad entre dos materias: la correlativa deja de ser requisito de la otra.
     * Después de eliminarla, recalcula el estado de la materia hija y el de las que dependen de ella:
     * si ya cumple todas sus correlativas, pasa de {@code BLOQUEADA} a {@code HABILITADA}.
     *
     * @param codigoPadre Código de la correlativa (la materia que había que cursar o aprobar antes).
     * @param codigoHija Código de la materia que la exigía.
     * @throws VertexNotFoundException si alguno de los códigos no pertenece a una materia.
     * @throws EdgeNotFoundException si la primera materia no es correlativa de la segunda.
     */
    public void eliminarCorrelatividad(String codigoPadre, String codigoHija){
        Vertex padre = grafo.findVertex(codigoPadre);
        Vertex hija = grafo.findVertex(codigoHija);
        Edge correlativa = grafo.findEdge(padre, hija);
        if(correlativa == null){
            throw new EdgeNotFoundException("La materia " + padre.element().getNombre() + " no es correlativa de " + hija.element().getNombre());
        }
        grafo.removeEdge(correlativa);
        recalcularEstado(hija);
    }
    /**
     * Cambia la condición que debe cumplir una correlativa para desbloquear una materia.
     * Después del cambio, recalcula el estado de la materia hija y el de las que dependen de ella:
     * una condición más exigente puede dejarla {@code BLOQUEADA}, y una más suave puede habilitarla.
     *
     * @param codigoPadre Código de la correlativa.
     * @param codigoHija Código de la materia que la exige.
     * @param requisitoNuevo Nueva condición: CURSADA o APROBADA.
     * @throws VertexNotFoundException si alguno de los códigos no pertenece a una materia.
     * @throws EdgeNotFoundException si la primera materia no es correlativa de la segunda.
     * @throws IllegalArgumentException si el requisito es nulo o no es CURSADA ni APROBADA.
     */
    public void modificarRequisito(String codigoPadre, String codigoHija, Estado requisitoNuevo){
        Vertex padre = grafo.findVertex(codigoPadre);
        Vertex hija = grafo.findVertex(codigoHija);
        Edge correlativa = grafo.findEdge(padre, hija);
        if(correlativa == null){
            throw new EdgeNotFoundException("La materia " + padre.element().getNombre() + " no es correlativa de " + hija.element().getNombre());
        }
        //replace se encarga de que el requisito sea válido
        grafo.replace(correlativa, requisitoNuevo);
        recalcularEstado(hija);
    }

    /**
     * Cambia el estado de una materia según el avance del usuario, y recalcula el de las materias
     * que dependen de ella. Si la materia ya tiene el estado pedido, no hace nada.
     * @param codigo Código de la materia.
     * @param nuevo Nuevo estado: APROBADA, CURSADA o EN_CURSO. Con {@code null} se quita la marca y la
     * materia pasa a HABILITADA o BLOQUEADA según sus correlativas.
     * @throws VertexNotFoundException si el código no pertenece a una materia.
     * @throws IllegalArgumentException si el estado es BLOQUEADA o HABILITADA y la materia no lo tiene
     * ya (los calcula el programa), o si la materia tiene correlativas pendientes.
     */
    public void cambiarEstado(String codigo, Estado nuevo){
        Vertex vertice = grafo.findVertex(codigo);
        Materia materia = vertice.element();
        if (nuevo == null){
            //Fuerzo BLOQUEADA para que recalcularEstado detecte el cambio y lo propague
            //Así evito copiar parte de su código
            materia.setEstado(Estado.BLOQUEADA);
            recalcularEstado(vertice);
        }
        else{
            //Me ahorro el método si el estado "nuevo" es el que ya tenía la materia
            if(nuevo != materia.getEstado()){
                //Técnicamente este if es innecesario porque por diseño la GUI no permitirá esto
                //pero como no molesta lo dejo para explicitar
                if(nuevo == Estado.BLOQUEADA || nuevo == Estado.HABILITADA){
                    throw new IllegalArgumentException("El nuevo estado debe ser: APROBADA, CURSADA, o EN_CURSO");
                }
                if(!habilitada(codigo)){
                    throw new IllegalArgumentException("Una materia con correlativas pendientes solo puede estar bloqueada");
                }
                materia.setEstado(nuevo);
                recalcularSucesoras(vertice);
            }
        }
    }

    //==================== MÉTODOS AUXILIARES ====================

    private boolean habilitada(String codigoMateria){
        Vertex vertice = grafo.findVertex(codigoMateria);
        boolean habilitada = true;
        
        //Una materia B está habilitada si para todos su predecesores se cumple que:
        //el estado de A es igual o mayor (aprobada > cursada > las demás) que el del arco
        //que la conecta con B
        for(Edge e : grafo.incidentEdges(vertice)){
            Estado estado = grafo.opposite(vertice, e).element().getEstado();
            if(estado.compareTo(e.element()) < 0){
                habilitada = false;
                break;
            }
        }
        return habilitada;
    }

    private void recalcularEstado(Vertex v){
        Materia m = v.element();
        Estado actual = m.getEstado();
        Estado nuevo = actual;
        
        if(!habilitada(m.getCodigo())){
            nuevo = Estado.BLOQUEADA;
        }
        else{
            if(actual == Estado.BLOQUEADA){
                nuevo = Estado.HABILITADA;
            }
        }
        if(actual != nuevo){
            m.setEstado(nuevo);
            recalcularSucesoras(v);
        } 
    }

    private void recalcularSucesoras(Vertex v){
        for(Edge s : grafo.succesorEdges(v)){
                recalcularEstado(grafo.opposite(v, s)); 
            }
    }
    
}