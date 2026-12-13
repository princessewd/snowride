package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.AlgorithmesGraphes;
import model.Criteres;
import model.Domaine;
import model.Intersection;
import model.Liaison;
import model.Trajet;
import model.Utilisateur;

public class ControleurSaisie {
    private Scanner scanner;
    private AlgorithmesGraphes algorithmes = new AlgorithmesGraphes();
    private Recherche recherche = new Recherche();

    public ControleurSaisie(Scanner scanner) {
        this.scanner = scanner;
    }

    // Lecture sécurisée
    public String lireTexte(String message) {
        while (true) {
            String ligne = lireLigne(message);
            if (!ligne.isEmpty()) {
                return ligne;
            }
            afficherErreur("Saisie vide, veuillez recommencer");
        }
    }

    public String lireLigne(String message) {
        System.out.print(message + " ");
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Fin de la saisie");
        }
        return scanner.nextLine().trim();
    }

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

    public Utilisateur lireUtilisateur() {
        if (lireEntier("Vous êtes : 1 = skieur, 2 = piéton", 1, 2) == 2) {
            return new Utilisateur(Utilisateur.PIETON);
        }
        while (true) {
            String niveau = lireTexte("Votre niveau (PV, PB, PR ou PN) :").toUpperCase();
            try {
                return new Utilisateur(niveau);
            } catch (IllegalArgumentException e) {
                afficherErreur(e.getMessage());
            }
        }
    }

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

    public Intersection lireIntersectionOptionnelle(Domaine domaine, String message, Intersection parDefaut) {
        while (true) {
            String texte = lireLigne(message);
            if (texte.isEmpty()) {
                return parDefaut;
            }
            Intersection i = trouverIntersection(domaine, texte);
            if (i != null) {
                return i;
            }
            afficherErreur("L'intersection « " + texte + " » n'existe pas dans le domaine " + domaine.getNom());
        }
    }

    public Intersection trouverIntersection(Domaine domaine, String texte) {
        String t = texte.trim().toUpperCase();
        String chiffres = t.startsWith("I") ? t.substring(1).trim() : t;
        if (!chiffres.matches("\\d+")) {
            return null;
        }
        try {
            return domaine.getIntersection(Integer.parseInt(chiffres));
        } catch (NumberFormatException e) {
            return null;   // nombre trop grand
        }
    }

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

    // Chargement d'un domaine
    public Domaine chargerDomaine(String chemin) {
        try {
            return FichiersDomaine.charger(chemin);
        } catch (IllegalArgumentException e) {
            afficherErreur(e.getMessage());
            return null;
        }
    }

    // Définition des critères
    public Criteres lireCriteres(Utilisateur utilisateur) {
        Criteres criteres = new Criteres(utilisateur);
        if (!lireOuiNon("Souhaitez-vous définir des critères de recherche ?")) {
            return criteres;
        }

        boolean pieton = utilisateur != null && utilisateur.estPieton();
        if (!pieton) {
            lireExclusionsRemontees(criteres);
        }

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

        while (!pieton) {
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

    // Remontées à éviter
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

    // Recherche d'itinéraire
    public boolean estPointDeBlocage(Domaine domaine, Intersection intersection, Criteres criteres) {
        return recherche.estPointDeBlocage(domaine, intersection, criteres);
    }

    public Trajet rechercherItineraire(Domaine domaine, Intersection depart, Intersection arrivee, Criteres criteres) {
        String probleme = recherche.diagnostiquer(domaine, depart, arrivee, criteres);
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

    // Messages
    public void afficherErreur(String message) {
        System.out.println("Erreur : " + message);
    }

    public void afficher(String message) {
        System.out.println(message);
    }
}
