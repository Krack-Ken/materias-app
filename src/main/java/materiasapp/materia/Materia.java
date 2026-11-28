package materiasapp.materia;

import java.util.Locale;

public class Materia {
    //Atributos de instancia
    private String codigo;        //String por si algun se requiere una combinación alfanumerica
    private String nombre;
    private Estado estado; 
    private Integer anio;         //Integer por si alguna materia no tiene un año definido
    private Integer cuatrimestre; //Integer por la misma razón  que anio

    //Constructor
    public Materia(String codigo, String nombre, Estado estado, Integer anio, Integer cuatrimestre) {
        //En los primeros casos uso set para ahorrarme de repetir la Materiaalidación de los datos
        this.setCodigo(codigo);      
        this.setNombre(nombre);   
        this.setEstado(estado);
        this.anio = anio;
        this.cuatrimestre = cuatrimestre;
    }

    //Getters y Setters
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if(codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El código no puede ser nulo o Materiaacío");
        }
        //transformo todos los caracteres a minuscula para que no haya problemas al comparar
        //y elimino los espacios en blanco por la misma razón     
        this.codigo = codigo.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);     
    }
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no puede ser nulo o Materiaacío");
        }
        //transformo todos los caracteres a minuscula para que no haya problemas al comparar
        //y elimino los espacios en blanco de los extremos por la misma razón     
        this.nombre = nombre.trim().toLowerCase(Locale.ROOT);
    }
    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if(estado == null){
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        this.estado = estado;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Integer getCuatrimestre() {
        return cuatrimestre;
    }   

    public void setCuatrimestre(Integer cuatrimestre) {
        this.cuatrimestre = cuatrimestre;
    }
}
