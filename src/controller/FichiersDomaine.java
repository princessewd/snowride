package controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import model.ChargeurDomaine;
import model.Domaine;

public final class FichiersDomaine {
    public static final String[] DOMAINES = {"Aussois", "Bonneval", "DomaineFictif"};

    private FichiersDomaine() { }

    public static String chemin(String nomDomaine) {
        Path dansSrc = Path.of("src", nomDomaine + ".txt");
        return Files.exists(dansSrc) ? dansSrc.toString() : nomDomaine + ".txt";
    }

    public static Domaine charger(String chemin) {
        Domaine domaine;
        try {
            domaine = ChargeurDomaine.chargerDomaine(chemin);
        } catch (NoSuchFileException e) {
            throw new IllegalArgumentException("Domaine skiable inconnu : le fichier « " + chemin + " » est introuvable");
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire le fichier « " + chemin + " » : " + e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Le fichier « " + chemin + " » est incorrect : " + e.getMessage());
        }
        if (domaine.getIntersections().isEmpty()) {
            throw new IllegalArgumentException("Le fichier « " + chemin + " » est vide : aucune intersection trouvée");
        }
        if (domaine.getStationBase() == null) {
            throw new IllegalArgumentException("Le fichier « " + chemin + " » est incorrect : aucun sommet STATION");
        }
        return domaine;
    }
}
