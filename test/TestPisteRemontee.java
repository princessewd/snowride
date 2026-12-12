import model.ChargeurDomaine;
import model.Domaine;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestPisteRemontee {

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("snowride-test-");
        int echecs = 0;

        try {
            echecs += executer("Chargement domaine valide", () -> {
                String contenu = """
                        #id;service
                        INTERSECTIONS;3
                        I1;STATION,POSTE_SECOURS
                        I2;AUCUN
                        I3;RESTAURANT

                        #nom;depart;arrivee;type;ouverte;etat;duree;longueur;attente;capacite;accessibilite
                        REMONTEES;1
                        R1;I1;I2;TC;true;BON;6;1400;2;2400;SKIEUR,PIETON

                        #id;nom;depart;arrivee;niveau;ouverte;duree;longueur;qualiteNeige;accessibilite
                        PISTES;1
                        P1;Bleue1;I2;I3;PB;true;5;1200;DAMEE;SKIEUR
                        """;
                Domaine domaine = ChargeurDomaine.chargerDomaine(
                        ecrireFichier(tempDir, "domaine_valide.txt", contenu).toString());
                verifier(domaine != null, "Le domaine doit être chargé");
                verifier(domaine.getIntersection(1) != null, "I1 doit exister");
                verifier(domaine.getIntersection(2) != null, "I2 doit exister");
                verifier(domaine.getIntersection(3) != null, "I3 doit exister");
            });

            echecs += executer("Rejet intersection non déclarée", () -> {
                String contenu = """
                        #id;service
                        INTERSECTIONS;2
                        I1;STATION
                        I2;AUCUN

                        #nom;depart;arrivee;type;ouverte;etat;duree;longueur;attente;capacite;accessibilite
                        REMONTEES;0

                        #id;nom;depart;arrivee;niveau;ouverte;duree;longueur;qualiteNeige;accessibilite
                        PISTES;1
                        P1;Fautive;I1;I99;PB;true;5;1000;DAMEE;SKIEUR
                        """;
                Path fichier = ecrireFichier(tempDir, "reference_invalide.txt", contenu);
                verifierExceptionIlegale(
                        fichier,
                        "I99",
                        "Le message doit mentionner l'identifiant I99");
            });

            echecs += executer("Rejet identifiant en double", () -> {
                String contenu = """
                        #id;service
                        INTERSECTIONS;2
                        I1;STATION
                        I1;RESTAURANT
                        """;
                Path fichier = ecrireFichier(tempDir, "doublon_id.txt", contenu);
                verifierExceptionIlegale(
                        fichier,
                        "I1",
                        "Le message doit mentionner l'identifiant I1");
            });

            echecs += executer("Rejet fichier inexistant", () -> {
                Path fichier = tempDir.resolve("fichier_absent.txt");
                boolean erreurIOException = false;
                try {
                    ChargeurDomaine.chargerDomaine(fichier.toString());
                } catch (IOException e) {
                    erreurIOException = true;
                }
                verifier(erreurIOException, "Une IOException doit être levée pour un fichier absent");
            });

            echecs += executer("Structure incohérente", () -> {
                String contenu = """
                        #id;service
                        INTERSECTIONS;3
                        I1;STATION
                        I2;AUCUN
                        I3;AUCUN

                        #nom;depart;arrivee;type;ouverte;etat;duree;longueur;attente;capacite;accessibilite
                        REMONTEES;1
                        R1;I1;I2;TS;true;BON;5;1000;1;1800;SKIEUR

                        #id;nom;depart;arrivee;niveau;ouverte;duree;longueur;qualiteNeige;accessibilite
                        PISTES;0
                        """;
                Path fichier = ecrireFichier(tempDir, "structure_incoherente.txt", contenu);
                Domaine domaine = ChargeurDomaine.chargerDomaine(fichier.toString());
                verifier(domaine != null, "Une structure incohérente doit produire un domaine chargeable");
            });
        } finally {
            try {
                Files.walk(tempDir)
                        .sorted((a, b) -> b.compareTo(a))
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException ignored) {
                            }
                        });
            } catch (IOException ignored) {
            }
        }

        if (echecs > 0) {
            throw new AssertionError(echecs + " test(s) de chargement ont échoué");
        }
        System.out.println("Tous les tests de chargement du domaine ont réussi.");
    }

    private interface TestAction {
        void executer() throws Exception;
    }

    private static int executer(String nom, TestAction action) {
        try {
            action.executer();
            System.out.println("[OK] " + nom);
            return 0;
        } catch (Throwable e) {
            System.out.println("[ECHEC] " + nom + " : " + e.getMessage());
            return 1;
        }
    }

    private static Path ecrireFichier(Path dossier, String nom, String contenu) throws IOException {
        Path fichier = dossier.resolve(nom);
        Files.writeString(fichier, contenu, StandardCharsets.UTF_8);
        return fichier;
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void verifierExceptionIlegale(Path fichier, String texteAttendu, String message)
            throws IOException {
        try {
            ChargeurDomaine.chargerDomaine(fichier.toString());
            throw new AssertionError(message);
        } catch (IllegalArgumentException e) {
            verifier(e.getMessage() != null && e.getMessage().contains(texteAttendu), message);
        }
    }
}
