import model.*;

import java.util.*;

/*
 Preuve de test de l'algorithme de Ford-Fulkerson (livrable 4) sur src/DomaineFictif.txt.
 Source : I1 (la STATION), puits : I3. Capacités des remontées en skieurs/h : R1 = 2400, R2 = 1800, R3 = 500.
 Les pistes ne limitent pas le débit. Chaque calcul se fait sur une copie : le domaine d'origine ne change pas.
 Pour chaque test, on affiche le titre, le résultat attendu, le résultat obtenu et le verdict.

 Lancement depuis la racine du projet : .\run-tests.ps1
 */
public class TestFord {

    private static int nbEchecs = 0;

    public static void main(String[] args) throws Exception {
        Domaine domaine = ChargeurDomaine.chargerDomaine("src/DomaineFictif.txt");
        Gestionnaire gestionnaire = new Gestionnaire("admin");
        Intersection source = domaine.getStationBase();
        Intersection puits = domaine.getIntersection(3);
        Remontee r1 = remontee(domaine, "R1", 1);
        Remontee r2 = remontee(domaine, "R2", 2);

        // --- Test 1 : flot maximal du domaine tel quel ---
        FordFulkerson ford = new FordFulkerson();
        int flot = ford.calculerFlotMax(domaine, source, puits);
        titre("Test 1 : flot maximal de I1 à I3 (R1 = 2400, R2 = 1800, R3 = 500 skieurs/h)");
        System.out.println("Attendu : 1800 skieurs/h, R2 saturée et goulot, R1 utilisée à 1800/2400");
        System.out.println("Résultat : " + flot + " skieurs/h");
        System.out.println("           saturées : " + noms(ford.getRemonteesSaturees()));
        System.out.println("           goulots : " + noms(ford.getGoulots()));
        System.out.println("           R1 : " + ford.getFlot(r1.getId()) + "/" + ford.getCapacite(r1)
                + ", R2 : " + ford.getFlot(r2.getId()) + "/" + ford.getCapacite(r2));
        verdict(flot == 1800
                && noms(ford.getRemonteesSaturees()).equals("[R2 (I2 -> I5)]")
                && noms(ford.getGoulots()).equals("[R2 (I2 -> I5)]")
                && ford.getFlot(r1.getId()) == 1800 && ford.getCapacite(r1) == 2400);

        // --- Test 2 : doublement de R2 sur une copie ---
        Domaine amelioree = domaine.copier();
        amelioree.doublerRemontee(r2.getId());
        FordFulkerson fordAmeliore = new FordFulkerson();
        int flotAmeliore = fordAmeliore.calculerFlotMax(amelioree, amelioree.getStationBase(), amelioree.getIntersection(3));
        titre("Test 2 : flot maximal de I1 à I3 après doublement de R2 (capacité 3600), sur une copie");
        System.out.println("Attendu : 2400 skieurs/h, le goulot devient R1");
        System.out.println("Résultat : " + flotAmeliore + " skieurs/h");
        System.out.println("           goulots : " + noms(fordAmeliore.getGoulots()));
        verdict(flotAmeliore == 2400 && noms(fordAmeliore.getGoulots()).equals("[R1 (I1 -> I2)]"));

        // --- Test 3 : gain mesuré du doublement ---
        int gain = ford.calculerGainDoublement(domaine, r2.getId(), source, puits);
        titre("Test 3 : gain de flot apporté par le doublement de R2");
        System.out.println("Attendu : +600 skieurs/h (2400 - 1800)");
        System.out.println("Résultat : +" + gain + " skieurs/h");
        verdict(gain == 600);

        // --- Test 4 : R2 fermée ---
        Domaine ferme = domaine.copier();
        gestionnaire.fermerLiaison(ferme, r2.getId());
        FordFulkerson fordFerme = new FordFulkerson();
        titre("Test 4 : flot maximal de I1 à I3 avec R2 fermée (sur une copie)");
        System.out.println("Attendu : 0 skieur/h, aucune erreur");
        try {
            int flotFerme = fordFerme.calculerFlotMax(ferme, ferme.getStationBase(), ferme.getIntersection(3));
            System.out.println("Résultat : " + flotFerme + " skieur/h, remontées saturées : " + noms(fordFerme.getRemonteesSaturees()));
            verdict(flotFerme == 0 && fordFerme.getRemonteesSaturees().isEmpty());
        } catch (RuntimeException e) {
            System.out.println("Résultat : erreur -> " + e.getMessage());
            verdict(false);
        }

        // --- Test 5 : le domaine d'origine n'a pas changé ---
        int flotApres = new FordFulkerson().calculerFlotMax(domaine, source, puits);
        titre("Test 5 : le domaine d'origine est inchangé après tous ces calculs");
        System.out.println("Attendu : 11 liaisons, R2 ouverte avec 1800 skieurs/h, flot toujours égal à 1800");
        System.out.println("Résultat : " + domaine.getLiaisons().size() + " liaisons, R2 ouverte = " + r2.estOuvert()
                + " avec " + r2.fluxMaximal() + " skieurs/h, flot = " + flotApres);
        verdict(domaine.getLiaisons().size() == 11 && r2.estOuvert() && r2.fluxMaximal() == 1800 && flotApres == 1800
                && amelioree.getLiaisons().size() == 12 && ferme.getLiaison(r2.getId()).estOuvert() == false);

        // --- Test 6 : flot sans limite ---
        FordFulkerson fordPiste = new FordFulkerson();
        fordPiste.calculerFlotMax(domaine, domaine.getIntersection(5), puits);
        titre("Test 6 : flot de I5 à I3 par la seule piste P5 (aucune remontée sur le chemin)");
        System.out.println("Attendu : flot sans limite, aucun goulot");
        System.out.println("Résultat : illimité = " + fordPiste.estIllimite() + ", goulots : " + noms(fordPiste.getGoulots()));
        verdict(fordPiste.estIllimite() && fordPiste.getGoulots().isEmpty());

        // --- Test 7 : entrées invalides ---
        titre("Test 7 : source identique au puits, puis intersection absente du domaine");
        System.out.println("Attendu : une erreur claire dans chaque cas, le programme continue");
        boolean memePoint = erreur(domaine, source, source);
        boolean absente = erreur(domaine, source, new Intersection(9, "I9", 0, "", new ArrayList<String>()));
        verdict(memePoint && absente);

        System.out.println();
        System.out.println(nbEchecs == 0 ? "TOUS LES TESTS DE FORD-FULKERSON SONT VALIDES"
                : nbEchecs + " TEST(S) EN ECHEC");
    }

    private static boolean erreur(Domaine domaine, Intersection source, Intersection puits) {
        try {
            new FordFulkerson().calculerFlotMax(domaine, source, puits);
            System.out.println("Résultat : aucune erreur (anormal)");
            return false;
        } catch (IllegalArgumentException e) {
            System.out.println("Résultat : erreur signalée -> " + e.getMessage());
            return true;
        }
    }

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

    // [R1 (I1 -> I2), R2 (I2 -> I5)] : le nom ne suffit pas, deux liaisons peuvent s'appeler R1
    private static String noms(List<Remontee> remontees) {
        List<String> res = new ArrayList<>();
        for (Remontee r : remontees) {
            res.add(r.getNom() + " (" + r.getDepart().getNom() + " -> " + r.getArrivee().getNom() + ")");
        }
        return res.toString();
    }

    private static Remontee remontee(Domaine domaine, String nom, int idDepart) {
        for (Liaison l : domaine.getLiaisons()) {
            if (l instanceof Remontee && l.getNom().equals(nom) && l.getDepart().getId() == idDepart) {
                return (Remontee) l;
            }
        }
        throw new IllegalStateException("Remontée " + nom + " absente du fichier");
    }
}
