package schottentotten.modele.partie;

/**
 * Observateur de la {@link Partie} : patron Observer qui permet au modèle de prévenir les vues
 * sans les connaître.
 *
 * <p>Invariant : l'observateur ne modifie pas la partie depuis {@link #miseAJour}, il la relit
 * seulement pour se redessiner.</p>
 */
@FunctionalInterface
public interface ObservateurPartie {

    /**
     * Prévient l'observateur qu'un changement vient d'avoir lieu.
     *
     * @param partie partie qui a changé, déjà dans son nouvel état
     * @param evenement nature du changement
     */
    void miseAJour(Partie partie, EvenementPartie evenement);
}
