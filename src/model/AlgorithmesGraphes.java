package model;

import java.util.*;

public class AlgorithmesGraphes {

    /** Critère minimisé par Dijkstra (livrable 3 : paramètre poid). */
    public enum Poids { DUREE, LONGUEUR }

    /** Entrée de la file de priorité. */
    private static final class Etat implements Comparable<Etat> {
        final Intersection sommet;
        final double cout;

        Etat(Intersection sommet, double cout) {
            this.sommet = sommet;
            this.cout = cout;
        }

        @Override
        public int compareTo(Etat autre) {
            return Double.compare(this.cout, autre.cout);
        }
    }

    /** Résultat d'un Dijkstra : coût final et liaison d'arrivée de chaque sommet atteint. */
    private static final class Resultat {
        final Map<Intersection, Double> cout = new HashMap<>();
        final Map<Intersection, Liaison> parent = new HashMap<>();
    }

    // ------------------------------------------------------------------
    // Dijkstra (cœur commun)
    // ------------------------------------------------------------------

    /**
     * Dijkstra avec file de priorité, O((S + L) log S).
     * Si arrivee est null, calcule les plus courts chemins vers tous les sommets atteignables.
     * Si criteres est non null, seules les liaisons compatibles sont utilisées.
     */
    private Resultat calculerPlusCourts(Domaine domaine, Intersection depart, Intersection arrivee,
                                        Poids poid, Criteres criteres) {
        Resultat r = new Resultat();
        r.cout.put(depart, 0.0);

        PriorityQueue<Etat> file = new PriorityQueue<>();
        file.add(new Etat(depart, 0.0));
        Set<Intersection> fixes = new HashSet<>();

        while (!file.isEmpty()) {
            Etat etat = file.poll();
            Intersection u = etat.sommet;

            // Entrée obsolète : le sommet a déjà été fixé avec un coût plus petit.
            if (!fixes.add(u)) {
                continue;
            }
            if (u.equals(arrivee)) {
                break;
            }

            List<Liaison> sortantes = domaine.getLiaisonsSortantes(u);
            if (sortantes == null) {
                continue;
            }

            for (Liaison liaison : sortantes) {
                if (!liaison.estOuvert()) {
                    continue;
                }
                if (criteres != null && !criteres.estCompatible(liaison)) {
                    continue;
                }
                Intersection v = liaison.getArrivee();
                if (v == null || fixes.contains(v)) {
                    continue;
                }

                double nouveau = etat.cout + poids(liaison, poid);
                Double actuel = r.cout.get(v);
                if (actuel == null || nouveau < actuel) {
                    r.cout.put(v, nouveau);
                    r.parent.put(v, liaison);
                    file.add(new Etat(v, nouveau));
                }
            }
        }
        return r;
    }

    private double poids(Liaison liaison, Poids poid) {
        return poid == Poids.LONGUEUR ? liaison.getLongueur() : liaison.getDuree();
    }

    /** Reconstruit la liste des liaisons depuis le départ jusqu'à l'arrivée, vide si inatteignable. */
    private List<Liaison> reconstruire(Resultat r, Intersection depart, Intersection arrivee) {
        List<Liaison> chemin = new ArrayList<>();
        if (!r.cout.containsKey(arrivee)) {
            return chemin;
        }
        Intersection courant = arrivee;
        while (!courant.equals(depart)) {
            Liaison l = r.parent.get(courant);
            if (l == null) {
                return new ArrayList<>();
            }
            chemin.add(l);
            courant = l.getDepart();
        }
        Collections.reverse(chemin);
        return chemin;
    }

    private boolean invalide(Domaine domaine, Intersection a, Intersection b) {
        return domaine == null || a == null || b == null || a.equals(b);
    }

    // ------------------------------------------------------------------
    // Dijkstra et recherche d'itinéraire
    // ------------------------------------------------------------------

    /** Itinéraire le plus court selon le critère choisi (durée ou longueur), sans critères usager. */
    public List<Liaison> dijkstra(Domaine domaine, Intersection depart, Intersection arrivee, Poids poid) {
        if (invalide(domaine, depart, arrivee)) {
            return new ArrayList<>();
        }
        Resultat r = calculerPlusCourts(domaine, depart, arrivee, poid, null);
        return reconstruire(r, depart, arrivee);
    }

    /**
     * Itinéraire le plus rapide respectant les critères de l'usager.
     * Les liaisons incompatibles sont exclues avant Dijkstra ; les limites (durée, longueur,
     * descentes) sont vérifiées sur le chemin trouvé.
     * Limite connue : si le chemin le plus court viole une limite, aucun autre chemin n'est recherché.
     */
    public Trajet rechercherTrajet(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        Trajet vide = new Trajet(depart);
        if (invalide(domaine, depart, arrivee)) {
            return vide;
        }

        Resultat r = calculerPlusCourts(domaine, depart, arrivee, Poids.DUREE, criteres);
        List<Liaison> liaisons = reconstruire(r, depart, arrivee);
        if (liaisons.isEmpty()) {
            return vide;
        }

        Trajet trajet = new Trajet(depart);
        for (Liaison l : liaisons) {
            trajet.ajouterEtape(l);
        }
        if (criteres != null && !criteres.respecteLimites(trajet)) {
            return vide;
        }
        return trajet;
    }

    /** Services les plus proches, triés par durée croissante depuis le départ. Un seul Dijkstra. */
    public List<Intersection> classerServicesParProximite(Domaine domaine, Intersection depart, String service) {
        if (domaine == null || depart == null || service == null || service.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String recherche = service.trim();

        // arrivee == null : le calcul va jusqu'au bout, donc tous les coûts sont définitifs.
        Resultat r = calculerPlusCourts(domaine, depart, null, Poids.DUREE, null);

        List<Intersection> resultats = new ArrayList<>();
        for (Intersection i : r.cout.keySet()) {
            if (i.possedeService(recherche)) {
                resultats.add(i);
            }
        }
        resultats.sort(Comparator.comparingDouble(r.cout::get));
        return resultats;
    }

    // ------------------------------------------------------------------
    // BFS
    // ------------------------------------------------------------------

    /** Distance en nombre de liaisons depuis la source, pour chaque sommet atteignable. */
    public Map<Intersection, Integer> bfsDistances(Domaine domaine, Intersection source) {
        Map<Intersection, Integer> distances = new LinkedHashMap<>();
        if (domaine == null || source == null || domaine.getIntersection(source.getId()) == null) {
            return distances;
        }

        Deque<Intersection> file = new ArrayDeque<>();
        distances.put(source, 0);
        file.add(source);

        while (!file.isEmpty()) {
            Intersection u = file.poll();
            List<Liaison> sortantes = domaine.getLiaisonsSortantes(u);
            if (sortantes == null) {
                continue;
            }
            for (Liaison liaison : sortantes) {
                if (!liaison.estOuvert()) {
                    continue;
                }
                Intersection v = liaison.getArrivee();
                if (v != null && !distances.containsKey(v)) {
                    distances.put(v, distances.get(u) + 1);
                    file.add(v);
                }
            }
        }
        return distances;
    }

    /** Sommets atteignables depuis la source (utilisé pour les fermetures). */
    public Set<Intersection> bfs(Domaine domaine, Intersection source) {
        return new LinkedHashSet<>(bfsDistances(domaine, source).keySet());
    }

    // ------------------------------------------------------------------
    // DFS
    // ------------------------------------------------------------------

    /** Exploration en profondeur récursive simple, O(S + L). */
    public List<Intersection> dfs(Domaine domaine, Intersection source) {
        List<Intersection> decouverts = new ArrayList<>();
        if (domaine == null || source == null || domaine.getIntersection(source.getId()) == null) {
            return decouverts;
        }
        parcoursProfondeurRec(domaine, source, new HashSet<>(), decouverts);
        return decouverts;
    }

    private void parcoursProfondeurRec(Domaine domaine, Intersection courant, Set<Integer> marques,
                                       List<Intersection> decouverts) {
        marques.add(courant.getId());
        decouverts.add(courant);

        List<Liaison> sortantes = domaine.getLiaisonsSortantes(courant);
        if (sortantes == null) {
            return;
        }
        for (Liaison liaison : sortantes) {
            if (!liaison.estOuvert()) {
                continue;
            }
            Intersection suivant = liaison.getArrivee();
            if (suivant != null && !marques.contains(suivant.getId())) {
                parcoursProfondeurRec(domaine, suivant, marques, decouverts);
            }
        }
    }

    /**
     * Parcours de glisse : DFS récursif avec retour en arrière, sans marquage des sommets
     * (un parcours peut repasser par la même intersection).
     * Un trajet est retenu quand il revient au départ et respecte les critères.
     * profondeurMax (nombre maximal de liaisons) garantit la fin de la recherche.
     */
    public List<Trajet> rechercherParcoursGlisse(Domaine domaine, Intersection depart,
                                                 Criteres criteres, int profondeurMax) {
        List<Trajet> resultats = new ArrayList<>();
        if (domaine == null || depart == null || criteres == null || profondeurMax <= 0) {
            return resultats;
        }
        explorerGlisse(domaine, depart, depart, new ArrayDeque<>(), criteres, profondeurMax, resultats);
        return resultats;
    }

    private void explorerGlisse(Domaine domaine, Intersection depart, Intersection courant,
                                Deque<Liaison> chemin, Criteres criteres, int profondeurMax,
                                List<Trajet> resultats) {
        if (chemin.size() >= profondeurMax) {
            return;
        }
        List<Liaison> sortantes = domaine.getLiaisonsSortantes(courant);
        if (sortantes == null) {
            return;
        }
        for (Liaison liaison : sortantes) {
            if (!liaison.estOuvert() || !criteres.estCompatible(liaison)) {
                continue;
            }
            Intersection suivant = liaison.getArrivee();
            if (suivant == null) {
                continue;
            }

            chemin.addLast(liaison);
            if (suivant.equals(depart)) {
                Trajet trajet = new Trajet(depart);
                for (Liaison l : chemin) {
                    trajet.ajouterEtape(l);
                }
                if (criteres.respecteLimites(trajet)) {
                    resultats.add(trajet);
                }
            } else {
                explorerGlisse(domaine, depart, suivant, chemin, criteres, profondeurMax, resultats);
            }
            chemin.removeLast();
        }
    }
    
    /*
    BESOIN:
    - Criteres : estCompatible(), respecteLimites(int, int, int), depasseLimitesMax(), calculerCout()
    - Domaine : getIntersection(), getIntersections(), getLiaisons(), getLiaisonsSortantes()
    - Trajet : ajouterEtape() (met à jour les totaux)
     */

    private static final int INFINI = 1000000000;
    private static final int LIMITE_NOEUDS = 500000;

    private List<Liaison> meilleurChemin;
    private int meilleurCout;
    private int nbNoeudsExplores;
    private Criteres criteresEnCours;
    private Intersection arriveeEnCours;
    private Map<Integer, Integer> dureeRestante;
    private Map<Integer, Integer> longueurRestante;

    // --- Extension : recherche multicritères ---
    /**
     * Cherche le meilleur trajet simple (sans repasser deux fois par la même intersection)
     * qui respecte toutes les limites des critères (durée, longueur, descentes, minimum et maximum).
     * Le meilleur est celui de coût pondéré minimal (poids durée et longueur des critères).
     * Retourne un trajet vide s'il n'existe aucune solution.
     */
    public Trajet rechercherTrajetMulticriteres(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        Trajet resultat = new Trajet(depart);
        if (domaine == null || depart == null || arrivee == null || criteres == null || depart.equals(arrivee)) {
            return resultat;
        }
        if (domaine.getIntersection(depart.getId()) == null || domaine.getIntersection(arrivee.getId()) == null) {
            return resultat;
        }

        // distances minimales jusqu'à l'arrivée : elles servent de bornes pour couper les branches inutiles
        dureeRestante = calculerDistancesVersArrivee(domaine, arrivee, criteres, true);
        longueurRestante = calculerDistancesVersArrivee(domaine, arrivee, criteres, false);
        if (dureeRestante.get(depart.getId()) >= INFINI) {
            return resultat;
        }

        meilleurChemin = null;
        meilleurCout = INFINI;
        nbNoeudsExplores = 0;
        criteresEnCours = criteres;
        arriveeEnCours = arrivee;

        explorerMulticriteres(domaine, depart, new HashSet<Integer>(), new ArrayList<Liaison>(), 0, 0, 0);

        if (meilleurChemin != null) {
            for (Liaison l : meilleurChemin) {
                resultat.ajouterEtape(l);
            }
        }
        return resultat;
    }

    // parcours en profondeur avec retour en arrière et coupes (séparation et évaluation)
    private void explorerMulticriteres(Domaine domaine, Intersection courant, Set<Integer> visites,
                                       List<Liaison> chemin, int duree, int longueur, int nbDescentes) {
        if (nbNoeudsExplores >= LIMITE_NOEUDS) {
            return;
        }
        nbNoeudsExplores++;

        if (courant.getId() == arriveeEnCours.getId()) {
            if (criteresEnCours.respecteLimites(duree, longueur, nbDescentes)) {
                int cout = criteresEnCours.calculerCout(duree, longueur);
                if (meilleurChemin == null || cout < meilleurCout) {
                    meilleurCout = cout;
                    meilleurChemin = new ArrayList<>(chemin);
                }
            }
            return;
        }

        visites.add(courant.getId());
        List<Liaison> sortantes = domaine.getLiaisonsSortantes(courant);
        if (sortantes != null) {
            for (Liaison l : sortantes) {
                if (!l.estOuvert() || !criteresEnCours.estCompatible(l)) {
                    continue;
                }
                Intersection suivant = l.getArrivee();
                if (visites.contains(suivant.getId())) {
                    continue;
                }

                int nouvelleDuree = duree + l.getDuree();
                int nouvelleLongueur = longueur + l.getLongueur();
                int nouvellesDescentes = nbDescentes;
                if (l instanceof Piste) {
                    nouvellesDescentes++;
                }

                int resteDuree = dureeRestante.get(suivant.getId());
                int resteLongueur = longueurRestante.get(suivant.getId());
                if (resteDuree >= INFINI || resteLongueur >= INFINI) {
                    continue;
                }
                // minorants : le trajet final ne peut pas être meilleur que ces valeurs
                int dureeMinorante = nouvelleDuree + resteDuree;
                int longueurMinorante = nouvelleLongueur + resteLongueur;
                if (criteresEnCours.depasseLimitesMax(dureeMinorante, longueurMinorante, nouvellesDescentes)) {
                    continue;
                }
                if (meilleurChemin != null && criteresEnCours.calculerCout(dureeMinorante, longueurMinorante) >= meilleurCout) {
                    continue;
                }

                chemin.add(l);
                explorerMulticriteres(domaine, suivant, visites, chemin, nouvelleDuree, nouvelleLongueur, nouvellesDescentes);
                chemin.remove(chemin.size() - 1);
            }
        }
        visites.remove(courant.getId());
    }

    // plus petite durée (ou longueur) pour rejoindre l'arrivée depuis chaque intersection, en relâchant les liaisons tant que ça améliore
    private Map<Integer, Integer> calculerDistancesVersArrivee(Domaine domaine, Intersection arrivee, Criteres criteres, boolean parDuree) {
        Map<Integer, Integer> distances = new HashMap<>();
        for (Intersection i : domaine.getIntersections()) {
            distances.put(i.getId(), INFINI);
        }
        distances.put(arrivee.getId(), 0);

        boolean amelioration = true;
        while (amelioration) {
            amelioration = false;
            for (Liaison l : domaine.getLiaisons()) {
                if (!l.estOuvert() || !criteres.estCompatible(l)) {
                    continue;
                }
                int poids = parDuree ? l.getDuree() : l.getLongueur();
                int distanceArrivee = distances.get(l.getArrivee().getId());
                int idDepart = l.getDepart().getId();
                if (distanceArrivee < INFINI && distanceArrivee + poids < distances.get(idDepart)) {
                    distances.put(idDepart, distanceArrivee + poids);
                    amelioration = true;
                }
            }
        }
        return distances;
    }
}
