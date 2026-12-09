import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public static Domaine chargerDomaine(String cheminFichier) throws IOException {
    if (cheminFichier == null || cheminFichier.isBlank()) {
        throw new IllegalArgumentException("Le chemin du fichier est invalide.");
    }

    Domaine domaine = new Domaine();
    String section = "";

    Path path = Path.of(cheminFichier);
    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
        String ligne;
        int numeroLigne = 0;

        while ((ligne = reader.readLine()) != null) {
            numeroLigne++;
            String ligneNettoyee = ligne.trim();

            if (ligneNettoyee.isEmpty() || ligneNettoyee.startsWith("#")) {
                continue;
            }

            if (ligneNettoyee.equalsIgnoreCase("[INTERSECTIONS]")) {
                section = "INTERSECTIONS";
                continue;
            }

            if (ligneNettoyee.equalsIgnoreCase("[LIAISONS]")) {
                section = "LIAISONS";
                continue;
            }

            String[] parties = ligneNettoyee.split("\\s*;\\s*", -1);

            if ("INTERSECTIONS".equals(section)) {
                Intersection intersection = parserIntersection(parties, numeroLigne);
                domaine.ajouterIntersection(intersection);
            } else if ("LIAISONS".equals(section)) {
                Liaison liaison = parserLiaison(parties, domaine, numeroLigne);
                domaine.ajouterLiaison(liaison);
            } else {
                throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " hors section ([INTERSECTIONS] ou [LIAISONS]) : " + ligneNettoyee
                );
            }
        }
    }

    return domaine;
}


    private static Intersection creerIntersection(String[] champs, int numLigne) {
        // Exemple attendu : id ; nom ; altitude ; zone ; services (séparés par virgule)
        if (champs.length < 4) {
            throw new IllegalArgumentException("Intersection invalide ligne " + numLigne);
        }

        int id = Integer.parseInt(champs[0]);
        String nom = champs[1];
        int altitude = Integer.parseInt(champs[2]);
        String zone = champs[3];

        List<String> services = new ArrayList<>();
        if (champs.length >= 5 && !champs[4].isBlank()) {
            for (String s : champs[4].split("\\s*,\\s*")) {
                if (!s.isBlank()) {
                    services.add(s);
                }
            }
        }

        return new Intersection(id, nom, altitude, zone, services);
    }

    private static Liaison creerLiaison(String[] champs, Domaine domaine, int numLigne) {
        // Exemple attendu : CATEGORIE ; id ; nom ; duree ; longueur ; ouvert ; idDepart ; idArrivee ; ...
        if (champs.length < 8) {
            throw new IllegalArgumentException("Liaison invalide ligne " + numLigne);
        }

        String typeObjet = champs[0].toUpperCase();
        int id = Integer.parseInt(champs[1]);
        String nom = champs[2];
        int duree = Integer.parseInt(champs[3]);
        int longueur = Integer.parseInt(champs[4]);
        boolean ouvert = Boolean.parseBoolean(champs[5]);

        int idDepart = Integer.parseInt(champs[6]);
        int idArrivee = Integer.parseInt(champs[7]);

        Intersection depart = domaine.getIntersection(idDepart);
        Intersection arrivee = domaine.getIntersection(idArrivee);

        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("Sommet introuvable ligne " + numLigne);
        }

        rswitch (typeObjet) {
          case "PISTE":
            String niveau = (champs.length > 8) ? champs[8] : "";
            String qualiteNeige = (champs.length > 9) ? champs[9] : "";
            return new Piste(id, nom, duree, longueur, ouvert, depart, arrivee, niveau, qualiteNeige);

          case "REMONTEE":
            String type = (champs.length > 8) ? champs[8] : "";
            String etat = (champs.length > 9) ? champs[9] : "";
            int capacite = (champs.length > 10) ? Integer.parseInt(champs[10]) : 0;
            int dureeAttente = (champs.length > 11) ? Integer.parseInt(champs[11]) : 0;
            String accessibilite = (champs.length > 12) ? champs[12] : "";
            return new Remontee(id, nom, duree, longueur, ouvert, depart, arrivee, type, etat, capacite, dureeAttente, accessibilite);

          default:
            throw new IllegalArgumentException("Type de liaison inconnu ligne " + numLigne + " : " + typeObjet);
        }
    }
}
