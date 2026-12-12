import model.*;
import controller.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/*
 Preuve de test de la gestion des cas limites, des données erronées et des situations sans solution (livrable 4).
 Les fichiers erronés sont créés par le test, chacun avec une seule erreur, puis supprimés.
 Les saisies de l'utilisateur sont simulées avec un Scanner qui lit un texte.
 Pour chaque test, on affiche le titre, le résultat attendu, le résultat obtenu et le verdict.

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestCasLimites {

    private static int nbEchecs = 0;

    public static void main(String[] args) throws Exception {
        try {
            testFichiersErrones();
        } catch (RuntimeException e) {
            erreurNonGeree("fichiers erronés", e);
        }
        try {
            testIntersectionsIdentiques();
        } catch (RuntimeException e) {
            erreurNonGeree("intersections identiques", e);
        }
        try {
            testSaisieIdentifiant();
        } catch (RuntimeException e) {
            erreurNonGeree("saisie d'un identifiant", e);
        }
        try {
            testCriteres();
        } catch (RuntimeException e) {
            erreurNonGeree("critères", e);
        }
        try {
            testGestionnaireEtFermeture();
        } catch (RuntimeException e) {
            erreurNonGeree("gestionnaire et fermeture", e);
        }

        System.out.println();
        System.out.println(nbEchecs == 0 ? "TOUS LES CAS LIMITES SONT VALIDES" : nbEchecs + " TEST(S) EN ECHEC");
    }

    // --- Fichiers erronés ---
    private static void testFichiersErrones() throws Exception {
        String interOk = "INTERSECTIONS;3\nI1;STATION\nI2;AUCUN\nI3;AUCUN";
        String remOk = "REMONTEES;1\nR1;I1;I2;TC;true;BON;4;1150;1;2400;SKIEUR";
        String pisOk = "PISTES;1\nP1;I2;I1;PV;true;6;1350;DAMEE";
        ControleurSaisie controleur = new ControleurSaisie(new Scanner(""));

        // le contrôle : un fichier correct doit être chargé
        titre("Test 1 : fichier correct (3 intersections, 1 remontée, 1 piste)");
        System.out.println("Attendu : le domaine est chargé");
        Domaine ok = chargerFichier(controleur, fichier(interOk, remOk, pisOk));
        System.out.println("Résultat : " + (ok == null ? "aucun domaine" : ok.getIntersections().size() + " intersections"));
        verdict(ok != null && ok.getIntersections().size() == 3);

        testFichier(controleur, "Test 2 : fichier inexistant", "inexistant.txt", null, "introuvable");
        testFichier(controleur, "Test 3 : fichier vide", "", "vide", "vide");
        testFichier(controleur, "Test 4 : INTERSECTIONS;6 annoncées mais seulement 5 lignes",
                fichier("INTERSECTIONS;6\nI1;STATION\nI2;AUCUN\nI3;AUCUN\nI4;AUCUN\nI5;AUCUN", remOk, pisOk), null, "lignes annoncées");
        testFichier(controleur, "Test 5 : champ non numérique (durée = abc)",
                fichier(interOk, "REMONTEES;1\nR1;I1;I2;TC;true;BON;abc;1150;1;2400;SKIEUR", pisOk), null, "non numérique");
        testFichier(controleur, "Test 6 : durée négative (-4)",
                fichier(interOk, "REMONTEES;1\nR1;I1;I2;TC;true;BON;-4;1150;1;2400;SKIEUR", pisOk), null, "négative");
        testFichier(controleur, "Test 7 : identifiant d'intersection en double (I2 deux fois)",
                fichier("INTERSECTIONS;3\nI1;STATION\nI2;AUCUN\nI2;AUCUN", remOk, pisOk), null, "déjà présente");
        testFichier(controleur, "Test 8 : liaison vers une intersection absente (I9)",
                fichier(interOk, "REMONTEES;1\nR1;I1;I9;TC;true;BON;4;1150;1;2400;SKIEUR", pisOk), null, "introuvable");
        testFichier(controleur, "Test 9 : aucun sommet STATION",
                fichier("INTERSECTIONS;3\nI1;AUCUN\nI2;AUCUN\nI3;AUCUN", remOk, pisOk), null, "STATION");
        testFichier(controleur, "Test 10 : deux sommets STATION",
                fichier("INTERSECTIONS;3\nI1;STATION\nI2;STATION\nI3;AUCUN", remOk, pisOk), null, "STATION");
    }

    // contenuVide : si non null, le fichier est créé avec ce contenu (cas du fichier vide)
    private static void testFichier(ControleurSaisie controleur, String titre, String chemin, String contenuVide, String motCle)
            throws Exception {
        titre(titre);
        System.out.println("Attendu : erreur avec un message précis (mot clé « " + motCle + " »), aucun domaine créé, le programme continue");
        Domaine domaine;
        if (contenuVide != null) {
            domaine = chargerFichier(controleur, fichier("", "", ""));
        } else {
            domaine = chargerFichier(controleur, chemin);
        }
        String message = controleur.getDerniereErreur();
        System.out.println("Résultat : " + (domaine == null ? "aucun domaine créé" : "domaine créé (anormal)")
                + ", ligne indiquée : " + (message.toLowerCase().contains("ligne") ? "oui" : "non"));
        verdict(domaine == null && message.contains(motCle));
    }

    // crée un fichier temporaire ; un contenu vide donne un fichier vide
    private static String fichier(String intersections, String remontees, String pistes) throws Exception {
        String contenu = "";
        if (!intersections.isEmpty()) {
            contenu = "#id;service\n" + intersections
                    + "\n\n#nom;depart;arrivee;type;ouverte;etat;duree;longueur;attente;capacite;accessibilite\n" + remontees
                    + "\n\n#nom;depart;arrivee;niveau;ouverte;duree;longueur;qualiteNeige\n" + pistes + "\n";
        }
        Path temporaire = Files.createTempFile("snowride", ".txt");
        Files.writeString(temporaire, contenu);
        return temporaire.toString();
    }

    private static Domaine chargerFichier(ControleurSaisie controleur, String chemin) throws Exception {
        try {
            return controleur.chargerDomaine(chemin);
        } finally {
            Files.deleteIfExists(Path.of(chemin));
        }
    }

    // --- Intersections identiques ---
    private static void testIntersectionsIdentiques() throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Intersection i1 = domaine.getIntersection(1);
        AlgorithmesGraphes algo = new AlgorithmesGraphes();
        ControleurSaisie controleur = new ControleurSaisie(new Scanner(""));

        titre("Test 11 : itinéraire de I1 à I1");
        System.out.println("Attendu : trajet vide, durée 0, message explicite, aucune exception");
        Trajet trajet = algo.rechercherTrajet(domaine, i1, i1, new Criteres(null));
        Trajet multicriteres = algo.rechercherTrajetMulticriteres(domaine, i1, i1, new Criteres(null));
        Trajet parControleur = controleur.rechercherItineraire(domaine, i1, i1, new Criteres(null));
        System.out.println("Résultat : " + trajet + ", durée " + trajet.getDureeTotale()
                + " | multicritères : " + multicriteres + " | contrôleur : " + (parControleur == null ? "aucun trajet" : "trajet"));
        verdict(trajet.estVide() && trajet.getDureeTotale() == 0 && multicriteres.estVide() && parControleur == null
                && controleur.getDerniereErreur().contains("identiques"));
    }

    // --- Saisie d'un identifiant inexistant ---
    private static void testSaisieIdentifiant() throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");

        titre("Test 12 : saisie de l'arrivée I9 (absente), puis 99, puis I3");
        System.out.println("Attendu : erreur signalée à chaque saisie invalide, nouvelle saisie demandée, I3 finalement acceptée");
        ControleurSaisie controleur = new ControleurSaisie(new Scanner("I9\n99\nI3\n"));
        Intersection arrivee = controleur.lireIntersection(domaine, "Arrivée :");
        System.out.println("Résultat : intersection obtenue = " + arrivee + ", dernière erreur signalée : " + controleur.getDerniereErreur());
        verdict(arrivee != null && arrivee.getId() == 3 && controleur.getDerniereErreur().contains("99"));

        titre("Test 13 : saisie d'un texte qui n'est pas un identifiant (abc), puis une saisie vide, puis I2");
        System.out.println("Attendu : erreur signalée, nouvelle saisie demandée, I2 finalement acceptée");
        ControleurSaisie controleur2 = new ControleurSaisie(new Scanner("abc\n\nI2\n"));
        Intersection depart = controleur2.lireIntersection(domaine, "Départ :");
        System.out.println("Résultat : intersection obtenue = " + depart + ", dernière erreur signalée : " + controleur2.getDerniereErreur());
        verdict(depart != null && depart.getId() == 2 && controleur2.getDerniereErreur().contains("vide"));
    }

    // --- Critères incohérents et parcours sans solution ---
    private static void testCriteres() throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");

        titre("Test 14 : critères incohérents, nbDescentesMin = 3 supérieur à nbDescentesMax = 1");
        System.out.println("Attendu : critères refusés avec un message, les anciennes valeurs sont conservées");
        Criteres criteres = new Criteres(null);
        try {
            criteres.definirNbDescentes(3, 1);
            System.out.println("Résultat : aucune erreur (anormal)");
            verdict(false);
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : refusé -> " + e.getMessage());
            verdict(criteres.getNbDescentesMin() == 0 && criteres.getNbDescentesMax() == Criteres.PAS_DE_LIMITE);
        }

        titre("Test 15 : saisie des critères avec des descentes incohérentes (3 puis 1), corrigées ensuite (1 puis 3)");
        System.out.println("Attendu : message d'erreur, nouvelle saisie demandée, critères finalement acceptés (1 à 3 descentes)");
        // réponses : définir oui, skieur, aucun type exclu, durée (2 vides), longueur (2 vides), descentes 3 et 1 puis 1 et 3, minimiser la durée
        String reponses = "o\n1\n\n\n\n\n\n3\n1\n1\n3\n1\n";
        ControleurSaisie controleur = new ControleurSaisie(new Scanner(reponses));
        Criteres lus = controleur.lireCriteres(null);
        System.out.println("Résultat : descentes " + lus.getNbDescentesMin() + " à " + lus.getNbDescentesMax()
                + ", dernière erreur signalée : " + controleur.getDerniereErreur());
        verdict(lus.getNbDescentesMin() == 1 && lus.getNbDescentesMax() == 3
                && controleur.getDerniereErreur().contains("inférieur au minimum"));

        titre("Test 16 : parcours de glisse depuis I1 avec dureeMax = 5 min");
        System.out.println("Attendu : liste vide, message « aucun parcours », aucune exception");
        Criteres courts = new Criteres(null);
        courts.setDureeMax(5);
        ControleurSaisie controleur2 = new ControleurSaisie(new Scanner(""));
        List<Trajet> parcours = controleur2.rechercherParcours(domaine, domaine.getIntersection(1), courts, 8);
        System.out.println("Résultat : " + parcours.size() + " parcours");
        verdict(parcours.isEmpty() && controleur2.getDerniereErreur().toLowerCase().contains("aucun parcours"));
    }

    // --- Gestionnaire et fermeture ---
    private static void testGestionnaireEtFermeture() throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Gestionnaire gestionnaire = new Gestionnaire("admin");

        titre("Test 17 : fermerLiaison avec un identifiant inexistant (999)");
        System.out.println("Attendu : erreur explicite, le programme continue");
        try {
            gestionnaire.fermerLiaison(domaine, 999);
            System.out.println("Résultat : aucune erreur (anormal)");
            verdict(false);
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
            verdict(e.getMessage().contains("999"));
        }

        titre("Test 18 : fermeture demandée avec l'identifiant 999, puis avec le nom R2");
        System.out.println("Attendu : erreur signalée, nouvelle saisie demandée, R2 finalement fermée");
        Domaine copie = domaine.copier();
        ControleurSaisie controleur = new ControleurSaisie(new Scanner("999\nR2\n"));
        boolean fermee = controleur.changerEtatLiaison(gestionnaire, copie, false);
        Liaison r2 = null;
        for (Liaison l : copie.getLiaisons()) {
            if (l.getNom().equals("R2")) {
                r2 = l;
            }
        }
        System.out.println("Résultat : fermeture réussie = " + fermee + ", R2 ouverte = " + r2.estOuvert()
                + ", dernière erreur signalée : " + controleur.getDerniereErreur());
        verdict(fermee && !r2.estOuvert() && controleur.getDerniereErreur().contains("999"));

        titre("Test 19 : R2 fermée, itinéraire de I1 à I3");
        System.out.println("Attendu : message « aucun itinéraire », aucune exception");
        Trajet trajet = controleur.rechercherItineraire(copie, copie.getIntersection(1), copie.getIntersection(3), new Criteres(null));
        System.out.println("Résultat : " + (trajet == null ? "aucun trajet" : "trajet trouvé (anormal)"));
        verdict(trajet == null && controleur.getDerniereErreur().startsWith("Aucun itinéraire"));

        titre("Test 20 : le domaine d'origine n'a pas été modifié par la fermeture sur la copie");
        System.out.println("Attendu : R2 toujours ouverte et itinéraire I1 -> I3 toujours possible");
        Trajet original = new AlgorithmesGraphes().rechercherTrajet(domaine, domaine.getIntersection(1), domaine.getIntersection(3),
                new Criteres(null));
        System.out.println("Résultat : " + original);
        verdict(!original.estVide());
    }

    // --- Affichage ---
    private static void titre(String texte) {
        System.out.println();
        System.out.println(texte);
    }

    private static void verdict(boolean ok) {
        if (!ok) {
            nbEchecs++;
        }
        System.out.println(ok ? "Verdict : VALIDE" : "Verdict : ECHEC");
    }

    private static void erreurNonGeree(String partie, RuntimeException e) {
        System.out.println("ERREUR NON GEREE pendant les tests « " + partie + " » : " + e);
        nbEchecs++;
    }
}
