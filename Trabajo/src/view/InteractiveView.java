package view;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import model.BackupIOException;
import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;

/** Vista interactiva por consola. Solo hace E/S: la lógica de negocio es del modelo. */
public  class InteractiveView extends BaseView {

    private final Scanner scanner = new Scanner(System.in);
    //Constructro para APP
    private final boolean modoAscii;
    public InteractiveView(boolean modoAscii){
        this.modoAscii=modoAscii;
    }

    // ---------------------------------------------------------------- BaseView

    @Override
    public void iniciar() {
        try {
            boolean salir = false;
            while (!salir) {
                mostrarMenuPrincipal();
                switch (leerEntero("Opción: ", 0, 4)) {
                    case 1 : 
                        menuCultivos();
                        break;
                    case 2 : 
                        mostrarAgenda();
                        break;
                    case 3 : 
                        pendiente("Calendario");
                        break;
                    case 4 : 
                        menuJson();
                        break;
                    case 0 : {
                        controller.finalizar();
                        salir = true;
                    }
                }
            }
        } catch (NoSuchElementException e) {   // entrada cerrada (Ctrl+D / Ctrl+Z)
            showErrorMessage("Entrada cerrada.");
            controller.finalizar();
        }
    }

    @Override
    public void showMessage(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void showErrorMessage(String mensaje) {
        System.out.println("Error: " + mensaje);
    }

    @Override
    public void finalizar() {
        System.out.println("Hasta pronto.");
    }

    // Metodos para mostrar los menus

    private void mostrarMenuPrincipal() {
        System.out.println();
        System.out.println("------GERMINA ----");
        System.out.println("1. Cultivos");
        System.out.println("2. Agenda");
        System.out.println("3. Calendario");
        System.out.println("4. Exportar/importar");
        System.out.println("0. Salir");
    }

    private void pendiente(String opcion) {
        showMessage("'" + opcion + "' aún no está implementado.");
    }
    //Mostrar cultivos
    private void menuCultivos() {
        int opcion;
        do {
            System.out.println();
            System.out.println("--- CULTIVOS ---");
            System.out.println("1. Nuevo cultivo");
            System.out.println("2. Listar todos (por fecha de siembra)");
            System.out.println("3. Listar por bancal");
            System.out.println("0. Volver");
            opcion = leerEntero("Opción: ", 0, 3);
            switch (opcion) {
                case 1 :
                    nuevoCultivo();
                    break;
                case 2 :
                     listarTodos();
                     break;
                case 3:
                     listarPorBancal();
                     break;
                default : 
                showMessage("OPcion no valida");
            }
        } while (opcion != 0);
    }

    // -Altas de cultivos

    private void nuevoCultivo() {
        try {
            String especie = leerTexto("Especie: ");
            Familia familia = leerFamilia();
            String bancal = leerBancal();
            LocalDate fechaSiembra = leerFecha("Fecha de siembra (AAAA-MM-DD): ");

            if(!confirmarRotacion(bancal, familia, fechaSiembra, null)){
                showMessage("Alta cancelada");
                return;
            }
            int dias = leerEntero("Días hasta la cosecha: ");
            int riego = leerEntero("Regar cada cuántos días: ");

            controller.agregarCultivo(especie, familia, bancal, fechaSiembra, dias, riego);
            showMessage("Cultivo agregado.");
        } catch (HuertoException | RepositoryException e) {
            showErrorMessage(e.getMessage());
        }
    }

    private void listarTodos() {
        try {
            elegirYVerDetalle(controller.getCultivosPorFecha());
        } catch (RepositoryException e) {
            showErrorMessage(e.getMessage());
        }
    }

    private void listarPorBancal() {
        try {
            ArrayList<String> bancales = controller.getBancales();
            if (bancales.isEmpty()) {
                showMessage("No hay cultivos todavía.");
                return;
            }
            System.out.println("Bancales existentes:");
            for (int i = 0; i < bancales.size(); i++) {
                System.out.println((i + 1) + ". " + bancales.get(i));
            }
            int opcion = leerEntero("Elige bancal: ", 1, bancales.size());
            elegirYVerDetalle(controller.getCultivosPorBancal(bancales.get(opcion - 1)));
        } catch (RepositoryException e) {
            showErrorMessage(e.getMessage());
        }
    }

    //Muestra una lista de cultivo para elegir a uno
    private void elegirYVerDetalle(List<Cultivo> lista) {
        if (lista.isEmpty()) {
            showMessage("No hay cultivos que mostrar.");
            return;
        }
        for (int i = 0; i < lista.size(); i++) {
            Cultivo c = lista.get(i);
            System.out.println((i + 1) + ". " + c.getEspecie() + " | bancal " + c.getBancal()
                    + " | siembra " + c.getFechaSiembra()
                    + " | cosecha prevista " + c.getFechaCosecha());
        }
        int opcion = leerEntero("Elige un cultivo para ver su detalle (0 para volver): ", 0, lista.size());
        if (opcion != 0) {
            menuDetalle(lista.get(opcion - 1));
        }
    }

    // Menus de detaslles del cultivo

    private void menuDetalle(Cultivo c) {
        int opcion;
        do {
            imprimirDetalle(c);
            System.out.println();
            System.out.println("1. Modificar cultivo");
            System.out.println("2. Añadir tarea manual");
            System.out.println("3. Gestionar una tarea");
            System.out.println("4. Eliminar cultivo");
            System.out.println("0. Volver");
            opcion = leerEntero("Opción: ", 0, 4);
            switch (opcion) {
                case 1 :modificarCultivo(c);
                    break;
                case 2 : agregarTareaManual(c);
                    break;
                case 3 : gestionarTarea(c);
                    break;
                case 4 : 
                    if (eliminarCultivo(c)) {
                        opcion = 0;   // el cultivo ya no existe: salir del detalle
                    }
                    break;
                
                default :
                showErrorMessage("OPcion no valida");
            }
        } while (opcion != 0);
    }

    private void imprimirDetalle(Cultivo c) {
        System.out.println();
        System.out.println("--- DETALLE DEL CULTIVO ---");
        System.out.println("Especie: " + c.getEspecie());
        System.out.println("Familia: " + c.getFamilia());
        System.out.println("Bancal: " + c.getBancal());
        System.out.println("Fecha de siembra: " + c.getFechaSiembra());
        System.out.println("Cosecha prevista: " + c.getFechaCosecha() + " (" + c.getDiasHastaCosecha() + " días)");
        System.out.println("Riego cada " + c.getRiegoCadaDias() + " días");
        System.out.println("Estado: " + (c.isCosechado() ? "cosechado" : "en cultivo"));
        System.out.println("Tareas:");

        LocalDate hoy = controller.hoy();
        ArrayList<Tarea> tareas = controller.getTareasOrdenadas(c);
        for (int i = 0; i < tareas.size(); i++) {
            Tarea t = tareas.get(i);
            String estado = t.isCompletada() ? "COMPLETADA" : (t.isAtrasada(hoy) ? "ATRASADA" : "PENDIENTE");
            String origen = t.isGenerada() ? "" : " (MANUAL)";
            System.out.println((i + 1) + ". [" + estado + "] " + t.getFecha() + " " + t.getTipo()
                    + " - " + t.getDescripcion() + origen);
        }
    }

    private void modificarCultivo(Cultivo c) {
        String especie = c.getEspecie();
        Familia familia = c.getFamilia();
        String bancal = c.getBancal();
        LocalDate fechaSiembra = c.getFechaSiembra();
        int dias = c.getDiasHastaCosecha();
        int riego = c.getRiegoCadaDias();

        boolean seguir = true;
        while (seguir) {
            System.out.println();
            System.out.println("¿Qué quieres modificar?");
            System.out.println("1. Especie (" + especie + ")");
            System.out.println("2. Familia (" + familia + ")");
            System.out.println("3. Bancal (" + bancal + ")");
            System.out.println("4. Fecha de siembra (" + fechaSiembra + ")");
            System.out.println("5. Días hasta la cosecha (" + dias + ")");
            System.out.println("6. Riego cada (" + riego + " días)");
            System.out.println("0. Guardar cambios y volver");
            System.out.println("7. Cancelar sin guardar");
            switch (leerEntero("Opción: ", 0, 7)) {
                case 1 : especie = leerTexto("Especie: ");
                break;
                case 2 : familia = leerFamilia();
                break;
                case 3 :bancal = leerBancal();
                break;
                case 4 : fechaSiembra = leerFecha("Fecha de siembra (AAAA-MM-DD): ");
                break;
                case 5 : dias = leerEntero("Días hasta la cosecha: ");
                break;
                case 6 : riego = leerEntero("Regar cada cuántos días: ");
                break;
                case 0 : 
                    try {
                        controller.modificarCultivo(c, especie, familia, bancal, fechaSiembra, dias, riego);
                        showMessage("Cultivo modificado.");
                        seguir = false;
                    } catch (HuertoException | RepositoryException e) {
                        showErrorMessage(e.getMessage());   // se sigue en el menú para corregirlo
                    }
                    break;
                
                case 7 : seguir = false;break;
            }
        }
    }

    private boolean eliminarCultivo(Cultivo c) {
        if (!confirmar("¿Eliminar el cultivo y todas sus tareas?")) {
            return false;
        }
        try {
            controller.eliminarCultivo(c);
            showMessage("Cultivo eliminado.");
            return true;
        } catch (RepositoryException e) {
            showErrorMessage(e.getMessage());
            return false;
        }
    }

    // TRaeas

    private void agregarTareaManual(Cultivo c) {
        try {
            TipoTarea tipo = leerTipoTarea();
            LocalDate fecha = leerFecha("Fecha de la tarea (AAAA-MM-DD): ");
            String descripcion = leerTexto("Descripción: ");
            controller.agregarTareaManual(c, tipo, fecha, descripcion);
            showMessage("Tarea añadida.");
        } catch (HuertoException | RepositoryException e) {
            showErrorMessage(e.getMessage());
        }
    }

    private void gestionarTarea(Cultivo c) {
        ArrayList<Tarea> tareas = controller.getTareasOrdenadas(c);
        if (tareas.isEmpty()) {
            showMessage("Este cultivo no tiene tareas.");
            return;
        }
        int numero = leerEntero("Número de la tarea (0 para cancelar): ", 0, tareas.size());
        if (numero == 0) {
            return;
        }
        Tarea t = tareas.get(numero - 1);

        System.out.println("1. Marcar completada/pendiente");
        System.out.println("2. Modificar");
        System.out.println("3. Eliminar");
        System.out.println("0. Cancelar");
        try {
            switch (leerEntero("Opción: ", 0, 3)) {
                case 1 :
                    controller.cambiarEstadoTarea(c, t, !t.isCompletada());
                    showMessage(t.isCompletada() ? "Tarea completada." : "Tarea pendiente.");
                break;
                case 2:
                    TipoTarea tipo = leerTipoTarea();
                    LocalDate fecha = leerFecha("Nueva fecha (AAAA-MM-DD): ");
                    String descripcion = leerTexto("Nueva descripción: ");
                    controller.modificarTarea(c, t, tipo, fecha, descripcion);
                    showMessage("Tarea modificada.");
                break;
                case 3 :
                    if (confirmar("¿Eliminar esta tarea?")) {
                        controller.eliminarTarea(c, t);
                        showMessage("Tarea eliminada.");
                    }
                break;
                default :
                showErrorMessage("Opcion no valisa");
                break;
            }
        } catch (HuertoException | RepositoryException e) {
            showErrorMessage(e.getMessage());
        }
    }

    // -elección de familia/bancal/tipo

    private Familia leerFamilia() {
        Familia[] familias = Familia.values();
        System.out.println("Familias:");
        for (int i = 0; i < familias.length; i++) {
            System.out.println((i + 1) + ". " + familias[i] + " (" + familias[i].getEjemplos() + ")");
        }
        return familias[leerEntero("Elige familia: ", 1, familias.length) - 1];
    }

    private TipoTarea leerTipoTarea() {
        TipoTarea[] tipos = TipoTarea.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        return tipos[leerEntero("Elige el tipo de tarea: ", 1, tipos.length) - 1];
    }

    /** Muestra los bancales existentes y deja escribir uno (existente o nuevo). */
    private String leerBancal() {
        try {
            ArrayList<String> bancales = controller.getBancales();
            if (!bancales.isEmpty()) {
                System.out.println("Bancales existentes: " + String.join(", ", bancales));
            }
        } catch (RepositoryException e) {
            showErrorMessage(e.getMessage());
        }
        return leerTexto("Bancal (escribe uno existente o uno nuevo): ");
    }

    // Lectura d teclado (robusta)

    // Leer texto 
    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    //Leer un entero
    private int leerEntero(String mensaje) {
        return leerEntero(mensaje, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    //Leer un entero con rango x si se necesita
    private int leerEntero(String mensaje, int min, int max) {
        while (true) {
            try {
                int valor = Integer.parseInt(leerTexto(mensaje));
                if (valor >= min && valor <= max) {
                    return valor;
                }
                showErrorMessage("Introduce un número entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                showErrorMessage("Introduce un número entero válido.");
            }
        }
    }

    //Leer un echa con fromato a trvaes de LOcalDate
    private LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(leerTexto(mensaje));
            } catch (DateTimeParseException e) {
                showErrorMessage("Fecha no válida. Usa el formato AAAA-MM-DD (por ejemplo, 2027-03-15).");
            }
        }
    }

    //Pregunta de confirmacion
    private boolean confirmar(String pregunta) {
        while (true) {
            String respuesta = leerTexto(pregunta + " (s/n): ").toLowerCase();
            if (respuesta.equals("s")) return true;
            if (respuesta.equals("n")) return false;
            showErrorMessage("Responde 's' o 'n'.");
        }
    }

    //Rotacion de cultivos
    private boolean confirmarRotacion(String bancal, Familia FAMILIA, LocalDate fechaSiembra,Cultivo excluir)throws RepositoryException{
        List<Cultivo> conflictos= controller.getConflictRotacion(bancal, FAMILIA, fechaSiembra, excluir);
        if(conflictos.isEmpty()){
            return true;
        }
        showMessage("En la rotacion de este bancal hay cultivos de la misma familia, sembrados a menos de 3 años");
        for(Cultivo c : conflictos){
            System.out.println(c.getEspecie()+"(siembra" + c.getFechaCosecha() + ")");
        }
        return confirmar("Desea continua?");
    }

    //MEnu de agenda
    //Mostaramos las tareas q hay , y pedimos un numero para  cambiar la tarea si esta hecha o no
    private void mostrarAgenda(){
        try{
            while (true) {
                ArrayList<TareaCultivo> agenda= controller.getAgenda();
                if(agenda.isEmpty()){
                    showErrorMessage("NO hay tareas pendientes en los prox 7 dias");
                    return;
                }
                LocalDate hoy= controller.hoy();
                System.out.println("|---AGENDA---|");
                for(int i=0;i<agenda.size();i++){
                    Tarea t=agenda.get(i).getTarea();
                    Cultivo c=agenda.get(i).getCultivo();
                    String estado= t.isAtrasada(hoy)? "ATRASADA": "PENDIENTE";
                    System.out.println((i+1)+estado+t.getFecha()+t.getTipo()+c.getEspecie()+ "Bancal:"+c.getBancal() + "-"+t.getDescripcion());
                }
                int num;
                do{
                    num=leerEntero("Num  d l tarea ha marcar como completada (0 sino quieres marcar inguna)");
                }while(num <0 || num>agenda.size());
                if(num==0){
                    return;
                }
                TareaCultivo elegida= agenda.get(num-1);
                controller.cambiarEstadoTarea(elegida.getCultivo(), elegida.getTarea(),true);
                showMessage("Tarea Completada con exito");
                }

        }catch(HuertoException | RepositoryException e){
            showErrorMessage(e.getMessage());
        }
    }
    // menu de exportar Json

    private void menuJson(){
        System.out.println("---Exportar/importar---");
        System.out.println("1.Expo cultivos");
        System.out.println("2.Imprt cultivos");
        System.out.println("0.Salir");
        //Le metemosun rango con la fucion  pq no hacemos case en este caso 
        int opcion= leerEntero("Introduce opcion",0,2);
        if(opcion==0){
            return;
        }

        String nombre = leerTexto("Nombre del fichero (en tu carpeta de usuario): ");
        try {
            if (opcion == 1) {
                int n = controller.exportarCultivos(nombre);
                showMessage("Exportados " + n + " cultivo(s) a " + nombre);
            } else {
                ArrayList<Cultivo> importados = controller.importarCultivos(nombre);
                if (importados.isEmpty()) {
                    showMessage("No se ha importado ningún cultivo (duplicados o no válidos).");
                } else {
                    showMessage("Importados " + importados.size() + " cultivo(s):");
                    for (Cultivo c : importados) {
                        System.out.println(" - " + c.getEspecie() + " (bancal " + c.getBancal() + ")");
                    }
                }
            }
        } catch (RepositoryException | BackupIOException e) {
            showErrorMessage(e.getMessage());
        }

    }
}
