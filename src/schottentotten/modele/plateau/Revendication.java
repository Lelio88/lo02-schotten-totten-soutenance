package schottentotten.modele.plateau;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.joueurs.Joueur;

/**
 * Règle de revendication d'une borne.
 *
 * <p>Un joueur peut revendiquer une borne dont les deux côtés sont complets s'il l'emporte, ou une
 * borne dont seul le côté de l'adversaire est incomplet s'il prouve que l'adversaire ne peut pas
 * la battre, quelles que soient les cartes qu'il pose ensuite. La preuve s'appuie uniquement sur
 * les cartes qui ne sont pas encore posées : celles de la main du revendiquant en font partie.</p>
 *
 * <p>Pour l'instant seules les cartes Clan sont prises en compte ; les cartes Tactique qui
 * modifient une formation seront ajoutées avec elles.</p>
 */
public final class Revendication {

    /** Classe utilitaire : elle ne s'instancie pas. */
    private Revendication() {
        // Aucune instance : la règle est portée par une méthode statique.
    }

    /**
     * Indique si un joueur a le droit de revendiquer une borne.
     *
     * @param borne borne visée
     * @param revendiquant joueur qui revendique
     * @param adversaire autre joueur
     * @param cartesRestantes cartes Clan pas encore posées sur le plateau, main du revendiquant
     *        comprise
     * @return {@code true} si la revendication est valable
     * @throws RevendicationInvalideException si l'évaluation d'une borne aux côtés complets échoue
     * @throws UnsupportedOperationException si un côté contient une carte autre qu'une carte Clan
     */
    public static boolean estPossible(final Borne borne, final Joueur revendiquant,
            final Joueur adversaire, final Collection<CarteClan> cartesRestantes)
            throws RevendicationInvalideException {
        Objects.requireNonNull(borne, "borne");
        Objects.requireNonNull(cartesRestantes, "cartesRestantes");
        if (borne.estRevendiquee() || !borne.estPleine(revendiquant)) {
            return false;
        }
        if (borne.estPleine(adversaire)) {
            return borne.evaluerGagnant() == revendiquant;
        }
        final List<CarteClan> miennes = borne.getCartesClanJoueur(revendiquant);
        final List<CarteClan> siennes = borne.getCartesClanJoueur(adversaire);
        return !peutEtreBattu(miennes, siennes, new ArrayList<>(cartesRestantes), 0);
    }

    /**
     * Cherche une façon pour l'adversaire de compléter son côté en battant strictement le
     * revendiquant. Une égalité parfaite ne compte pas : le revendiquant a complété son côté en
     * premier et la remporte.
     *
     * @param miennes formation complète du revendiquant
     * @param siennes cartes de l'adversaire, complétées au fil de la récursion
     * @param restantes cartes que l'adversaire peut encore poser
     * @param debut premier indice de {@code restantes} encore utilisable (évite les doublons)
     * @return {@code true} si une complétion bat la formation du revendiquant
     */
    private static boolean peutEtreBattu(final List<CarteClan> miennes,
            final List<CarteClan> siennes, final List<CarteClan> restantes, final int debut) {
        if (siennes.size() == Borne.CARTES_PAR_COTE) {
            return bat(siennes, miennes);
        }
        for (int i = debut; i < restantes.size(); i++) {
            siennes.add(restantes.get(i));
            final boolean battu = peutEtreBattu(miennes, siennes, restantes, i + 1);
            siennes.remove(siennes.size() - 1);
            if (battu) {
                return true;
            }
        }
        return false;
    }

    /**
     * Indique si une formation bat strictement une autre.
     *
     * @param attaquante formation testée
     * @param defenseure formation à battre
     * @return {@code true} si l'attaquante a une combinaison plus forte, ou la même combinaison
     *         avec une somme des forces plus grande
     */
    private static boolean bat(final List<CarteClan> attaquante, final List<CarteClan> defenseure) {
        final Combinaison combinaisonAttaquante = Combinaison.determiner(attaquante);
        final Combinaison combinaisonDefenseure = Combinaison.determiner(defenseure);
        if (combinaisonAttaquante != combinaisonDefenseure) {
            return combinaisonAttaquante.estPlusForteQue(combinaisonDefenseure);
        }
        return Combinaison.sommeDesForces(attaquante) > Combinaison.sommeDesForces(defenseure);
    }
}
