package view;
import controller.Controller;
public abstract class  BaseView {

    protected Controller controller;
    public void setControlador(Controller c){
        this.controller=c;
    }

    public abstract void iniciar();
    public abstract void finalizar();
    public abstract void showErrorMessage(String mensaje);
    public abstract void showMessage(String mensaje);

   



    
}
