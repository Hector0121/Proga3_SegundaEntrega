package view;

import java.util.ArrayList;
import java.util.Scanner;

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
            System.out.println("0).Salir");
            opcion= redInt("Ingrese una opcion: ");
            switch(opcion){
                case 1:
                    nuevoCultivo();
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




    


}
