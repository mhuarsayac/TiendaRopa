import ui.App;
import views.MainView;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--consola")) {
            // Interfaz de consola original (mismos Controllers)
            new MainView().ejecutar();
        } else {
            // Interfaz gráfica (Swing)
            App.iniciar();
        }
    }
}
