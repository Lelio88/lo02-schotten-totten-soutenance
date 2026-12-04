package schottentotten.modele.partie;

/**
 * Changements de la {@link Partie} que les vues peuvent vouloir afficher.
 *
 * <p>Chaque constante est notifiée une fois que le modèle a atteint son nouvel état : un
 * observateur qui relit la partie y voit déjà le changement.</p>
 */
public enum EvenementPartie {

    /** Une nouvelle partie vient d'être préparée : bornes vides, mains distribuées. */
    PARTIE_INITIALISEE,

    /** Un joueur a posé une carte sur une borne. */
    CARTE_POSEE,

    /** Une borne vient d'être attribuée à un joueur. */
    BORNE_REVENDIQUEE,

    /** Un tour s'est achevé et la main est passée à l'autre joueur. */
    TOUR_TERMINE,

    /** Un joueur a gagné : plus aucun tour ne sera joué. */
    PARTIE_TERMINEE
}
