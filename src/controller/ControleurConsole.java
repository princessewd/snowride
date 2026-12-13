package controller;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.Accessibilite;
import model.AnalyseCapacite;
import model.Criteres;
import model.Domaine;
import model.EtudeFermeture;
import model.Gestionnaire;
import model.Intersection;
import model.Liaison;
import model.Piste;
import model.Remontee;
import model.Trajet;
import model.Utilisateur;
import view.Format;
import view.VueConsole;

public class ControleurConsole {
    private static final int PROFONDEUR_CIRCUIT_DEFAUT = 6;
    private static final int PROFONDEUR_CIRCUIT_MAX = 10;
    private static final int NB_CIRCUITS_AFFICHES = 10;
    private static final int SEUIL_ATTENTE_DEFAUT = 5;

    private final ControleurSaisie saisie;
    private final VueConsole vue;
    private final Recherche recherche = new Recherche();
    private final Gestionnaire gestionnaire = new Gestionnaire("admin");
    private Domaine domaine;

    public ControleurConsole(ControleurSaisie saisie, VueConsole vue) {
        this.saisie = saisie;
        this.vue = vue;
    }

    public void lancer() {
        vue.afficherBanniere();
        if (!choisirDomaine()) {
            vue.afficher("Au revoir !");
            return;
        }
        while (true) {
            vue.afficherMenu("Profil (domaine " + domaine.getNom() + ")", "Quitter",
                    "Administrateur", "Utilisateur", "Changer de domaine skiable");
            int choix = saisie.lireEntier("Votre choix :", 0, 3);
            if (choix == 0) {
                vue.afficher("Au revoir !");
                return;
            }
            if (choix == 1) menuAdministrateur();
            else if (choix == 2) menuUtilisateur();
            else choisirDomaine();
        }
    }

    // Choix du domaine

    private boolean choisirDomaine() {
        while (true) {
            String[] domaines = FichiersDomaine.DOMAINES;
            String[] options = new String[domaines.length + 1];
            System.arraycopy(domaines, 0, options, 0, domaines.length);
            options[domaines.length] = "Autre fichier";
            vue.afficherMenu("Choix du domaine skiable", domaine == null ? "Quitter" : "Retour", options);
            int choix = saisie.lireEntier("Votre choix :", 0, options.length);
            if (choix == 0) {
                return domaine != null;
            }
            String chemin = (choix <= domaines.length)
                    ? FichiersDomaine.chemin(domaines[choix - 1])
                    : saisie.lireTexte("Chemin du fichier :");
            Domaine charge = saisie.chargerDomaine(chemin);
            if (charge != null) {
                domaine = charge;
                vue.afficher("Domaine " + domaine.getNom() + " chargé : " + domaine.getIntersections().size()
                        + " intersections, " + domaine.getLiaisons().size() + " pistes et remontées.");
                return true;
            }
        }
    }

    // Administrateur

    private void menuAdministrateur() {
        while (true) {
            vue.afficherMenu("Administrateur", "Retour",
                    "Ouvrir une remontée", "Fermer une remontée",
                    "Ouvrir une piste", "Fermer une piste",
                    "Analyse de la station", "État des pistes et remontées");
            int choix = saisie.lireEntier("Votre choix :", 0, 6);
            switch (choix) {
                case 0: return;
                case 1: ouvrir(remontees(false), "remontée"); break;
                case 2: fermer(remontees(true), "remontée"); break;
                case 3: ouvrir(pistes(false), "piste"); break;
                case 4: fermer(pistes(true), "piste"); break;
                case 5: menuAnalyse(); break;
                default: afficherEtatComplet(); break;
            }
        }
    }

    private void ouvrir(List<? extends Liaison> fermees, String type) {
        vue.afficherTitre("Ouvrir une " + type);
        if (fermees.isEmpty()) {
            vue.afficher("Toutes les " + type + "s sont déjà ouvertes.");
            return;
        }
        Liaison l = choisirDansListe(fermees, type + " à ouvrir");
        if (l == null) return;
        gestionnaire.ouvrirLiaison(domaine, l.getId());
        vue.afficher("La " + type + " " + l.getNom() + " est maintenant ouverte.");
    }

    private void fermer(List<? extends Liaison> ouvertes, String type) {
        vue.afficherTitre("Fermer une " + type);
        if (ouvertes.isEmpty()) {
            vue.afficher("Toutes les " + type + "s sont déjà fermées.");
            return;
        }
        Liaison l = choisirDansListe(ouvertes, type + " à fermer");
        if (l == null) return;

        EtudeFermeture etude = gestionnaire.etudierFermeture(domaine, List.of(l));
        vue.afficherEtudeFermeture(etude);
        if (etude.estCritique() && !saisie.lireOuiNon("Confirmer malgré tout la fermeture ?")) {
            vue.afficher("Fermeture annulée.");
            return;
        }
        gestionnaire.fermerLiaison(domaine, l.getId());
        vue.afficher("La " + type + " " + l.getNom() + " est maintenant fermée.");
    }

    private Liaison choisirDansListe(List<? extends Liaison> liaisons, String quoi) {
        vue.afficherListeNumerotee(liaisons);
        vue.afficher("  [0] Retour");
        int choix = saisie.lireEntier("Numéro de la " + quoi + " :", 0, liaisons.size());
        return choix == 0 ? null : liaisons.get(choix - 1);
    }

    private List<Remontee> remontees(boolean ouvertes) {
        List<Remontee> res = new ArrayList<>();
        for (Liaison l : domaine.getLiaisons())
            if (l instanceof Remontee && l.estOuvert() == ouvertes) res.add((Remontee) l);
        return res;
    }

    private List<Piste> pistes(boolean ouvertes) {
        List<Piste> res = new ArrayList<>();
        for (Liaison l : domaine.getLiaisons())
            if (l instanceof Piste && l.estOuvert() == ouvertes) res.add((Piste) l);
        return res;
    }

    private void afficherEtatComplet() {
        List<Liaison> remontees = new ArrayList<>();
        List<Liaison> pistes = new ArrayList<>();
        for (Liaison l : domaine.getLiaisons()) {
            if (l instanceof Remontee) remontees.add(l);
            else pistes.add(l);
        }
        vue.afficherEtat("Remontées", remontees);
        vue.afficherEtat("Pistes", pistes);
    }

    // Analyse de la station

    private void menuAnalyse() {
        while (true) {
            vue.afficherMenu("Analyse de la station", "Retour",
                    "Capacité entre deux points et suggestions (Ford-Fulkerson)",
                    "Simuler la fermeture de pistes ou remontées (sans les fermer)",
                    "Remontées à améliorer (temps d'attente)",
                    "Accessibilité du domaine depuis la station");
            int choix = saisie.lireEntier("Votre choix :", 0, 4);
            switch (choix) {
                case 0: return;
                case 1: analyserCapacite(); break;
                case 2: simulerFermeture(); break;
                case 3: analyserAttente(); break;
                default: analyserAccessibilite(); break;
            }
        }
    }

    private void analyserCapacite() {
        vue.afficherTitre("Capacité (skieurs par heure)");
        Intersection station = domaine.getStationBase();
        Intersection source = saisie.lireIntersectionOptionnelle(domaine,
                "Point de départ des skieurs (Entrée = station " + station.getNom() + ") :", station);
        Intersection puits = saisie.lireIntersection(domaine, "Point d'arrivée (ex : un sommet) :");
        if (source.equals(puits)) {
            saisie.afficherErreur("Le départ et l'arrivée sont identiques");
            return;
        }
        AnalyseCapacite analyse = new AnalyseCapacite(domaine, source, puits);
        for (String ligne : Format.rapportCapacite(analyse, source, puits).split("\n")) {
            vue.afficher(ligne);
        }
    }

    private void simulerFermeture() {
        vue.afficherTitre("Simulation de fermeture");
        Set<Liaison> choisies = new LinkedHashSet<>();
        do {
            Liaison l = saisie.lireLiaison(domaine, "Piste ou remontée à fermer (identifiant ou nom) :");
            if (!l.estOuvert()) {
                saisie.afficherErreur(l.getNom() + " est déjà fermée");
            } else {
                choisies.add(l);
            }
        } while (saisie.lireOuiNon("Ajouter une autre piste ou remontée ?"));

        if (choisies.isEmpty()) {
            vue.afficher("Aucune liaison ouverte choisie, rien à simuler.");
            return;
        }
        vue.afficher("Liaisons simulées fermées : " + Format.nomsLiaisons(choisies));
        EtudeFermeture etude = gestionnaire.etudierFermeture(domaine, new ArrayList<>(choisies));
        vue.afficherEtudeFermeture(etude);
        vue.afficher("(Simulation seulement : rien n'a été fermé.)");
    }

    private void analyserAttente() {
        vue.afficherTitre("Remontées à améliorer");
        int seuil = saisie.lireEntierOptionnel("Attente maximale acceptable en minutes (Entrée = "
                + SEUIL_ATTENTE_DEFAUT + ") :", 0, SEUIL_ATTENTE_DEFAUT);
        boolean trouve = false;
        for (Remontee r : remontees(true)) {
            if (r.aAmeliorer(seuil)) {
                vue.afficher("  " + r.getNom() + " [" + r.getType() + "] : " + r.getDureeAttente()
                        + " min d'attente, capacité " + r.getCapacite() + " skieurs/h, état " + r.getEtat());
                trouve = true;
            }
        }
        if (!trouve) {
            vue.afficher("Aucune remontée ouverte n'a plus de " + seuil + " min d'attente.");
        } else {
            vue.afficher("Suggestion : augmenter la capacité de ces remontées ou les doubler"
                    + " (voir l'analyse de capacité).");
        }
    }

    private void analyserAccessibilite() {
        vue.afficherTitre("Accessibilité depuis la station " + domaine.getStationBase().getNom());
        Accessibilite acces = new Accessibilite(domaine);
        vue.afficher("Intersections inaccessibles depuis la station : " + Format.noms(acces.getInaccessibles()));
        vue.afficher("Intersections d'où l'on ne peut pas rentrer   : " + Format.noms(acces.getSansRetour()));
        if (acces.toutEstAccessible()) {
            vue.afficher("=> Tout le domaine est accessible et chacun peut rentrer à la station.");
        }
    }

    // Utilisateur

    private void menuUtilisateur() {
        vue.afficherTitre("Votre profil");
        Utilisateur utilisateur = saisie.lireUtilisateur();

        // Piéton : directement la recherche de chemin
        if (utilisateur.estPieton()) {
            do {
                trouverChemin(utilisateur);
            } while (saisie.lireOuiNon("Chercher un autre chemin ?"));
            return;
        }

        while (true) {
            vue.afficherMenu("Skieur (pistes "
                            + Format.libelleNiveau(utilisateur.getNiveau()) + "s au maximum)", "Retour",
                    "Trouver mon chemin", "Définir un circuit de glisse",
                    "Voir les pistes et remontées ouvertes");
            int choix = saisie.lireEntier("Votre choix :", 0, 3);
            switch (choix) {
                case 0: return;
                case 1: trouverChemin(utilisateur); break;
                case 2: definirCircuit(utilisateur); break;
                default:
                    vue.afficherEtat("Remontées ouvertes", domaine.getRemonteesOuvertes());
                    vue.afficherEtat("Pistes ouvertes", domaine.getPistesOuvertes());
                    break;
            }
        }
    }

    private void trouverChemin(Utilisateur utilisateur) {
        vue.afficherTitre("Trouver mon chemin");
        Intersection depart = saisie.lireIntersection(domaine, "Où êtes-vous ? (ex : I1) :");
        List<String> services = recherche.servicesDuDomaine(domaine);

        // Destination : intersection ou service
        Intersection arrivee = null;
        String service = null;
        while (arrivee == null && service == null) {
            String texte = saisie.lireTexte("Votre destination (ex : I5, ou un service parmi " + services + ") :");
            arrivee = saisie.trouverIntersection(domaine, texte);
            if (arrivee == null) {
                if (services.contains(texte.toUpperCase())) {
                    service = texte.toUpperCase();
                } else {
                    saisie.afficherErreur("Destination invalide : « " + texte
                            + " » n'est ni une intersection ni un service du domaine " + domaine.getNom());
                }
            } else if (arrivee.equals(depart)) {
                saisie.afficherErreur("Destination invalide : vous êtes déjà en " + depart.getNom());
                arrivee = null;
            }
        }

        Criteres criteres = saisie.lireCriteres(utilisateur);

        if (service != null) {
            if (depart.possedeService(service)) {
                vue.afficher("Il y a déjà le service " + service + " ici, en " + depart.getNom() + ".");
                return;
            }
            arrivee = recherche.servicePlusProche(domaine, depart, service, criteres);
            if (arrivee == null) {
                saisie.afficherErreur("Aucun service " + service + " n'est accessible depuis "
                        + depart.getNom() + " avec vos critères");
                return;
            }
            vue.afficher("Le service " + service + " le plus proche est en " + arrivee.getNom() + ".");
        }

        Trajet trajet = saisie.rechercherItineraire(domaine, depart, arrivee, criteres);
        if (trajet != null) {
            vue.afficherTrajet("Votre chemin :", trajet);
        }
    }

    private void definirCircuit(Utilisateur utilisateur) {
        vue.afficherTitre("Circuit de glisse (boucle qui revient au point de départ)");
        Intersection station = domaine.getStationBase();
        Intersection depart = saisie.lireIntersectionOptionnelle(domaine,
                "Point de départ (Entrée = station " + station.getNom() + ") :", station);
        Criteres criteres = saisie.lireCriteres(utilisateur);
        int profondeur = saisie.lireEntier("Nombre maximal de pistes et remontées dans le circuit (1 à "
                + PROFONDEUR_CIRCUIT_MAX + ", conseillé " + PROFONDEUR_CIRCUIT_DEFAUT + ") :", 1, PROFONDEUR_CIRCUIT_MAX);

        List<Trajet> circuits = recherche.circuits(domaine, depart, criteres, profondeur);
        if (circuits.isEmpty()) {
            saisie.afficherErreur("Aucun parcours ne respecte tous vos critères");
            return;
        }
        int nb = Math.min(NB_CIRCUITS_AFFICHES, circuits.size());
        vue.afficher(circuits.size() + " circuit(s) trouvé(s)" + (circuits.size() > nb ? ", voici les " + nb + " meilleurs" : "") + " :");
        for (int i = 0; i < nb; i++) {
            Trajet t = circuits.get(i);
            vue.afficher("  [" + (i + 1) + "] " + Format.cheminCourt(t) + "  (" + Format.resume(t) + ")");
        }
        int choix = saisie.lireEntier("Numéro du circuit à détailler (0 = aucun) :", 0, nb);
        if (choix > 0) {
            vue.afficherTrajet("Votre circuit :", circuits.get(choix - 1));
        }
    }
}
