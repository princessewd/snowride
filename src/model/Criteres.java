package model;

import java.util.HashSet;
import java.util.Set;

/* Préférences de recherche d'un usager. Elles définissent le sous-graphe G'' :
 - estCompatible(Liaison) : la liaison peut-elle être empruntée (niveau de piste, type de remontée) ?
 - respecteLimites(Trajet) : le trajet trouvé respecte-t-il les limites globales (durée, longueur) ?
 Une valeur <= 0 pour dureeMax ou longueurMax signifie « pas de limite ».
 */
public class Criteres {
    private Utilisateur utilisateur;          // null : pas de contrainte de niveau
    private int dureeMax;                     // en minutes, <= 0 : pas de limite
    private int dureeMin;                     // en minutes, <= 0 : pas de minimum
    private int nbDescentesMin;               // <= 0 : pas de minimum
    private int nbDescentesMax;               // <= 0 : pas de limite
    private int longueurMax;                  // en mètres, <= 0 : pas de limite
    private final Set<String> typesRemonteeExclus = new HashSet<>();

    public Criteres(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public boolean estCompatible(Liaison l) {
        if (l == null) return false;
        if (l instanceof Piste && utilisateur != null) {
            return utilisateur.peutEmprunter(((Piste) l).getNiveau());
        }
        if (l instanceof Remontee) {
            String type = ((Remontee) l).getType();
            return type == null || !typesRemonteeExclus.contains(type.toUpperCase());
        }
        return true;
    }

    public boolean respecteLimites(Trajet t) {
        if (t == null) return false;
        if (dureeMax > 0 && t.getDureeTotale() > dureeMax) return false;
        if (dureeMin > 0 && t.getDureeTotale() < dureeMin) return false;
        if (nbDescentesMin > 0 && t.getNbDescentes() < nbDescentesMin) return false;
        if (nbDescentesMax > 0 && t.getNbDescentes() > nbDescentesMax) return false;
        if (longueurMax > 0 && t.getLongueurTotale() > longueurMax) return false;
        return true;
    }

    public void exclureTypeRemontee(String type) {
        if (type != null) typesRemonteeExclus.add(type.trim().toUpperCase());
    }

    public void setDureeMax(int dureeMax) { this.dureeMax = dureeMax; }
    public void setDureeMin(int dureeMin) { this.dureeMin = dureeMin; }
    public int getDureeMin() { return dureeMin; }
    public void setNbDescentesMin(int nbDescentesMin) { this.nbDescentesMin = nbDescentesMin; }
    public void setNbDescentesMax(int nbDescentesMax) { this.nbDescentesMax = nbDescentesMax; }
    public int getNbDescentesMin() { return nbDescentesMin; }
    public int getNbDescentesMax() { return nbDescentesMax; }
    public void setLongueurMax(int longueurMax) { this.longueurMax = longueurMax; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public int getDureeMax() { return dureeMax; }
    public int getLongueurMax() { return longueurMax; }
    public Set<String> getTypesRemonteeExclus() { return typesRemonteeExclus; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("niveau=").append(utilisateur == null ? "tous" : utilisateur.getNiveau());
        if (!typesRemonteeExclus.isEmpty()) sb.append(", sans ").append(typesRemonteeExclus);
        if (dureeMax > 0) sb.append(", dureeMax=").append(dureeMax).append(" min");
        if (longueurMax > 0) sb.append(", longueurMax=").append(longueurMax).append(" m");
        return sb.toString();
    }
}
