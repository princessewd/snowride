import model.*;

import java.util.*;

/*
 Test de l'algorithme de Dijkstra (AlgorithmesGraphes.dijkstra et AlgorithmesGraphes.rechercherTrajet).

 Pour chaque recherche, on vérifie que l'algorithme renvoie :
   - soit un trajet VALIDE (liaisons enchaînées de depart à arrivee, toutes ouvertes et compatibles
     avec les critères, donc appartenant au sous-graphe filtré) dont la DURÉE TOTALE EST MINIMALE ;
   - soit un résultat VIDE quand aucun chemin n'existe dans le sous-graphe filtré.

 La référence ("oracle") est calculée par un algorithme différent : Floyd-Warshall sur le
 sous-graphe filtré. Les deux méthodes doivent trouver exactement la même durée minimale.

 Partie 1 : cas calculés à la main sur le domaine, faciles à relire.
 Partie 2 : vérification exhaustive, toutes les paires (départ, arrivée) x plusieurs jeux de critères.

 Lancement (depuis la racine du projet) :
   javac -encoding UTF-8 -d out src/model/*.java test/TestDijkstra.java
   java -cp out TestDijkstra [fichier]          (par défaut : src/DomaineFictif.txt)
 */
public class TestDijkstra {

    private static final AlgorithmesGraphes algo = new AlgorithmesGraphes();
    private static Domaine domaine;
    private static int nbReussis = 0;
    private static int nbEchecs = 0;

    public static void main(String[] args) throws Exception {
        String fichier = args.length > 0 ? args[0] : "src/DomaineFictif.txt";
        domaine = ChargeurDomaine.chargerDomaine(fichier);

        titre("TEST DIJKSTRA - domaine " + domaine.getNom() + " (" + domaine.getIntersections().size()
                + " intersections, " + domaine.getLiaisons().size() + " liaisons)");
        afficherDomaine();

        if (domaine.getNom().equals("DomaineFictif")) {
            titre("PARTIE 1 - Cas calculés à la main");
            casManuels();
        }

        titre("PARTIE 2 - Comparaison exhaustive avec Floyd-Warshall (toutes les paires)");
        casExhaustifs();

        titre("BILAN");
        System.out.println("  Tests réussis : " + nbReussis);
        System.out.println("  Tests échoués : " + nbEchecs);
        System.out.println(nbEchecs == 0 ? "  ==> TOUS LES TESTS SONT PASSÉS" : "  ==> DES TESTS ONT ÉCHOUÉ");
        System.exit(nbEchecs == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ Partie 1

    private static void casManuels() {
        Intersection i1 = inter(1), i2 = inter(2), i3 = inter(3), i4 = inter(4), i5 = inter(5), i6 = inter(6);

        // Sans critère (seules les liaisons fermées sont exclues)
        attendreChemin("I1 -> I6 sans critère : 4 étapes (25 min) battent 3 étapes (26 min)",
                algo.dijkstra(domaine, i1, i6), null, i1, i6, 25);
        attendreChemin("I6 -> I1 : la remontée retour R1 (4 min) bat la piste P1 (6 min)",
                algo.dijkstra(domaine, i6, i1), null, i6, i1, 7);
        attendreChemin("I1 -> I4 sans critère", algo.dijkstra(domaine, i1, i4), null, i1, i4, 30);
        attendreVide("Départ = arrivée -> résultat vide", algo.dijkstra(domaine, i3, i3));
        attendreVide("Intersection absente du domaine -> résultat vide",
                algo.dijkstra(domaine, i1, new Intersection(99, "I99", 0, "", null)));

        // Avec critères (sous-graphe G'')
        Criteres pb = new Criteres(new Utilisateur("Bleu", "PB"));
        attendreChemin("I1 -> I3, skieur PB", algo.rechercherTrajet(domaine, i1, i3, pb).getEtapes(), pb, i1, i3, 23);
        attendreVide("I1 -> I6, skieur PB : I6 n'est desservie que par des pistes rouges",
                algo.rechercherTrajet(domaine, i1, i6, pb).getEtapes());

        Criteres pv = new Criteres(new Utilisateur("Vert", "PV"));
        attendreChemin("I1 -> I5, skieur PV (remontées uniquement)",
                algo.rechercherTrajet(domaine, i1, i5, pv).getEtapes(), pv, i1, i5, 20);
        attendreVide("I5 -> I1, skieur PV : aucune piste verte ne part de I5",
                algo.rechercherTrajet(domaine, i5, i1, pv).getEtapes());

        Criteres sansTS = new Criteres(null);
        sansTS.exclureTypeRemontee("TS");
        attendreVide("I1 -> I5 sans télésiège (TS) : R2 est le seul accès",
                algo.rechercherTrajet(domaine, i1, i5, sansTS).getEtapes());

        Criteres pbMax20 = new Criteres(new Utilisateur("Bleu", "PB"));
        pbMax20.setDureeMax(20);
        attendreVide("I1 -> I3, PB, durée max 20 min (le minimum est 23)",
                algo.rechercherTrajet(domaine, i1, i3, pbMax20).getEtapes());
        Criteres pbMax25 = new Criteres(new Utilisateur("Bleu", "PB"));
        pbMax25.setDureeMax(25);
        attendreChemin("I1 -> I3, PB, durée max 25 min",
                algo.rechercherTrajet(domaine, i1, i3, pbMax25).getEtapes(), pbMax25, i1, i3, 23);

        // Fermeture en temps réel (sous-graphe G')
        Gestionnaire g = new Gestionnaire("admin");
        int idR2 = liaisonNommee("R2").getId();
        g.fermerLiaison(domaine, idR2);
        attendreVide("I1 -> I5 avec R2 fermée", algo.dijkstra(domaine, i1, i5));
        g.ouvrirLiaison(domaine, idR2);
        attendreChemin("I1 -> I5 après réouverture de R2", algo.dijkstra(domaine, i1, i5), null, i1, i5, 20);
    }

    // ------------------------------------------------------------------ Partie 2

    private static void casExhaustifs() {
        Map<String, Criteres> jeux = new LinkedHashMap<>();
        jeux.put("dijkstra() sans critère", null);
        for (String niveau : List.of("PV", "PB", "PR", "PN")) {
            jeux.put("rechercherTrajet() niveau " + niveau, new Criteres(new Utilisateur("u", niveau)));
        }
        Criteres sansTS = new Criteres(new Utilisateur("u", "PN"));
        sansTS.exclureTypeRemontee("TS");
        jeux.put("rechercherTrajet() niveau PN sans TS", sansTS);

        verifierJeux(jeux, "");

        // Même chose avec une liaison fermée (la première piste du domaine)
        Liaison fermee = null;
        for (Liaison l : domaine.getLiaisons()) if (l instanceof Piste) { fermee = l; break; }
        if (fermee != null) {
            fermee.setOuvert(false);
            verifierJeux(jeux, " [" + fermee.getNom() + " fermée]");
            fermee.setOuvert(true);
        }
    }

    private static void verifierJeux(Map<String, Criteres> jeux, String suffixe) {
        for (Map.Entry<String, Criteres> jeu : jeux.entrySet()) {
            Criteres c = jeu.getValue();
            Map<Integer, Map<Integer, Integer>> ref = floydWarshall(c);
            int paires = 0, avecChemin = 0, sansChemin = 0, erreurs = 0;

            for (Intersection d : domaine.getIntersections()) {
                for (Intersection a : domaine.getIntersections()) {
                    if (d.equals(a)) continue;
                    paires++;
                    List<Liaison> res = (c == null) ? algo.dijkstra(domaine, d, a)
                                                    : algo.rechercherTrajet(domaine, d, a, c).getEtapes();
                    Integer attendu = ref.get(d.getId()).get(a.getId());
                    String erreur = (attendu == null) ? erreurSiNonVide(res) : erreurChemin(res, c, d, a, attendu);
                    if (erreur != null) {
                        erreurs++;
                        System.out.println("      [ECHEC] " + d + " -> " + a + " : " + erreur);
                    } else if (attendu == null) {
                        sansChemin++;
                    } else {
                        avecChemin++;
                    }
                }
            }
            String detail = paires + " paires : " + avecChemin + " chemins minimaux, "
                    + sansChemin + " absences de chemin" + (erreurs > 0 ? ", " + erreurs + " erreurs" : "");
            resultat(erreurs == 0, jeu.getKey() + suffixe, detail);
        }
    }

    /** Oracle : durées minimales sur le sous-graphe filtré (liaisons ouvertes et compatibles). null = inaccessible. */
    private static Map<Integer, Map<Integer, Integer>> floydWarshall(Criteres c) {
        List<Integer> ids = new ArrayList<>();
        for (Intersection i : domaine.getIntersections()) ids.add(i.getId());
        int n = ids.size();
        long inf = Long.MAX_VALUE / 4;
        long[][] dist = new long[n][n];
        for (long[] ligne : dist) Arrays.fill(ligne, inf);
        for (int k = 0; k < n; k++) dist[k][k] = 0;

        for (Liaison l : domaine.getLiaisons()) {
            if (!dansSousGraphe(l, c)) continue;
            int u = ids.indexOf(l.getDepart().getId()), v = ids.indexOf(l.getArrivee().getId());
            dist[u][v] = Math.min(dist[u][v], l.getDuree());
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (dist[i][k] + dist[k][j] < dist[i][j]) dist[i][j] = dist[i][k] + dist[k][j];

        Map<Integer, Map<Integer, Integer>> res = new HashMap<>();
        for (int i = 0; i < n; i++) {
            Map<Integer, Integer> ligne = new HashMap<>();
            for (int j = 0; j < n; j++) if (dist[i][j] < inf) ligne.put(ids.get(j), (int) dist[i][j]);
            res.put(ids.get(i), ligne);
        }
        return res;
    }

    private static boolean dansSousGraphe(Liaison l, Criteres c) {
        return l.estOuvert() && (c == null || c.estCompatible(l));
    }

    // ------------------------------------------------------------------ Vérifications

    /** null si le chemin est valide et de durée minimale, sinon la description du problème. */
    private static String erreurChemin(List<Liaison> chemin, Criteres c, Intersection depart, Intersection arrivee, int dureeMin) {
        if (chemin == null || chemin.isEmpty()) return "aucun chemin renvoyé alors qu'il en existe un de " + dureeMin + " min";

        Set<Liaison> duDomaine = Collections.newSetFromMap(new IdentityHashMap<>());
        duDomaine.addAll(domaine.getLiaisons());
        Set<Intersection> visitees = new HashSet<>();
        visitees.add(depart);
        Intersection courant = depart;
        int somme = 0;

        for (Liaison l : chemin) {
            if (l == null) return "liaison nulle dans le chemin";
            if (!duDomaine.contains(l)) return l.getNom() + " n'appartient pas au domaine";
            if (!l.estOuvert()) return l.getNom() + " est fermée";
            if (c != null && !c.estCompatible(l)) return l.getNom() + " ne respecte pas les critères (" + c + ")";
            if (!l.getDepart().equals(courant)) return "chemin discontinu : " + l.getNom() + " part de " + l.getDepart() + " et non de " + courant;
            courant = l.getArrivee();
            if (!visitees.add(courant)) return "le chemin repasse par " + courant;
            somme += l.getDuree();
        }
        if (!courant.equals(arrivee)) return "le chemin s'arrête en " + courant + " au lieu de " + arrivee;
        if (somme != dureeMin) return "durée " + somme + " min alors que le minimum est " + dureeMin + " min";
        return null;
    }

    private static String erreurSiNonVide(List<Liaison> chemin) {
        return (chemin == null || chemin.isEmpty()) ? null
                : "un chemin a été renvoyé (" + chemin + ") alors qu'aucun n'existe dans le sous-graphe filtré";
    }

    private static void attendreChemin(String nom, List<Liaison> chemin, Criteres c, Intersection d, Intersection a, int dureeMin) {
        String erreur = erreurChemin(chemin, c, d, a, dureeMin);
        resultat(erreur == null, nom, erreur != null ? erreur : dureeMin + " min : " + formater(chemin));
    }

    private static void attendreVide(String nom, List<Liaison> chemin) {
        String erreur = erreurSiNonVide(chemin);
        resultat(erreur == null, nom, erreur != null ? erreur : "aucun chemin (résultat vide)");
    }

    // ------------------------------------------------------------------ Affichage

    private static void resultat(boolean ok, String nom, String detail) {
        if (ok) nbReussis++; else nbEchecs++;
        System.out.println((ok ? "  [OK]    " : "  [ECHEC] ") + nom);
        System.out.println("            " + detail);
    }

    private static String formater(List<Liaison> chemin) {
        StringBuilder sb = new StringBuilder(chemin.get(0).getDepart().getNom());
        for (Liaison l : chemin) sb.append(" -").append(l.getNom()).append("(").append(l.getDuree()).append(")-> ").append(l.getArrivee().getNom());
        return sb.toString();
    }

    private static void afficherDomaine() {
        for (Liaison l : domaine.getLiaisons()) {
            String info = (l instanceof Piste) ? "piste " + ((Piste) l).getNiveau() : "remontée " + ((Remontee) l).getType();
            System.out.printf("  %-14s %-4s -> %-4s %3d min  (%s)%n", l.getNom(), l.getDepart(), l.getArrivee(), l.getDuree(), info);
        }
    }

    private static void titre(String t) {
        System.out.println();
        System.out.println("=".repeat(80));
        System.out.println(" " + t);
        System.out.println("=".repeat(80));
    }

    private static Intersection inter(int id) {
        Intersection i = domaine.getIntersection(id);
        if (i == null) throw new IllegalStateException("Intersection I" + id + " absente du fichier");
        return i;
    }

    private static Liaison liaisonNommee(String nom) {
        for (Liaison l : domaine.getLiaisons()) if (l.getNom().equals(nom)) return l;
        throw new IllegalStateException("Liaison " + nom + " absente du fichier");
    }
}
