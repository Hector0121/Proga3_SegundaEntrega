package view;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.*;
import model.*;


import java.time.LocalDate;


public class InteractiveView  extends BaseView{

    Scanner sc= new Scanner(System.in);
    //Menus
    @Override 
    public void iniciar(){
        int opcion;
        do{
            System.out.println("|----GERMINA----|");
            System.out.println("1).Nuevo Cultivo");
            System.out.println("2.)Listar todos los cutivos");
            System.out.println("3.)Lstar cultvos por bancal");
            System.out.println("0).Salir");
            opcion= redInt("Ingrese una opcion: ");
            switch(opcion){
                case 1:
                    nuevoCultivo();
                    break;
                case 2:
                    listarTodosCultivos();
                    break;
                case 3:
                    listarxBancal();
                    break;
                case 0:
                    finalizar();
                    break;
                default:
                    System.out.println("Opcion invalida. Intente nuevamente.");
                    break; 
            } 

        } while(opcion!=0);
    }

    // mostrar detaslles del cult

    public void imprimirDetallesDCult(Cultivo c){
        System.out.println("|----DETALLES DEL CULTIVO----");
        System.out.println("Especie:"+c.getEspecie());
        System.out.println("Familia:"+c.getFamilia());
         System.out.println("Bancal: " + c.getBancal());
        System.out.println("Fecha de siembra: " + c.getFechaSiembra());
        System.out.println("Cosecha prevista: " + c.getDiasHastaCosecha());
        System.out.println("Riego cada " + c.getRiegoCadaDias() + " días");
        System.out.println("Estado: " + (c.isCosechado() ? "cosechado" : "en cultivo"));
        System.out.println("|TAREAS:");
        LocalDate hoy=controller.diaHoy();

        ArrayList<Tarea>tareas =controller.getTareaOrdFech(c);

        int tam=tareas.size();

        for(int i=0;i<tam;i++){
            Tarea t= tareas.get(i);
            String marca =t.isComplatada() ? "COMPLETED":(t.isAtrasada(hoy) ? "ATRASADA" : "PENDIENTE");
            String origen=t.isGenerada() ? "":"(MANUAL)";

            System.out.println(i+1+"-"+ marca + " "+ t.getFecha() + " " + t.getTipoTarea() + " " + t.getDescripcion() + "-" + origen);

        }
        
    }

    @Override 
    public void showErrorMessage(String mensaje){
        System.out.println(mensaje);
    }
    
    @Override 
    public void showMessage(String mensaje){
        System.out.println(mensaje);
    }
    @Override 
    public void finalizar(){
        System.out.println("Finalizando la aplicacion...");
    }
    //Metodos de lectura por teclado

    //Aplicamos un control

    private String redaText(String prom1){
        System.out.println(prom1);
        return sc.nextLine();
    }

    private int  redInt(String prom2){
       while(true){
            System.out.println(prom2);
            String input = sc.nextLine();
            try{
                return Integer.parseInt(input);
            }catch(NumberFormatException e){
                System.out.println("Error: Por favor ingrese un número entero válido.");
            }
        }
    }
    private LocalDate redDate(String prom3){
        while(true){
            System.out.println(prom3);
            String input = sc.nextLine();
            try{
                return LocalDate.parse(input);
            }catch(Exception e){
                System.out.println("Error: Por favor ingrese una fecha válida en formato YYYY-MM-DD.");
            }
        }
    }

    //Metodos de nuevoCultivo y failia

    private void nuevoCultivo(){
        String especie= redaText("Ingrese el nombre de la especie: ");
    //Aqui va la familia
        Familia nombreFamilia=leerFamilia();
        String bancal= redaText("Ingrese el nombre del bancal: ");
        LocalDate fechaSiembra= redDate("Ingrese la fecha de siembra (YYYY-MM-DD): ");
        int diasHastaCosecha= redInt("Ingrese los días hasta la cosecha: ");
        int riegoCadaDias= redInt("Ingrese cada cuantos días se debe regar: ");

        try{
            controller.agregarCultivo(especie,nombreFamilia,bancal,fechaSiembra,diasHastaCosecha,riegoCadaDias);
            showMessage("Cultivo agregado exitosamente.");
        }catch(Exception e){
            showErrorMessage(e.getMessage());
        }
    }

    private Familia leerFamilia(){
        Familia[] familias=Familia.values();
        int total=familias.length;
        showMessage("Familias que possemos:");
        for(int i=0;i<total;i++){
            showMessage((i+1)+")."+familias[i]);
        }

        String nombreFamilia=redaText("Ingrese el nombre de la familia: ");
        nombreFamilia=nombreFamilia.toUpperCase();
        do{
            for(int i=0;i<total;i++){
                if(nombreFamilia.equals(familias[i].name())){
                    return familias[i];
                }
            }
            nombreFamilia=redaText("Familia no valida. Ingrese nuevamente: ");
            nombreFamilia=nombreFamilia.toUpperCase();
        }while(true);
    }


    //CURD d cultivos

    private void listarTodosCultivos(){
        try {
            ArrayList<Cultivo> list= controller.geCultivosxFecha();
            if(list.isEmpty()){
                showErrorMessage("NO hay cultivos q mostrar");
                return ;
            }
            for(int i=0;i<list.size();i++){
                Cultivo c=list.get(i);
                 System.out.println((i + 1) + ". " + c.getEspecie() + " | bancal " + c.getBancal()
                    + " | siembra " + c.getFechaSiembra()
                    + " | cosecha prevista " + c.getDiasHastaCosecha());
            }
                int opc=redInt("Introduce el cultivo para ver detalles (0 para salir)");

            while(opc <0 ||  opc > list.size()){
                showErrorMessage("Error opcion no valida");
                opc=redInt("Introduce el cultivo de nuevo:");
            }

            if(opc !=0){
                imprimirDetallesDCult(list.get(opc-1));
            }
        } catch (Exception e) {
            showErrorMessage(e.getMessage());
        }

    }

    //Listar por bancal:
    private void listarPorBancal() {
    try {
        // 1. Elegir el bancal
        ArrayList<String> bancales = controller.getBancales();
        if (bancales.isEmpty()) {
            showMessage("No hay cultivos todavía.");
            return;
        }
        System.out.println("Bancales existentes:");
        for (int i = 0; i < bancales.size(); i++) {
            System.out.println((i + 1) + ". " + bancales.get(i));
        }
        int opBancal = redInt("Elige bancal: ");
        while (opBancal < 1 || opBancal > bancales.size()) {
            showErrorMessage("Elige un número entre 1 y " + bancales.size() + ".");
            opBancal = redInt("Elige bancal: ");
        }

        // 2. Listar los cultivos de ese bancal y elegir uno
        ArrayList<Cultivo> lista = controller.getCultXBancal((bancales.get(opBancal - 1)));
        for (int i = 0; i < lista.size(); i++) {
            Cultivo c = lista.get(i);
            System.out.println((i + 1) + ". " + c.getEspecie() + " | bancal " + c.getBancal()
                    + " | siembra " + c.getFechaSiembra()
                    + " | cosecha prevista " + c.getRiegoCadaDias());
        }
        int opcion = redInt("Elige un cultivo para ver su detalle (0 para volver): ");
        while (opcion < 0 || opcion > lista.size()) {
            showErrorMessage("Elige un número entre 0 y " + lista.size() + ".");
            opcion = redInt("Elige un cultivo para ver su detalle (0 para volver): ");
        }
        if (opcion != 0) {
            imprimirDetallesDCult((lista.get(opcion - 1)));
        }
    } catch (RepositoryException e) {
        showErrorMessage(e.getMessage());
    }
    }
    //Menu para  la gestion del crud de listas

    private void menuTareas(Cultivo c) {
        int opcion;
        do {
            imprimirDetallesDCult(c);
            System.out.println("\n1. Modificar cultivo");
            System.out.println("2. Añadir tarea manual");
            System.out.println("3. Gestionar una tarea");
            System.out.println("4. Eliminar cultivo");
            System.out.println("0. Volver");
            opcion = redInt("Opción: ");
            switch (opcion) {
                case 1:
                    modificarCultivo(c);
                    break;
                case 2:
                    agregarTareaManual(c);
                    break;
                case 3:
                    gestionarTarea(c);
                    break;
                case 4:
                    if (eliminarCultivo(c)) {
                        opcion = 0;      // el cultivo ya no existe: salir del detalle
                    }
                    break;
                case 0:
                    break;
                default:
                    showErrorMessage("Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }


    //Funciones de apoyo al crud
    private boolean confirmar(String pregunta) {
        while (true) {
            String r = redaText(pregunta + " (s/n): ").toLowerCase();
            if (r.equals("s")) {
                return true;
            }
            if (r.equals("n")) {
                return false;
            }
            showErrorMessage("Responde s o n.");
        }
    }

    private TipoTarea leerTipoTarea() {
        TipoTarea[] tipos = TipoTarea.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);
        }
        int opcion = redInt("Elige el tipo de tarea: ");
        while (opcion < 1 || opcion > tipos.length) {
            showErrorMessage("Elige un número entre 1 y " + tipos.length + ".");
            opcion = redInt("Elige el tipo de tarea: ");
        }
        return tipos[opcion - 1];
    }


    private Tarea elegirTarea(Cultivo c) {
        ArrayList<Tarea> tareas = controller.getTareaOrdFech(c);
            if (tareas.isEmpty()) {
            showMessage("Este cultivo no tiene tareas.");
            return null;
        }
        int n = redInt("Número de la tarea (0 para cancelar): ");
        while (n < 0 || n > tareas.size()) {
            showErrorMessage("Elige un número entre 0 y " + tareas.size() + ".");
            n = redInt("Número de la tarea (0 para cancelar): ");
        }
        if (n == 0) {
            return null;
        }
        return tareas.get(n - 1);
    }


    //Crud
    private void agregarTareaManual(Cultivo c) {
        try {
            TipoTarea tipo = leerTipoTarea();
            LocalDate fecha = redDate("Fecha de la tarea (AAAA-MM-DD): ");
            String descripcion = redaText("Descripción: ");
            controller.agregaTareaManual(c, tipo, fecha, descripcion)
            showMessage("Tarea añadida.");
        } catch (HuertoException | RepositoryException e) {
            showErrorMessage(e.getMessage());
        }
    }

    private void gestionarTarea(Cultivo c) {
        Tarea t = elegirTarea(c);
        if (t == null) {
            return;
        }
        System.out.println("1. Marcar completada/pendiente");
        System.out.println("2. Modificar");
        System.out.println("3. Eliminar");
        System.out.println("0. Cancelar");
        int opcion = redInt("Opción: ");
        try {
            switch (opcion) {
                case 1:
                    controller.cambiarEstadoTarea(c, t, !t.isCompletada());
                    mostrarMensaje(t.isCompletada() ? "Tarea completada." : "Tarea pendiente.");
                    break;
                case 2:
                    TipoTarea tipo = leerTipoTarea();
                    LocalDate fecha = redDate("Nueva fecha (AAAA-MM-DD): ");
                    String descripcion = redaText("Nueva descripción: ");
                    controller.modificarTarea(c, t, tipo, fecha, descripcion);
                    showMessage("Tarea modificada.");
                    break;
                case 3:
                    if (confirmar("¿Eliminar esta tarea?")) {
                        controller.eliminarTarea(c, t);
                        showMessage("Tarea eliminada.");
                    }
                    break;
                case 0:
                    break;
                default:
                    showErrorMessage("Opción no válida.");
                    break;
            }
        } catch (HuertoException | RepositoryException e) {
        showErrorMessage(e.getMessage());
        }
    }

    // Devuelve true si el cultivo se ha eliminado
    private boolean eliminarCultivo(Cultivo c) {
        if (!confirmar("¿Eliminar el cultivo y todas sus tareas?")) {
            return false;
        }
        try {
            controller.eliminarCult(c);;
            showMessage("Cultivo eliminado.");
            return true;
        } catch (RepositoryException e) {
            showErrorMessage(e.getMessage());
            return false;
        }
    }
    private void modificarCultivo(Cultivo c){

        String espc =c.getEspecie();
        Familia familia =c.getFamilia();
        String bacal=c.getBancal();
        LocalDate fechSimb=c.getFechaSiembra();
        int diasHastCosech=c.getDiasHastaCosecha();
        int riegoXdias=c.getRiegoCadaDias();
        int opc;
        do{
            System.out.println("1.)Especie");
            System.out.println("2.)familia");
            System.out.println("3.)Bancal");
            System.out.println("4.)Fecha de Siembra");
            System.out.println("5.)Dias hasta la cosecha");
            System.out.println("6.)Reigo cada dia");
            System.out.println("0.)Salir ");
            opc=redInt("Introduce opcion:");

            switch (opc) {
                case 1:
                    espc =redaText("Introduce el nombre de la especie:");
                    
                    break;
                case 2:
                    familia =leerFamilia();
                    break;
                case 3:
                    bacal= redaText("Introduce el bancal");
                    break;
                case 4:
                    fechSimb=redDate("Introudce la echa de siembra");
                    break;
                case 5:
                    diasHastCosech=redInt("Introudce los dias hasta la cosecha");
                    break;
                case 6:
                    riegoXdias= redInt("Introduce el numeorde veces q se riego el cultivo");
                    break;
                default:
                    showErrorMessage("OPcion no valida");
                    break;
            }
        }while(opc !=0);
        
        try {
            controller.modificarCut(c, espc, familia, bacal, fechSimb, riegoXdias, opc);
        } catch (Exception e) {
            showErrorMessage(e.getMessage());
        }
    }
}

    



