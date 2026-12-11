import model.*;

import java.util.*;

/*
 Tests unitaires des classes Utilisateur, Trajet et Domaine sur le domaine src/DomaineFictif.txt
 (6 intersections, 11 liaisons : 4 remontées et 7 pistes).
 Pour chaque test, on affiche le titre du test puis le résultat obtenu.

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestClasses {

    public static void main(String[] args) throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");

        // ---------------- Utilisateur ----------------
        Utilisateur emma = new Utilisateur("Emma", "PB");
        System.out.println();
        System.out.println("Test 1 : un usager de niveau PB peut-il emprunter les pistes PV, PB, PR, PN ?");
        System.out.println("Résultat : PV=" + emma.peutEmprunter("PV") + ", PB=" + emma.peutEmprunter("PB")
                + ", PR=" + emma.peutEmprunter("PR") + ", PN=" + emma.peutEmprunter("PN"));

        System.out.println();
        System.out.println("Test 2 : un usager de niveau PB peut-il emprunter une piste de niveau inconnu (PX) ?");
        System.out.println("Résultat : " + emma.peutEmprunter("PX"));

        System.out.println();
        System.out.println("Test 3 : créer un usager de niveau inconnu (XX)");
        try {
            new Utilisateur("Paul", "XX");
            System.out.println("Résultat : aucune erreur (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
        }

        // ---------------- Trajet ----------------
        Trajet trajet = new Trajet(domaine.getIntersection(1));
        System.out.println();
        System.out.println("Test 4 : trajet vide au départ de I1");
        System.out.println("Résultat : " + trajet + " | vide = " + trajet.estVide()
                + " | arrivée = " + trajet.getArrivee());

        trajet.ajouterEtape(liaison(domaine, "R1"));
        trajet.ajouterEtape(liaison(domaine, "R2"));
        trajet.ajouterEtape(liaison(domaine, "P5"));
        System.out.println();
        System.out.println("Test 5 : trajet I1 -> I3 par R1, R2, P5 (durée des remontées = trajet + attente)");
        System.out.println("Résultat : " + trajet);

        Trajet copie = trajet.copier();
        trajet.retirerDerniereEtape();
        System.out.println();
        System.out.println("Test 6 : retirer la dernière étape (P5), la copie faite avant ne doit pas changer");
        System.out.println("Résultat : original = " + trajet);
        System.out.println("           copie    = " + copie);

        // ---------------- Domaine ----------------
        System.out.println();
        System.out.println("Test 7 : contenu du domaine chargé");
        System.out.println("Résultat : " + domaine.getIntersections().size() + " intersections, "
                + domaine.getLiaisons().size() + " liaisons, station = " + domaine.getStationBase().getNom()
                + ", " + domaine.getPistesOuvertes().size() + " pistes ouvertes, "
                + domaine.getRemonteesOuvertes().size() + " remontées ouvertes");

        Gestionnaire gestionnaire = new Gestionnaire("admin");
        Liaison p7 = liaison(domaine, "P7");
        gestionnaire.fermerLiaison(domaine, p7.getId());
        System.out.println();
        System.out.println("Test 8 : sous-graphe temps réel G' avec la piste P7 fermée");
        System.out.println("Résultat : G' = " + domaine.sousGrapheTempsReel().getLiaisons().size()
                + " liaisons, le domaine garde " + domaine.getLiaisons().size() + " liaisons");
        gestionnaire.ouvrirLiaison(domaine, p7.getId());

        Criteres criteres = new Criteres(emma);
        System.out.println();
        System.out.println("Test 9 : sous-graphe G'' d'un usager de niveau PB (pistes PV et PB + toutes les remontées)");
        System.out.println("Résultat : G'' = " + domaine.sousGrapheSelonCriteres(criteres).getLiaisons().size() + " liaisons");

        Domaine copieDomaine = domaine.copier();
        copieDomaine.getLiaison(liaison(domaine, "R2").getId()).setOuvert(false);
        System.out.println();
        System.out.println("Test 10 : fermer R2 dans une copie du domaine, R2 doit rester ouverte dans l'original");
        System.out.println("Résultat : R2 dans la copie = " + copieDomaine.getLiaison(liaison(domaine, "R2").getId()).estOuvert()
                + ", R2 dans l'original = " + liaison(domaine, "R2").estOuvert());

        Remontee doublon = copieDomaine.doublerRemontee(liaison(domaine, "R2").getId());
        System.out.println();
        System.out.println("Test 11 : doubler la remontée R2 dans la copie");
        System.out.println("Résultat : nouvelle remontée \"" + doublon.getNom() + "\" (id " + doublon.getId() + "), copie = "
                + copieDomaine.getLiaisons().size() + " liaisons, original = " + domaine.getLiaisons().size() + " liaisons");

        // ---------------- Données incohérentes ----------------
        Intersection a = new Intersection(1, "I1", 0, "", Arrays.asList("STATION"));
        Intersection b = new Intersection(2, "I2", 0, "", Arrays.asList("AUCUN"));
        Domaine petit = new Domaine("petit", "test");
        petit.ajouterIntersection(a);
        petit.ajouterIntersection(b);
        petit.ajouterLiaison(new Piste(1, "PA", 5, 500, true, a, b, "PV", "DAMEE"));

        System.out.println();
        System.out.println("Test 12 : ajouter une deuxième STATION");
        try {
            petit.ajouterIntersection(new Intersection(3, "I3", 0, "", Arrays.asList("STATION")));
            System.out.println("Résultat : aucune erreur (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
        }

        System.out.println();
        System.out.println("Test 13 : ajouter une intersection avec un identifiant déjà utilisé");
        try {
            petit.ajouterIntersection(new Intersection(2, "I2bis", 0, "", Arrays.asList("AUCUN")));
            System.out.println("Résultat : aucune erreur (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
        }

        System.out.println();
        System.out.println("Test 14 : ajouter une liaison vers une intersection absente du domaine (I9)");
        Intersection absente = new Intersection(9, "I9", 0, "", Arrays.asList("AUCUN"));
        try {
            petit.ajouterLiaison(new Piste(2, "PB", 5, 500, true, a, absente, "PV", "DAMEE"));
            System.out.println("Résultat : aucune erreur (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
        }
    }

    private static Liaison liaison(Domaine domaine, String nom) {
        for (Liaison l : domaine.getLiaisons()) if (l.getNom().equals(nom)) return l;
        throw new IllegalStateException("Liaison " + nom + " absente du fichier");
    }
}