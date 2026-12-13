package view;

import java.util.Collection;
import java.util.List;
import model.EtudeFermeture;
import model.Liaison;
import model.Trajet;

public class VueConsole {

    // Titres et menus
    public void afficherBanniere() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("               SNOWRIDE");
        System.out.println("========================================");
    }

    public void afficherTitre(String titre) {
        System.out.println();
        System.out.println("---- " + titre + " ----");
    }

    public void afficherMenu(String titre, String optionZero, String... options) {
        afficherTitre(titre);
        for (int i = 0; i < options.length; i++) {
            System.out.println("[" + (i + 1) + "] " + options[i]);
        }
        System.out.println("[0] " + optionZero);
    }

    public void afficher(String message) {
        System.out.println(message);
    }

    // Pistes et remontées
    public void afficherListeNumerotee(List<? extends Liaison> liaisons) {
        for (int i = 0; i < liaisons.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + Format.decrire(liaisons.get(i)));
        }
    }

    public void afficherEtat(String titre, Collection<? extends Liaison> liaisons) {
        afficherTitre(titre);
        if (liaisons.isEmpty()) {
            System.out.println("  (aucune)");
            return;
        }
        for (Liaison l : liaisons) {
            System.out.println("  " + (l.estOuvert() ? "OUVERTE  " : "FERMÉE   ") + Format.decrire(l));
        }
    }

    // Trajets
    public void afficherTrajet(String titre, Trajet trajet) {
        System.out.println();
        System.out.println(titre + " " + trajet.getDepart().getNom() + " -> " + trajet.getArrivee().getNom());
        for (String ligne : Format.etapes(trajet).split("\n")) {
            System.out.println("  " + ligne);
        }
    }

    // Analyse
    public void afficherEtudeFermeture(EtudeFermeture etude) {
        afficherTitre("Conséquences de la fermeture");
        System.out.println("Intersections devenues inaccessibles depuis la station : " + Format.noms(etude.getIntersectionsIsolees()));
        System.out.println("Intersections d'où l'on ne peut plus rentrer à la station : " + Format.noms(etude.getPerteRetour()));
        System.out.println("  dont encore accessibles (skieurs piégés)             : " + Format.noms(etude.getIntersectionsPiegees()));
        if (etude.estCritique()) {
            System.out.println("=> Fermeture CRITIQUE : une partie du domaine est coupée de la station.");
        } else {
            System.out.println("=> Fermeture sans conséquence sur l'accès au domaine.");
        }
    }
}
