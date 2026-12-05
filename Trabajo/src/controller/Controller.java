package controller;

import model.*;
import java.time.LocalDate;
import view.BaseView;
import java.util.ArrayList;


public class Controller {
    private Model model;
    private BaseView view;
    
    //Contructor
    public Controller (Model model, BaseView view){
        this.model=model;
        this.view=view;
    }

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException{
        return model.agregarCultivo(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);

    }

    public void iniciar(){
        view.iniciar();
    }
    public void finalizar(){
        view.finalizar();
    }

    //Metodos prar ordenar
    public LocalDate diaHoy(){
        return model.hoy();
    }

    public ArrayList<Tarea> getTareaOrdFech(Cultivo c){
        return model.getTareasOrd(c);
    }

    
}
