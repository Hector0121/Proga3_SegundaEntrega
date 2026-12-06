package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Tarea implements Serializable {
    //Atributos
    private UUID id;
    private TipoTarea tipo;
    private LocalDate fecha;
    private String descripcion;
    private boolean completada;
    private boolean generada;

    //Contructor
    public Tarea(TipoTarea tipoTarea,LocalDate fecha, String descripcion,boolean generada){
        this.id = UUID.randomUUID();
        this.tipo = tipoTarea;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.completada = false;
        this.generada = generada;
    }

    public Tarea(){
        this.id = UUID.randomUUID();
        this.completada = false;

    }
    public boolean isAtrasada(LocalDate hoy) {
        return !completada && fecha.isBefore(hoy);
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

    public TipoTarea getTipo() { 
        return tipo;
     }
    public void setTipo(TipoTarea tipo) {
         this.tipo = tipo;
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
    public boolean isCompletada() { 
        return completada; 
    }
    public void setCompletada(boolean completada) {
         this.completada = completada; 
        }
    public boolean isGenerada() { 
        return generada;
     }
  


}
