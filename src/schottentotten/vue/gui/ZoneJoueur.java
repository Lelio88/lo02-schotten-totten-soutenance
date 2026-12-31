package schottentotten.vue.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import schottentotten.controleur.Question;
import schottentotten.controleur.SaisieJoueur;
import schottentotten.modele.cartes.Carte;

/**
 * Bas de la fenêtre : la main du joueur et les boutons qui répondent à la question posée.
 *
 * <p>Choix non évident : la zone ne connaît pas les règles. Elle affiche la question reçue,
 * active les boutons qui ont un sens pour elle et transmet la réponse à la {@link SaisieJoueur}.
 * Une question qui n'a pas de bouton dédié (couleur d'une troupe d'élite, ruse) passe par un champ
 * de saisie, ce qui laisse toute la partie jouable à la souris et au clavier.</p>
 *
 * <p>Invariant : les méthodes ne sont appelées que depuis le fil Swing ; une réponse n'est
 * envoyée que si la question posée l'attend.</p>
 */
final class ZoneJoueur extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Nombre maximal de cartes en main (variante tactique). */
    private static final int CARTES_MAXIMUM = 7;

    /** Largeur et hauteur réservées à la main, pour que la fenêtre ne change pas de taille. */
    private static final Dimension TAILLE_MAIN = new Dimension(720, 40);

    /** Réponse « passer son tour ». */
    private static final int PASSER = -1;

    /** Réponse « sauvegarder la partie ». */
    private static final int SAUVEGARDER = -2;

    /** Canal qui reçoit les réponses. */
    private final transient SaisieJoueur saisie;

    /** Question de la consigne et dernier refus. */
    private final JLabel consigne = new JLabel(" ", SwingConstants.CENTER);

    /** Message du dernier refus ou de la dernière erreur. */
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

    /** Boutons des cartes de la main. */
    private final JButton[] cartes = new JButton[CARTES_MAXIMUM];

    /** Boutons d'action : passer, sauvegarder, oui, non, pioches, valider. */
    private final JButton passer = new JButton("Passer");
    private final JButton sauvegarder = new JButton("Sauvegarder");
    private final JButton oui = new JButton("Oui");
    private final JButton non = new JButton("Non");
    private final JButton piocheClan = new JButton("Pioche Clan");
    private final JButton piocheTactique = new JButton("Pioche Tactique");
    private final JButton valider = new JButton("Valider");

    /** Champ de saisie des réponses sans bouton dédié. */
    private final JTextField champ = new JTextField(6);

    /** Question en attente de réponse, ou {@code null}. */
    private Question question;

    /** Indice de la carte choisie, ou -1. */
    private int carteChoisie = -1;

    /**
     * Crée la zone.
     *
     * @param saisie canal qui reçoit les réponses du joueur
     */
    ZoneJoueur(final SaisieJoueur saisie) {
        super(new BorderLayout(0, 4));
        this.saisie = saisie;
        setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        final JPanel textes = new JPanel(new GridLayout(2, 1));
        textes.add(consigne);
        textes.add(message);
        add(textes, BorderLayout.NORTH);

        final JPanel main = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        main.setPreferredSize(TAILLE_MAIN);
        for (int i = 0; i < CARTES_MAXIMUM; i++) {
            final int indice = i;
            cartes[i] = new JButton();
            cartes[i].addActionListener(e -> carteCliquee(indice));
            main.add(cartes[i]);
        }
        add(main, BorderLayout.CENTER);

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        for (final JButton bouton : new JButton[] {passer, sauvegarder, oui, non, piocheClan,
            piocheTactique}) {
            actions.add(bouton);
        }
        actions.add(champ);
        actions.add(valider);
        add(actions, BorderLayout.SOUTH);

        passer.addActionListener(e -> envoyer(PASSER, 0));
        sauvegarder.addActionListener(e -> envoyer(SAUVEGARDER, 0));
        oui.addActionListener(e -> repondreOui());
        non.addActionListener(e -> envoyer(0, 0));
        piocheClan.addActionListener(e -> envoyer(1, 0));
        piocheTactique.addActionListener(e -> envoyer(2, 0));
        valider.addActionListener(e -> validerSaisie());
        champ.addActionListener(e -> validerSaisie());
        reinitialiser();
    }

    /**
     * Affiche une question et la main du joueur, et active les boutons qui y répondent.
     *
     * @param nouvelle nature de la question
     * @param invite texte de la question
     * @param main cartes de la main à proposer
     */
    void poserQuestion(final Question nouvelle, final String invite, final List<Carte> main) {
        question = nouvelle;
        carteChoisie = -1;
        message.setText(" ");
        consigne.setText(consigneDe(nouvelle, invite));
        for (int i = 0; i < CARTES_MAXIMUM; i++) {
            final boolean presente = i < main.size();
            cartes[i].setVisible(presente);
            if (presente) {
                final Carte carte = main.get(i);
                cartes[i].setText(FormatCarte.libelle(carte));
                cartes[i].setBackground(FormatCarte.fond(carte));
                cartes[i].setForeground(FormatCarte.texte(FormatCarte.fond(carte)));
                cartes[i].setOpaque(true);
                cartes[i].setToolTipText(carte.getNom());
            }
            cartes[i].setEnabled(nouvelle == Question.CARTE);
        }
        passer.setEnabled(nouvelle == Question.CARTE);
        sauvegarder.setEnabled(nouvelle == Question.CARTE);
        oui.setEnabled(nouvelle == Question.REVENDICATION);
        non.setEnabled(nouvelle == Question.REVENDICATION);
        piocheClan.setEnabled(nouvelle == Question.PIOCHE);
        piocheTactique.setEnabled(nouvelle == Question.PIOCHE);
        champ.setEnabled(nouvelle == Question.AUTRE);
        valider.setEnabled(nouvelle == Question.AUTRE);
        champ.setText("");
        revalidate();
        repaint();
    }

    /**
     * Retire la question affichée : plus aucun bouton n'est actif et la main est cachée, pour
     * qu'un adversaire installé devant le même écran ne la voie pas.
     */
    void reinitialiser() {
        question = null;
        carteChoisie = -1;
        consigne.setText(" ");
        for (final JButton carte : cartes) {
            carte.setEnabled(false);
            carte.setVisible(false);
        }
        for (final JButton bouton : new JButton[] {passer, sauvegarder, oui, non, piocheClan,
            piocheTactique, valider}) {
            bouton.setEnabled(false);
        }
        champ.setEnabled(false);
    }

    /**
     * Affiche un refus ou une erreur sous la consigne.
     *
     * @param texte texte à afficher
     */
    void signaler(final String texte) {
        message.setText(texte);
    }

    /**
     * Retient la carte choisie dans la main.
     *
     * @param indice indice de la carte dans la main
     */
    void carteCliquee(final int indice) {
        if (question == Question.CARTE) {
            carteChoisie = indice;
            consigne.setText("Carte " + (indice + 1) + " choisie : cliquez sur une borne");
        }
    }

    /**
     * Réagit à un clic sur une borne : la joue avec la carte choisie, ou la choisit si la
     * question porte sur une borne.
     *
     * @param numero numéro de la borne cliquée
     */
    void borneCliquee(final int numero) {
        if (question == Question.BORNE) {
            envoyer(numero, 0);
        } else if (question == Question.CARTE) {
            if (carteChoisie < 0) {
                message.setText("Choisissez d'abord une carte de votre main.");
            } else {
                envoyer(carteChoisie, numero);
            }
        }
    }

    /** Répond « oui » à la question posée. */
    void repondreOui() {
        envoyer(1, 0);
    }

    private void validerSaisie() {
        if (question != Question.AUTRE) {
            return;
        }
        try {
            envoyer(Integer.parseInt(champ.getText().trim()), 0);
        } catch (NumberFormatException e) {
            message.setText("Entrez un nombre entier.");
        }
    }

    private void envoyer(final int choix, final int borne) {
        if (question != null && saisie.repondre(choix, borne)) {
            reinitialiser();
        }
    }

    private static String consigneDe(final Question question, final String invite) {
        switch (question) {
            case CARTE:
                return "À vous : choisissez une carte, puis une borne";
            case BORNE:
                return "Cliquez sur la borne choisie";
            case REVENDICATION:
                return "Voulez-vous revendiquer une borne ?";
            case PIOCHE:
                return "Piochez dans :";
            default:
                return invite.trim();
        }
    }
}
