import model.*;

import java.util.*;

/*
 Test du DFS récursif (parcours de glisse) sur le domaine src/DomaineFictif.txt, toujours depuis I1.
 Le DFS avec retour en arrière cherche les cycles qui partent de I1 et y reviennent (parcours de glisse)
 et ne garde que ceux qui respectent les critères de l'usager (nombre de descentes, durée).
 Il renvoie la liste des cycles faisables, ou une liste vide si aucun cycle n'est réalisable.
 Pour chaque test, on affiche le titre du test puis le résultat obtenu par l'algorithme.

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestDFS {

    private static final AlgorithmesGraphes algo = new AlgorithmesGraphes();
    private static final int PROFONDEUR_MAX = 8;   // nombre maximal de liaisons dans un parcours

    public static void main(String[] args) throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Intersection i1 = domaine.getIntersection(1);

        // Test 1 : contrainte sur le nombre de descentes
        Criteres descentes = new Criteres(null);
        descentes.setNbDescentesMin(2);
        descentes.setNbDescentesMax(3);
        descentes.setDureeMax(40);
        afficher("Test 1 : parcours de glisse depuis I1, entre 2 et 3 descentes et 40 min maximum",
                algo.rechercherParcoursGlisse(domaine, i1, descentes, PROFONDEUR_MAX));

        // Test 2 : contrainte sur la durée
        Criteres duree = new Criteres(null);
        duree.setDureeMin(30);
        duree.setDureeMax(33);
        afficher("Test 2 : parcours de glisse depuis I1, entre 30 et 33 min",
                algo.rechercherParcoursGlisse(domaine, i1, duree, PROFONDEUR_MAX));

        // Test 3 : critères impossibles à satisfaire (le plus court cycle avec une descente dure 11 min)
        Criteres impossible = new Criteres(null);
        impossible.setNbDescentesMin(1);
        impossible.setDureeMax(10);
        afficher("Test 3 : parcours de glisse depuis I1, au moins 1 descente en 10 min maximum",
                algo.rechercherParcoursGlisse(domaine, i1, impossible, PROFONDEUR_MAX));
    }

    private static void afficher(String titre, List<Trajet> parcours) {
        System.out.println();
        System.out.println(titre);
        if (parcours.isEmpty()) {
            System.out.println("Résultat : aucun parcours");
            return;
        }
        System.out.println("Résultat : " + parcours.size() + " parcours");
        for (Trajet t : parcours) {
            // I1 -R1-> I2 -P1-> I1 : le nom de la liaison est affiché, car deux liaisons
            // peuvent relier les mêmes intersections (ex. remontée R1 ou piste P1 de I2 à I1)
            StringBuilder chemin = new StringBuilder(t.getDepart().getNom());
            for (Liaison l : t.getEtapes()) chemin.append(" -").append(l.getNom()).append("-> ").append(l.getArrivee().getNom());
            System.out.println("  " + chemin );
            System.out.println(" (" + t.getDureeTotale() + " min, " + t.getNbDescentes() + " descentes)");
        }
    }
}
