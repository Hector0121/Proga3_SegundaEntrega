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
        //Hay q comprobar que el cultivo q nos pasan este en al AryyList
        boolean comprobar= cult.equals(cultivo);
        if(!comprobar){
            throw new RepositoryException("El cultivo no existe el cultivo(no se puede eliminar)");
        }else{
            cult.remove(cultivo);
        }

        
    }

    @Override
    public void modificarCultivo(Cultivo cultivo) throws RepositoryException {
        //modificar un cultivo
        //Vnao a recorrer al arry listapara pillar la poscion del elemnto a modificar
        //Si no lo encontramos  devolveremos un mensje y si si lo encontramos lo modificamos

        int pos=-1;
        int tam=cult.size();

        for(int i=0;i<tam;i++){
            if(cult.get(i).equals(cultivo)){
                pos=i;
                break;
            }
        }
        if(pos==-1){
            throw new RepositoryException("El cultivo no existe(no se puede modificar)");
        }else{
            cult.set(pos, cultivo);
        }
    }

    @Override
    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
        // Implementación de obtener todos los cultivos
        return new ArrayList<>(cult);
    }
}
