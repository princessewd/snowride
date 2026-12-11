package model;
import java.util.ArrayList;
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
        if (i == null) throw new IllegalArgumentException("Intersection nulle");
        if (intersections.containsKey(i.getId()))
            throw new IllegalArgumentException("Intersection déjà présente : " + i.getId());
        intersections.put(i.getId(), i);
        adjacence.put(i.getId(), new ArrayList<>());
        if (stationBase == null && i.possedeService("STATION")) stationBase = i;
    }

    public void ajouterLiaison(Liaison l) {
        if (l == null) throw new IllegalArgumentException("Liaison nulle");
        if (liaisons.containsKey(l.getId()))
            throw new IllegalArgumentException("Liaison déjà présente : " + l.getId());
        if (!intersections.containsKey(l.getDepart().getId()) || !intersections.containsKey(l.getArrivee().getId()))
            throw new IllegalArgumentException("Extrémité inconnue pour la liaison " + l.getNom());
        liaisons.put(l.getId(), l);
        adjacence.get(l.getDepart().getId()).add(l);
    }

    public Intersection getIntersection(int id) { return intersections.get(id); }

    public Liaison getLiaison(int id) { return liaisons.get(id); }

    public Collection<Intersection> getIntersections() { return Collections.unmodifiableCollection(intersections.values()); }
    public Collection<Liaison> getLiaisons() { return Collections.unmodifiableCollection(liaisons.values()); }
// unmodifiableCollection renvoie une vue en lecture seule, pour que personne ne puisse faire
// add/remove directement et casser la cohérence de la liste d'adjacence
    public List<Liaison> getLiaisonsSortantes(Intersection i) {
        if (i == null) return Collections.emptyList();
        List<Liaison> sortantes = adjacence.get(i.getId());
        return sortantes == null ? Collections.emptyList() : Collections.unmodifiableList(sortantes);
    }

    public List<Piste> getPistesOuvertes() {
        List<Piste> res = new ArrayList<>();
        for (Liaison l : liaisons.values())
            if (l instanceof Piste && l.estOuvert()) res.add((Piste) l);
        return res;
    }

    public List<Remontee> getRemonteesOuvertes() {
        List<Remontee> res = new ArrayList<>();
        for (Liaison l : liaisons.values())
            if (l instanceof Remontee && l.estOuvert()) res.add((Remontee) l);
        return res;
    }

    /** G' : copie du domaine ne gardant que les liaisons ouvertes. */
    public Domaine sousGrapheTempsReel() {
        return copierSi(null, true);
    }

    /** G'' : copie du domaine ne gardant que les liaisons ouvertes et compatibles avec les critères. */
    public Domaine sousGrapheSelonCriteres(Criteres criteres) {
        return copierSi(criteres, true);
    }

    public Domaine copier() {
        return copierSi(null, false);
    }

    private Domaine copierSi(Criteres criteres, boolean ouvertesSeulement) {
        Domaine copie = new Domaine(nom, fichierSource);
        for (Intersection i : intersections.values()) copie.ajouterIntersection(i.copier());
        for (Liaison l : liaisons.values()) {
            if (ouvertesSeulement && !l.estOuvert()) continue;
            if (criteres != null && !criteres.estCompatible(l)) continue;
            copie.ajouterLiaison(l.copier(copie.getIntersection(l.getDepart().getId()),
                                          copie.getIntersection(l.getArrivee().getId())));
        }
        return copie;
    }

    /** Ajoute une remontée parallèle à celle d'identifiant idRemontee (capacité doublée sur l'axe). */
    public Remontee doublerRemontee(int idRemontee) {
        Liaison l = liaisons.get(idRemontee);
        if (!(l instanceof Remontee))
            throw new IllegalArgumentException("Remontée inexistante : " + idRemontee);
        int nouvelId = Collections.max(liaisons.keySet()) + 1;
        Remontee doublon = ((Remontee) l).dupliquer(nouvelId);
        ajouterLiaison(doublon);
        return doublon;
    }

    public String getNom() { return nom; }
    public String getFichierSource() { return fichierSource; }
    public Intersection getStationBase() { return stationBase; }
}