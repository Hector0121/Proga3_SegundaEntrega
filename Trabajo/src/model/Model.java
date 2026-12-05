package model;
import java.time.LocalDate;
import java.util.ArrayList;

public class Model {
    private IRepository repository;
    private boolean guardarOp;

    public Model(IRepository repositorio, boolean guardarOpera){
        this.repository = repositorio;  
        this.guardarOp = guardarOpera;

    }


    //Metodos de validacion de paramentros
    private  boolean comprobarEspecie(String especie){
        boolean  comprobable =false;
        if(especie !=null && especie.length()>0 &&(!especie.trim().matches("[\\p{L}-]+"))){
            comprobable=true; //El parametro es valido
            
        }
        return comprobable;

    }


    private boolean combrobarFamily(Familia familia){
        boolean compr=false;
        if(familia !=null){
            compr=true; //El parametro es valido
        }
        return compr;
    }

    private boolean combrobarBacal(String bancal){
         //Ojo no lo normalizamos en este metodo
        boolean compr=false;
        if(bancal !=null && bancal.length()>0){
            compr=true; //El parametro es valido
        }
    return compr;
    }
    private boolean combrobarFechaSiembra(LocalDate fechaSiembra){
        boolean compr=false;
        if(fechaSiembra !=null){
            compr=true; 
        }
        return compr;
    }
    private boolean combrobardiasCosecha(int diasHastaCosecha){
        boolean compr=false;
        if(diasHastaCosecha<1 || diasHastaCosecha>750){
            compr=true; 
        }
        return compr;
    }
    private boolean combrobaRiego(int riegoCadaDias,int diasHastaCosecha){
        boolean compr=false;
        if(riegoCadaDias<1 || riegoCadaDias>diasHastaCosecha){
            compr=true; //El parametro es valido
        }
        return compr;
    }

    //Metodos
    public Cultivo agregarCultivo(String especie, Familia familia,String bancal,LocalDate fechaSiembra,int diasHastaCosecha,int riegoCadaDias)throws RepositoryException,HuertoException{
        // Validacion de los paramentros
        boolean controlador=true;
        if((controlador =comprobarEspecie(especie))==false){
            throw new HuertoException("El nombre de la especie no es valido");
        }else{
            especie.trim();
        }
        controlador=true;
        if((controlador =combrobarFamily(familia))==false){
            throw new HuertoException("La familia no es valida");
        }
        controlador=true;
        if((controlador =combrobarBacal(bancal) )==false){
            throw new HuertoException("El nombre del bacal no es valido");
        }else{
            //Normalizo el bancal
            bancal = bancal.toUpperCase();
        }
        controlador=true;
        if((controlador =combrobarFechaSiembra(fechaSiembra))==false){
            throw new HuertoException("La fecha de siembra no es valida");
        }
        controlador=true;
        if((controlador =combrobardiasCosecha(diasHastaCosecha))==false){
            throw new HuertoException("El numero de dias hasta la cosecha no es valido");
        }
        controlador=true;
        if((controlador =combrobaRiego(riegoCadaDias,diasHastaCosecha))==false){
            throw new HuertoException("La frecuencia de riego no es valida");
        }

        //Creamos el cultivo on el contructor
        Cultivo cultivo= new Cultivo(especie,familia,bancal,fechaSiembra,diasHastaCosecha,riegoCadaDias);
        
        //Generamos las tareas de ese cultivo
        generarTarea(cultivo);

        //Guardamos el cultivo
        repository.agregarCultivo(cultivo);
        //Devolvemos el cultivo como pide el metodo
        return cultivo;

    }
    private void generarTarea(Cultivo cultivo){
        //Vamos a agregar las tareas del cultio q nos han pasado
        //Para ello necesitaremos:
        LocalDate fechaSiembra = cultivo.getFechaSiembra();
        int dias = cultivo.getDiasHastaCosecha();
        String especie = cultivo.getEspecie();

        //Simbra
        cultivo.getTareas().add(new Tarea (TipoTarea.SIEMBRA,fechaSiembra,"Siembra d la especie" +especie,true));

        //Riego
        cultivo.getTareas().add(new Tarea(TipoTarea.REIGO,fechaSiembra.plusDays(dias),"Riego de la especie" +especie,true));

        //Abonao
        // Se abona cada mitad de ciclo

        cultivo.getTareas().add(new Tarea(TipoTarea.ABONADO,fechaSiembra.plusDays(dias/2),"Abonado de la especie" +especie,true));

        //Cosecha
        cultivo.getTareas().add(new Tarea(TipoTarea.COSECHA,fechaSiembra.plusDays(dias),"Cosecha de la especie" +especie,true));
    }

    public LocalDate hoy(){
        return LocalDate.now();
    }
    //Ordenar Tareas
    //Ordenamso por fechas

    public ArrayList<Tarea> getTareasOrd(Cultivo c){
        ArrayList<Tarea> tareas = new ArrayList<>(c.getTareas());
        tareas.sort((a,b) ->a.getFecha().compareTo(b.getFecha()));
        return tareas;


    }

    
}
