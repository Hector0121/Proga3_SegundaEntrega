package model;

import java.util.List;

// Exportación/importación de cultivos (con sus tareas) a un formato concreto (JSON, XML...)
public interface IBackupIO {

    void exportarCultivos(List<Cultivo> cultivos, String nombreFichero) throws BackupIOException;

    List<Cultivo> importarCultivos(String nombreFichero) throws BackupIOException;

    //Descripcion del formao
    String getDescripcion();
}