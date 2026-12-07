

import controller.*;
import model.*;
import view.*;


public class App {
    public static void main(String[] args) {
        boolean guardarCadaOperacion = false;   // por defecto: --save exit
        boolean modoAscii = false;

        // 1. Leer los parámetros
        try {
            int i = 0;
            while (i < args.length) {
                if (args[i].equals("--save")) {
                    i++;
                    if (i >= args.length) {
                        throw new IllegalArgumentException("Falta el valor de --save");
                    }
                    if (args[i].equals("each")) {
                        guardarCadaOperacion = true;
                    } else if (args[i].equals("exit")) {
                        guardarCadaOperacion = false;
                    } else {
                        throw new IllegalArgumentException("Valor no válido para --save: " + args[i]);
                    }
                } else if (args[i].equals("--ascii")) {
                    modoAscii = true;
                } else {
                    throw new IllegalArgumentException("Parámetro desconocido: " + args[i]);
                }
                i++;
            }
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.err.println("Uso: java -jar germina.jar [--save each|exit] [--ascii]");
            System.exit(1);
            
        }

        // 2. Montar el MVC (las instancias concretas dependen de los parámetros)
        IRepository repositorio = new BinaryRepository();
        IBackupIO exportador = new JSONBackupIO();
        Model modelo = new Model(repositorio, exportador, guardarCadaOperacion);
        BaseView vista = new InteractiveView(modoAscii);
        Controller controlador = new Controller(modelo, vista);

        vista.setControlador(controlador);
        controlador.iniciar();
    }
}