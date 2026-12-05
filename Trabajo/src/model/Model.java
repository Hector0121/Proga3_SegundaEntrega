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

        // Riego: cada 'riego' días, sin incluir el día de siembra ni el de cosecha
        for (int dia = riego; dia < dias; dia += riego) {
            cultivo.getTareas().add(new Tarea(TipoTarea.RIEGO, fechaSiembra.plusDays(dia),
                    "Riego de la especie " + especie, true));
        }

        // Abonado: a mitad del ciclo
        cultivo.getTareas().add(new Tarea(TipoTarea.ABONADO, fechaSiembra.plusDays(dias / 2),
                "Abonado de la especie " + especie, true));

        // Cosecha
        cultivo.getTareas().add(new Tarea(TipoTarea.COSECHA, fechaSiembra.plusDays(dias),
                "Cosecha de la especie " + especie, true));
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