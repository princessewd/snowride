import model.*;

import java.util.*;

/*
 Test de la classe Gestionnaire et de l'étude de fermeture (EtudeFermeture) sur src/DomaineFictif.txt.
 Une étude de fermeture simule la fermeture de liaisons : elle ne modifie pas le domaine réel.
 Elle donne les intersections isolées (plus accessibles depuis I1), celles qui ne peuvent plus
 rentrer à la station, et dit si la fermeture est critique.
 Pour chaque test, on affiche le titre du test puis le résultat obtenu.

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestFermeture {

    public static void main(String[] args) throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Gestionnaire gestionnaire = new Gestionnaire("admin");

        // Test 1 : fermeture de R2 (I2 -> I5), seule remontée vers le haut du domaine
        afficher("Test 1 : étude de la fermeture de R2 (I2 -> I5)",
                gestionnaire.etudierFermeture(domaine, liste(liaison(domaine, "R2"))));

        // Test 2 : fermeture de P2 et P3, les deux pistes qui ramènent vers I2 : usagers piégés en haut
        afficher("Test 2 : étude de la fermeture de P2 (I5 -> I2) et P3 (I6 -> I2)",
                gestionnaire.etudierFermeture(domaine, liste(liaison(domaine, "P2"), liaison(domaine, "P3"))));

        // Test 3 : fermeture de P7 (I3 -> I4), seul accès à I4
        afficher("Test 3 : étude de la fermeture de P7 (I3 -> I4)",
                gestionnaire.etudierFermeture(domaine, liste(liaison(domaine, "P7"))));

        // Test 4 : fermeture de P1 (I2 -> I1), la remontée R1 ramène aussi à I1 : sans conséquence
        afficher("Test 4 : étude de la fermeture de P1 (I2 -> I1)",
                gestionnaire.etudierFermeture(domaine, liste(liaison(domaine, "P1"))));

        // Test 5 : une étude ne modifie pas le domaine
        System.out.println();
        System.out.println("Test 5 : après les études, R2 est toujours ouverte dans le domaine ?");
        System.out.println("Résultat : " + liaison(domaine, "R2").estOuvert());

        // Test 6 : fermer puis ouvrir une liaison modifie le domaine en mémoire
        Liaison p7 = liaison(domaine, "P7");
        gestionnaire.fermerLiaison(domaine, p7.getId());
        System.out.println();
        System.out.println("Test 6 : nombre de pistes ouvertes après fermeture de P7, puis après réouverture");
        System.out.print("Résultat : " + domaine.getPistesOuvertes().size());
        gestionnaire.ouvrirLiaison(domaine, p7.getId());
        System.out.println(" puis " + domaine.getPistesOuvertes().size());

        // Tests d'erreurs : le programme ne doit pas s'arrêter brutalement
        System.out.println();
        System.out.println("Test 7 : fermer une liaison qui n'existe pas (id 999)");
        try {
            gestionnaire.fermerLiaison(domaine, 999);
            System.out.println("Résultat : aucune erreur (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
        }

        System.out.println();
        System.out.println("Test 8 : étudier la fermeture d'une liaison déjà fermée (P7)");
        gestionnaire.fermerLiaison(domaine, p7.getId());
        try {
            gestionnaire.etudierFermeture(domaine, liste(p7));
            System.out.println("Résultat : aucune erreur (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
        }
        gestionnaire.ouvrirLiaison(domaine, p7.getId());

        System.out.println();
        System.out.println("Test 9 : étudier la fermeture d'une liste vide");
        try {
            gestionnaire.etudierFermeture(domaine, new ArrayList<Liaison>());
            System.out.println("Résultat : aucune erreur (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
        }
    }

    private static void afficher(String titre, EtudeFermeture etude) {
        System.out.println();
        System.out.println(titre);
        System.out.println("Intersections isolées   : " + noms(etude.getIntersectionsIsolees()));
        System.out.println("Ne peuvent plus rentrer : " + noms(etude.getPerteRetour()));
        System.out.println("Piégées (accessibles)   : " + noms(etude.getIntersectionsPiegees()));
        System.out.println("Fermeture critique      : " + etude.estCritique());
    }

    private static String noms(Set<Intersection> intersections) {
        if (intersections.isEmpty()) return "aucune";
        StringJoiner noms = new StringJoiner(", ");
        for (Intersection i : intersections) noms.add(i.getNom());
        return noms.toString();
    }

    private static List<Liaison> liste(Liaison... liaisons) {
        List<Liaison> res = new ArrayList<>();
        for (Liaison l : liaisons) res.add(l);
        return res;
    }

    private static Liaison liaison(Domaine domaine, String nom) {
        for (Liaison l : domaine.getLiaisons()) if (l.getNom().equals(nom)) return l;
        throw new IllegalStateException("Liaison " + nom + " absente du fichier");
    }
}