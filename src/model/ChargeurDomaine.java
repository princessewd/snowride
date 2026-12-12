package model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* Charge un domaine depuis un fichier texte au format :

   #id;service                                   <- ligne de commentaire = noms des colonnes
   INTERSECTIONS;6                               <- section ; nombre de lignes attendues
   I1;STATION,RESTAURANT
   ...
   #nom;depart;arrivee;type;ouverte;etat;duree;longueur;attente;capacite;accessibilite
   REMONTEES;4
   ...
   #nom;depart;arrivee;niveau;ouverte;duree;longueur;qualiteNeige
   PISTES;7
   ...

 Les colonnes sont retrouvées par leur nom (ligne # qui précède la section), ce qui permet
 d'accepter des colonnes en plus ou dans un autre ordre selon les fichiers.
 Les intersections "I12" reçoivent l'identifiant 12. Les liaisons reçoivent un identifiant
 unique 1, 2, 3... dans l'ordre du fichier.
 */
public class ChargeurDomaine {

    private ChargeurDomaine() { }

    public static Domaine chargerDomaine(String cheminFichier) throws IOException {
        if (cheminFichier == null || cheminFichier.isBlank()) {
            throw new IllegalArgumentException("Le chemin du fichier est invalide.");
        }

        Path path = Path.of(cheminFichier);
        String nomFichier = path.getFileName().toString();
        String nomDomaine = nomFichier.contains(".") ? nomFichier.substring(0, nomFichier.lastIndexOf('.')) : nomFichier;
        Domaine domaine = new Domaine(nomDomaine, cheminFichier);

        String section = "";
        int attendues = 0;
        int lues = 0;
        Map<String, Integer> colonnes = new HashMap<>();
        Map<String, Integer> colonnesSection = new HashMap<>();
        int prochainIdLiaison = 1;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String ligne;
            int numeroLigne = 0;

            while ((ligne = reader.readLine()) != null) {
                numeroLigne++;
                String l = ligne.replace("﻿", "").trim();
                if (l.isEmpty()) continue;

                if (l.startsWith("#")) {
                    colonnes = lireEntete(l.substring(1));
                    continue;
                }

                String[] champs = l.split("\\s*;\\s*", -1);

                // Début d'une section : "INTERSECTIONS;6", "REMONTEES;4", "PISTES;7"
                String motCle = champs[0].toUpperCase();
                if (motCle.equals("INTERSECTIONS") || motCle.equals("REMONTEES") || motCle.equals("PISTES")) {
                    verifierNombre(section, attendues, lues);
                    section = motCle;
                    attendues = (champs.length > 1 && !champs[1].isEmpty()) ? Integer.parseInt(champs[1]) : -1;
                    lues = 0;
                    colonnesSection = colonnes;
                    continue;
                }

                try {
                    switch (section) {
                        case "INTERSECTIONS":
                            domaine.ajouterIntersection(creerIntersection(champs, numeroLigne));
                            break;
                        case "REMONTEES":
                        case "PISTES":
                            domaine.ajouterLiaison(creerLiaison(section, champs, colonnesSection, domaine,
                                    prochainIdLiaison++, numeroLigne));
                            break;
                        default:
                            throw new IllegalArgumentException("Ligne " + numeroLigne
                                    + " hors section (INTERSECTIONS, REMONTEES ou PISTES) : " + l);
                    }
                } catch (IllegalArgumentException e) {
                    throw ajouterNumeroLigne(e, numeroLigne);
                }
                lues++;
            }
        }
        verifierNombre(section, attendues, lues);
        return domaine;
    }

    // ajoute « Ligne N : » au message, sauf s'il indique déjà la ligne
    private static IllegalArgumentException ajouterNumeroLigne(IllegalArgumentException e, int numeroLigne) {
        String message = e.getMessage();
        if (message != null && message.toLowerCase().contains("ligne")) {
            return e;
        }
        return new IllegalArgumentException("Ligne " + numeroLigne + " : " + message);
    }

    private static Map<String, Integer> lireEntete(String entete) {
        Map<String, Integer> res = new HashMap<>();
        String[] noms = entete.split("\\s*;\\s*");
        for (int k = 0; k < noms.length; k++) res.put(noms[k].trim().toLowerCase(), k);
        return res;
    }

    private static void verifierNombre(String section, int attendues, int lues) {
        if (!section.isEmpty() && attendues >= 0 && attendues != lues) {
            throw new IllegalArgumentException("Section " + section + " : " + attendues
                    + " lignes annoncées mais " + lues + " lues");
        }
    }

    /** "I12" -> 12 */
    static int idIntersection(String code, int numLigne) {
        String chiffres = code.replaceAll("\\D", "");
        if (chiffres.isEmpty())
            throw new IllegalArgumentException("Identifiant d'intersection invalide ligne " + numLigne + " : " + code);
        return Integer.parseInt(chiffres);
    }

    private static Intersection creerIntersection(String[] champs, int numLigne) {
        // id ; services (séparés par des virgules, "AUCUN" s'il n'y en a pas)
        String code = champs[0];
        int id = idIntersection(code, numLigne);

        List<String> services = new ArrayList<>();
        for (int k = 1; k < champs.length; k++) {           // tolère des services répartis sur plusieurs colonnes
            for (String s : champs[k].split("\\s*,\\s*")) {
                if (!s.isBlank() && !s.equalsIgnoreCase("AUCUN")) services.add(s.trim());
            }
        }
        return new Intersection(id, code, 0, "", services);
    }

    private static Liaison creerLiaison(String section, String[] champs, Map<String, Integer> col,
                                        Domaine domaine, int id, int numLigne) {
        String nom = champ(champs, col, "nom", numLigne);
        String codeDepart = champ(champs, col, "depart", numLigne);
        String codeArrivee = champ(champs, col, "arrivee", numLigne);
        Intersection depart = domaine.getIntersection(idIntersection(codeDepart, numLigne));
        Intersection arrivee = domaine.getIntersection(idIntersection(codeArrivee, numLigne));
        if (depart == null || arrivee == null) {
            String codeManquant = depart == null ? codeDepart : codeArrivee;
            throw new IllegalArgumentException("Intersection introuvable : " + codeManquant
                    + " (ligne " + numLigne + ")");
        }
        boolean ouvert = Boolean.parseBoolean(champ(champs, col, "ouverte", numLigne));
        int duree = entier(champs, col, "duree", numLigne);
        int longueur = entier(champs, col, "longueur", numLigne);

        if (section.equals("PISTES")) {
            return new Piste(id, nom, duree, longueur, ouvert, depart, arrivee,
                    champ(champs, col, "niveau", numLigne).toUpperCase(),
                    champOptionnel(champs, col, "qualiteneige"));
        }
        return new Remontee(id, nom, duree, longueur, ouvert, depart, arrivee,
                champ(champs, col, "type", numLigne).toUpperCase(),
                champOptionnel(champs, col, "etat"),
                entierOptionnel(champs, col, "capacite"),
                entierOptionnel(champs, col, "attente"),
                champOptionnel(champs, col, "accessibilite"));
    }

    private static String champ(String[] champs, Map<String, Integer> col, String nom, int numLigne) {
        Integer k = col.get(nom.toLowerCase());
        if (k == null) throw new IllegalArgumentException("Colonne '" + nom + "' absente de l'en-tête (ligne " + numLigne + ")");
        if (k >= champs.length || champs[k].isEmpty())
            throw new IllegalArgumentException("Champ '" + nom + "' manquant ligne " + numLigne);
        return champs[k];
    }

    private static String champOptionnel(String[] champs, Map<String, Integer> col, String nom) {
        Integer k = col.get(nom.toLowerCase());
        return (k == null || k >= champs.length) ? "" : champs[k];
    }

    private static int entier(String[] champs, Map<String, Integer> col, String nom, int numLigne) {
        String v = champ(champs, col, nom, numLigne);
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Champ '" + nom + "' non numérique ligne " + numLigne + " : " + v);
        }
    }

    private static int entierOptionnel(String[] champs, Map<String, Integer> col, String nom) {
        String v = champOptionnel(champs, col, nom);
        return v.isEmpty() ? 0 : Integer.parseInt(v);
    }
}
