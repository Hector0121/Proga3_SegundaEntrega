package model;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
public  class JSONBackupIO implements IBackupIO {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(LocalDate.class, new LocalDateAdapter().nullSafe()).create();

    //Ruta del fichero
    private Path ruta(String nombFich)throws BackupIOException{
        //Controlamos lo parametros(el nombr dl ficero)
        if(nombFich == null || nombFich.trim().isEmpty()){
            throw new BackupIOException("Debes indicar un nombre de fichero.");
        }
        return  Paths.get(System.getProperty("user.home"),nombFich.trim());
    }

    @Override
    public void exportarCultivos(ArrayList<Cultivo> cultivos, String nombFich)throws BackupIOException{
        Path ruta= ruta(nombFich);
        //Try-catch  obligatorio
        try {
            //Escribirmos
            String json =gson.toJson(cultivos);
            Files.write(ruta, json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new BackupIOException("No se ha podido escribir el fichero de exportación.",e);
        }
    } 

    @Override 
    public ArrayList<Cultivo> importarCultivos(String nombFich) throws BackupIOException{

        Path ruta=ruta(nombFich);
        // Controlamos la ruta
        if(!Files.exists(ruta)){
            throw new BackupIOException("El fichero indicado no existe en tu carpeta de usuario.");
        }
        //TRY-CATCH
        try {
            //LECTURA y guardado
            String cont =Files.readString(ruta,StandardCharsets.UTF_8);
            Cultivo[] leidos=gson.fromJson(cont, Cultivo[].class);
            if(leidos==null){
                throw new BackupIOException("El fichero está vacío.");
            }
            return  new ArrayList<>(Arrays.asList(leidos));
        } catch (IOException | JsonParseException  | DateTimeException e) {
            throw new BackupIOException(("No se ha podido leer el fichero: el contenido no es un JSON válido de cultivos."));
        }
    }

    @Override 
    public String getDescripcion(){
        return "JSON";
    }

}
