import controller.ControleurConsole;
import controller.ControleurSaisie;
import java.util.Scanner;
import view.VueConsole;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ControleurConsole application = new ControleurConsole(new ControleurSaisie(scanner), new VueConsole());
        try {
            application.lancer();
        } catch (IllegalStateException e) {
            // Fin de la saisie
            System.out.println();
            System.out.println("Au revoir !");
        }
    }
}
