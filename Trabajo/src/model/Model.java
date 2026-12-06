package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;

public class Model {
    private IRepository repository;
    private boolean guardarOp;

    public Model(IRepository repositorio, boolean guardarOpera) {
        this.repository = repositorio;
        this.guardarOp = guardarOpera;
    }

    
    //validación de parámetros
    // Todos devuelven true si el parámetro es VÁLIDO
    

    private boolean comprobarEspecie(String especie) {
        // Solo letras (con tildes y ñ), espacios y guiones
        return especie != null && especie.trim().matches("[\\p{L} -]+");
    }

    private boolean combrobarFamily(Familia familia) {
        return familia != null;
    }

    private boolean combrobarBacal(String bancal) {
        // Ojo: no lo normalizamos en este método
        return bancal != null && !bancal.trim().isEmpty();
    }

    private boolean combrobarFechaSiembra(LocalDate fechaSiembra) {
        return fechaSiembra != null;
    }

    private boolean combrobardiasCosecha(int diasHastaCosecha) {
        return diasHastaCosecha >= 1 && diasHastaCosecha <= 730;
    }

    private boolean combrobaRiego(int riegoCadaDias, int diasHastaCosecha) {
        return riegoCadaDias >= 1 && riegoCadaDias <= diasHastaCosecha;
    }


    // CRUD de cultivos


    // C: crear
    public Cultivo agregarCultivo(String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias)
            throws RepositoryException, HuertoException {

        // 1. Validación de los parámetros
        if (!comprobarEspecie(especie)) {
            throw new HuertoException("El nombre de la especie no es válido");
        }
        if (!combrobarFamily(familia)) {
            throw new HuertoException("La familia no es válida");
        }
        if (!combrobarBacal(bancal)) {
            throw new HuertoException("El nombre del bancal no es válido");
        }
        if (!combrobarFechaSiembra(fechaSiembra)) {
            throw new HuertoException("La fecha de siembra no es válida");
        }
        if (!combrobardiasCosecha(diasHastaCosecha)) {
            throw new HuertoException("Los días hasta la cosecha deben estar entre 1 y 730");
        }
        if (!combrobaRiego(riegoCadaDias, diasHastaCosecha)) {
            throw new HuertoException("El riego debe ser cada 1 a " + diasHastaCosecha + " días");
        }

        // 2. Normalización (una vez validado todo)
        especie = especie.trim();
        bancal = bancal.trim().toUpperCase();

        // 3. Creamos el cultivo con el constructor
        Cultivo cultivo = new Cultivo(especie, familia, bancal, fechaSiembra,
                diasHastaCosecha, riegoCadaDias);

        // 4. Generamos las tareas de ese cultivo
        generarTarea(cultivo);

        // 5. Guardamos el cultivo
        repository.agregarCultivo(cultivo);
        if (guardarOp) {
            repository.guardar();
        }

        // 6. Devolvemos el cultivo como pide el método
        return cultivo;
    }

    //Cultivos x fecha
    public ArrayList<Cultivo> getCultivosPorFecha() throws RepositoryException {
        ArrayList<Cultivo> lista = repository.getTodosLosCultivos();
        lista.sort((a, b) -> b.getFechaSiembra().compareTo(a.getFechaSiembra()));
        return lista;
    }

    //Bancales
    public ArrayList<String> getBancales() throws RepositoryException {
        ArrayList<String> bancales = new ArrayList<>();
        for (Cultivo c : repository.getTodosLosCultivos()) {
            if (!bancales.contains(c.getBancal())) {
                bancales.add(c.getBancal());
            }
        }
        Collections.sort(bancales);
        return bancales;
    }

    //Ord cult x Bancal
    public ArrayList<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        String normalizado = bancal.trim().toUpperCase();
        ArrayList<Cultivo> resultado = new ArrayList<>();
        for (Cultivo c : getCultivosPorFecha()) {
            if (c.getBancal().equals(normalizado)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    // eliminar el cultivo (
    public void eliminarCultivo(Cultivo cultivo) throws RepositoryException {
        repository.eliminarCultivo(cultivo);
        if (guardarOp) {
            repository.guardar();
        }
    }
    //Modificar cultivos

    public void modificarCultivo(Cultivo c, String especie, Familia familia,String bancal,LocalDate fechSiemb, int diasHastaCoasech, int reigoCadaDia) throws HuertoException,RepositoryException{

        //Comporbacion de parametros:
        if (!comprobarEspecie(especie)) {
            throw new HuertoException("El nombre de la especie no es válido");
        }
        if (!combrobarFamily(familia)) {
            throw new HuertoException("La familia no es válida");
        }
        if (!combrobarBacal(bancal)) {
            throw new HuertoException("El nombre del bancal no es válido");
        }
        if (!combrobarFechaSiembra(fechSiemb)) {
            throw new HuertoException("La fecha de siembra no es válida");
        }
        if (!combrobardiasCosecha(diasHastaCoasech)) {
            throw new HuertoException("Los días hasta la cosecha deben estar entre 1 y 730");
        }
        if (!combrobaRiego(reigoCadaDia, diasHastaCoasech)) {
            throw new HuertoException("El riego debe ser cada 1 a " + diasHastaCoasech + " días");
        }
        especie = especie.trim();
        bancal = bancal.trim().toUpperCase();

        c.setEspecie(especie);
        c.setFamilia(familia);
        c.setBancal(bancal);
        c.setFechaSiembra(fechSiemb);
        c.setDiasHastaCosecha(diasHastaCoasech);
        c.setRiegoCadaDias(reigoCadaDia);

        regenerarTareas(c);

        repository.modificarCultivo(c);
        if(guardarOp){
            repository.guardar();
        }

    }



    
    // Generación  de tareas
   

    private void generarTarea(Cultivo cultivo) {
        // Vamos a agregar las tareas del cultivo que nos han pasado
        // Para ello necesitamos:
        LocalDate fechaSiembra = cultivo.getFechaSiembra();
        int dias = cultivo.getDiasHastaCosecha();
        int riego = cultivo.getRiegoCadaDias();
        String especie = cultivo.getEspecie();

        // Siembra
        cultivo.getTareas().add(new Tarea(TipoTarea.SIEMBRA, fechaSiembra,
                "Siembra de la especie " + especie, true));

        // Riego
        for (int dia = riego; dia < dias; dia += riego) {
            cultivo.getTareas().add(new Tarea(TipoTarea.RIEGO, fechaSiembra.plusDays(dia),
                    "Riego de la especie " + especie, true));
        }

        // Abonado a mitad del ciclo
        cultivo.getTareas().add(new Tarea(TipoTarea.ABONADO, fechaSiembra.plusDays(dias / 2),
                "Abonado de la especie " + especie, true));

        // Cosecha
        cultivo.getTareas().add(new Tarea(TipoTarea.COSECHA, fechaSiembra.plusDays(dias),
                "Cosecha de la especie " + especie, true));
    }

    //Crud de tareas

    public Tarea agregarTareaManual(Cultivo cultivo, TipoTarea tipo, LocalDate fecha,
            String descripcion) throws HuertoException, RepositoryException {
        if (tipo == null || fecha == null || descripcion == null || descripcion.trim().isEmpty()) {
            throw new HuertoException("El tipo, la fecha y la descripción son obligatorios");
        }
        Tarea tarea = new Tarea(tipo, fecha, descripcion.trim(), false);   // false = manual
        cultivo.getTareas().add(tarea);

        repository.modificarCultivo(cultivo);
        if (guardarOp) {
            repository.guardar();
        }
        return tarea;
    }

    public void cambiarEstadoTarea(Cultivo cultivo, Tarea tarea, boolean completada)
            throws HuertoException, RepositoryException {
        comprobarPertenencia(cultivo, tarea);
        tarea.setComplatada(completada);
        if (tarea.getTipoTarea() == TipoTarea.COSECHA) {
            cultivo.setCosechado(completada);       // regla de la p. 8 del PDF
        }

        repository.modificarCultivo(cultivo);
        if (guardarOp) {
            repository.guardar();
        }
    }

    public void eliminarTarea(Cultivo cultivo, Tarea tarea)
            throws HuertoException, RepositoryException {
        comprobarPertenencia(cultivo, tarea);
        cultivo.getTareas().remove(tarea);

        repository.modificarCultivo(cultivo);
        if (guardarOp) {
            repository.guardar();
        }
    }

    public void modificarTarea(Cultivo cultivo, Tarea tarea, TipoTarea tipo,
            LocalDate fecha, String descripcion) throws HuertoException, RepositoryException {
        comprobarPertenencia(cultivo, tarea);
        if (tipo == null || fecha == null || descripcion == null || descripcion.trim().isEmpty()) {
            throw new HuertoException("El tipo, la fecha y la descripción son obligatorios");
        }
        tarea.setTipoTarea(tipo);
        tarea.setFecha(fecha);
        tarea.setDescripcion(descripcion.trim());

        // Por si se ha cambiado el tipo de una cosecha completada
        boolean cosechado = false;
        for (Tarea t : cultivo.getTareas()) {
            if (t.getTipoTarea() == TipoTarea.COSECHA && t.isComplatada()) {
                cosechado = true;
            }
        }
        cultivo.setCosechado(cosechado);

        repository.modificarCultivo(cultivo);
        if (guardarOp) {
            repository.guardar();
        }
    }

    private void comprobarPertenencia(Cultivo cultivo, Tarea tarea) throws HuertoException {
        if (!cultivo.getTareas().contains(tarea)) {
            throw new HuertoException("La tarea no pertenece a este cultivo");
        }
    }
    private void regenerarTareas(Cultivo cultivo) {
        LocalDate siembra = cultivo.getFechaSiembra();
        int dias = cultivo.getDiasHastaCosecha();
        int riego = cultivo.getRiegoCadaDias();
        String especie = cultivo.getEspecie();

        // 1. Borrar las generadas que siguen pendientes
        cultivo.getTareas().removeIf(t -> t.isGenerada() && !t.isCompletada());

        // 2. Siembra
        if (!hayGeneradaCompletada(cultivo, TipoTarea.SIEMBRA)) {
            cultivo.getTareas().add(new Tarea(TipoTarea.SIEMBRA, siembra,
                    "Siembra de la especie " + especie, true));
        }

        // 3. Riegos (sin incluir el día de siembra ni el de cosecha)
        for (int dia = riego; dia < dias; dia += riego) {
            LocalDate fecha = siembra.plusDays(dia);
            if (!hayRiegoCompletadoEn(cultivo, fecha)) {
                cultivo.getTareas().add(new Tarea(TipoTarea.RIEGO, fecha,
                        "Riego de la especie " + especie, true));
            }
        }

        // 4. Abonado
        if (!hayGeneradaCompletada(cultivo, TipoTarea.ABONADO)) {
            cultivo.getTareas().add(new Tarea(TipoTarea.ABONADO, siembra.plusDays(dias / 2),
                    "Abonado de la especie " + especie, true));
        }

        // 5. Cosecha
        if (!hayGeneradaCompletada(cultivo, TipoTarea.COSECHA)) {
            cultivo.getTareas().add(new Tarea(TipoTarea.COSECHA, siembra.plusDays(dias),
                    "Cosecha de la especie " + especie, true));
        }
    }

    private boolean hayGeneradaCompletada(Cultivo cultivo, TipoTarea tipo) {
        for (Tarea t : cultivo.getTareas()) {
            if (t.getTipo() == tipo && t.isGenerada() && t.isCompletada()) {
                return true;
            }
        }
        return false;
    }

    private boolean hayRiegoCompletadoEn(Cultivo cultivo, LocalDate fecha) {
        for (Tarea t : cultivo.getTareas()) {
            if (t.getTipo() == TipoTarea.RIEGO && t.isCompletada()
                    && t.getFecha().equals(fecha)) {
                return true;
            }
        }
        return false;
    }

    //Para la vista

    public LocalDate hoy() {
        return LocalDate.now();
    }

    // Tareas de un cultivo ordenadas por fecha (más próxima primero)
    public ArrayList<Tarea> getTareasOrd(Cultivo c) {
        ArrayList<Tarea> tareas = new ArrayList<>(c.getTareas());
        tareas.sort((a, b) -> a.getFecha().compareTo(b.getFecha()));
        return tareas;
    }
}