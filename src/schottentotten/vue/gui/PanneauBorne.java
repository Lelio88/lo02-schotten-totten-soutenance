package schottentotten.vue.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JPanel;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.plateau.Borne;

/**
 * Dessin d'une borne : les cartes du joueur du haut, la borne au milieu, celles du joueur du bas.
 *
 * <p>Choix non évident : le panneau dessine une copie de l'état de la borne, prise par
 * {@link #actualiser()}, et non la borne elle-même. La partie peut continuer dans un autre fil
 * pendant que Swing dessine ; la copie évite de lire une liste en cours de modification.</p>
 *
 * <p>Une borne peut porter jusqu'à quatre cartes par côté (Combat de Boue) : les dimensions
 * laissent la place de les dessiner toutes.</p>
 *
 * <p>Invariant : le panneau ne modifie jamais le modèle. Une borne revendiquée est marquée du
 * nom de son propriétaire.</p>
 */
final class PanneauBorne extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Largeur préférée d'un panneau. */
    private static final int LARGEUR = 110;

    /** Hauteur préférée d'un panneau. */
    private static final int HAUTEUR = 360;

    /** Hauteur d'une carte. */
    static final int HAUTEUR_CARTE = 34;

    /** Espace vertical entre deux cartes. */
    static final int ECART = 4;

    /** Distance entre la borne et la première carte de chaque côté. */
    static final int DEPART = 30;

    /** Marge autour des cartes. */
    private static final int MARGE = 8;

    /** Borne dessinée. */
    private final transient Borne borne;

    /** Joueur dont les cartes sont dessinées en haut. */
    private final transient Joueur haut;

    /** Joueur dont les cartes sont dessinées en bas. */
    private final transient Joueur bas;

    /** Copie des cartes du joueur du haut, prise par {@link #actualiser()}. */
    private transient List<Carte> cartesHaut = List.of();

    /** Copie des cartes du joueur du bas, prise par {@link #actualiser()}. */
    private transient List<Carte> cartesBas = List.of();

    /** Texte écrit sous le numéro de la borne : propriétaire, mode de combat ou rien. */
    private String legende = "";

    /** Indique si la borne est revendiquée. */
    private boolean revendiquee;

    /**
     * Crée le panneau d'une borne.
     *
     * @param borne borne à dessiner
     * @param haut joueur dessiné en haut
     * @param bas joueur dessiné en bas
     */
    PanneauBorne(final Borne borne, final Joueur haut, final Joueur bas) {
        this.borne = borne;
        this.haut = haut;
        this.bas = bas;
        setPreferredSize(new Dimension(LARGEUR, HAUTEUR));
        setBackground(new Color(0xF5EBD7));
        actualiser();
    }

    /**
     * Choisit l'action déclenchée par un clic sur le panneau.
     *
     * @param action action appelée avec le numéro de la borne cliquée
     */
    void surClic(final IntConsumer action) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(final MouseEvent e) {
                action.accept(borne.getNumero());
            }
        });
    }

    /**
     * Copie l'état actuel de la borne et redessine le panneau.
     *
     * <p>À appeler quand le modèle est stable, c'est-à-dire pendant la notification de la
     * partie.</p>
     */
    void actualiser() {
        cartesHaut = new ArrayList<>(borne.getCartesJoueur(haut));
        cartesBas = new ArrayList<>(borne.getCartesJoueur(bas));
        revendiquee = borne.estRevendiquee();
        if (revendiquee) {
            legende = borne.getRevendiqueePar().getNom();
        } else if (borne.getModeCombat() != null) {
            legende = borne.getModeCombat().getNom();
        } else {
            legende = "";
        }
        repaint();
    }

    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);
        final Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            dessinerCartes(g2, cartesHaut, true);
            dessinerCartes(g2, cartesBas, false);
            dessinerBorne(g2);
        } finally {
            g2.dispose();
        }
    }

    /** Dessine la borne au centre : son numéro, son mode de combat et son propriétaire. */
    private void dessinerBorne(final Graphics2D g2) {
        final int milieu = getHeight() / 2;
        g2.setColor(revendiquee ? new Color(0x6D4C41) : new Color(0xBCAAA4));
        g2.fillRoundRect(MARGE, milieu - 22, getWidth() - 2 * MARGE, 44, 14, 14);
        g2.setColor(Color.WHITE);
        centrer(g2, "Borne " + borne.getNumero(), milieu - 4);
        if (!legende.isEmpty()) {
            centrer(g2, legende, milieu + 14);
        }
    }

    /** Dessine les cartes d'un joueur en partant de la borne vers le bord du panneau. */
    private void dessinerCartes(final Graphics2D g2, final List<Carte> cartes,
            final boolean enHaut) {
        final int milieu = getHeight() / 2;
        for (int i = 0; i < cartes.size(); i++) {
            final int decalage = DEPART + i * (HAUTEUR_CARTE + ECART);
            final int y = enHaut ? milieu - decalage - HAUTEUR_CARTE : milieu + decalage;
            dessinerCarte(g2, cartes.get(i), y);
        }
    }

    /** Dessine une carte : fond de sa couleur, liseré, texte centré. */
    private void dessinerCarte(final Graphics2D g2, final Carte carte, final int y) {
        final Color fond = FormatCarte.fond(carte);
        final int largeur = getWidth() - 2 * MARGE - 12;
        final int x = MARGE + 6;
        g2.setColor(fond);
        g2.fillRoundRect(x, y, largeur, HAUTEUR_CARTE, 12, 12);
        g2.setColor(fond.darker());
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, largeur, HAUTEUR_CARTE, 12, 12);
        g2.setColor(FormatCarte.texte(fond));
        centrer(g2, FormatCarte.libelle(carte), y + HAUTEUR_CARTE / 2 + 5);
    }

    /** Écrit un texte centré horizontalement, sur la ligne de base donnée. */
    private void centrer(final Graphics2D g2, final String texte, final int ligne) {
        final FontMetrics metriques = g2.getFontMetrics();
        g2.drawString(texte, (getWidth() - metriques.stringWidth(texte)) / 2, ligne);
    }
}
