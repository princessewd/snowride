import model.*;
import model.AlgorithmesGraphes.Poids;

import java.util.List;

/*
 Test de l'algorithme de Dijkstra sur le domaine src/DomaineFictif.txt, toujours de I1 à I6.
 Pour chaque test, on affiche le titre du test puis le résultat obtenu par l'algorithme.

 Durées utilisées (une remontée compte sa durée + son temps d'attente) :
   R1 I1->I2 : 5 min   R2 I2->I5 : 15 min   P5 I5->I3 : 3 min   P6 I3->I6 : 2 min   P4 I5->I6 : 6 min

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestDijkstra {

    private static final AlgorithmesGraphes algo = new AlgorithmesGraphes();

    public static void main(String[] args) throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Intersection i1 = domaine.getIntersection(1);
        Intersection i6 = domaine.getIntersection(6);

        // Test 1 : aucun critère
        afficher("Test 1 : chemin le plus rapide de I1 à I6, sans aucun critère",
                algo.dijkstra(domaine, i1, i6, Poids.DUREE));

        // Test 2 : le trajet doit durer au moins 26 min, donc le chemin par I3 (25 min) est exclu
        Criteres dureeMin = new Criteres(null);
        dureeMin.setDureeMin(26);
        afficher("Test 2 : chemin le plus rapide de I1 à I6, avec une durée minimum de 26 min",
                algo.rechercherTrajet(domaine, i1, i6, dureeMin).getEtapes());

        // Test 3 : fermeture de R2 (I2 -> I5), seul accès à I5 : plus aucun chemin vers I6
        Gestionnaire gestionnaire = new Gestionnaire("admin");
        int idR2 = liaison(domaine, "R2").getId();
        gestionnaire.fermerLiaison(domaine, idR2);
        afficher("Test 2 : chemin le plus rapide de I1 à I6, avec la remontée R2 (I2 -> I5) fermée",
                algo.dijkstra(domaine, i1, i6, Poids.DUREE));
        gestionnaire.ouvrirLiaison(domaine, idR2);
    }

    private static void afficher(String titre, List<Liaison> chemin) {
        System.out.println();
        System.out.println(titre);
        System.out.println("Résultat : " + formater(chemin));
    }

    /** I1 -> I2 -> ... (x min), ou "aucun chemin" si la liste est vide. */
    private static String formater(List<Liaison> chemin) {
        if (chemin == null || chemin.isEmpty()) return "aucun chemin";
        StringBuilder sb = new StringBuilder(chemin.get(0).getDepart().getNom());
        int duree = 0;
        for (Liaison l : chemin) {
            sb.append(" -> ").append(l.getArrivee().getNom());
            duree += l.getDuree();
        }
        return sb.append(" (").append(duree).append(" min)").toString();
    }

    private static Liaison liaison(Domaine domaine, String nom) {
        for (Liaison l : domaine.getLiaisons()) if (l.getNom().equals(nom)) return l;
        throw new IllegalStateException("Liaison " + nom + " absente du fichier");
    }
}
