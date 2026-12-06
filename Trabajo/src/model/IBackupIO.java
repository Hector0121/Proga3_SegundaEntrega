package model;

import java.util.ArrayList;
import java.util.List;

// Exportación/importación de cultivos (con sus tareas) a un formato concreto (JSON, XML...)
public interface IBackupIO {

   

    ArrayList<Cultivo> importarCultivos(String nombreFichero) throws BackupIOException;

    //Descripcion del formao
    String getDescripcion();

    void exportarCultivos(ArrayList<Cultivo> cultivos, String nombFich) throws BackupIOException;


}