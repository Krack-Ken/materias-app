package materiasapp.materia;

import java.util.Locale;

/**
 * Objeto que almacena los componentes clave de una materia a excepción de las correlativas
 * que se almacenan en el grafo
 * Normaliza el codigo y el nombre para facilitar la búsqueda de materias, evitando al máximo
 * los errores por typo del usuario.
 */
public class Materia {
    //Atributos de instancia
    private String codigo;        //String por si algun se requiere una combinación alfanumerica
    private String nombre;
    private Estado estado; 
    private Integer anio;         //Integer por si alguna materia no tiene un año definido
    private Integer cuatrimestre; //Integer por la misma razón  que anio

    //Constructor

    /**
     * Crea una materia aplicando las mismas reglas de validación y normalización que los set.
     * @param codigo        Código de la materia, se borran espacios y se ajusta a mayúculas todas sus letras.
     * @param nombre        Nombre de la materia, se eliminan espacios innecesarios y se ajusta a minúsculas.
     * @param estado        Estado actual de la materia. 
     * @param anio          Año al que pertenece la materia, entre 1 y 10. Por genericidad, puede ser nulo.
     * @param cuatrimestre  Cuatrimestre al que pertenece la materia, entre 1 y N. Por genericidad, puede ser nulo.
     * @throws IllegalArgumentException si el código o el nombre son nulos o están en blanco, si el estado es nulo,
     *                                  o si el año o el cuatrimestre tienen valor y están fuera de rango.
     * @throws IllegalArgumentException si el código o el nombre son nulos o están en blanco, o si el estado es nulo. 
     */
    public Materia(String codigo, String nombre, Estado estado, Integer anio, Integer cuatrimestre) {
        //En los primeros casos uso set para ahorrarme de repetir la validación de los datos.
        this.setCodigo(codigo);      
        this.setNombre(nombre);   
        this.setEstado(estado);
        this.setAnio(anio);
        this.setCuatrimestre(cuatrimestre);
    }

    //Getters y Setters
    public String getCodigo() {
        return codigo;
    }
    /**
     * Asigna el código de la materia, quitando todos los espacios y pasando las letras a mayúsculas.
     * <p>
     * Si la materia ya está insertada en un grafo, el código no debe cambiarse con este método:
     * el índice del grafo quedaría desactualizado. En ese caso, usar {@code replace} del grafo.
     *
     * @param codigo Nuevo código de la materia.
     * @throws IllegalArgumentException si el código es nulo o está en blanco.
     */
    public void setCodigo(String codigo) {
        if(codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El código no puede ser nulo o vacío");
        }
        //transformo todos los caracteres a mayúscula para que no haya problemas al comparar
        //y elimino los espacios en blanco por la misma razón     
        this.codigo = codigo.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);     
    }
    public String getNombre() {
        return nombre;
    }
    /**
     * Asigna el nombre de la materia, quitando los espacios de los extremos y pasando las letras a minúsculas.
     *
     * @param nombre Nuevo nombre de la materia.
     * @throws IllegalArgumentException si el nombre es nulo o está en blanco.
     */
    public void setNombre(String nombre) {
        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no puede ser nulo o vacío");
        }
        //transformo todos los caracteres a minuscula para que no haya problemas al comparar
        //y elimino los espacios en blanco de los extremos por la misma razón     
        this.nombre = nombre.trim().toLowerCase(Locale.ROOT);
    }
    public Estado getEstado() {
        return estado;
    }
    /**
     * Asigna el estado actual de la materia.
     *
     * @param estado Nuevo estado de la materia.
     * @throws IllegalArgumentException si el estado es nulo.
     */
    public void setEstado(Estado estado) {
        if(estado == null){
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        this.estado = estado;
    }

    public Integer getAnio() {
        return anio;
    }
    /**
     * Asigna el año al que pertenece la materia.
     *
     * @param anio Nuevo año entre 1 y 10, o {@code null} si la materia no tiene un año definido.
     * @throws IllegalArgumentException si el año no es nulo y está fuera del rango 1–10.
     * @param anio Nuevo año, o {@code null} si la materia no tiene un año definido.
     */
    public void setAnio(Integer anio) {
        if(anio != null && (anio < 1 || anio > 10)){
            throw new IllegalArgumentException("El año debe estar entre 1 y 10, " + anio + " se sale del rango");
        }
        this.anio = anio;
    }

    public Integer getCuatrimestre() {
        return cuatrimestre;
    }   
    /**
     * Asigna el cuatrimestre al que pertenece la materia.
     *
     * @param cuatrimestre Nuevo cuatrimestre entre 1 y N, o {@code null} si la materia no tiene uno definido.
     * @throws IllegalArgumentException si el cuatrimestre no es nulo y está fuera del rango 1–N.
     */
    public void setCuatrimestre(Integer cuatrimestre) {
        if(cuatrimestre != null && cuatrimestre < 1){
            throw new IllegalArgumentException("El cuatrimestre debe ser positivo, " + cuatrimestre + " se sale del rango");
        }
        this.cuatrimestre = cuatrimestre;
    }
}
