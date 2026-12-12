package schottentotten.modele.cartes;

/**
 * Carte qui compte dans la formation d'un côté de borne : elle a une couleur et une force.
 *
 * <p>Les cartes Clan en sont l'exemple de base ; les troupes d'élite en font partie une fois que
 * leur joueur a choisi leur couleur et leur force. Les autres cartes Tactique (modes de combat,
 * ruses) ne sont jamais posées d'un côté et n'entrent donc pas dans une formation.</p>
 */
public interface CarteCombattante {

    /**
     * Donne la couleur de la carte.
     *
     * @return la couleur, ou {@code null} pour une troupe d'élite dont la couleur n'est pas choisie
     */
    Couleur getCouleur();

    /**
     * Donne la force de la carte.
     *
     * @return la force, de 1 à 9
     */
    int getForce();
}
