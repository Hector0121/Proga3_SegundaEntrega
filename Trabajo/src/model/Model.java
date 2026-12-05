package model;

public class Model {
    private IRepository repository;
    private boolean guardarOp;

    public Model(IRepository repositorio, boolean guardarOpera){
        this.repository = repositorio;  
        this.guardarOp = guardarOpera;

    }
}
