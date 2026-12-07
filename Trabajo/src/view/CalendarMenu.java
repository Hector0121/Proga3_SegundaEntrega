package view;


import es.usal.progiii.calendar.ConsoleCalendar;
import es.usal.progiii.calendar.EventStyle;


import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;

public class CalendarMenu {
    //Atributos
    private final Controlador controlador;
    private final InteractiveView view;
    private  final boolean modoAscii;
    private final ConsoleCalendar calendario= new ConsoleCalendar();

     private boolean vistMensual=true;
     private LocalDate reference;
     private String filterBancal=null;
     private TipoTarea filterTypeTask= null;

     //Constructor

     public  CalendarMenu (Controlador controlador, InteractiveView view, boolean modoAscii){
        this.controlador=controlador;
        this.view=view;
        this.modoAscii=modoAscii;
        this.calendario.setModoAscii(modoAscii);
     }
     //Metdos de la clase calendarios
     //Case del menu con sus "metodos"/funcions dentro de cada case dp d la opcion
     public void ejecutar(){
        reference=controlador.hoy();
        vistMensual=true;
        filterBancal=null;
        filterTypeTask=null;

        boolean salir=false;// bandera para salir de while

        while(!salir){
            dibujar();
            mostraOpc();
            int opci=view.leerEntero("Opcion",0,9);
            switch (opci) {
                case 1:
                    vistMensual=true;
                    break;
                case 2:
                    vistMensual=false;
                    break;
                case 3:
                    reference=vistMensual?reference.minusMonths(1) : reference.minusWeeks(1);
                    break;
                case 4:
                    reference=vistMensual ? reference.plusMonths(1): reference.plusWeeks(1);
                    break;
                case 5:
                    reference=view.leerFecha("Introduce la fecha a la q quieres acceder: ");
                    break;
                case 6:
                    reference=controlador.hoy();
                    break;
                case 7:
                    elegirBancal();
                    break;
                case 8:
                    filterTypeTask= view.leerTipoTarea();
                    break;
                case 9:
                    filterBancal=null;
                    filterTypeTask=null;
                    break;
                case 0:
                    salir=true;
                    break;
            
                
            }
        }

     }

     //Dibujo del calendario
     private void dibujar(){
        LocalDate hoy = controlador.hoy();
        calendario.limpiarEventos();
        calendario.setHoy(hoy);
        calendario.setSubtitulo("Bancal:" + (filterBancal==null ? "todos" : filterBancal ) + "|Types: " + (filterTypeTask==null? "todos": filterTypeTask));
     
        //Rnago de fechas a mostra(no queremos un calendario ifinito)

        LocalDate desde;
        LocalDate hasta;
        if(vistMensual){
            YearMonth mes= YearMonth.from(reference);
            desde=mes.atDay(1);
            hasta=mes.atEndOfMonth();
            //Vamos a mostr solo un mus 
        }else{
            desde=reference.with(DayOfWeek.MONDAY);
            hasta=desde.plusDays(6);
        }

        //try-catch

        try {
            ArrayList<TareaCultivo> tareas= controlador.getTareas(desde, hasta, filterBancal,filterTypeTask);
            String separatos=modoAscii ? "-" : ".";

            for(TareaCultivo tc :tareas){
                Tarea t=tc.getTarea();
                String txt=t.getTipo() + separatos + tc.getCultivo().getEspecie() + "("+tc.getCultivo().getBancal()+")";calendario.agregarEvento(t.getFecha(),txt,estilio(t, hoy));
            }
        } catch (RepositoryException e) {
            // TODO: handle exception
            view.showErrorMessage(e.getMessage());
        }
        if(vistMensual){
            calendario.imprimirMes(YearMonth.from(reference));
        }else{
            calendario.imprimirSemana(reference);
        }
    }
     //Eligmos el estilo 
     private EventStyle estilio(Tarea t, LocalDate hoy){
        if(t.isCompletada()){
            return EventStyle.COMPLETADO;
        }
        if(t.isAtrasada(hoy)){
            return  EventStyle.ATRASADO;
        }
        return EventStyle.NORMAL; //Son metodos del. jar
     }
     //System.out del menu lo dividimos para mejorar la lectura al igualq en al vista
     private void mostraOpc(){
        System.out.println("|------CALENDARIO------|");
        System.out.println("1.)Vista mensual \t 2.)Vista semanal");
        System.out.println("3.)Anteiror \t 4.)Siguiente");
        System.out.println("5.)Ir a una fecha\t 6.)Volver al dia de hoy");
        System.out.println("7.)Filtrar por bancal \t 8.)Filtrar por tipo de tarea");
        System.out.println("9.)Quitar filtros \t 0.)Volver al menu principal");

     }
     private void elegirBancal(){
        try {
            ArrayList<String> bancales =controlador.getBancales();
            if(bancales.isEmpty()){
                view.showErrorMessage("Todavía no hay bancales.");
                return;
            }
            System.out.println("Bnacales existentes");
            for(int i=0;i<bancales.size();i++){
                System.out.println((i+1)+".)"+ bancales.get(i));
            }
            int opcion=view.leerEntero("Introduce el numero del bancal", 1, bancales.size());
            filterBancal=bancales.get(opcion-1);
        } catch (Exception e) {
            // TODO: handle exception
            view.showErrorMessage(e.getMessage());
        }
     }

}
