package view;


import controlador.Controlador;
public abstract class  BaseView {

    protected Controlador controlador;
    public void setControlador(Controlador c){
        this.controlador=c;
    }

    public abstract void iniciar();
    public abstract void finalizar();
    public abstract void showErrorMessage(String mensaje);
    public abstract void showMessage(String mensaje);

   



    
}
