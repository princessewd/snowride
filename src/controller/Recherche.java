package controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.AlgorithmesGraphes;
import model.Criteres;
import model.Domaine;
import model.Intersection;
import model.Trajet;

public class Recherche {
    private final AlgorithmesGraphes algorithmes = new AlgorithmesGraphes();

    public String diagnostiquer(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        if (domaine == null) {
            return "Aucun domaine skiable n'est chargé";
        }
        if (depart == null || domaine.getIntersection(depart.getId()) == null) {
            return "Le point de départ n'existe pas dans le domaine";
        }
        if (arrivee == null || domaine.getIntersection(arrivee.getId()) == null) {
            return "Le point d'arrivée n'existe pas dans le domaine";
        }
        if (depart.equals(arrivee)) {
            return "Le départ et l'arrivée sont identiques";
        }
        if (!algorithmes.bfs(domaine, depart).contains(arrivee)) {
            return "Aucun itinéraire : l'arrivée est inaccessible depuis le départ avec les pistes et remontées actuellement ouvertes";
        }
        Domaine selonCriteres = domaine.sousGrapheSelonCriteres(criteres);
        if (!algorithmes.bfs(selonCriteres, depart).contains(arrivee)) {
            if (Criteres.PRATIQUE_PIETON.equals(criteres.getPratique())) {
                return "Aucun itinéraire à pied : l'arrivée n'est pas accessible aux piétons depuis le départ";
            }
            return "Aucun itinéraire : l'arrivée est inaccessible avec vos critères, ils sont peut-être trop stricts";
        }
        return "";
    }

    public boolean estPointDeBlocage(Domaine domaine, Intersection intersection, Criteres criteres) {
        Intersection station = domaine.getStationBase();
        if (station == null) {
            return false;
        }
        Domaine selonCriteres = domaine.sousGrapheSelonCriteres(criteres);
        return !algorithmes.bfs(selonCriteres, intersection).contains(station);
    }

    public Intersection servicePlusProche(Domaine domaine, Intersection depart, String service, Criteres criteres) {
        Domaine selonCriteres = domaine.sousGrapheSelonCriteres(criteres);
        for (Intersection i : algorithmes.classerServicesParProximite(selonCriteres,
                selonCriteres.getIntersection(depart.getId()), service)) {
            if (i.getId() != depart.getId()) {
                return domaine.getIntersection(i.getId());
            }
        }
        return null;
    }

    public List<String> servicesDuDomaine(Domaine domaine) {
        Set<String> services = new LinkedHashSet<>();
        for (Intersection i : domaine.getIntersections()) {
            for (String s : i.getServices()) services.add(s.trim().toUpperCase());
        }
        return new ArrayList<>(services);
    }

    public List<Trajet> circuits(Domaine domaine, Intersection depart, Criteres criteres, int profondeurMax) {
        List<Trajet> circuits = algorithmes.rechercherParcoursGlisse(domaine, depart, criteres, profondeurMax);
        circuits.sort(Comparator.comparingInt(Trajet::getNbDescentes).reversed()
                .thenComparingInt(Trajet::getDureeTotale));
        return circuits;
    }
}
