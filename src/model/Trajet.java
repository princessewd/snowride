package model;

import java.util.ArrayList;
import java.util.List;
/* résultat d'une recherche (itinéraire ou parcours de glisse). Elle contient le départ, l'arrivée,
la liste ordonnée des liaisons empruntées et les totaux (durée, longueur, nombre de descentes),
mis à jour par ajouterEtape()
*/

/*
BESOIN:
- Liaison : getArrivee(), getDuree() (attente comprise pour une remontée), getLongueur(), getNom()
- Piste : doit hériter de Liaison (une piste = +1 descente, une remontée = +0)
- AlgorithmesGraphes : utilisera ajouterEtape(), retirerDerniereEtape() et copier()
 */



public class Trajet {
    private Intersection depart;
    private Intersection arrivee;
    private List<Liaison> etapes = new ArrayList<>();
    private int dureeTotale = 0;
    private int longueurTotale = 0;
    private int nbDescentes = 0;

    public Trajet(Intersection depart) {
        this.depart = depart;
        this.arrivee = depart;
    }

    public void ajouterEtape(Liaison l) {
        etapes.add(l);
    }

    public void retirerDerniereEtape() {
        if (etapes.isEmpty()) return;
        Liaison l = etapes.remove(etapes.size() - 1);
    }

    public Trajet copier() {
        Trajet t = new Trajet(depart);
        for (Liaison l : etapes) t.ajouterEtape(l);
        return t;
    }

    public boolean estVide() { return etapes.isEmpty(); }

    public List<Intersection> getIntersections() {
    }

    public Intersection getDepart() { return depart; }
    public Intersection getArrivee() { return arrivee; }
    public List<Liaison> getEtapes() { return etapes; }
    public int getDureeTotale() { return dureeTotale; }
    public int getLongueurTotale() { return longueurTotale; }
    public int getNbDescentes() { return nbDescentes; }

    @Override
    public String toString() {
        if (etapes.isEmpty()) return "Trajet vide";
        return etapes.size() + " étape(s) | " + dureeTotale + " min, " + longueurTotale + " m, "
                + nbDescentes + " descente(s)";
    }
}