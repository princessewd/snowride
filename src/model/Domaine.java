package model;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
/* représentation mémoire du domaine skiable. La classe stocke les intersections et les liaisons + fournit
les sous-graphes G' (temps réel) et G'' (selon les critères)
 */
/*
 BESOIN:
- Intersection : getId(), getServices(), getZone(), copier()
- Liaison : getId(), getDepart(), getArrivee(), estOuvert(), copier(depart, arrivee)
- Piste et Remontee : doivent hériter de Liaison ; Remontee : dupliquer(int nouvelId)
- Criteres : estCompatible(Liaison)
- ChargeurDomaine : appellera ajouterIntersection() puis ajouterLiaison()
 */


public class Domaine {
    private String nom;
    private String fichierSource;
    private Intersection stationBase;
    private Map<Integer, Intersection> intersections = new LinkedHashMap<>();
    private Map<Integer, Liaison> liaisons = new LinkedHashMap<>();
    private Map<Integer, List<Liaison>> adjacence = new HashMap<>();

    public Domaine(String nom, String fichierSource) {
        this.nom = nom;
        this.fichierSource = fichierSource;
    }

    public void ajouterIntersection(Intersection i) {

    }

    public void ajouterLiaison(Liaison l) {

    }

    public Intersection getIntersection(int id) { return intersections.get(id); }

    public Liaison getLiaison(int id) { return liaisons.get(id); }

    public Collection<Intersection> getIntersections() { return Collections.unmodifiableCollection(intersections.values()); }
    public Collection<Liaison> getLiaisons() { return Collections.unmodifiableCollection(liaisons.values()); }
// unmodifiableCollection renvoie une vue en lecture seule, pour que personne ne puisse faire
// add/remove directement et casser la cohérence de la liste d'adjacence
    public List<Liaison> getLiaisonsSortantes(Intersection i) {

    }

    public List<Piste> getPistesOuvertes() {

    }

    public List<Remontee> getRemonteesOuvertes() {
    }


    public Domaine sousGrapheTempsReel() {
    }

    public Domaine sousGrapheSelonCriteres(Criteres criteres) {
    }

    public Domaine copier() {
    }

    /** Ajoute une remontée parallèle à celle d'identifiant idRemontee (capacité doublée sur l'axe). */
    public Remontee doublerRemontee(int idRemontee) {

    }

    public String getNom() { return nom; }
    public String getFichierSource() { return fichierSource; }
    public Intersection getStationBase() { return stationBase; }
}