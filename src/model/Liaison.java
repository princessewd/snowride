package model;

import java.util.ArrayList;
import java.util.List;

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
        this.id = id;
        this.nom = nom;
        this.duree = duree;
        this.longueur = longueur;
        this.ouvert = ouvert;
        this.depart = depart;
        this.arrivee = arrivee;
    }

    public void setOuvert(boolean ouvert) {
        this.ouvert = ouvert;
    }

    public boolean estOuvert() {
        return ouvert;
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

    public int getId() {
        return id;
    }

    /** Copie de la liaison rattachée à d'autres intersections (utilisée pour construire les sous-graphes). */
    public abstract Liaison copier(Intersection nouveauDepart, Intersection nouvelleArrivee);

    @Override
    public String toString() {
        return nom + " (" + depart.getNom() + " -> " + arrivee.getNom() + ", " + getDuree() + " min)";
    }
}
