package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnalyseCapacite {
    private final int flotMax;
    private final boolean illimite;
    private final Map<Remontee, Integer> flotsUtilises = new LinkedHashMap<>();
    private final List<Remontee> goulots = new ArrayList<>();
    private Remontee meilleurDoublement;
    private int gainDoublement;
    private final Map<Remontee, Integer> reouvertures = new LinkedHashMap<>();   // flot après réouverture

    public AnalyseCapacite(Domaine domaine, Intersection source, Intersection puits) {
        FordFulkerson ff = new FordFulkerson();
        flotMax = ff.calculerFlotMax(domaine, source, puits);
        illimite = ff.estIllimite();
        if (illimite) {
            return;
        }

        // Débit par remontée
        for (Remontee r : domaine.getRemonteesOuvertes()) {
            if (ff.getFlot(r.getId()) > 0) {
                flotsUtilises.put(r, ff.getFlot(r.getId()));
            }
        }

        // Goulots et meilleur doublement
        for (Remontee copie : ff.getGoulots()) {
            Remontee r = (Remontee) domaine.getLiaison(copie.getId());
            goulots.add(r);
            int gain = new FordFulkerson().calculerGainDoublement(domaine, r.getId(), source, puits);
            if (gain > gainDoublement) {
                gainDoublement = gain;
                meilleurDoublement = r;
            }
        }

        // Réouvertures utiles
        for (Liaison l : domaine.getLiaisons()) {
            if (!(l instanceof Remontee) || l.estOuvert()) continue;
            Domaine essai = domaine.copier();
            essai.getLiaison(l.getId()).setOuvert(true);
            FordFulkerson ffEssai = new FordFulkerson();
            int apres = ffEssai.calculerFlotMax(essai, source, puits);
            if (ffEssai.estIllimite() || apres > flotMax) {
                reouvertures.put((Remontee) l, ffEssai.estIllimite() ? FordFulkerson.CAPACITE_ILLIMITEE : apres);
            }
        }
    }

    public int getFlotMax() { return flotMax; }
    public boolean estIllimite() { return illimite; }
    public Map<Remontee, Integer> getFlotsUtilises() { return flotsUtilises; }
    public List<Remontee> getGoulots() { return goulots; }
    public Remontee getMeilleurDoublement() { return meilleurDoublement; }
    public int getGainDoublement() { return gainDoublement; }
    public Map<Remontee, Integer> getReouvertures() { return reouvertures; }
}
