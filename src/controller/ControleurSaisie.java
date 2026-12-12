package controller;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.AlgorithmesGraphes;
import model.ChargeurDomaine;
import model.Criteres;
import model.Domaine;
import model.Gestionnaire;
import model.Intersection;
import model.Liaison;
import model.Trajet;
import model.Utilisateur;

/*
BESOIN:
- ChargeurDomaine : chargerDomaine(String) statique, lève IOException ou IllegalArgumentException
- Domaine : getIntersection(int), getLiaison(int), getLiaisons(), getStationBase(), sousGrapheSelonCriteres()
- Gestionnaire : ouvrirLiaison(), fermerLiaison() lèvent IllegalArgumentException si l'id est inconnu
- Utilisateur : constructeur (lève IllegalArgumentException si le niveau est inconnu)
- AlgorithmesGraphes : bfs(), rechercherTrajetMulticriteres(), rechercherParcoursGlisse()
 */

/**
 * Contrôleur de la saisie et des erreurs : lit les réponses de l'utilisateur, les valide,
 * redemande tant qu'elles sont incorrectes et transforme les exceptions du modèle en messages clairs.
 */
public class ControleurSaisie {
    private Scanner scanner;
    private AlgorithmesGraphes algorithmes = new AlgorithmesGraphes();
    private String derniereErreur = "";

    public ControleurSaisie(Scanner scanner) {
        this.scanner = scanner;
    }

    // --- Lecture sécurisée ---
    /** Lit une ligne non vide. */
    public String lireTexte(String message) {
        while (true) {
            String ligne = lireLigne(message);
            if (!ligne.isEmpty()) {
                return ligne;
            }
            afficherErreur("Saisie vide, veuillez recommencer");
        }
    }

    /** Lit une ligne, éventuellement vide. */
    public String lireLigne(String message) {
        System.out.print(message + " ");
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Fin de la saisie");
        }
        return scanner.nextLine().trim();
    }

    /** Lit un entier compris entre min et max (inclus). */
    public int lireEntier(String message, int min, int max) {
        while (true) {
            String texte = lireTexte(message);
            try {
                int valeur = Integer.parseInt(texte);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
                afficherErreur("La valeur doit être comprise entre " + min + " et " + max);
            } catch (NumberFormatException e) {
                afficherErreur("« " + texte + " » n'est pas un nombre entier");
            }
        }
    }

    /** Comme lireEntier, mais une saisie vide renvoie la valeur par défaut. */
    public int lireEntierOptionnel(String message, int min, int valeurParDefaut) {
        while (true) {
            String texte = lireLigne(message);
            if (texte.isEmpty()) {
                return valeurParDefaut;
            }
            try {
                int valeur = Integer.parseInt(texte);
                if (valeur >= min) {
                    return valeur;
                }
                afficherErreur("La valeur doit être au moins " + min);
            } catch (NumberFormatException e) {
                afficherErreur("« " + texte + " » n'est pas un nombre entier");
            }
        }
    }

    public boolean lireOuiNon(String message) {
        while (true) {
            String texte = lireTexte(message + " (o/n)").toLowerCase();
            if (texte.equals("o") || texte.equals("oui")) {
                return true;
            }
            if (texte.equals("n") || texte.equals("non")) {
                return false;
            }
            afficherErreur("Répondez par o ou n");
        }
    }

    /** Lit le nom et le niveau maximal (PV, PB, PR ou PN) d'un usager. */
    public Utilisateur lireUtilisateur() {
        String nom = lireTexte("Votre nom :");
        while (true) {
            String niveau = lireTexte("Votre niveau (PV, PB, PR ou PN) :").toUpperCase();
            try {
                return new Utilisateur(nom, niveau);
            } catch (IllegalArgumentException e) {
                afficherErreur(e.getMessage());
            }
        }
    }

    /** Lit l'identifiant d'une intersection (par exemple 5 ou I5) et redemande si elle n'existe pas dans le domaine. */
    public Intersection lireIntersection(Domaine domaine, String message) {
        while (true) {
            String texte = lireTexte(message);
            try {
                String chiffres = texte.toUpperCase().startsWith("I") ? texte.substring(1) : texte;
                Intersection i = domaine.getIntersection(Integer.parseInt(chiffres.trim()));
                if (i != null) {
                    return i;
                }
                afficherErreur("L'intersection « " + texte + " » n'existe pas dans le domaine " + domaine.getNom());
            } catch (NumberFormatException e) {
                afficherErreur("« " + texte + " » n'est pas un identifiant valide (exemple : I5)");
            }
        }
    }

    /**
     * Lit une liaison par son identifiant numérique ou par son nom.
     * Si plusieurs liaisons portent le même nom, la liste des identifiants est affichée.
     */
    public Liaison lireLiaison(Domaine domaine, String message) {
        while (true) {
            String texte = lireTexte(message);
            try {
                Liaison l = domaine.getLiaison(Integer.parseInt(texte));
                if (l != null) {
                    return l;
                }
                afficherErreur("Aucune liaison n'a l'identifiant " + texte + " dans le domaine " + domaine.getNom());
            } catch (NumberFormatException e) {
                List<Liaison> trouvees = chercherLiaisonsParNom(domaine, texte);
                if (trouvees.size() == 1) {
                    return trouvees.get(0);
                }
                if (trouvees.isEmpty()) {
                    afficherErreur("Aucune liaison ne s'appelle « " + texte + " »");
                } else {
                    afficherErreur("Plusieurs liaisons s'appellent « " + texte + " », saisissez l'identifiant parmi : "
                            + listerIdentifiants(trouvees));
                }
            }
        }
    }

    private List<Liaison> chercherLiaisonsParNom(Domaine domaine, String nom) {
        List<Liaison> trouvees = new ArrayList<>();
        for (Liaison l : domaine.getLiaisons()) {
            if (l.getNom() != null && l.getNom().equalsIgnoreCase(nom)) {
                trouvees.add(l);
            }
        }
        return trouvees;
    }

    private String listerIdentifiants(List<Liaison> liaisons) {
        StringBuilder sb = new StringBuilder();
        for (Liaison l : liaisons) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(l.getId()).append(" (").append(l.getDepart().getNom()).append(" -> ")
                    .append(l.getArrivee().getNom()).append(")");
        }
        return sb.toString();
    }

    // --- Chargement d'un domaine ---
    /** Charge un domaine depuis un fichier. Retourne null et affiche la cause si le chargement échoue. */
    public Domaine chargerDomaine(String chemin) {
        try {
            Domaine domaine = ChargeurDomaine.chargerDomaine(chemin);
            if (domaine.getIntersections().isEmpty()) {
                afficherErreur("Le fichier « " + chemin + " » est vide : aucune intersection trouvée");
                return null;
            }
            if (domaine.getStationBase() == null) {
                afficherErreur("Le fichier « " + chemin + " » est incorrect : aucun sommet STATION");
                return null;
            }
            return domaine;
        } catch (NoSuchFileException e) {
            afficherErreur("Domaine skiable inconnu : le fichier « " + chemin + " » est introuvable");
        } catch (IOException e) {
            afficherErreur("Impossible de lire le fichier « " + chemin + " » : " + e.getMessage());
        } catch (IllegalArgumentException e) {
            afficherErreur("Le fichier « " + chemin + " » est incorrect : " + e.getMessage());
        }
        return null;
    }

    // --- Définition des critères ---
    /**
     * Interroge l'utilisateur sur ses critères. S'il refuse, les critères par défaut sont conservés
     * (seul son niveau s'applique). Une durée, une longueur ou un nombre de descentes vide signifie « sans limite ».
     */
    public Criteres lireCriteres(Utilisateur utilisateur) {
        Criteres criteres = new Criteres(utilisateur);
        if (!lireOuiNon("Souhaitez-vous définir des critères de recherche ?")) {
            return criteres;
        }

        int pratique = lireEntier("Votre pratique : 1 = skieur, 2 = piéton", 1, 2);
        criteres.definirPratique(pratique == 1 ? Criteres.PRATIQUE_SKIEUR : Criteres.PRATIQUE_PIETON);

        lireExclusionsRemontees(criteres);

        while (true) {
            int min = lireEntierOptionnel("Durée minimale en minutes (Entrée = aucune)", 0, 0);
            int max = lireEntierOptionnel("Durée maximale en minutes (Entrée = illimitée)", 0, Criteres.PAS_DE_LIMITE);
            try {
                criteres.definirDuree(min, max);
                break;
            } catch (IllegalArgumentException e) {
                afficherErreur(e.getMessage());
            }
        }

        while (true) {
            int min = lireEntierOptionnel("Longueur minimale en mètres (Entrée = aucune)", 0, 0);
            int max = lireEntierOptionnel("Longueur maximale en mètres (Entrée = illimitée)", 0, Criteres.PAS_DE_LIMITE);
            try {
                criteres.definirLongueur(min, max);
                break;
            } catch (IllegalArgumentException e) {
                afficherErreur(e.getMessage());
            }
        }

        while (true) {
            int min = lireEntierOptionnel("Nombre minimal de descentes (Entrée = aucun)", 0, 0);
            int max = lireEntierOptionnel("Nombre maximal de descentes (Entrée = illimité)", 0, Criteres.PAS_DE_LIMITE);
            try {
                criteres.definirNbDescentes(min, max);
                break;
            } catch (IllegalArgumentException e) {
                afficherErreur(e.getMessage());
            }
        }

        int priorite = lireEntier("Que minimiser ? 1 = la durée, 2 = la longueur, 3 = un compromis", 1, 3);
        if (priorite == 1) {
            criteres.definirPoids(1, 0);
        } else if (priorite == 2) {
            criteres.definirPoids(0, 1);
        } else {
            criteres.definirPoids(1, 1);
        }
        return criteres;
    }

    // lit une liste de types à exclure séparés par des espaces ou des virgules, par exemple : TSK TS
    private void lireExclusionsRemontees(Criteres criteres) {
        while (true) {
            String texte = lireLigne("Types de remontées à éviter parmi " + Criteres.TYPES_REMONTEES
                    + " (Entrée = aucun) :");
            if (texte.isEmpty()) {
                return;
            }
            String[] types = texte.toUpperCase().split("[\\s,;]+");
            boolean valide = true;
            for (String type : types) {
                if (!Criteres.TYPES_REMONTEES.contains(type)) {
                    afficherErreur("Type de remontée inconnu : " + type);
                    valide = false;
                }
            }
            if (valide) {
                for (String type : types) {
                    criteres.exclureTypeRemontee(type);
                }
                return;
            }
        }
    }

    // --- Gestionnaire : ouverture et fermeture ---
    /** Ouvre ou ferme une liaison choisie par l'utilisateur. Retourne false si l'opération a échoué. */
    public boolean changerEtatLiaison(Gestionnaire gestionnaire, Domaine domaine, boolean ouvrir) {
        Liaison l = lireLiaison(domaine, ouvrir ? "Liaison à ouvrir (identifiant ou nom) :" : "Liaison à fermer (identifiant ou nom) :");
        try {
            if (ouvrir) {
                gestionnaire.ouvrirLiaison(domaine, l.getId());
            } else {
                gestionnaire.fermerLiaison(domaine, l.getId());
            }
            return true;
        } catch (IllegalArgumentException e) {
            afficherErreur(e.getMessage());
            return false;
        }
    }

    // --- Recherche d'itinéraire ---
    /**
     * Vérifie une recherche avant de la lancer. Retourne le message d'erreur correspondant,
     * ou une chaîne vide si la recherche peut avoir lieu.
     */
    public String diagnostiquerRecherche(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        if (domaine == null) {
            return "Aucun domaine skiable n'est chargé";
        }
        if (depart == null || domaine.getIntersection(depart.getId()) == null) {
            return "Le point de départ n'existe pas dans le domaine";
        }
        if (arrivee == null || domaine.getIntersection(arrivee.getId()) == null) {
            return "Le point d'arrivée n'existe pas dans le domaine";
        }
        if (depart.equals(arrivee)) {
            return "Le départ et l'arrivée sont identiques";
        }
        if (!algorithmes.bfs(domaine, depart).contains(arrivee)) {
            return "Aucun itinéraire : l'arrivée est inaccessible depuis le départ avec les pistes et remontées actuellement ouvertes";
        }
        Domaine selonCriteres = domaine.sousGrapheSelonCriteres(criteres);
        if (!algorithmes.bfs(selonCriteres, depart).contains(arrivee)) {
            return "Aucun itinéraire : l'arrivée est inaccessible avec vos critères, ils sont peut-être trop stricts";
        }
        return "";
    }

    /** Vrai si, avec ces critères, on ne peut plus rejoindre la station depuis cette intersection. */
    public boolean estPointDeBlocage(Domaine domaine, Intersection intersection, Criteres criteres) {
        Intersection station = domaine.getStationBase();
        if (station == null) {
            return false;
        }
        Domaine selonCriteres = domaine.sousGrapheSelonCriteres(criteres);
        return !algorithmes.bfs(selonCriteres, intersection).contains(station);
    }

    /** Lance la recherche multicritères en gérant les cas d'erreur. Retourne null s'il n'y a pas de résultat. */
    public Trajet rechercherItineraire(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        String probleme = diagnostiquerRecherche(domaine, depart, arrivee, criteres);
        if (!probleme.isEmpty()) {
            afficherErreur(probleme);
            return null;
        }

        Trajet trajet = algorithmes.rechercherTrajetMulticriteres(domaine, depart, arrivee, criteres);
        if (trajet.estVide()) {
            afficherErreur("Aucun itinéraire ne respecte tous vos critères (durée, longueur, descentes)");
            return null;
        }
        if (estPointDeBlocage(domaine, arrivee, criteres)) {
            afficher("Attention : une fois à l'arrivée, vous ne pourrez plus revenir à la station avec ces critères");
        }
        return trajet;
    }

    // --- Parcours de glisse ---
    /** Cherche les parcours qui reviennent au départ. Retourne une liste vide et signale l'absence de solution. */
    public List<Trajet> rechercherParcours(Domaine domaine, Intersection depart, Criteres criteres, int profondeurMax) {
        List<Trajet> parcours = new ArrayList<>();
        if (domaine == null || depart == null || domaine.getIntersection(depart.getId()) == null) {
            afficherErreur("Le point de départ n'existe pas dans le domaine");
            return parcours;
        }
        if (profondeurMax <= 0) {
            afficherErreur("La longueur maximale d'un parcours doit être positive");
            return parcours;
        }
        parcours = algorithmes.rechercherParcoursGlisse(domaine, depart, criteres, profondeurMax);
        if (parcours.isEmpty()) {
            afficherErreur("Aucun parcours ne respecte tous vos critères");
        }
        return parcours;
    }

    // --- Messages ---
    public void afficherErreur(String message) {
        derniereErreur = message;
        System.out.println("Erreur : " + message);
    }

    /** Dernier message d'erreur affiché (chaîne vide s'il n'y en a pas eu). */
    public String getDerniereErreur() {
        return derniereErreur;
    }

    public void afficher(String message) {
        System.out.println(message);
    }
}
