package model;

import java.util.*;

public class AlgorithmesGraphes {

    public enum Poids { DUREE, LONGUEUR }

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

    private static final class Resultat {
        final Map<Intersection, Double> cout = new HashMap<>();
        final Map<Intersection, Liaison> parent = new HashMap<>();
    }

    // Dijkstra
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

            // Sommet déjà traité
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

    // Recherche d'itinéraire et services proches
    public List<Liaison> dijkstra(Domaine domaine, Intersection depart, Intersection arrivee, Poids poid) {
        if (invalide(domaine, depart, arrivee)) {
            return new ArrayList<>();
        }
        Resultat r = calculerPlusCourts(domaine, depart, arrivee, poid, null);
        return reconstruire(r, depart, arrivee);
    }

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

    public List<Intersection> classerServicesParProximite(Domaine domaine, Intersection depart, String service) {
        if (domaine == null || depart == null || service == null || service.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String recherche = service.trim();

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

    // BFS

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

    public Set<Intersection> bfs(Domaine domaine, Intersection source) {
        return new LinkedHashSet<>(bfsDistances(domaine, source).keySet());
    }

    // DFS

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
    

    private static final int INFINI = 1000000000;
    private static final int LIMITE_NOEUDS = 500000;

    private List<Liaison> meilleurChemin;
    private int meilleurCout;
    private int nbNoeudsExplores;
    private Criteres criteresEnCours;
    private Intersection arriveeEnCours;
    private Map<Integer, Integer> dureeRestante;
    private Map<Integer, Integer> longueurRestante;

    // Recherche multicritères
    public Trajet rechercherTrajetMulticriteres(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        Trajet resultat = new Trajet(depart);
        if (domaine == null || depart == null || arrivee == null || criteres == null || depart.equals(arrivee)) {
            return resultat;
        }
        if (domaine.getIntersection(depart.getId()) == null || domaine.getIntersection(arrivee.getId()) == null) {
            return resultat;
        }

        // Bornes pour l'élagage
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

    // DFS avec retour en arrière et élagage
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
                if (l instanceof Piste && ((Piste) l).estDescente()) {
                    nouvellesDescentes++;
                }

                int resteDuree = dureeRestante.get(suivant.getId());
                int resteLongueur = longueurRestante.get(suivant.getId());
                if (resteDuree >= INFINI || resteLongueur >= INFINI) {
                    continue;
                }
                // Minorants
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

    // Distances minimales vers l'arrivée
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
