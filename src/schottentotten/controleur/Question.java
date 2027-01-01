package schottentotten.controleur;

/** Ce que le jeu demande au joueur humain à un instant donné. */
public enum Question {

    /** Choisir une carte de la main, ou passer, ou sauvegarder. */
    CARTE,

    /** Choisir une borne. */
    BORNE,

    /** Répondre oui ou non à la proposition de revendiquer une borne. */
    REVENDICATION,

    /** Choisir la pioche Clan ou la pioche Tactique. */
    PIOCHE,

    /** Répondre à une autre question : couleur, force, ruse, carte à remettre. */
    AUTRE
}
