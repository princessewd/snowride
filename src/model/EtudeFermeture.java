package model;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
/* simule la fermeture d'une liste de liaisons sans modifier le domaine : compare
le domaine avant/après pour trouver les intersections devenues inaccessibles, celles
qui ne peuvent plus rentrer, les zones perdues et la criticité.
 */

/*
  BESOIN:
  - Liaison : getId(), estOuvert(), getDepart(), getArrivee()
- Intersection : getZone()
- Domaine : ajouterIntersection / ajouterLiaison terminées (pour pouvoir tester)
- Optionnel : remplacer le BFS interne par AlgorithmesGraphes.bfs()
 */

public class EtudeFermeture {
    private List<Liaison> liaisonsFermees;
    private Set<Intersection> intersectionsIsolees = new LinkedHashSet<>();
    private Set<Intersection> perteRetour = new LinkedHashSet<>();
    private Set<Intersection> intersectionsPiegees = new LinkedHashSet<>();
    private Set<String> zonesInaccessibles = new LinkedHashSet<>();

    public EtudeFermeture(List<Liaison> liaisonsFermees) {
        this.liaisonsFermees = new ArrayList<>(liaisonsFermees);
    }

    public void calculer(Domaine domaine) {
        if (domaine.getStationBase() == null)
            throw new IllegalArgumentException("Le domaine n'a pas de sommet STATION");
        if (liaisonsFermees.isEmpty())
            throw new IllegalArgumentException("Aucune liaison à fermer");

        Set<Integer> ids = new HashSet<>();
        for (Liaison l : liaisonsFermees) ids.add(l.getId());


        Set<Integer> aucune = new HashSet<>();
        Set<Intersection> accAvant = parcours(domaine, aucune, false);
        Set<Intersection> accApres = parcours(domaine, ids, false);
        Set<Intersection> retAvant = parcours(domaine, aucune, true);
        Set<Intersection> retApres = parcours(domaine, ids, true);

        intersectionsIsolees.clear(); perteRetour.clear(); intersectionsPiegees.clear(); zonesInaccessibles.clear();
        for (Intersection i : accAvant)
            if (!accApres.contains(i)) {
                intersectionsIsolees.add(i);

            }
        for (Intersection i : retAvant)
            if (!retApres.contains(i)) {
                perteRetour.add(i);
                if (accApres.contains(i)) intersectionsPiegees.add(i);
            }
    }


    /* BFS depuis la station de base sur les liaisons ouvertes non ignorées.
       inverse = false : intersections accessibles depuis la station.
       inverse = true  : intersections depuis lesquelles on peut revenir à la station. */
    private Set<Intersection> parcours(Domaine domaine, Set<Integer> ignorees, boolean inverse) {
        Set<Intersection> visites = new LinkedHashSet<>();
        java.util.ArrayDeque<Intersection> file = new java.util.ArrayDeque<>();
        visites.add(domaine.getStationBase());
        file.add(domaine.getStationBase());
        while (!file.isEmpty()) {
            Intersection courant = file.poll();
            for (Liaison l : domaine.getLiaisons()) {
                if (!l.estOuvert() || ignorees.contains(l.getId())) continue;
                Intersection origine = inverse ? l.getArrivee() : l.getDepart();
                Intersection cible = inverse ? l.getDepart() : l.getArrivee();
                if (origine.equals(courant) && visites.add(cible)) file.add(cible);
            }
        }
        return visites;
    }

    public boolean estCritique() { return !intersectionsIsolees.isEmpty() || !perteRetour.isEmpty(); }

    public List<Liaison> getLiaisonsFermees() { return liaisonsFermees; }
    public Set<Intersection> getIntersectionsIsolees() { return intersectionsIsolees; }
    public Set<Intersection> getPerteRetour() { return perteRetour; }
    public Set<Intersection> getIntersectionsPiegees() { return intersectionsPiegees; }
    public Set<String> getZonesInaccessibles() { return zonesInaccessibles; }
}