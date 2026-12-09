package modelo.materia;

import java.util.Locale;

/**
 * Materia de un plan de estudios: código, nombre, estado, año y cuatrimestre. Las correlativas
 * no se guardan acá sino en el grafo.
 * <p>
 * Lo que identifica a la materia (código y nombre) es inmutable, porque el grafo lo usa como índice:
 * cambiarlo desde afuera lo desactualizaría. Para corregirlos hay que crear otra materia y
 * reemplazarla en el grafo. El estado, que es el avance del usuario, sí se puede modificar.
 * El año y el cuatrimestre también se cambian reemplazando la materia.
 * <p>
 * Normaliza el código (sin espacios y en mayúsculas) y el nombre (sin espacios en los extremos
 * y en mayúsculas) para facilitar la búsqueda, evitando los errores de tipeo del usuario.
 */
public class Materia {
    //Atributos de instancia
    private final String codigo;        //String por si algun se requiere una combinación alfanumerica
    private final String nombre;
    private Estado estado; 
    private final Integer anio;         //Integer por si alguna materia no tiene un año definido
    private final Integer cuatrimestre; //Integer por la misma razón  que anio

    //Constructor

    /**
     * Crea una materia aplicando las mismas reglas de validación y normalización que los check.
     * @param codigo        Código de la materia, se borran espacios y se ajusta a mayúculas todas sus letras.
     * @param nombre        Nombre de la materia, se eliminan espacios innecesarios y se ajusta a mayúsculas.
     * @param estado        Estado actual de la materia. 
     * @param anio          Año al que pertenece la materia, entre 1 y 10. Por genericidad, puede ser nulo.
     * @param cuatrimestre  Cuatrimestre al que pertenece la materia, debe ser mayor a 1. Por genericidad, puede ser nulo.
     * @throws IllegalArgumentException si el código o el nombre son nulos o están en blanco, si el estado es nulo,
     *                                  o si el año o el cuatrimestre tienen valor y están fuera de rango.
     */
    public Materia(String codigo, String nombre, Estado estado, Integer anio, Integer cuatrimestre) {
        //En los primeros casos uso check para ahorrarme de repetir la validación de los datos.
        this.codigo = checkCodigo(codigo);      
        this.nombre = checkNombre(nombre);   
        this.estado = checkEstado(estado);
        this.anio = checkAnio(anio);
        this.cuatrimestre = checkCuatrimestre(cuatrimestre);
    }

    //Getters y checks
    public String getCodigo() {
        return codigo;
    }
    /**
     * Verifica y normaliza el código de la materia, quitando todos los espacios y pasando las letras a mayúsculas.
     * <p>
     * Si la materia ya está insertada en un grafo, el código no debe cambiarse con este método:
     * el índice del grafo quedaría desactualizado. En ese caso, usar {@code replace} del grafo.
     *
     * @param codigo código de la materia.
     * @throws IllegalArgumentException si el código es nulo o está en blanco.
     */
    private String checkCodigo(String codigo) {
        if(codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El código no puede ser nulo o vacío");
        }
        //transformo todos los caracteres a mayúscula para que no haya problemas al comparar
        //y elimino los espacios en blanco por la misma razón     
        return codigo.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);     
    }
    public String getNombre() {
        return nombre;
    }
    /**
     * Verifica y normaliza el nombre de la materia, quitando los espacios de los extremos y pasando las letras a mayúsculas.
     *
     * @param nombre nombre de la materia.
     * @throws IllegalArgumentException si el nombre es nulo o está en blanco.
     */
    private String checkNombre(String nombre) {
        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no puede ser nulo o vacío");
        }
        //transformo todos los caracteres a mayúscula para que no haya problemas al comparar
        //y elimino los espacios en blanco de los extremos por la misma razón     
        return nombre.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }
    public Estado getEstado() {
        return estado;
    }
    /**
     * Verifica el estado actual de la materia.
     *
     * @param estado estado de la materia.
     * @throws IllegalArgumentException si el estado es nulo.
     */
    private Estado checkEstado(Estado estado) {
        if(estado == null){
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        return estado;
    }
    public void setEstado(Estado estado){
        this.estado = checkEstado(estado);
    }

    public Integer getAnio() {
        return anio;
    }
    /**
     * Asigna el año al que pertenece la materia.
     *
     * @param anio Nuevo año entre 1 y 10, o {@code null} si la materia no tiene un año definido.
     * @throws IllegalArgumentException si el año no es nulo y está fuera del rango 1–10.
     */
    private Integer checkAnio(Integer anio) {
        if(anio != null && (anio < 1 || anio > 10)){
            throw new IllegalArgumentException("El año debe estar entre 1 y 10, " + anio + " se sale del rango");
        }
        return anio;
    }

    public Integer getCuatrimestre() {
        return cuatrimestre;
    }   
    /**
     * Verifica el cuatrimestre al que pertenece la materia.
     *
     * @param cuatrimestre cuatrimestre mayor a 1, o {@code null} si la materia no tiene uno definido.
     * @throws IllegalArgumentException si el cuatrimestre no es nulo o es negativo o 0.
     */
    private Integer checkCuatrimestre(Integer cuatrimestre) {
        if(cuatrimestre != null && cuatrimestre < 1){
            throw new IllegalArgumentException("El cuatrimestre debe ser positivo, " + cuatrimestre + " se sale del rango");
        }
        return cuatrimestre;
    }
}
