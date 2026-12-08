package model;

import java.util.Arrays;
import java.util.List;

/* Usager de la station. Il ne porte que son nom et son niveau maximal (PV, PB, PR ou PN),
 ses préférences de recherche (durée, longueur...) sont dans la classe Criteres.
 */
public class Utilisateur {
    private static final List<String> ordre = Arrays.asList("PV", "PB", "PR", "PN");

    private String nom;
    private String niveau;

    public Utilisateur(String nom, String niveau) {
        if (!ordre.contains(niveau))
            throw new IllegalArgumentException("Niveau inconnu : " + niveau + " (attendu : PV, PB, PR ou PN)");
        this.nom = nom;
        this.niveau = niveau;
    }

    public boolean peutEmprunter(String niveauPiste) {
        int positionPiste = ordre.indexOf(niveauPiste);   // -1 si le niveau n'existe pas
        return positionPiste != -1 && positionPiste <= ordre.indexOf(niveau);
    }

    public String getNom() { return nom; }
    public String getNiveau() { return niveau; }
}