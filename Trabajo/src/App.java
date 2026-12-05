import model.*;

public class App {
    public static void main(String[] args) throws Exception {
       IRepository repository = new BinaryRepository();
       Model modelo= new Model(repository, true);
    }
}
