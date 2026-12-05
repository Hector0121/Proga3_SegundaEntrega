import model.*;
import view.*;
import controller.*;

public class App {
    public static void main(String[] args) throws Exception {
       IRepository repository = new BinaryRepository();
       Model modelo= new Model(repository, true);
       BaseView vista = new InteractiveView();
        Controller controlador = new Controller(modelo, vista);

        vista.setControlador(controlador);
        controlador.iniciar();
        
    }
}
