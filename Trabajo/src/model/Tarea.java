package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Tarea implements Serializable {
    //Atributos
    private UUID id;
    private TipoTarea tipoTarea;
    private LocalDate fecha;
    private String descripcion;
    private boolean complatada;
    private boolean generada;

    //Contructor
    public Tarea(TipoTarea tipoTarea,LocalDate fecha, String descripcion,boolean generada){
        this.id = UUID.randomUUID();
        this.tipoTarea = tipoTarea;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.complatada = false;
        this.generada = generada;
    }

    public Tarea(){
        this.id = UUID.randomUUID();
        this.complatada = false;

    }

    //Metodos
    @Override 
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tarea tarea = (Tarea) o;
        return id.equals(tarea.id);
    }

    @Override 
    public int hashCode() {
        return id.hashCode();
    }


    //Getter y Setters
    public UUID getId() {
        return id;
    }

    //NO hay setter de id

    public TipoTarea getTipoTarea() {
        return tipoTarea;
    }

    public void setTipoTarea(TipoTarea tipoTarea) {
        this.tipoTarea = tipoTarea;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isComplatada() {
        return complatada;
    }

    public void setComplatada(boolean complatada) {
        this.complatada = complatada;
    }

    public boolean isGenerada() {
        return generada;
    }

    public void setGenerada(boolean generada) {
        this.generada = generada;
    }   

    public boolean isAtrasada(LocalDate hoy){
        return !complatada && fecha.isBefore(hoy);
    }
  


}
