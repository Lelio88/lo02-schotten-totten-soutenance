package schottentotten.modele.cartes;

import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Carte Tactique de mode de combat (Colin-Maillard, Combat de Boue) : elle se pose à côté d'une
 * borne et change la façon dont cette borne se joue.
 *
 * <p>Choix non évident : les deux modes sont décrits par leurs effets (capacité d'un côté, prise
 * en compte des combinaisons) plutôt que reconnus par leur nom, ce qui évite les comparaisons de
 * chaînes. Invariant : une borne n'a qu'un seul mode de combat.</p>
 *
 * <p>Exemple : {@code borne.setModeCombat(ModeCombat.combatDeBoue())} fait passer chaque côté à
 * quatre cartes.</p>
 */
public class ModeCombat extends CarteTactique {

    /** Capacité d'un côté de borne sous Combat de Boue. */
    public static final int CAPACITE_COMBAT_DE_BOUE = 4;

    /** Nombre de cartes que chaque joueur pose de son côté de la borne. */
    private final int capacite;

    /** Vrai si seule la somme des forces compte, sans combinaison. */
    private final boolean sansCombinaison;

    /**
     * Crée un mode de combat.
     *
     * @param nom nom de la carte
     * @param capacite nombre de cartes par côté de borne
     * @param sansCombinaison {@code true} si les combinaisons ne comptent pas
     */
    public ModeCombat(final String nom, final int capacite, final boolean sansCombinaison) {
        super(nom);
        if (capacite < Borne.CARTES_PAR_COTE) {
            throw new IllegalArgumentException("Capacité invalide : " + capacite);
        }
        this.capacite = capacite;
        this.sansCombinaison = sansCombinaison;
    }

    /**
     * Crée la carte Colin-Maillard : les combinaisons ne comptent plus, seule la somme des forces
     * départage les deux côtés.
     *
     * @return la carte
     */
    public static ModeCombat colinMaillard() {
        return new ModeCombat("Colin-Maillard", Borne.CARTES_PAR_COTE, true);
    }

    /**
     * Crée la carte Combat de Boue : chaque côté de la borne reçoit quatre cartes.
     *
     * @return la carte
     */
    public static ModeCombat combatDeBoue() {
        return new ModeCombat("Combat de Boue", CAPACITE_COMBAT_DE_BOUE, false);
    }

    /**
     * Donne le nombre de cartes que chaque côté de la borne reçoit sous ce mode.
     *
     * @return la capacité d'un côté
     */
    public int getCapacite() {
        return capacite;
    }

    /**
     * Indique si ce mode ignore les combinaisons.
     *
     * @return {@code true} si seule la somme des forces compte
     */
    public boolean ignoreLesCombinaisons() {
        return sansCombinaison;
    }

    @Override
    public boolean estJouableSurBorne(final Borne b, final Joueur j) {
        return b != null && j != null && !b.estRevendiquee() && b.getModeCombat() == null;
    }

    @Override
    public void appliquerEffet(final Borne b, final Partie p) {
        b.setModeCombat(this);
    }
}
