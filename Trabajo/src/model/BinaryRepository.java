package model;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class BinaryRepository implements IRepository {

    private ArrayList<Cultivo> cult = new ArrayList<>();

    @Override 

    public void cargar() throws RepositoryException {
        // Implementación de carga desde un archivo binario
        File f = new File(System.getProperty("user.home")+File.separator+"germina.bin");
        if(!f.exists()){
            return;
        }
        try (ObjectInputStream obj= new ObjectInputStream(new FileInputStream(f))){
            
            cult=(ArrayList <Cultivo>)obj.readObject();
        } catch (IOException  | ClassNotFoundException e) {
            throw new RepositoryException("No se ha podido leer el fichero de datos germina.bin",e);
            // TODO: handle exception
        }
        
    }

    @Override 
    public  void guardar () throws RepositoryException {
        // Implementación de guardado en un archivo binario
        File f = new File(System.getProperty("user.home")+File.separator+"germina.bin");

        try (ObjectOutputStream obj = new ObjectOutputStream(new FileOutputStream(f))){
            obj.writeObject(cult);
            
        } catch (IOException e) {
            throw new RepositoryException("No se ha podido guardar el fichero de datos germina.bin",e);
        }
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
        boolean borrado = cult.remove(cultivo);

        if(!borrado){
            throw new RepositoryException("El cultivo no existe, por lo que no se puede eliminar.");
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
            throw new RepositoryException("El cultivo no existe, por lo que no se puede modificar.");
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
