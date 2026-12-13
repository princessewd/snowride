package view;

import java.util.Collection;
import java.util.Map;
import model.AnalyseCapacite;
import model.FordFulkerson;
import model.Intersection;
import model.Liaison;
import model.Piste;
import model.Remontee;
import model.Trajet;

public final class Format {

    private Format() { }

    public static String decrire(Liaison l) {
        StringBuilder sb = new StringBuilder();
        if (l instanceof Remontee) {
            Remontee r = (Remontee) l;
            sb.append("Remontée ").append(r.getNom()).append(" [").append(r.getType()).append("]");
        } else if (l instanceof Piste && !((Piste) l).estDescente()) {
            sb.append("Chemin piéton ").append(l.getNom());
        } else if (l instanceof Piste) {
            Piste p = (Piste) l;
            sb.append("Piste ").append(p.getNom()).append(" [").append(libelleNiveau(p.getNiveau())).append("]");
        } else {
            sb.append(l.getNom());
        }
        sb.append(" ").append(l.getDepart().getNom()).append(" -> ").append(l.getArrivee().getNom());
        sb.append(" (").append(l.getDuree()).append(" min");
        if (l instanceof Remontee && ((Remontee) l).getDureeAttente() > 0) {
            sb.append(" dont ").append(((Remontee) l).getDureeAttente()).append(" min d'attente");
        }
        sb.append(", ").append(l.getLongueur()).append(" m)");
        return sb.toString();
    }

    public static String libelleNiveau(String niveau) {
        if (niveau == null) return "?";
        switch (niveau) {
            case "PV": return "verte";
            case "PB": return "bleue";
            case "PR": return "rouge";
            case "PN": return "noire";
            case "PIETON": return "piéton";
            default: return niveau.toLowerCase();
        }
    }

    public static String etapes(Trajet trajet) {
        StringBuilder sb = new StringBuilder();
        int n = 1;
        for (Liaison l : trajet.getEtapes()) {
            String verbe = (l instanceof Remontee) ? "Prendre la "
                    : ((Piste) l).estDescente() ? "Descendre la " : "Suivre le ";
            String description = decrire(l);
            sb.append(n).append(". ").append(verbe).append(Character.toLowerCase(description.charAt(0)))
                    .append(description.substring(1)).append("\n");
            n++;
        }
        sb.append("Total : ").append(resume(trajet));
        return sb.toString();
    }

    public static String resume(Trajet trajet) {
        return trajet.getDureeTotale() + " min, " + trajet.getLongueurTotale() + " m, "
                + trajet.getNbDescentes() + " descente(s)";
    }

    public static String cheminCourt(Trajet trajet) {
        StringBuilder sb = new StringBuilder(trajet.getDepart().getNom());
        for (Liaison l : trajet.getEtapes()) {
            sb.append(" -").append(l.getNom()).append("-> ").append(l.getArrivee().getNom());
        }
        return sb.toString();
    }

    public static String noms(Collection<Intersection> intersections) {
        if (intersections.isEmpty()) return "aucune";
        StringBuilder sb = new StringBuilder();
        for (Intersection i : intersections) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(i.getNom());
        }
        return sb.toString();
    }

    public static String nomsLiaisons(Iterable<? extends Liaison> liaisons) {
        StringBuilder sb = new StringBuilder();
        for (Liaison l : liaisons) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(l.getNom());
        }
        return sb.length() == 0 ? "aucune" : sb.toString();
    }

    public static String rapportCapacite(AnalyseCapacite analyse, Intersection source, Intersection puits) {
        StringBuilder sb = new StringBuilder();
        String trajet = source.getNom() + " -> " + puits.getNom();
        if (analyse.estIllimite()) {
            return "Débit illimité de " + trajet + " : on peut y aller uniquement par des pistes,\n"
                    + "aucune remontée ne limite le passage.";
        }
        int flot = analyse.getFlotMax();
        sb.append("Débit maximal de ").append(trajet).append(" : ").append(flot).append(" skieurs/h\n");
        if (flot > 0) {
            sb.append("\nRemontées utilisées :\n");
            for (Map.Entry<Remontee, Integer> e : analyse.getFlotsUtilises().entrySet()) {
                int capacite = e.getKey().fluxMaximal();
                sb.append("  ").append(e.getKey().getNom()).append(" : ").append(e.getValue()).append(" / ")
                        .append(capacite).append(" skieurs/h (").append(100 * e.getValue() / capacite).append(" %)")
                        .append(e.getValue() == capacite ? "  SATURÉE" : "").append("\n");
            }
        } else {
            sb.append("Aucun skieur ne peut aller de ").append(trajet).append(" avec les remontées ouvertes.\n");
        }

        sb.append("\nSuggestions :\n");
        boolean suggestion = false;
        if (!analyse.getGoulots().isEmpty()) {
            sb.append("Goulots d'étranglement (ce sont eux qui limitent le débit) : ")
                    .append(Format.nomsLiaisons(analyse.getGoulots())).append("\n");
            if (analyse.getMeilleurDoublement() != null) {
                sb.append("- Doubler la remontée ").append(analyse.getMeilleurDoublement().getNom())
                        .append(" ferait passer le débit de ").append(flot).append(" à ")
                        .append(flot + analyse.getGainDoublement()).append(" skieurs/h (+")
                        .append(analyse.getGainDoublement()).append(").\n");
            } else {
                sb.append("- Doubler une seule de ces remontées ne suffit pas : il faut augmenter leur capacité ensemble.\n");
            }
            suggestion = true;
        }
        for (Map.Entry<Remontee, Integer> e : analyse.getReouvertures().entrySet()) {
            boolean illimite = e.getValue() >= FordFulkerson.CAPACITE_ILLIMITEE;
            sb.append("- Rouvrir la remontée ").append(e.getKey().getNom()).append(" ferait passer le débit à ")
                    .append(illimite ? "un débit illimité" : e.getValue() + " skieurs/h (+" + (e.getValue() - flot) + ")")
                    .append(".\n");
            suggestion = true;
        }
        if (!suggestion) {
            sb.append("Aucune amélioration simple trouvée pour ce trajet.\n");
        }
        return sb.toString().trim();
    }
}
