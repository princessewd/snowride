package model;

import java.util.*;

public class AlgorithmesGraphes {

    public List<Liaison> dijkstra(Domaine domaine, Intersection depart, Intersection arrivee) {
        if (domaine == null || depart == null || arrivee == null) {
            return new ArrayList<>();
        }
        if (depart.equals(arrivee)) {
            return new ArrayList<>();
        }

        Collection<Intersection> sommets = domaine.getIntersections();
        HashMap<Intersection, Double> dureeMin = new HashMap<>();
        HashMap<Intersection, Boolean> marque = new HashMap<>();
        HashMap<Intersection, Liaison> liaisonParents = new HashMap<>();

        for (Intersection i : sommets) {
            dureeMin.put(i, Double.POSITIVE_INFINITY);
            marque.put(i, false);
        }

        if (!dureeMin.containsKey(depart) || !dureeMin.containsKey(arrivee)) {
            return new ArrayList<>();
        }

        dureeMin.put(depart, 0.0);

        while (true) {
            Intersection u = null;

            for (Intersection i : sommets) {
                if (!marque.get(i) && (u == null || dureeMin.get(i) < dureeMin.get(u))) {
                    u = i;
                }
            }

            if (u == null || dureeMin.get(u) == Double.POSITIVE_INFINITY) {
                break;
            }

            marque.put(u, true);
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
                Intersection v = liaison.getArrivee();
                if (v != null && !marque.get(v)) {
                    double nouveau = dureeMin.get(u) + liaison.getDuree();
                    if (nouveau < dureeMin.get(v)) {
                        dureeMin.put(v, nouveau);
                        liaisonParents.put(v, liaison);
                    }
                }
            }
        }

        if (dureeMin.get(arrivee) == Double.POSITIVE_INFINITY) {
            return new ArrayList<>();
        }

        ArrayList<Liaison> liaisonsEmpruntees = new ArrayList<>();
        Intersection courant = arrivee;

        while (!courant.equals(depart) && liaisonParents.containsKey(courant)) {
            Liaison l = liaisonParents.get(courant);
            liaisonsEmpruntees.add(l);
            courant = l.getDepart();
        }

        if (!courant.equals(depart)) {
            return new ArrayList<>();
        }

        Collections.reverse(liaisonsEmpruntees);
        return liaisonsEmpruntees;
    }

    public Set<Intersection> bfs(Domaine domaine, Intersection source) {
        Set<Intersection> visites = new LinkedHashSet<>();
        if (domaine == null || source == null || domaine.getIntersection(source.getId()) == null) {
            return visites;
        }

        Queue<Intersection> file = new ArrayDeque<>();
        visites.add(source);
        file.add(source);

        while (!file.isEmpty()) {
            Intersection courant = file.poll();
            List<Liaison> sortantes = domaine.getLiaisonsSortantes(courant);
            if (sortantes == null) {
                continue;
            }

            for (Liaison liaison : sortantes) {
                if (!liaison.estOuvert()) {
                    continue;
                }
                Intersection suivant = liaison.getArrivee();
                if (suivant != null && !visites.contains(suivant)) {
                    visites.add(suivant);
                    file.add(suivant);
                }
            }
        }

        return visites;
    }

    public List<Intersection> dfs(Domaine domaine, Intersection source) {
        List<Intersection> decouverts = new ArrayList<>();
        if (domaine == null || source == null || domaine.getIntersection(source.getId()) == null) {
            return decouverts;
        }

        Set<Integer> marques = new HashSet<>();
        parcoursProfondeurRec(domaine, source, marques, decouverts);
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

    public Trajet rechercherTrajet(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        Trajet trajet = new Trajet(depart);

        if (domaine == null || depart == null || arrivee == null || depart.equals(arrivee)) {
            return trajet;
        }

        Collection<Intersection> sommets = domaine.getIntersections();
        Map<Intersection, Double> dureeMin = new HashMap<>();
        Map<Intersection, Boolean> marque = new HashMap<>();
        Map<Intersection, Liaison> liaisonParents = new HashMap<>();

        for (Intersection i : sommets) {
            dureeMin.put(i, Double.POSITIVE_INFINITY);
            marque.put(i, false);
        }

        if (!dureeMin.containsKey(depart) || !dureeMin.containsKey(arrivee)) {
            return trajet;
        }

        dureeMin.put(depart, 0.0);

        while (true) {
            Intersection u = null;

            for (Intersection i : sommets) {
                if (!marque.get(i) && (u == null || dureeMin.get(i) < dureeMin.get(u))) {
                    u = i;
                }
            }

            if (u == null || dureeMin.get(u) == Double.POSITIVE_INFINITY) {
                break;
            }

            marque.put(u, true);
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
                if (v != null && !marque.get(v)) {
                    double nouvelleDuree = dureeMin.get(u) + liaison.getDuree();
                    if (nouvelleDuree < dureeMin.get(v)) {
                        dureeMin.put(v, nouvelleDuree);
                        liaisonParents.put(v, liaison);
                    }
                }
            }
        }

        if (dureeMin.get(arrivee) == Double.POSITIVE_INFINITY) {
            return trajet;
        }

        LinkedList<Liaison> chemin = new LinkedList<>();
        Intersection courant = arrivee;

        while (!courant.equals(depart) && liaisonParents.containsKey(courant)) {
            Liaison l = liaisonParents.get(courant);
            chemin.addFirst(l);
            courant = l.getDepart();
        }

        if (!courant.equals(depart)) {
            return trajet;
        }

        for (Liaison l : chemin) {
            trajet.ajouterEtape(l);
        }

        if (criteres != null && !criteres.respecteLimites(trajet)) {
            return new Trajet(depart);
        }

        return trajet;
    }

    //Trouve les intersections atteignables depuis depart qui proposent le service demandé, puis les classe par durée minimale croissante depuis depart.
    
    public List<Intersection> classerServicesParProximite(Domaine domaine, Intersection depart, String service) {
        if (domaine == null || depart == null || service == null || service.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String serviceRecherche = service.trim();
        Map<Intersection, Double> dureeDepuisDepart = calculerDureesDepuisDepart(domaine, depart);

        List<Intersection> resultats = new ArrayList<>();
        for (Intersection inter : domaine.getIntersections()) {
            if (dureeDepuisDepart.containsKey(inter) && inter.possedeService(serviceRecherche)) {
                resultats.add(inter);
            }
        }

        resultats.sort(Comparator.comparingDouble(dureeDepuisDepart::get));
        return resultats;
    }

    private Map<Intersection, Double> calculerDureesDepuisDepart(Domaine domaine, Intersection depart) {
        Collection<Intersection> sommets = domaine.getIntersections();
        HashMap<Intersection, Double> dureeMin = new HashMap<>();
        HashMap<Intersection, Boolean> marque = new HashMap<>();

        for (Intersection i : sommets) {
            dureeMin.put(i, Double.POSITIVE_INFINITY);
            marque.put(i, false);
        }

        if (!dureeMin.containsKey(depart)) {
            return new HashMap<>();
        }

        dureeMin.put(depart, 0.0);

        while (true) {
            Intersection u = null;
            for (Intersection i : sommets) {
                if (!marque.get(i) && (u == null || dureeMin.get(i) < dureeMin.get(u))) {
                    u = i;
                }
            }

            if (u == null || dureeMin.get(u) == Double.POSITIVE_INFINITY) {
                break;
            }

            marque.put(u, true);

            List<Liaison> sortantes = domaine.getLiaisonsSortantes(u);
            if (sortantes == null) {
                continue;
            }

            for (Liaison liaison : sortantes) {
                if (!liaison.estOuvert()) {
                    continue;
                }
                Intersection v = liaison.getArrivee();
                if (v != null && !marque.get(v)) {
                    double nouvelleDuree = dureeMin.get(u) + liaison.getDuree();
                    if (nouveauCoutValide(dureeMin.get(u), liaison.getDuree(), dureeMin.get(v))) {
                        dureeMin.put(v, nouvelleDuree);
                    }
                }
            }
        }

        Map<Intersection, Double> dureesAtteignables = new HashMap<>();
        for (Map.Entry<Intersection, Double> entry : dureeMin.entrySet()) {
            if (entry.getValue() < Double.POSITIVE_INFINITY) {
                dureesAtteignables.put(entry.getKey(), entry.getValue());
            }
        }

        return dureesAtteignables;
    }

    private boolean nouveauCoutValide(double dureeCourante, double dureeLiaison, double dureeActuelleVoisin) {
        return (dureeCourante + dureeLiaison) < dureeActuelleVoisin;
    }
}