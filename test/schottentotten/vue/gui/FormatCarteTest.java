package schottentotten.vue.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.cartes.ModeCombat;
import schottentotten.modele.cartes.TroupeElite;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/** Tests de l'aspect des cartes et du dessin d'une borne, sans fenêtre. */
class FormatCarteTest {

    /** Abscisse d'un point à l'intérieur d'une carte. */
    private static final int PIXEL_X = 55;

    /** Ordonnée d'un point à l'intérieur de la première carte du joueur du bas. */
    private static final int PIXEL_Y_PREMIERE_CARTE_BAS = 235;

    /** Joueur minimal pour distinguer les deux côtés de la borne. */
    private static final class JoueurDeTest extends Joueur {
        JoueurDeTest(final String nom) {
            super(nom);
        }

        @Override
        public void jouerTour(final Partie partie) {
            // Sans effet : ces tests ne jouent pas de tour.
        }
    }

    @Test
    void uneCarteClanAfficheSaForce() {
        assertEquals("7", FormatCarte.libelle(new CarteClan("test", Couleur.ROUGE, 7)));
    }

    @Test
    void uneTroupeNonConfigureeAfficheSonNom() {
        assertEquals("Joker", FormatCarte.libelle(new TroupeElite("Joker")));
    }

    @Test
    void chaqueClanADesTeintesDistinctes() {
        final long teintes = java.util.Arrays.stream(Couleur.values())
                .map(FormatCarte::fond).distinct().count();
        assertEquals(Couleur.values().length, teintes);
    }

    @Test
    void uneCarteSansCouleurEstGrise() {
        assertEquals(FormatCarte.fond((Couleur) null), FormatCarte.fond(ModeCombat.colinMaillard()));
    }

    @Test
    void leTexteResteLisible() {
        assertEquals(Color.BLACK, FormatCarte.texte(FormatCarte.fond(Couleur.JAUNE)));
        assertEquals(Color.WHITE, FormatCarte.texte(FormatCarte.fond(Couleur.MAUVE)));
    }

    @Test
    void uneCarteAjouteeAuJoueurDuBasSeDessineSansFenetre() {
        final Joueur alice = new JoueurDeTest("Alice");
        final Joueur bruno = new JoueurDeTest("Bruno");
        final Borne borne = new Borne(3);
        final BufferedImage vide = dessiner(new PanneauBorne(borne, bruno, alice));

        borne.ajouterCarte(new CarteClan("test", Couleur.ROUGE, 5), alice);
        final BufferedImage rempli = dessiner(new PanneauBorne(borne, bruno, alice));

        assertNotEquals(vide.getRGB(PIXEL_X, PIXEL_Y_PREMIERE_CARTE_BAS),
                rempli.getRGB(PIXEL_X, PIXEL_Y_PREMIERE_CARTE_BAS));
    }

    @Test
    void unPanneauNeDessineUneCarteAjouteeQuApresActualiser() {
        final Joueur alice = new JoueurDeTest("Alice");
        final Joueur bruno = new JoueurDeTest("Bruno");
        final Borne borne = new Borne(3);
        final PanneauBorne panneau = new PanneauBorne(borne, bruno, alice);
        final BufferedImage avant = dessiner(panneau);

        borne.ajouterCarte(new CarteClan("test", Couleur.ROUGE, 5), alice);
        final BufferedImage sansActualiser = dessiner(panneau);
        panneau.actualiser();
        final BufferedImage apres = dessiner(panneau);

        assertEquals(avant.getRGB(PIXEL_X, PIXEL_Y_PREMIERE_CARTE_BAS),
                sansActualiser.getRGB(PIXEL_X, PIXEL_Y_PREMIERE_CARTE_BAS));
        assertNotEquals(avant.getRGB(PIXEL_X, PIXEL_Y_PREMIERE_CARTE_BAS),
                apres.getRGB(PIXEL_X, PIXEL_Y_PREMIERE_CARTE_BAS));
    }

    private static BufferedImage dessiner(final PanneauBorne panneau) {
        panneau.setSize(panneau.getPreferredSize());
        final BufferedImage image = new BufferedImage(110, 360, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D g = image.createGraphics();
        panneau.paint(g);
        g.dispose();
        return image;
    }

    @Test
    void quatreCartesParCoteTiennentDansLePanneau() {
        final Joueur alice = new JoueurDeTest("Alice");
        final Joueur bruno = new JoueurDeTest("Bruno");
        final Borne borne = new Borne(1);
        borne.setModeCombat(ModeCombat.combatDeBoue());
        for (int i = 0; i < 4; i++) {
            borne.ajouterCarte(new CarteClan("test", Couleur.ROUGE, i + 1), alice);
            borne.ajouterCarte(new CarteClan("test", Couleur.ROUGE, i + 1), bruno);
        }
        final PanneauBorne panneau = new PanneauBorne(borne, bruno, alice);
        final BufferedImage image = dessiner(panneau);
        final int milieu = panneau.getHeight() / 2;
        final int pas = PanneauBorne.HAUTEUR_CARTE + PanneauBorne.ECART;
        final int fond = FormatCarte.fond(Couleur.ROUGE).getRGB();

        final int derniereDuBas = milieu + PanneauBorne.DEPART + 3 * pas
                + PanneauBorne.HAUTEUR_CARTE - 2;
        final int derniereDuHaut = milieu - PanneauBorne.DEPART - 3 * pas
                - PanneauBorne.HAUTEUR_CARTE + 2;

        assertEquals(fond, image.getRGB(PIXEL_X, derniereDuBas));
        assertEquals(fond, image.getRGB(PIXEL_X, derniereDuHaut));
    }
}
