package model;
import java.util.ArrayList;

public class BinaryRepository implements IRepository {

    private ArrayList<Cultivo> cult = new ArrayList<>();

    @Override 

    public void cargar() throws RepositoryException {
        // Implementación de carga desde un archivo binario
    }

    @Override 
    public  void guardar () throws RepositoryException {
        // Implementación de guardado en un archivo binario
    }

    @Override  
    public Cultivo agregarCultivo(Cultivo cultivo) throws RepositoryException {
        // Implementación de agregar un cultivo
        cult.add(cultivo);
        return cultivo;
    }

    @Override
    public void eliminarCultivo(Cultivo cultivo) throws RepositoryException {
        // Implementación de eliminar un cultivo
        //Hay q comprobar que elcultivo q nos pasan este en al AryyList
        
    }

    @Override
    public void modificarCultivo(Cultivo cultivo) throws RepositoryException {
        // Implementación de modificar un cultivo
    }

    @Override
    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
        // Implementación de obtener todos los cultivos
        return new ArrayList<>(cult);
    }
}
