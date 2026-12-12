package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
BESOIN:
- Domaine : copier(), getIntersection(), getLiaisons(), getLiaisonsSortantes(), doublerRemontee()
- Remontee : fluxMaximal() (capacité en skieurs/h, 0 si la remontée est fermée)
- Liaison : getId(), getDepart(), getArrivee(), estOuvert()
 */

/**
 * Flot maximal de skieurs entre deux intersections (algorithme de Ford-Fulkerson).
 * Une remontée a pour capacité son débit (fluxMaximal), une piste n'est pas limitée
 * et une liaison fermée a une capacité nulle.
 * Les chemins augmentants sont cherchés par un parcours en largeur avec marquage direct et indirect
 * sur le graphe résiduel. Le calcul se fait sur une copie : le domaine donné n'est jamais modifié.
 */
public class FordFulkerson {
    public static final int CAPACITE_ILLIMITEE = 1000000000;

    private Domaine copie;
    private Map<Integer, Integer> flots = new HashMap<>();
    private Map<Integer, List<Liaison>> entrantes = new HashMap<>();
    private Map<Integer, Boolean> accessibles = new HashMap<>();
    private int flotMax = 0;
    private boolean illimite = false;

    // --- Calcul du flot maximal ---
    /**
     * Calcule le flot maximal de source vers puits.
     * @return le flot maximal en skieurs par heure (CAPACITE_ILLIMITEE si rien ne le limite)
     * @throws IllegalArgumentException si la source ou le puits est absent du domaine, ou s'ils sont identiques
     */
    public int calculerFlotMax(Domaine domaine, Intersection source, Intersection puits) {
        if (domaine == null || source == null || puits == null
                || domaine.getIntersection(source.getId()) == null || domaine.getIntersection(puits.getId()) == null) {
            throw new IllegalArgumentException("La source et le puits doivent appartenir au domaine");
        }
        if (source.equals(puits)) {
            throw new IllegalArgumentException("La source et le puits sont identiques");
        }

        initialiser(domaine);

        // marquage : pour chaque intersection, la liaison utilisée, son sens et la quantité qu'on peut y faire passer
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

                // marquage direct : arc non saturé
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

                // marquage indirect : arc entrant qui porte un flot non nul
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
                // plus de chemin augmentant : les sommets marqués servent à trouver la coupe minimale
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

            // mise à jour du flot en remontant du puits vers la source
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

    // une liaison fermée ne laisse rien passer, une piste n'est pas limitée, une remontée l'est par son débit
    private int capacite(Liaison l) {
        if (!l.estOuvert()) {
            return 0;
        }
        if (l instanceof Remontee) {
            return ((Remontee) l).fluxMaximal();
        }
        return CAPACITE_ILLIMITEE;
    }

    // --- Résultats du dernier calcul ---
    public int getFlotMax() {
        return flotMax;
    }

    /** Vrai si rien ne limite le flot (par exemple un trajet fait uniquement de pistes). */
    public boolean estIllimite() {
        return illimite;
    }

    /** Flot qui passe sur la liaison, en skieurs par heure. */
    public int getFlot(int idLiaison) {
        Integer flot = flots.get(idLiaison);
        return (flot == null) ? 0 : flot;
    }

    /** Capacité de la remontée en skieurs par heure (0 si elle est fermée). */
    public int getCapacite(Remontee r) {
        return capacite(r);
    }

    /** Remontées de la copie qui transportent autant que leur capacité. */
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

    /**
     * Goulots d'étranglement : remontées de la coupe minimale, c'est-à-dire celles qui partent d'une
     * intersection encore atteignable depuis la source et arrivent sur une intersection qui ne l'est plus.
     * Augmenter leur capacité est la seule façon d'augmenter le flot.
     */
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

    // --- Mesure du gain d'une amélioration ---
    /**
     * Gain de flot obtenu en doublant une remontée. Le doublement est fait sur une copie du domaine,
     * le domaine donné reste inchangé.
     * @throws IllegalArgumentException si l'identifiant n'est pas celui d'une remontée
     */
    public int calculerGainDoublement(Domaine domaine, int idRemontee, Intersection source, Intersection puits) {
        int avant = new FordFulkerson().calculerFlotMax(domaine, source, puits);
        Domaine amelioree = domaine.copier();
        amelioree.doublerRemontee(idRemontee);
        int apres = new FordFulkerson().calculerFlotMax(amelioree, source, puits);
        return apres - avant;
    }
}
