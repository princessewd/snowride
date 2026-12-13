package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FordFulkerson {
    public static final int CAPACITE_ILLIMITEE = 1000000000;

    private Domaine copie;
    private Map<Integer, Integer> flots = new HashMap<>();
    private Map<Integer, List<Liaison>> entrantes = new HashMap<>();
    private Map<Integer, Boolean> accessibles = new HashMap<>();
    private int flotMax = 0;
    private boolean illimite = false;

    // Calcul du flot maximal
    public int calculerFlotMax(Domaine domaine, Intersection source, Intersection puits) {
        if (domaine == null || source == null || puits == null
                || domaine.getIntersection(source.getId()) == null || domaine.getIntersection(puits.getId()) == null) {
            throw new IllegalArgumentException("La source et le puits doivent appartenir au domaine");
        }
        if (source.equals(puits)) {
            throw new IllegalArgumentException("La source et le puits sont identiques");
        }

        initialiser(domaine);

        // Marquage
        while (true) {
            Map<Integer, Liaison> liaisonMarque = new HashMap<>();
            Map<Integer, Boolean> sensDirect = new HashMap<>();
            Map<Integer, Integer> quantite = new HashMap<>();
            Deque<Integer> file = new ArrayDeque<>();

            quantite.put(source.getId(), CAPACITE_ILLIMITEE);
            file.add(source.getId());

            while (!file.isEmpty() && !quantite.containsKey(puits.getId())) {
                int courant = file.poll();
                int disponible = quantite.get(courant);

                // Marquage direct
                for (Liaison l : copie.getLiaisonsSortantes(copie.getIntersection(courant))) {
                    int suivant = l.getArrivee().getId();
                    int residuelle = capacite(l) - flots.get(l.getId());
                    if (residuelle > 0 && !quantite.containsKey(suivant)) {
                        liaisonMarque.put(suivant, l);
                        sensDirect.put(suivant, true);
                        quantite.put(suivant, Math.min(disponible, residuelle));
                        file.add(suivant);
                    }
                }

                // Marquage indirect
                for (Liaison l : entrantes.get(courant)) {
                    int precedent = l.getDepart().getId();
                    int flot = flots.get(l.getId());
                    if (flot > 0 && !quantite.containsKey(precedent)) {
                        liaisonMarque.put(precedent, l);
                        sensDirect.put(precedent, false);
                        quantite.put(precedent, Math.min(disponible, flot));
                        file.add(precedent);
                    }
                }
            }

            if (!quantite.containsKey(puits.getId())) {
                // Plus de chemin augmentant
                for (Intersection i : copie.getIntersections()) {
                    accessibles.put(i.getId(), quantite.containsKey(i.getId()));
                }
                return flotMax;
            }

            int sigma = quantite.get(puits.getId());
            if (sigma >= CAPACITE_ILLIMITEE / 2) {
                illimite = true;
                flotMax = CAPACITE_ILLIMITEE;
                return flotMax;
            }

            // Mise à jour du flot
            int courant = puits.getId();
            while (courant != source.getId()) {
                Liaison l = liaisonMarque.get(courant);
                if (sensDirect.get(courant)) {
                    flots.put(l.getId(), flots.get(l.getId()) + sigma);
                    courant = l.getDepart().getId();
                } else {
                    flots.put(l.getId(), flots.get(l.getId()) - sigma);
                    courant = l.getArrivee().getId();
                }
            }
            flotMax += sigma;
        }
    }

    private void initialiser(Domaine domaine) {
        copie = domaine.copier();
        flots = new HashMap<>();
        entrantes = new HashMap<>();
        accessibles = new HashMap<>();
        flotMax = 0;
        illimite = false;

        for (Intersection i : copie.getIntersections()) {
            entrantes.put(i.getId(), new ArrayList<Liaison>());
        }
        for (Liaison l : copie.getLiaisons()) {
            flots.put(l.getId(), 0);
            entrantes.get(l.getArrivee().getId()).add(l);
        }
    }

    // Capacité d'une liaison
    private int capacite(Liaison l) {
        if (!l.estOuvert()) {
            return 0;
        }
        if (l instanceof Remontee) {
            return ((Remontee) l).fluxMaximal();
        }
        return CAPACITE_ILLIMITEE;
    }

    // Résultats du dernier calcul
    public int getFlotMax() {
        return flotMax;
    }

    public boolean estIllimite() {
        return illimite;
    }

    public int getFlot(int idLiaison) {
        Integer flot = flots.get(idLiaison);
        return (flot == null) ? 0 : flot;
    }

    public int getCapacite(Remontee r) {
        return capacite(r);
    }

    public List<Remontee> getRemonteesSaturees() {
        List<Remontee> saturees = new ArrayList<>();
        if (copie == null) {
            return saturees;
        }
        for (Remontee r : copie.getRemonteesOuvertes()) {
            if (capacite(r) > 0 && getFlot(r.getId()) == capacite(r)) {
                saturees.add(r);
            }
        }
        return saturees;
    }

    public List<Remontee> getGoulots() {
        List<Remontee> goulots = new ArrayList<>();
        if (copie == null || illimite) {
            return goulots;
        }
        for (Remontee r : copie.getRemonteesOuvertes()) {
            boolean departAtteint = accessibles.get(r.getDepart().getId());
            boolean arriveeAtteinte = accessibles.get(r.getArrivee().getId());
            if (departAtteint && !arriveeAtteinte && capacite(r) > 0) {
                goulots.add(r);
            }
        }
        return goulots;
    }

    // Mesure du gain d'une amélioration
    public int calculerGainDoublement(Domaine domaine, int idRemontee, Intersection source, Intersection puits) {
        int avant = new FordFulkerson().calculerFlotMax(domaine, source, puits);
        Domaine amelioree = domaine.copier();
        amelioree.doublerRemontee(idRemontee);
        int apres = new FordFulkerson().calculerFlotMax(amelioree, source, puits);
        return apres - avant;
    }
}
