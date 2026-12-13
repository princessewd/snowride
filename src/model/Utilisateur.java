package model;

import java.util.Arrays;
import java.util.List;

public class Utilisateur {
    public static final String PIETON = "PIETON";
    private static final List<String> ordre = Arrays.asList("PV", "PB", "PR", "PN");

    private String niveau;

    public Utilisateur(String niveau) {
        if (!PIETON.equals(niveau) && !ordre.contains(niveau))
            throw new IllegalArgumentException("Niveau inconnu : " + niveau + " (attendu : PV, PB, PR ou PN)");
        this.niveau = niveau;
    }

    public boolean estPieton() { return PIETON.equals(niveau); }

    public boolean peutEmprunter(String niveauPiste) {
        if (estPieton()) return PIETON.equals(niveauPiste);
        int positionPiste = ordre.indexOf(niveauPiste);   // -1 si niveau inconnu
        return positionPiste != -1 && positionPiste <= ordre.indexOf(niveau);
    }

    public String getNiveau() { return niveau; }
}
