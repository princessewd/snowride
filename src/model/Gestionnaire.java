package model;
import java.util.List;
/* administrateur du domaine : ouvre ou ferme des liaisons en mémoire et lance les
 études de fermeture
 */
/*BESOIN:
- Liaison : setOuvert(boolean) (une ligne à décommenter dans ouvrirLiaison et fermerLiaison)
- Controller : doit attraper les IllegalArgumentException (id inconnu) et redemander la saisie
- EtudeFermeture : doit être terminée (voir ses propres manques)
 */

public class Gestionnaire {
    private String identifiant;

    public Gestionnaire(String identifiant) { this.identifiant = identifiant; }

    public void ouvrirLiaison(Domaine domaine, int idLiaison) {
        Liaison l = trouver(domaine, idLiaison);
        l.setOuvert(true);
    }

    public void fermerLiaison(Domaine domaine, int idLiaison) {
        Liaison l = trouver(domaine, idLiaison);
        l.setOuvert(false);
    }

    public EtudeFermeture etudierFermeture(Domaine domaine, List<Liaison> liaisonsFermees) {
        EtudeFermeture etude = new EtudeFermeture(liaisonsFermees);
        etude.calculer(domaine);
        return etude;
    }

    private Liaison trouver(Domaine domaine, int idLiaison) {
        Liaison l = domaine.getLiaison(idLiaison);
        if (l == null) throw new IllegalArgumentException("Liaison inexistante : " + idLiaison);
        return l;
    }

    public String getIdentifiant() { return identifiant; }
}