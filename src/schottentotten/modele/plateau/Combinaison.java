package schottentotten.modele.plateau;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;

/**
 * Formations possibles des cartes posées du côté d'un joueur d'une borne.
 *
 * <p>Invariant : les constantes sont déclarées de la plus forte à la plus faible ;
 * {@link #estPlusForteQue(Combinaison)} s'appuie sur cet ordre.</p>
 *
 * <p>Pour l'instant seules les cartes Clan sont évaluées : l'effet des cartes Tactique sur la
 * formation (Joker, Espion…) sera ajouté avec elles.</p>
 */
public enum Combinaison {

    /** Cartes consécutives de la même couleur. */
    SUITE_COULEUR,

    /** Cartes de même force. */
    BRELAN,

    /** Cartes de la même couleur. */
    COULEUR,

    /** Cartes de forces consécutives. */
    SUITE,

    /** Toute autre formation, départagée par la somme des forces. */
    SOMME;

    /** Nombre minimal de cartes d'une formation complète. */
    private static final int CARTES_MIN = Borne.CARTES_PAR_COTE;

    /**
     * Détermine la combinaison formée par des cartes Clan.
     *
     * @param cartes cartes du côté d'un joueur, au moins {@value #CARTES_MIN}
     * @return la combinaison la plus forte que ces cartes forment
     * @throws IllegalArgumentException s'il y a moins de {@value #CARTES_MIN} cartes
     */
    public static Combinaison determiner(final List<CarteClan> cartes) {
        Objects.requireNonNull(cartes, "cartes");
        if (cartes.size() < CARTES_MIN) {
            throw new IllegalArgumentException(
                    "Une formation compte au moins " + CARTES_MIN + " cartes : " + cartes.size());
        }
        final boolean memeCouleur = cartes.stream()
                .map(CarteClan::getCouleur)
                .distinct()
                .count() == 1;
        final TreeSet<Integer> forces = new TreeSet<>();
        for (final CarteClan carte : cartes) {
            forces.add(carte.getForce());
        }
        final boolean memeForce = forces.size() == 1;
        final boolean consecutives = forces.size() == cartes.size()
                && forces.last() - forces.first() == cartes.size() - 1;

        if (memeCouleur && consecutives) {
            return SUITE_COULEUR;
        }
        if (memeForce) {
            return BRELAN;
        }
        if (memeCouleur) {
            return COULEUR;
        }
        if (consecutives) {
            return SUITE;
        }
        return SOMME;
    }

    /**
     * Additionne les forces de cartes Clan, ce qui départage deux formations identiques.
     *
     * @param cartes cartes à additionner
     * @return la somme des forces
     */
    public static int sommeDesForces(final Collection<CarteClan> cartes) {
        int somme = 0;
        for (final CarteClan carte : cartes) {
            somme += carte.getForce();
        }
        return somme;
    }

    /**
     * Compare la force de deux combinaisons.
     *
     * @param autre combinaison à comparer
     * @return {@code true} si cette combinaison bat strictement l'autre
     */
    public boolean estPlusForteQue(final Combinaison autre) {
        return ordinal() < autre.ordinal();
    }
}
