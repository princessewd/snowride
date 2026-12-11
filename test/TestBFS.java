import model.*;

import java.util.*;

/*
 Test du parcours en largeur (BFS) sur le domaine src/DomaineFictif.txt, toujours depuis I1.
 Le BFS renvoie la liste des intersections atteignables, sans doublon. Les liaisons fermées ne sont pas empruntées : on voit donc l'impact d'une fermeture
 sur les zones accessibles du domaine.
 Pour chaque test, on affiche le titre du test puis le résultat obtenu par l'algorithme.

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestBFS {

    private static final AlgorithmesGraphes algo = new AlgorithmesGraphes();

    public static void main(String[] args) throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Intersection i1 = domaine.getIntersection(1);
        Gestionnaire gestionnaire = new Gestionnaire("admin");

        // Test 1 : tout est ouvert
        afficher("Test 1 : intersections atteignables depuis I1, tout le domaine ouvert",
                algo.bfs(domaine, i1));

        // Test 2 : fermeture de P5 (I5 -> I3), seul accès à I3 et donc à I4
        int idP5 = liaison(domaine, "P5").getId();
        gestionnaire.fermerLiaison(domaine, idP5);
        afficher("Test 2 : intersections atteignables depuis I1, avec la piste P5 (I5 -> I3) fermée",
                algo.bfs(domaine, i1));
        gestionnaire.ouvrirLiaison(domaine, idP5);

        // Test 3 : fermeture de R2 (I2 -> I5), seule remontée vers le haut du domaine
        int idR2 = liaison(domaine, "R2").getId();
        gestionnaire.fermerLiaison(domaine, idR2);
        afficher("Test 3 : intersections atteignables depuis I1, avec la remontée R2 (I2 -> I5) fermée",
                algo.bfs(domaine, i1));
        gestionnaire.ouvrirLiaison(domaine, idR2);
    }

    private static void afficher(String titre, Set<Intersection> atteignables) {
        System.out.println();
        System.out.println(titre);
        StringJoiner noms = new StringJoiner(", ");
        for (Intersection i : atteignables) noms.add(i.getNom());
        System.out.println("Résultat : " + noms);
    }

    private static Liaison liaison(Domaine domaine, String nom) {
        for (Liaison l : domaine.getLiaisons()) if (l.getNom().equals(nom)) return l;
        throw new IllegalStateException("Liaison " + nom + " absente du fichier");
    }
}
