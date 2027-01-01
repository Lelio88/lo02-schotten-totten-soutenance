package schottentotten.modele.joueurs;

/**
 * Canal par lequel un joueur humain échange avec l'interface : il affiche des messages et lit
 * des nombres.
 *
 * <p>Le modèle ne connaît ni la console ni la fenêtre : la vue en ligne de commande et la vue
 * graphique implémentent cette interface pour piloter un {@link JoueurPhysique}.</p>
 */
public interface EntreesJoueur {

    /**
     * Affiche un message au joueur.
     *
     * @param message texte à afficher
     */
    void afficher(String message);

    /**
     * Lit un nombre entier saisi par le joueur ; la saisie est redemandée tant qu'elle n'est
     * pas un entier.
     *
     * @return l'entier saisi
     */
    int lireEntier();

    /**
     * Lit l'indice de la carte à jouer, {@code -1} pour passer ou {@code -2} pour sauvegarder.
     *
     * <p>Par défaut, la question est posée comme n'importe quelle autre ; une vue peut la
     * redéfinir pour savoir ce qu'elle doit demander.</p>
     *
     * @return l'indice de la carte, ou un code d'action
     */
    default int lireCarte() {
        return lireEntier();
    }

    /**
     * Lit le numéro de la borne visée, de 1 à 9.
     *
     * @return le numéro de borne saisi
     */
    default int lireBorne() {
        return lireEntier();
    }

    /**
     * Lit la réponse à la question « revendiquer une borne ? ».
     *
     * @return {@code 1} pour oui, {@code 0} pour non
     */
    default int lireRevendication() {
        return lireEntier();
    }

    /**
     * Lit le choix de la pioche de fin de tour.
     *
     * @return {@code 1} pour la pioche Clan, {@code 2} pour la pioche Tactique
     */
    default int lirePioche() {
        return lireEntier();
    }

    /**
     * Signale au joueur un refus ou une erreur, en plus des messages ordinaires.
     *
     * @param message texte de l'erreur
     */
    default void signaler(final String message) {
        afficher(message);
    }
}
