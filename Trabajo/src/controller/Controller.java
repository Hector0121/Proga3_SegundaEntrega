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

    //Cud cultivos

    public ArrayList<Cultivo> geCultivosxFecha()throws RepositoryException{
        return model.getCultivosPorFecha();
    }
    //Error antado
    public ArrayList<Cultivo> getBancales()throws RepositoryException{
        return model.getBancales();
    }
    public ArrayList<Cultivo> getCultXBancal(String Bancal)throws RepositoryException{
        return model.getCultivosPorBancal(Bancal);

    }
    public void eliminarCult(Cultivo c) throws RepositoryException{
        model.eliminarCultivo(c);
    }
    public void modificarCut(Cultivo c, String especie, Familia familia, String bancal,LocalDate fechSiemb, int diasHatCosech, int riegoCadaDi) throws HuertoException, RepositoryException{
        return model.modificarCultivo(c, especie, familia, bancal, fechSiemb, diasHatCosech, riegoCadaDi);
    }

    public Tarea agregaTareaManual(Cultivo c, TipoTarea tipo, LocalDate fecha, String descp) throws HuertoException, RepositoryException{
        return model.agregarTareaManual(c, tipo, fecha, descp);
    }
    public void cambiarEstadoTarea(Cultivo c, Tarea T, boolean completed)throws HuertoException, RepositoryException{
        model.cambiarEstadoTarea(c, T, completed);
    }
    public void eliminarTarea(Cultivo c , Tarea t) throws HuertoException, RuntimeException{
        return model.eliminarTarea(c, t);

    }
    public void modificarTarea(Cultivo c, Tarea t, TipoTarea tipo, LocalDate fecha, String desc)throws HuertoException, RuntimeException{
        return model.modificarTarea(c, t, tipo, fecha, desc);
    }
}
