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

    default int lireCarte() {
        return lireEntier();
    }

    default int lireBorne() {
        return lireEntier();
    }

    default int lireRevendication() {
        return lireEntier();
    }

    default int lirePioche() {
        return lireEntier();
    }

    default void signaler(String message) {
        afficher(message);
    }
}
