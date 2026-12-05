package view;

import java.util.Scanner;

import java.time.LocalDate;


public class InteractiveView  extends BaseView{

    Scanner sc= new Scanner(System.in);

    @Override 
    public void iniciar(){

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


}
