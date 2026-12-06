package model;
//Imports necesarios para cultivo

import java.io.Serializable;
import java.util.ArrayList;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
public class Cultivo implements Serializable {

    //Atributos

    private UUID id;
    private String especie;
    private Familia familia;
    private String bancal;
    private LocalDate fechaSiembra;
    private int diasHastaCosecha;
    private int riegoCadaDias;
    private boolean cosechado;
    private List<Tarea> tareas;

    //Constructor
    public Cultivo(String especie,Familia familia, String bancal,LocalDate fechaSiembre, int diasHastaCosecha,int riego){
        this.id = UUID.randomUUID();
        this.especie = especie;
        this.familia = familia;
        this.bancal = bancal;
        this.fechaSiembra = fechaSiembre;
        this.diasHastaCosecha = diasHastaCosecha;
        this.riegoCadaDias = riego;
        this.cosechado = false;
        this.tareas = new ArrayList<>();
    }
    public Cultivo(){
        this.id=UUID.randomUUID();
        this.cosechado=false;
        this.tareas = new ArrayList<>();
    }

    public LocalDate getFechaCosecha() {
        return fechaSiembra.plusDays(diasHastaCosecha);
    }

    
    //Metodos
    @Override 
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cultivo cultivo = (Cultivo) o;
        return id.equals(cultivo.id);
    }
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    



    //Getters y Setters
    public UUID getId() {
        return id;
    }
    public String getEspecie() {
        return especie;
    }
    public Familia getFamilia() {
        return familia;
    }
    public String getBancal() {
        return bancal;
    }
    public LocalDate getFechaSiembra() {
        return fechaSiembra.plusDays(diasHastaCosecha);
    }
    public int getDiasHastaCosecha() {
        return diasHastaCosecha;
    }
    public int getRiegoCadaDias() {
        return riegoCadaDias;
    }
    public boolean isCosechado() {
        return cosechado;
    }
    public List<Tarea> getTareas() {
        return tareas;
    }


   //Setter de ud noimplementado pq no se puede modificar el id
    public void setEspecie(String especie) {
        this.especie = especie;
    }
    public void setFamilia(Familia familia) {
        this.familia = familia;
    }
    public void setBancal(String bancal) {
        this.bancal = bancal;
    }
    public void setFechaSiembra(LocalDate fechaSiembra) {
        this.fechaSiembra = fechaSiembra;
    }
    public void setDiasHastaCosecha(int diasHastaCosecha) {
        this.diasHastaCosecha = diasHastaCosecha;
    }
    public void setRiegoCadaDias(int riegoCadaDias) {
        this.riegoCadaDias = riegoCadaDias;
    }
    public void setCosechado(boolean cosechado) {
        this.cosechado = cosechado;
    }
    public void setTareas(List<Tarea> tareas) {
        this.tareas = tareas;
    }

    
    
}
