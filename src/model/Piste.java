package model;

import java.util.ArrayList;
import java.util.List;

public class Piste extends Liaison {
    private String niveau;
    private String qualiteNeige;

    public Piste(int id, String nom, int duree, int longueur, boolean ouvert, Intersection depart, Intersection arrivee, String niveau, String qualiteNeige) {
        super(id, nom, duree, longueur, ouvert, depart, arrivee);
        this.niveau = niveau;
        this.qualiteNeige = qualiteNeige;
    }

    @Override
    public Piste copier(Intersection nouveauDepart, Intersection nouvelleArrivee) {
        return new Piste(id, nom, duree, longueur, ouvert, nouveauDepart, nouvelleArrivee, niveau, qualiteNeige);
    }

    @Override
    public int getId() {
        return this.id;
    }

    public String getLibelle() {
        return this.nom + " (" + this.niveau + " - " + this.qualiteNeige + ")";
    }

    public boolean estDescente() {
        return !Utilisateur.PIETON.equalsIgnoreCase(niveau);
    }

    public String getNiveau() {
        return niveau;
    }

    public String getQualiteNeige() {
        return qualiteNeige;
    }
}
