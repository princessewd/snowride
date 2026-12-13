package model;

public abstract class Liaison {
    protected int id;
    protected String nom;
    protected int duree;
    protected int longueur;
    protected boolean ouvert;
    protected Intersection depart;
    protected Intersection arrivee;

    public Liaison(int id, String nom, int duree, int longueur, boolean ouvert,
                   Intersection depart, Intersection arrivee) {
        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("Liaison " + nom + " : intersection de départ ou d'arrivée manquante");
        }
        if (duree < 0) {
            throw new IllegalArgumentException("Liaison " + nom + " : durée négative (" + duree + ")");
        }
        if (longueur < 0) {
            throw new IllegalArgumentException("Liaison " + nom + " : longueur négative (" + longueur + ")");
        }
        this.id = id;
        this.nom = nom;
        this.duree = duree;
        this.longueur = longueur;
        this.ouvert = ouvert;
        this.depart = depart;
        this.arrivee = arrivee;
    }

    // État
    public void setOuvert(boolean ouvert) {
        this.ouvert = ouvert;
    }

    public boolean estOuvert() {
        return ouvert;
    }

    // Accesseurs
    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getDuree() {
        return duree;
    }

    public int getLongueur() {
        return longueur;
    }

    public Intersection getDepart() {
        return depart;
    }

    public Intersection getArrivee() {
        return arrivee;
    }

    public abstract Liaison copier(Intersection nouveauDepart, Intersection nouvelleArrivee);

    @Override
    public String toString() {
        return nom + " (" + depart.getNom() + " -> " + arrivee.getNom() + ", " + getDuree() + " min)";
    }
}
