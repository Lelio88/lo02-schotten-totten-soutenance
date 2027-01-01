package schottentotten.controleur;

import schottentotten.modele.joueurs.EntreesJoueur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.modele.joueurs.JoueurVirtuel;
import schottentotten.modele.joueurs.Strategie;
import schottentotten.modele.joueurs.StrategieDefensive;
import schottentotten.modele.joueurs.StrategieOffensive;

/**
 * Choix faits au démarrage : charger la sauvegarde, ou les joueurs, les bots et les options
 * d'une nouvelle partie.
 *
 * <p>Choix non évident : cette classe ne dépend d'aucune vue. La fenêtre de configuration la
 * remplit, et le programme en tire les joueurs, ce qui se teste sans écran.</p>
 *
 * <p>Invariant : un objet est immuable ; une configuration de chargement ignore les autres
 * champs.</p>
 */
public final class ConfigurationPartie {

    /** Composition des deux joueurs. */
    public enum Mode {
        /** Un joueur humain contre un bot. */
        JOUEUR_CONTRE_BOT,
        /** Deux joueurs humains. */
        JOUEUR_CONTRE_JOUEUR,
        /** Deux bots. */
        BOT_CONTRE_BOT
    }

    /** Stratégie d'un bot. */
    public enum Comportement {
        /** Le bot protège ses bornes : {@link StrategieDefensive}. */
        DEFENSIF,
        /** Le bot attaque les bornes de l'adversaire : {@link StrategieOffensive}. */
        AGRESSIF
    }

    /** Indique que la partie à jouer est la sauvegarde. */
    private final boolean chargement;

    /** Composition des joueurs. */
    private final Mode mode;

    /** Nom du premier joueur, s'il est humain. */
    private final String nom1;

    /** Nom du second joueur, s'il est humain. */
    private final String nom2;

    /** Comportement du premier joueur, s'il est un bot. */
    private final Comportement comportement1;

    /** Comportement du second joueur, s'il est un bot. */
    private final Comportement comportement2;

    /** Indique si la variante tactique est jouée. */
    private final boolean varianteTactique;

    /** Indique si les cartes d'extension sont ajoutées à la pioche. */
    private final boolean extensions;

    private ConfigurationPartie(final boolean chargement, final Mode mode, final String nom1,
            final String nom2, final Comportement comportement1, final Comportement comportement2,
            final boolean varianteTactique, final boolean extensions) {
        this.chargement = chargement;
        this.mode = mode;
        this.nom1 = nom1;
        this.nom2 = nom2;
        this.comportement1 = comportement1;
        this.comportement2 = comportement2;
        this.varianteTactique = varianteTactique;
        this.extensions = extensions;
    }

    /**
     * Crée la configuration qui reprend la partie sauvegardée.
     *
     * @return une configuration de chargement
     */
    public static ConfigurationPartie chargement() {
        return new ConfigurationPartie(true, Mode.JOUEUR_CONTRE_BOT, "", "",
                Comportement.DEFENSIF, Comportement.DEFENSIF, false, false);
    }

    /**
     * Crée la configuration d'une nouvelle partie.
     *
     * @param mode composition des joueurs
     * @param nom1 nom du premier joueur humain ; un nom vide est remplacé par « Joueur 1 »
     * @param nom2 nom du second joueur humain ; un nom vide est remplacé par « Joueur 2 »
     * @param comportement1 comportement du premier bot
     * @param comportement2 comportement du second bot
     * @param varianteTactique {@code true} pour jouer la variante tactique
     * @param extensions {@code true} pour ajouter les cartes d'extension
     * @return la configuration
     */
    public static ConfigurationPartie nouvelle(final Mode mode, final String nom1,
            final String nom2, final Comportement comportement1, final Comportement comportement2,
            final boolean varianteTactique, final boolean extensions) {
        return new ConfigurationPartie(false, mode, nomOu(nom1, "Joueur 1"),
                nomOu(nom2, "Joueur 2"), comportement1, comportement2, varianteTactique,
                extensions);
    }

    private static String nomOu(final String nom, final String defaut) {
        return nom == null || nom.isBlank() ? defaut : nom.trim();
    }

    /**
     * Indique si la partie à jouer est la sauvegarde.
     *
     * @return {@code true} pour reprendre la sauvegarde
     */
    public boolean isChargement() {
        return chargement;
    }

    /**
     * Indique si la variante tactique est jouée.
     *
     * @return {@code true} pour la variante tactique
     */
    public boolean isVarianteTactique() {
        return varianteTactique;
    }

    /**
     * Indique si les cartes d'extension sont ajoutées à la pioche.
     *
     * @return {@code true} pour jouer avec les extensions
     */
    public boolean isExtensions() {
        return extensions;
    }

    /**
     * Crée les deux joueurs décrits par la configuration.
     *
     * @param entrees canal d'échange donné aux joueurs humains
     * @return le premier joueur, puis le second
     */
    public Joueur[] creerJoueurs(final EntreesJoueur entrees) {
        switch (mode) {
            case JOUEUR_CONTRE_JOUEUR:
                return new Joueur[] {new JoueurPhysique(nom1, entrees),
                    new JoueurPhysique(nom2, entrees)};
            case BOT_CONTRE_BOT:
                return new Joueur[] {creerBot("Bot 1", comportement1),
                    creerBot("Bot 2", comportement2)};
            default:
                return new Joueur[] {new JoueurPhysique(nom1, entrees),
                    creerBot("Bot", comportement2)};
        }
    }

    private static Joueur creerBot(final String nom, final Comportement comportement) {
        final Strategie strategie = comportement == Comportement.AGRESSIF
                ? new StrategieOffensive() : new StrategieDefensive();
        return new JoueurVirtuel(nom, strategie);
    }
}
