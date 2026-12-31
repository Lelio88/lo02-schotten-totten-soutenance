package schottentotten.vue.gui;

import java.awt.Color;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteCombattante;
import schottentotten.modele.cartes.Couleur;

/**
 * Aspect d'une carte à l'écran : texte affiché et couleurs de dessin.
 *
 * <p>Choix non évident : ces règles sont isolées des composants Swing pour se tester sans fenêtre.
 * Une carte combattante affiche sa force, une autre carte affiche son nom.</p>
 */
final class FormatCarte {

    /** Couleur de fond d'une carte sans couleur (troupe d'élite non configurée, tactique). */
    private static final Color GRIS = new Color(0x9E9E9E);

    /** Classe utilitaire : pas d'instance. */
    private FormatCarte() {
    }

    /**
     * Donne le texte affiché sur une carte.
     *
     * @param carte carte à afficher
     * @return la force pour une carte combattante configurée, sinon le nom de la carte
     */
    static String libelle(final Carte carte) {
        if (carte instanceof CarteCombattante) {
            final CarteCombattante combattante = (CarteCombattante) carte;
            if (combattante.getCouleur() != null) {
                return Integer.toString(combattante.getForce());
            }
        }
        return carte.getNom();
    }

    /**
     * Donne la couleur de fond d'une carte.
     *
     * @param carte carte à dessiner
     * @return la couleur du clan, ou un gris si la carte n'en a pas
     */
    static Color fond(final Carte carte) {
        if (carte instanceof CarteCombattante) {
            return fond(((CarteCombattante) carte).getCouleur());
        }
        return GRIS;
    }

    /**
     * Donne la couleur de fond d'un clan.
     *
     * @param couleur couleur de clan, éventuellement absente
     * @return la teinte Swing correspondante, ou un gris si la couleur est absente
     */
    static Color fond(final Couleur couleur) {
        if (couleur == null) {
            return GRIS;
        }
        switch (couleur) {
            case VERT:
                return new Color(0x43A047);
            case MAUVE:
                return new Color(0x8E24AA);
            case BLEU:
                return new Color(0x1E88E5);
            case ROUGE:
                return new Color(0xE53935);
            case ORANGE:
                return new Color(0xFB8C00);
            case JAUNE:
                return new Color(0xFDD835);
            default:
                return GRIS;
        }
    }

    /**
     * Donne la couleur du texte lisible sur un fond donné.
     *
     * @param fond couleur de fond de la carte
     * @return noir sur un fond clair, blanc sur un fond foncé
     */
    static Color texte(final Color fond) {
        final double luminance = 0.299 * fond.getRed() + 0.587 * fond.getGreen()
                + 0.114 * fond.getBlue();
        return luminance > 150 ? Color.BLACK : Color.WHITE;
    }
}
