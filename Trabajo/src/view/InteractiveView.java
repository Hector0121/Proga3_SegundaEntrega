package view;

import java.util.Scanner;

import model.Familia;

import java.time.LocalDate;


public  abstract class InteractiveView  extends BaseView{

    Scanner sc= new Scanner(System.in);

    @Override 
    public void iniciar(){
        int opcion;
        do{
            System.out.println("|----GERMINA----|");
            System.out.println("1).Nuevo Cultivo");
            System.out.println("2).Salir");
            opcion= redInt("Ingrese una opcion: ");
            switch(opcion){
                case 1:
                    nuevoCultivo();
                    break;
                case 2:
                    System.out.println("Saliendo del programa...");
                    break;
                default:
                    System.out.println("Opcion invalida. Intente nuevamente.");
                    break;  

        }while(opcion!=2);
    }

    @Override 
    public void ShowErrorMessage(String mensaje){
        System.out.println(mensaje);
    }
    
    @Override 
    public void ShowMessage(String mensaje){
        System.out.println(mensaje);
    }
    @Override 
    public void finalizar(){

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
            ShowMessage("Cultivo agregado exitosamente.");
        }catch(Exception e){
            ShowErrorMessage(e.getMessage());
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
