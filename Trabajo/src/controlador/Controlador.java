package controlador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.BackupIOException;
import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.Model;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;
import view.BaseView;

public class Controlador {
    private final Model modelo;
    private final BaseView vista;

    public Controlador(Model modelo, BaseView vista) {
        this.modelo = modelo;
        this.vista = vista;
    }

   

    
    public void iniciar() {
        try {
            int total = modelo.cargarDatos();
            if (total > 0) {
                vista.showMessage("Se han cargado " + total + " cultivo(s).");
            } else {
                vista.showMessage("No se han encontrado datos previos: parece la primera ejecución.");
            }
        } catch (RepositoryException e) {
            vista.showErrorMessage("No se han podido cargar los datos. " + e.getMessage());
        }
        vista.iniciar();
    }

    // guardamos el estado
    public void finalizar() {
        try {
            modelo.guardarDatos();
            vista.showMessage("Datos guardados correctamente.");
        } catch (RepositoryException e) {
            vista.showErrorMessage("No se han podido guardar los datos. " + e.getMessage());
        }
        vista.finalizar();
    }

    // - Órdenes de la vista
  

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias)
            throws HuertoException, RepositoryException {
        return modelo.agregarCultivo(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);
    }

    public ArrayList<Cultivo> getCultivosPorFecha() throws RepositoryException {
        return modelo.getCultivosPorFecha();
    }

    public ArrayList<String> getBancales() throws RepositoryException {
        return modelo.getBancales();
    }

    public ArrayList<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        return modelo.getCultivosPorBancal(bancal);
    }

    public void eliminarCultivo(Cultivo cultivo) throws RepositoryException {
        modelo.eliminarCultivo(cultivo);
    }

    public void modificarCultivo(Cultivo cultivo, String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias)
            throws HuertoException, RepositoryException {
        modelo.modificarCultivo(cultivo, especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);
    }

    public ArrayList<Tarea> getTareasOrdenadas(Cultivo cultivo) {
        return modelo.getTareasOrdenadas(cultivo);
    }

    public Tarea agregarTareaManual(Cultivo cultivo, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {
        return modelo.agregarTareaManual(cultivo, tipo, fecha, descripcion);
    }

    public void cambiarEstadoTarea(Cultivo cultivo, Tarea tarea, boolean completada)
            throws HuertoException, RepositoryException {
        modelo.cambiarEstadoTarea(cultivo, tarea, completada);
    }

    public void modificarTarea(Cultivo cultivo, Tarea tarea, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {
        modelo.modificarTarea(cultivo, tarea, tipo, fecha, descripcion);
    }

    public void eliminarTarea(Cultivo cultivo, Tarea tarea) throws HuertoException, RepositoryException {
        modelo.eliminarTarea(cultivo, tarea);
    }

    public LocalDate hoy() {
        return modelo.hoy();
    }
    //Rotacion de cultivos
    public List<Cultivo> getConflictRotacion(String bancal, Familia familia, LocalDate fechaSiembra, Cultivo excluir) throws RepositoryException{
        return modelo.getConflictosRotate(bancal, familia, fechaSiembra, excluir);
    }
    //Agenda

    public ArrayList<TareaCultivo> getAgenda()throws RepositoryException{
        return modelo.getAgenda();
    }
    //JSON
     public int exportarCultivos(String nombFich) throws RepositoryException, BackupIOException{
        return modelo.exportarCultivos(nombFich);
     }
     public ArrayList<Cultivo> importarCultivos(String nombFich) throws RepositoryException, BackupIOException{
        return modelo.importarCultivos(nombFich);
     }
    //Calendario

    public ArrayList<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea type) throws RepositoryException{
        return  modelo.getTareas(desde, hasta, bancal, type);
    }
}
