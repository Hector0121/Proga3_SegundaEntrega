package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.HashSet;


public class Model {
    private final IRepository repositorio;
    private final IBackupIO exportador;
    private final boolean guardarCadaOperacion;   // --save each (true) | --save exit (false)

    public Model(IRepository repositorio, IBackupIO exportador, boolean guardarCadaOperacion) {
        this.repositorio = repositorio;
        this.exportador = exportador;
        this.guardarCadaOperacion = guardarCadaOperacion;
    }

    public int cargarDatos() throws RepositoryException {
        repositorio.cargar();
        return repositorio.getTodosLosCultivos().size();
    }

    public void guardarDatos() throws RepositoryException {
        repositorio.guardar();
    }

    //guardmos si se puedue
    private void guardarSiProcede() throws RepositoryException {
        if (guardarCadaOperacion) {
            repositorio.guardar();
        }
    }

    // Validacion d parametros q le pasana al modelo

    private boolean comprobarEspecie(String especie) {
        // Solo letras (con tildes y ñ), espacios y guiones (comporbacion robusta)
        return especie != null && especie.trim().matches("[\\p{L} -]+");
    }

    private boolean comprobarBancal(String bancal) {
        return bancal != null && !bancal.trim().isEmpty();
    }

    private boolean comprobarDiasCosecha(int diasHastaCosecha) {
        return diasHastaCosecha >= 1 && diasHastaCosecha <= 730;
    }

    private boolean comprobarRiego(int riegoCadaDias, int diasHastaCosecha) {
        return riegoCadaDias >= 1 && riegoCadaDias <= diasHastaCosecha;
    }

    //Validacion de parametros de cultivo
    private void validarCultivo(String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) throws HuertoException {
        if (!comprobarEspecie(especie)) {
            throw new HuertoException("El nombre de la especie no puede estar vacío.");
        }
        if (familia == null) {
            throw new HuertoException("Debes elegir una familia válida.");
        }
        if (!comprobarBancal(bancal)) {
            throw new HuertoException("El nombre del bancal no puede estar vacío.");
        }
        if (fechaSiembra == null) {
            throw new HuertoException("La fecha de siembra no es válida.");
        }
        if (!comprobarDiasCosecha(diasHastaCosecha)) {
            throw new HuertoException("Los días hasta la cosecha deben estar entre 1 y 730.");
        }
        if (!comprobarRiego(riegoCadaDias, diasHastaCosecha)) {
            throw new HuertoException("El riego debe ser cada 1 a " + diasHastaCosecha + " días.");
        }
    }

    private void validarTarea(TipoTarea tipo, LocalDate fecha, String descripcion) throws HuertoException {
        if (tipo == null || fecha == null || descripcion == null || descripcion.trim().isEmpty()) {
            throw new HuertoException("El tipo, la fecha y la descripción son obligatorios.");
        }
    }

    private String normalizarBancal(String bancal) {
        return bancal.trim().toUpperCase();
    }

    // CRUD de cultivos

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias)
            throws HuertoException, RepositoryException {

        validarCultivo(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);

        Cultivo cultivo = new Cultivo(especie.trim(), familia, normalizarBancal(bancal),
                fechaSiembra, diasHastaCosecha, riegoCadaDias);
        generarTareas(cultivo);

        repositorio.agregarCultivo(cultivo);
        guardarSiProcede();
        return cultivo;
    }

//Ordacion de cultivos
    public ArrayList<Cultivo> getCultivosPorFecha() throws RepositoryException {
        ArrayList<Cultivo> lista = repositorio.getTodosLosCultivos();
        lista.sort((a, b) -> b.getFechaSiembra().compareTo(a.getFechaSiembra()));
        return lista;
    }

 
    public ArrayList<String> getBancales() throws RepositoryException {
        ArrayList<String> bancales = new ArrayList<>();
        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            if (!bancales.contains(c.getBancal())) {
                bancales.add(c.getBancal());
            }
        }
        Collections.sort(bancales);
        return bancales;
    }

    public ArrayList<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        String normalizado = normalizarBancal(bancal);
        ArrayList<Cultivo> resultado = new ArrayList<>();
        for (Cultivo c : getCultivosPorFecha()) {
            if (c.getBancal().equals(normalizado)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public void eliminarCultivo(Cultivo cultivo) throws RepositoryException {
        repositorio.eliminarCultivo(cultivo);
        guardarSiProcede();
    }

    public void modificarCultivo(Cultivo cultivo, String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias)
            throws HuertoException, RepositoryException {

        // Se valida antes de tocar nada: si falla, el cultivo queda como estaba
        validarCultivo(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);

        cultivo.setEspecie(especie.trim());
        cultivo.setFamilia(familia);
        cultivo.setBancal(normalizarBancal(bancal));
        cultivo.setFechaSiembra(fechaSiembra);
        cultivo.setDiasHastaCosecha(diasHastaCosecha);
        cultivo.setRiegoCadaDias(riegoCadaDias);

        generarTareas(cultivo);

        repositorio.modificarCultivo(cultivo);
        guardarSiProcede();
    }

    // -Generación de tareas

   
    private void generarTareas(Cultivo cultivo) {
        LocalDate siembra = cultivo.getFechaSiembra();
        int dias = cultivo.getDiasHastaCosecha();
        int riego = cultivo.getRiegoCadaDias();
        String especie = cultivo.getEspecie();

        cultivo.getTareas().removeIf(t -> t.isGenerada() && !t.isCompletada());

        if (!hayGeneradaCompletada(cultivo, TipoTarea.SIEMBRA)) {
            cultivo.getTareas().add(new Tarea(TipoTarea.SIEMBRA, siembra,
                    "Siembra de la especie " + especie, true));
        }

        // Riegos: sin incluir el día de siembra ni el de cosecha
        for (int dia = riego; dia < dias; dia += riego) {
            LocalDate fecha = siembra.plusDays(dia);
            if (!hayRiegoCompletadoEn(cultivo, fecha)) {
                cultivo.getTareas().add(new Tarea(TipoTarea.RIEGO, fecha,
                        "Riego de la especie " + especie, true));
            }
        }

        if (!hayGeneradaCompletada(cultivo, TipoTarea.ABONADO)) {
            cultivo.getTareas().add(new Tarea(TipoTarea.ABONADO, siembra.plusDays(dias / 2),
                    "Abonado de la especie " + especie, true));
        }

        if (!hayGeneradaCompletada(cultivo, TipoTarea.COSECHA)) {
            cultivo.getTareas().add(new Tarea(TipoTarea.COSECHA, cultivo.getFechaCosecha(),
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
            if (t.getTipo() == TipoTarea.RIEGO && t.isCompletada() && t.getFecha().equals(fecha)) {
                return true;
            }
        }
        return false;
    }

    //  CRUD de tareas

    public Tarea agregarTareaManual(Cultivo cultivo, TipoTarea tipo, LocalDate fecha,
            String descripcion) throws HuertoException, RepositoryException {
        validarTarea(tipo, fecha, descripcion);
        Tarea tarea = new Tarea(tipo, fecha, descripcion.trim(), false);   // false = manual
        cultivo.getTareas().add(tarea);
        cultivoModificado(cultivo);
        return tarea;
    }

    public void cambiarEstadoTarea(Cultivo cultivo, Tarea tarea, boolean completada)
            throws HuertoException, RepositoryException {
        comprobarPertenencia(cultivo, tarea);
        tarea.setCompletada(completada);
        cultivoModificado(cultivo);
    }

    public void modificarTarea(Cultivo cultivo, Tarea tarea, TipoTarea tipo,
            LocalDate fecha, String descripcion) throws HuertoException, RepositoryException {
        comprobarPertenencia(cultivo, tarea);
        validarTarea(tipo, fecha, descripcion);
        tarea.setTipo(tipo);
        tarea.setFecha(fecha);
        tarea.setDescripcion(descripcion.trim());
        cultivoModificado(cultivo);
    }

    public void eliminarTarea(Cultivo cultivo, Tarea tarea)
            throws HuertoException, RepositoryException {
        comprobarPertenencia(cultivo, tarea);
        cultivo.getTareas().remove(tarea);
        cultivoModificado(cultivo);
    }

    private void comprobarPertenencia(Cultivo cultivo, Tarea tarea) throws HuertoException {
        if (!cultivo.getTareas().contains(tarea)) {
            throw new HuertoException("La tarea no pertenece a este cultivo.");
        }
    }

    //OPeraciosn ed ayuda
    private void cultivoModificado(Cultivo cultivo) throws RepositoryException {
        boolean cosechado = false;
        for (Tarea t : cultivo.getTareas()) {
            if (t.getTipo() == TipoTarea.COSECHA && t.isCompletada()) {
                cosechado = true;
            }
        }
        cultivo.setCosechado(cosechado);

        repositorio.modificarCultivo(cultivo);
        guardarSiProcede();
    }

    // Metodos de ayuda para la vista

    public LocalDate hoy() {
        return LocalDate.now();
    }

    //ordanacion d tareas
    public ArrayList<Tarea> getTareasOrdenadas(Cultivo cultivo) {
        ArrayList<Tarea> tareas = new ArrayList<>(cultivo.getTareas());
        tareas.sort((a, b) -> a.getFecha().compareTo(b.getFecha()));
        return tareas;
    }

    //Rotacion

    public List<Cultivo> getConflictosRotate(String bancal, Familia family, LocalDate fechaSiembra, Cultivo excluir) throws RepositoryException{
        List<Cultivo> conflict = new ArrayList<>();
        //  Validar parametros
        if(bancal ==null || family == null || fechaSiembra == null){
            return conflict;
        }
        
        // SI la familia es OTRA no hay rotacion
        if(family==Familia.OTRAS){
            return conflict;
        }
        //Nomrlaizamos el bancal

        bancal=normalizarBancal(bancal);
        // recooremoslos cultivos
        for(Cultivo c: repositorio.getTodosLosCultivos()){

            if(c.equals(excluir)){
                continue;
            }
            if(!c.getBancal().equals(bancal)){
                continue;
            }
            if(c.getFamilia() !=family){
                continue;
            }
            boolean cercano=c.getFechaSiembra().isAfter(fechaSiembra.minusYears(3)) && c.getFechaSiembra().isBefore(fechaSiembra.plusYears(3));
           if(cercano){
                conflict.add(c);
           }

        }
        return conflict;
    }

    //Agenda
    // Como fucnionara este metodo,  pillaremos TODAS  las atareas en un rago detiempo d 0-7 dias
    //Despes eliminaremos d elaslista dnd estan tods las tareas las que estan completadas
    //or ultimo añadiremos las treas atraada
    public ArrayList<TareaCultivo> getAgenda()throws RepositoryException{
        LocalDate hoy= hoy();
        LocalDate limite= hoy.plusDays(7);
        ArrayList<TareaCultivo> agenda= new ArrayList<>();

        // Añadimos todas las tareas en ese rango
        for(Cultivo c: repositorio.getTodosLosCultivos()){
            for(Tarea t: c.getTareas()){
                if(!t.getFecha().isBefore(hoy) && !t.getFecha().isAfter(limite)){
                    agenda.add(new TareaCultivo(c,t));
                }
            }
        }

        //Eliminamos las tareas completadas

        agenda.removeIf(tc-> tc.getTarea().isCompletada());

        //Añadimos las tareas q estan atrasadas
        for(Cultivo c: repositorio.getTodosLosCultivos()){
            for(Tarea t: c.getTareas()){
                if(t.isAtrasada(hoy)){
                    agenda.add(new TareaCultivo(c,t));
                }
            }
        }
        //Ordenamso para q slagan las primeras las atrasadas

        agenda.sort((a,b)->a.getTarea().getFecha().compareTo(b.getTarea().getFecha()));

        return agenda;
    }

    //IMpor y Expor en JSOn
    public int exportarCultivos(String nombFich)throws RepositoryException, BackupIOException{
        ArrayList<Cultivo> cultivos= repositorio.getTodosLosCultivos();
        exportador.exportarCultivos(cultivos, nombFich);
        return cultivos.size();
    }
    public ArrayList<Cultivo> importarCultivos(String nombFich)throws RepositoryException, BackupIOException{
        ArrayList<Cultivo> leidos= exportador. importarCultivos(nombFich);

        Set<UUID> idsExistentes = new HashSet<>();
        for(Cultivo c:repositorio.getTodosLosCultivos()){
            idsExistentes.add(c.getId());
        }

        ArrayList<Cultivo> importados = new ArrayList<>();

        for(Cultivo c:leidos){
            if(!esImportable(c) || idsExistentes.contains(c.getId())){
                continue;
            }
            repositorio.agregarCultivo(c);
            idsExistentes.add(c.getId());
            importados.add(c);

        }
        if(!importados.isEmpty()){
            guardarSiProcede();
        }
        return importados;
    }

    //Metodos de ayuda para Json
    private boolean esImportable(Cultivo c) {
    if (c == null || c.getId() == null || c.getTareas() == null) {
        return false;
    }
    for (Tarea t : c.getTareas()) {
        if (t == null || t.getId() == null || t.getTipo() == null || t.getFecha() == null) {
            return false;
        }
    }
    try {
        validarCultivo(c.getEspecie(), c.getFamilia(), c.getBancal(), c.getFechaSiembra(),
                c.getDiasHastaCosecha(), c.getRiegoCadaDias());
    } catch (HuertoException e) {
        return false;
    }
    return true;
    }

    //Calendario
    public ArrayList<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal,TipoTarea type) throws RepositoryException{
        String bancalNomrl=(bancal==null)? null:bancal.trim().toUpperCase();
        ArrayList<TareaCultivo> result= new ArrayList<>();

        for(Cultivo c: repositorio.getTodosLosCultivos()){
            if(bancalNomrl !=null && !c.getBancal().equals(bancalNomrl)){
                continue;
                //Comprobaciones
            }
            for(Tarea t:c.getTareas()){
                if(type !=null && t.getTipo() != type){
                    continue;
                }
                if(t.getFecha().isBefore(desde) || t.getFecha().isAfter(hasta)){
                    continue;
                }
                //fitramos 
                result.add(new TareaCultivo(c, t));
            }
        }

        //Ordenamos
        result.sort((a,b) -> a.getTarea().getFecha().compareTo(b.getTarea().getFecha()));
        return result;
    }
}
