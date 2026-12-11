import model.*;

import java.util.*;

/*
 Test de la recherche d'itinéraire avec les critères d'un usager (Utilisateur + Criteres) sur
 src/DomaineFictif.txt. rechercherTrajet utilise Dijkstra sur le sous-graphe G'' : seules les liaisons
 ouvertes et compatibles avec les critères sont utilisées. Si aucun chemin n'existe, le trajet est vide.

 Pistes du domaine : PV = P1 ; PB = P2, P5 ; PR = P3, P4, P6, P7. Remontées : R1 (TC), R2 (TS), R3 (TSK).
 Pour chaque test, on affiche le titre du test puis le résultat obtenu.

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestRechercheTrajet {

    private static final AlgorithmesGraphes algo = new AlgorithmesGraphes();

    public static void main(String[] args) throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Gestionnaire gestionnaire = new Gestionnaire("admin");
        Intersection i1 = domaine.getIntersection(1);
        Intersection i3 = domaine.getIntersection(3);
        Intersection i6 = domaine.getIntersection(6);

        // ---------- Selon le niveau de la piste ----------
        Criteres niveauPB = new Criteres(new Utilisateur("Emma", "PB"));
        afficher("Test 1 : de I1 à I3 pour un usager de niveau PB (P5 est une piste bleue)",
                algo.rechercherTrajet(domaine, i1, i3, niveauPB));

        Criteres niveauPV = new Criteres(new Utilisateur("Léa", "PV"));
        afficher("Test 2 : de I1 à I3 pour un usager de niveau PV (aucune piste verte vers I3)",
                algo.rechercherTrajet(domaine, i1, i3, niveauPV));

        afficher("Test 3 : de I1 à I6 pour un usager de niveau PB (P4 et P6 sont des pistes rouges)",
                algo.rechercherTrajet(domaine, i1, i6, niveauPB));

        Criteres niveauPR = new Criteres(new Utilisateur("Tom", "PR"));
        afficher("Test 4 : de I1 à I6 pour un usager de niveau PR",
                algo.rechercherTrajet(domaine, i1, i6, niveauPR));

        // ---------- Selon le niveau de la piste, avec une fermeture ----------
        int idP5 = liaison(domaine, "P5").getId();
        gestionnaire.fermerLiaison(domaine, idP5);
        afficher("Test 5 : de I1 à I6 pour un usager de niveau PR, avec P5 (I5 -> I3) fermée",
                algo.rechercherTrajet(domaine, i1, i6, niveauPR));

        afficher("Test 6 : de I1 à I3 pour un usager de niveau PB, avec P5 (seule piste vers I3) fermée",
                algo.rechercherTrajet(domaine, i1, i3, niveauPB));
        gestionnaire.ouvrirLiaison(domaine, idP5);

        // ---------- Sans un type de remontée ----------
        Criteres sansTSK = new Criteres(new Utilisateur("Tom", "PR"));
        sansTSK.exclureTypeRemontee("TSK");
        afficher("Test 7 : de I1 à I6 sans téléski (TSK), R3 n'est pas sur le chemin",
                algo.rechercherTrajet(domaine, i1, i6, sansTSK));

        Criteres sansTS = new Criteres(new Utilisateur("Tom", "PR"));
        sansTS.exclureTypeRemontee("TS");
        afficher("Test 8 : de I1 à I6 sans télésiège (TS), R2 est la seule remontée vers le haut",
                algo.rechercherTrajet(domaine, i1, i6, sansTS));
    }

    private static void afficher(String titre, Trajet trajet) {
        System.out.println();
        System.out.println(titre);
        if (trajet.estVide()) System.out.println("Résultat : aucun trajet");
        else System.out.println("Résultat : " + trajet);
    }

    private static Liaison liaison(Domaine domaine, String nom) {
        for (Liaison l : domaine.getLiaisons()) if (l.getNom().equals(nom)) return l;
        throw new IllegalStateException("Liaison " + nom + " absente du fichier");
    }
}