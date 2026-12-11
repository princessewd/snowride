package model;

public class Remontee extends Liaison {
    private String type;
    private String etat;
    private int capacite;
    private int dureeAttente;
    private String accessibilite;

    public Remontee(int id, String nom, int duree, int longueur, boolean ouvert, Intersection depart, Intersection arrivee, String type, String etat, int capacite, int dureeAttente, String accessibilite) {
        super(id, nom, duree, longueur, ouvert, depart, arrivee);
        this.type = type;
        this.etat = etat;
        this.capacite = capacite;
        this.dureeAttente = dureeAttente;
        this.accessibilite = accessibilite;
    }

    /** Durée réelle d'utilisation : temps de montée + temps d'attente. */
    @Override
    public int getDuree() {
        return duree + dureeAttente;
    }

    @Override
    public Remontee copier(Intersection nouveauDepart, Intersection nouvelleArrivee) {
        return new Remontee(id, nom, duree, longueur, ouvert, nouveauDepart, nouvelleArrivee,
                type, etat, capacite, dureeAttente, accessibilite);
    }

    /** Remontée parallèle identique (même axe), avec un nouvel identifiant. */
    public Remontee dupliquer(int nouvelId) {
        return new Remontee(nouvelId, nom + " (bis)", duree, longueur, ouvert, depart, arrivee,
                type, etat, capacite, dureeAttente, accessibilite);
    }

    public String getType() {
        return type;
    }

    public void augmenterCapacite(int ajout) {
        if (ajout > 0) {
            this.capacite += ajout;
        }
    }

    public void remplacer(int nouveauType, int nouvelleCapacite) {
        this.type = String.valueOf(nouveauType);
        if (nouvelleCapacite > 0) {
            this.capacite = nouvelleCapacite;
        }
    }

    public int fluxMaximal() {
      if (!this.ouvert) {
        return 0;
      }
      return this.capacite;
    }

    public boolean aAmeliorer(int seuilAttente) {
        return this.dureeAttente > seuilAttente;
    }

    @Override
    public int getId() {
        return this.id;
    }

    public String getLibelle() {
        return this.nom + " [" + this.type + "]";
    }

    public int getCapacite() {
        return capacite;
    }

    public int getDureeAttente() {
        return dureeAttente;
    }

    public void setDureeAttente(int dureeAttente) {
        this.dureeAttente = dureeAttente;
    }

    public String getEtat() {
        return etat;
    }

    public String getAccessibilite() {
        return accessibilite;
    }
}
