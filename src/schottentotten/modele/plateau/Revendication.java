package schottentotten.modele.plateau;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import schottentotten.modele.cartes.CarteCombattante;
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
 * <p>Limite connue : seules les cartes Clan encore à poser sont envisagées pour compléter le côté
 * de l'adversaire ; une troupe d'élite que l'adversaire pourrait encore poser n'est pas prise en compte.</p>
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
     * @throws IllegalStateException si une troupe d'élite posée n'a pas de couleur choisie
     */
    public static boolean estPossible(final Borne borne, final Joueur revendiquant,
            final Joueur adversaire, final Collection<? extends CarteCombattante> cartesRestantes)
            throws RevendicationInvalideException {
        Objects.requireNonNull(borne, "borne");
        Objects.requireNonNull(cartesRestantes, "cartesRestantes");
        if (borne.estRevendiquee() || !borne.estPleine(revendiquant)) {
            return false;
        }
        if (borne.estPleine(adversaire)) {
            return borne.evaluerGagnant() == revendiquant;
        }
        final List<CarteCombattante> miennes = borne.getCartesCombattantes(revendiquant);
        final List<CarteCombattante> siennes = borne.getCartesCombattantes(adversaire);
        return !peutEtreBattu(borne, miennes, siennes, new ArrayList<>(cartesRestantes), 0);
    }

    /**
     * Cherche une façon pour l'adversaire de compléter son côté en battant strictement le
     * revendiquant. Une égalité parfaite ne compte pas : le revendiquant a complété son côté en
     * premier et la remporte.
     *
     * @param borne borne disputée
     * @param miennes formation complète du revendiquant
     * @param siennes cartes de l'adversaire, complétées au fil de la récursion
     * @param restantes cartes que l'adversaire peut encore poser
     * @param debut premier indice de {@code restantes} encore utilisable (évite les doublons)
     * @return {@code true} si une complétion bat la formation du revendiquant
     */
    private static boolean peutEtreBattu(final Borne borne, final List<CarteCombattante> miennes,
            final List<CarteCombattante> siennes, final List<CarteCombattante> restantes,
            final int debut) {
        if (siennes.size() == borne.getCapacite()) {
            return borne.formationBat(siennes, miennes);
        }
        for (int i = debut; i < restantes.size(); i++) {
            siennes.add(restantes.get(i));
            final boolean battu = peutEtreBattu(borne, miennes, siennes, restantes, i + 1);
            siennes.remove(siennes.size() - 1);
            if (battu) {
                return true;
            }
        }
        return false;
    }
}
