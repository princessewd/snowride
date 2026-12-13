package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Accessibilite {
    private final List<Intersection> inaccessibles = new ArrayList<>();
    private final List<Intersection> sansRetour = new ArrayList<>();

    public Accessibilite(Domaine domaine) {
        Intersection station = domaine.getStationBase();
        if (station == null) {
            throw new IllegalArgumentException("Le domaine n'a pas de sommet STATION");
        }
        AlgorithmesGraphes algorithmes = new AlgorithmesGraphes();
        Set<Intersection> depuisStation = algorithmes.bfs(domaine, station);
        for (Intersection i : domaine.getIntersections()) {
            if (!depuisStation.contains(i)) inaccessibles.add(i);
            if (!algorithmes.bfs(domaine, i).contains(station)) sansRetour.add(i);
        }
    }

    public List<Intersection> getInaccessibles() { return inaccessibles; }
    public List<Intersection> getSansRetour() { return sansRetour; }
    public boolean toutEstAccessible() { return inaccessibles.isEmpty() && sansRetour.isEmpty(); }
}
