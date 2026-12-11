package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
BESOIN:
- Utilisateur : peutEmprunter(String niveauPiste)
- Piste : getNiveau(), getQualiteNeige()
- Remontee : getType(), getEtat(), getAccessibilite()
- Trajet : getDureeTotale(), getLongueurTotale(), getNbDescentes()
 */

/**
 * Préférences et contraintes d'une recherche. Elles définissent le sous-graphe G'' :
 * estCompatible() filtre les liaisons et respecteLimites() contrôle les bornes sur un trajet complet.
 * Une borne inférieure ou égale à 0 signifie « pas de limite » (PAS_DE_LIMITE).
 * Une liste vide ne restreint rien.
 */
public class Criteres {
    public static final int PAS_DE_LIMITE = 0;
    public static final String PRATIQUE_AUCUNE = "";
    public static final String PRATIQUE_SKIEUR = "SKIEUR";
    public static final String PRATIQUE_PIETON = "PIETON";
    public static final String NIVEAU_PIETON = "PIETON";
    public static final List<String> TYPES_REMONTEES = Arrays.asList("TC", "TS", "TSK", "TP");

    private Utilisateur utilisateur;
    private String pratique = PRATIQUE_AUCUNE;
    private final Set<String> typesRemonteeExclus = new HashSet<>();
    private List<String> qualitesNeigeAcceptees = new ArrayList<>();
    private List<String> etatsRemonteesAcceptes = new ArrayList<>();
    private int dureeMin = 0;
    private int dureeMax = PAS_DE_LIMITE;
    private int longueurMin = 0;
    private int longueurMax = PAS_DE_LIMITE;
    private int nbDescentesMin = 0;
    private int nbDescentesMax = PAS_DE_LIMITE;
    private int poidsDuree = 1;
    private int poidsLongueur = 0;

    /** @param utilisateur sert au niveau maximal des pistes ; null : pas de contrainte de niveau */
    public Criteres(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    // --- Filtre sur les liaisons (construction de G'') ---
    public boolean estCompatible(Liaison l) {
        if (l == null || !l.estOuvert()) {
            return false;
        }
        if (l instanceof Piste) {
            return pisteCompatible((Piste) l);
        }
        if (l instanceof Remontee) {
            return remonteeCompatible((Remontee) l);
        }
        return true;
    }

    private boolean pisteCompatible(Piste p) {
        boolean pistePietonne = NIVEAU_PIETON.equalsIgnoreCase(p.getNiveau());
        if (PRATIQUE_PIETON.equals(pratique)) {
            return pistePietonne;
        }
        if (PRATIQUE_SKIEUR.equals(pratique) && pistePietonne) {
            return false;
        }
        if (utilisateur != null && !utilisateur.peutEmprunter(p.getNiveau())) {
            return false;
        }
        return contient(qualitesNeigeAcceptees, p.getQualiteNeige());
    }

    private boolean remonteeCompatible(Remontee r) {
        String type = r.getType();
        if (type != null && typesRemonteeExclus.contains(type.toUpperCase())) {
            return false;
        }
        String acces = r.getAccessibilite();
        if (!pratique.isEmpty() && acces != null && !acces.trim().isEmpty()
                && !acces.toUpperCase().contains(pratique)) {
            return false;
        }
        return contient(etatsRemonteesAcceptes, r.getEtat());
    }

    // une liste vide accepte toutes les valeurs
    private boolean contient(List<String> liste, String valeur) {
        if (liste.isEmpty()) {
            return true;
        }
        if (valeur == null) {
            return false;
        }
        for (String s : liste) {
            if (s.equalsIgnoreCase(valeur.trim())) {
                return true;
            }
        }
        return false;
    }

    // --- Contrôle des limites sur un trajet ---
    public boolean respecteLimites(Trajet t) {
        if (t == null) {
            return false;
        }
        return respecteLimites(t.getDureeTotale(), t.getLongueurTotale(), t.getNbDescentes());
    }

    /** Vérifie les bornes minimales et maximales de la durée, de la longueur et du nombre de descentes. */
    public boolean respecteLimites(int duree, int longueur, int nbDescentes) {
        if (duree < dureeMin || longueur < longueurMin || nbDescentes < nbDescentesMin) {
            return false;
        }
        return !depasseLimitesMax(duree, longueur, nbDescentes);
    }

    /** Vrai si une borne maximale est dépassée ; sert à abandonner une branche de recherche. */
    public boolean depasseLimitesMax(int duree, int longueur, int nbDescentes) {
        return depasseMax(duree, dureeMax) || depasseMax(longueur, longueurMax)
                || depasseMax(nbDescentes, nbDescentesMax);
    }

    private boolean depasseMax(int valeur, int max) {
        return max > PAS_DE_LIMITE && valeur > max;
    }

    /** Coût pondéré de la recherche multicritères : poidsDuree * durée + poidsLongueur * longueur. */
    public int calculerCout(int duree, int longueur) {
        return poidsDuree * duree + poidsLongueur * longueur;
    }

    // --- Définition des critères ---
    public void exclureTypeRemontee(String type) {
        if (type != null) {
            typesRemonteeExclus.add(type.trim().toUpperCase());
        }
    }

    public void definirPratique(String nouvellePratique) {
        String p = normaliser(nouvellePratique);
        if (!p.equals(PRATIQUE_AUCUNE) && !p.equals(PRATIQUE_SKIEUR) && !p.equals(PRATIQUE_PIETON)) {
            throw new IllegalArgumentException("Pratique inconnue : " + nouvellePratique + " (attendu : SKIEUR ou PIETON)");
        }
        pratique = p;
    }

    public void definirQualitesNeigeAcceptees(List<String> qualites) {
        qualitesNeigeAcceptees = normaliserListe(qualites);
    }

    public void definirEtatsRemonteesAcceptes(List<String> etats) {
        etatsRemonteesAcceptes = normaliserListe(etats);
    }

    public void definirDuree(int min, int max) {
        verifierBornes(min, max, "durée");
        dureeMin = min;
        dureeMax = max;
    }

    public void definirLongueur(int min, int max) {
        verifierBornes(min, max, "longueur");
        longueurMin = min;
        longueurMax = max;
    }

    public void definirNbDescentes(int min, int max) {
        verifierBornes(min, max, "nombre de descentes");
        nbDescentesMin = min;
        nbDescentesMax = max;
    }

    /** Choisit ce que la recherche minimise : (1, 0) la durée, (0, 1) la longueur, (1, 1) un compromis. */
    public void definirPoids(int nouveauPoidsDuree, int nouveauPoidsLongueur) {
        if (nouveauPoidsDuree < 0 || nouveauPoidsLongueur < 0) {
            throw new IllegalArgumentException("Les poids ne peuvent pas être négatifs");
        }
        if (nouveauPoidsDuree == 0 && nouveauPoidsLongueur == 0) {
            throw new IllegalArgumentException("Au moins un poids doit être non nul");
        }
        poidsDuree = nouveauPoidsDuree;
        poidsLongueur = nouveauPoidsLongueur;
    }

    /** À appeler après des setters isolés : vérifie que chaque minimum ne dépasse pas son maximum. */
    public void verifierCoherence() {
        verifierBornes(dureeMin, dureeMax, "durée");
        verifierBornes(longueurMin, longueurMax, "longueur");
        verifierBornes(nbDescentesMin, nbDescentesMax, "nombre de descentes");
    }

    private void verifierBornes(int min, int max, String nom) {
        if (max > PAS_DE_LIMITE && min > max) {
            throw new IllegalArgumentException("Le maximum de " + nom + " (" + max
                    + ") est inférieur au minimum (" + min + ")");
        }
    }

    private List<String> normaliserListe(List<String> valeurs) {
        List<String> resultat = new ArrayList<>();
        if (valeurs != null) {
            for (String v : valeurs) {
                String n = normaliser(v);
                if (!n.isEmpty()) {
                    resultat.add(n);
                }
            }
        }
        return resultat;
    }

    private String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        return texte.trim().toUpperCase();
    }

    // --- Accesseurs ---
    public void setDureeMax(int dureeMax) { this.dureeMax = dureeMax; }
    public void setDureeMin(int dureeMin) { this.dureeMin = dureeMin; }
    public void setLongueurMax(int longueurMax) { this.longueurMax = longueurMax; }
    public void setLongueurMin(int longueurMin) { this.longueurMin = longueurMin; }
    public void setNbDescentesMin(int nbDescentesMin) { this.nbDescentesMin = nbDescentesMin; }
    public void setNbDescentesMax(int nbDescentesMax) { this.nbDescentesMax = nbDescentesMax; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public String getPratique() { return pratique; }
    public int getDureeMin() { return dureeMin; }
    public int getDureeMax() { return dureeMax; }
    public int getLongueurMin() { return longueurMin; }
    public int getLongueurMax() { return longueurMax; }
    public int getNbDescentesMin() { return nbDescentesMin; }
    public int getNbDescentesMax() { return nbDescentesMax; }
    public int getPoidsDuree() { return poidsDuree; }
    public int getPoidsLongueur() { return poidsLongueur; }
    public Set<String> getTypesRemonteeExclus() { return typesRemonteeExclus; }
    public List<String> getQualitesNeigeAcceptees() { return new ArrayList<>(qualitesNeigeAcceptees); }
    public List<String> getEtatsRemonteesAcceptes() { return new ArrayList<>(etatsRemonteesAcceptes); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("niveau=").append(utilisateur == null ? "tous" : utilisateur.getNiveau());
        if (!pratique.isEmpty()) {
            sb.append(", ").append(pratique.toLowerCase());
        }
        if (!typesRemonteeExclus.isEmpty()) {
            sb.append(", sans ").append(typesRemonteeExclus);
        }
        ajouterBornes(sb, "durée", dureeMin, dureeMax, "min");
        ajouterBornes(sb, "longueur", longueurMin, longueurMax, "m");
        ajouterBornes(sb, "descentes", nbDescentesMin, nbDescentesMax, "");
        return sb.toString();
    }

    private void ajouterBornes(StringBuilder sb, String nom, int min, int max, String unite) {
        if (min <= 0 && max <= PAS_DE_LIMITE) {
            return;
        }
        String haut = (max > PAS_DE_LIMITE) ? String.valueOf(max) : "illimité";
        sb.append(", ").append(nom).append(" ").append(Math.max(min, 0)).append(" à ").append(haut);
        if (!unite.isEmpty()) {
            sb.append(" ").append(unite);
        }
    }
}
