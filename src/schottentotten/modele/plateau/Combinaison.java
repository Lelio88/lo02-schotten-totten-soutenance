package schottentotten.modele.plateau;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import schottentotten.modele.cartes.CarteCombattante;
import schottentotten.modele.cartes.Couleur;

/**
 * Formations possibles des cartes posées du côté d'un joueur d'une borne.
 *
 * <p>Invariant : les constantes sont déclarées de la plus forte à la plus faible ;
 * {@link #estPlusForteQue(Combinaison)} s'appuie sur cet ordre.</p>
 *
 * <p>Toute carte combattante compte : cartes Clan, et troupes d'élite une fois leur couleur et leur
 * force choisies. Les formations de quatre cartes (Combat de Boue) sont évaluées de la même façon.</p>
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
     * Détermine la combinaison formée par des cartes combattantes.
     *
     * @param cartes cartes du côté d'un joueur, au moins {@value #CARTES_MIN}
     * @return la combinaison la plus forte que ces cartes forment
     * @throws IllegalArgumentException s'il y a moins de {@value #CARTES_MIN} cartes
     */
    public static Combinaison determiner(final List<? extends CarteCombattante> cartes) {
        Objects.requireNonNull(cartes, "cartes");
        if (cartes.size() < CARTES_MIN) {
            throw new IllegalArgumentException(
                    "Une formation compte au moins " + CARTES_MIN + " cartes : " + cartes.size());
        }
        final boolean memeCouleur = cartes.stream()
                .map(CarteCombattante::getCouleur)
                .distinct()
                .count() == 1;
        final TreeSet<Integer> forces = new TreeSet<>();
        for (final CarteCombattante carte : cartes) {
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
     * Additionne les forces de cartes combattantes, ce qui départage deux formations identiques.
     *
     * @param cartes cartes à additionner
     * @return la somme des forces
     */
    public static int sommeDesForces(final Collection<? extends CarteCombattante> cartes) {
        int somme = 0;
        for (final CarteCombattante carte : cartes) {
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
