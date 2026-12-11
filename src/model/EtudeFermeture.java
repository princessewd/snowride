package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* simule la fermeture d'une liste de liaisons sans modifier le domaine : compare
le domaine avant/après pour trouver les intersections devenues inaccessibles, celles
qui ne peuvent plus rentrer, les zones perdues et la criticité.
 */
public class EtudeFermeture {
    private List<Liaison> liaisonsFermees;
    private Set<Intersection> intersectionsIsolees = new LinkedHashSet<>();   // perte d'accessibilité
    private Set<Intersection> perteRetour = new LinkedHashSet<>();            // ne peuvent plus rentrer
    private Set<Intersection> intersectionsPiegees = new LinkedHashSet<>();   // encore accessibles mais sans retour
    private Set<String> zonesInaccessibles = new LinkedHashSet<>();

    public EtudeFermeture(List<Liaison> liaisonsFermees) {
        if (liaisonsFermees == null) throw new IllegalArgumentException("Liste de liaisons nulle");
        this.liaisonsFermees = new ArrayList<>(liaisonsFermees);
    }

    public void calculer(Domaine domaine) {
        if (domaine.getStationBase() == null)
            throw new IllegalArgumentException("Le domaine n'a pas de sommet STATION");
        if (liaisonsFermees.isEmpty())
            throw new IllegalArgumentException("Aucune liaison à fermer");

        // Vérifications : chaque liaison existe dans le domaine et est encore ouverte
        Set<Integer> ids = new HashSet<>();
        for (Liaison l : liaisonsFermees) {
            if (l == null) throw new IllegalArgumentException("Liaison nulle");
            Liaison dansDomaine = domaine.getLiaison(l.getId());
            if (dansDomaine == null)
                throw new IllegalArgumentException("Liaison " + l.getNom() + " absente du domaine");
            if (!dansDomaine.estOuvert())
                throw new IllegalArgumentException("Liaison " + l.getNom() + " déjà fermée");
            ids.add(l.getId());
        }

        // Accessibles (depuis la station) et Retour (vers la station), avant puis après la fermeture
        Set<Integer> aucune = new HashSet<>();
        Set<Intersection> accAvant = parcours(domaine, aucune, false);
        Set<Intersection> accApres = parcours(domaine, ids, false);
        Set<Intersection> retAvant = parcours(domaine, aucune, true);
        Set<Intersection> retApres = parcours(domaine, ids, true);

        intersectionsIsolees.clear(); perteRetour.clear(); intersectionsPiegees.clear(); zonesInaccessibles.clear();
        // isolées = accessibles avant mais plus après
        for (Intersection i : accAvant)
            if (!accApres.contains(i)) {
                intersectionsIsolees.add(i);
                if (i.getZone() != null && !i.getZone().isBlank()) zonesInaccessibles.add(i.getZone());
            }
        // perte de retour = pouvaient rentrer avant mais plus après ; piégées = elles restent accessibles
        for (Intersection i : retAvant)
            if (!retApres.contains(i)) {
                perteRetour.add(i);
                if (accApres.contains(i)) intersectionsPiegees.add(i);
            }
    }

    /* Parcours en largeur (BFS) depuis la station, sur les liaisons ouvertes qui ne sont pas ignorées.
       inverse = false : intersections accessibles depuis la station.
       inverse = true  : intersections depuis lesquelles on peut revenir à la station
                         (on lit chaque liaison à l'envers). */
    private Set<Intersection> parcours(Domaine domaine, Set<Integer> ignorees, boolean inverse) {
        // 1) pour chaque intersection (son id), la liste des intersections qu'on peut atteindre en une liaison
        Map<Integer, List<Intersection>> voisins = new HashMap<>();
        for (Liaison l : domaine.getLiaisons()) {
            if (!l.estOuvert() || ignorees.contains(l.getId())) continue;
            Intersection origine = inverse ? l.getArrivee() : l.getDepart();
            Intersection cible = inverse ? l.getDepart() : l.getArrivee();
            List<Intersection> liste = voisins.get(origine.getId());
            if (liste == null) {
                liste = new ArrayList<>();
                voisins.put(origine.getId(), liste);
            }
            liste.add(cible);
        }

        // 2) BFS : "aTraiter" joue le rôle de la file d'attente.
        //    On lit la liste de gauche à droite (position i) et on ajoute les nouveaux sommets à la fin.
        Set<Intersection> visites = new LinkedHashSet<>();
        List<Intersection> aTraiter = new ArrayList<>();
        visites.add(domaine.getStationBase());
        aTraiter.add(domaine.getStationBase());
        int i = 0;
        while (i < aTraiter.size()) {
            Intersection courant = aTraiter.get(i);
            i++;
            List<Intersection> suivants = voisins.get(courant.getId());
            if (suivants == null) continue;
            for (Intersection v : suivants) {
                if (!visites.contains(v)) {
                    visites.add(v);
                    aTraiter.add(v);
                }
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