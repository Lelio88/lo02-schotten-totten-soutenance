package schottentotten.vue.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import schottentotten.controleur.ConfigurationPartie;
import schottentotten.controleur.ControleurPartie;
import schottentotten.controleur.EcouteQuestions;
import schottentotten.controleur.Question;
import schottentotten.controleur.SaisieJoueur;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.ObservateurPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Pioche;

/**
 * Fenêtre principale de la vue graphique : le plateau de neuf bornes, l'état de la partie et la
 * zone où le joueur humain répond.
 *
 * <p>Patron Observer : la fenêtre s'abonne à la partie par le contrôleur et se redessine à chaque
 * {@link EvenementPartie}. Choix non évident : la partie est jouée dans un autre fil que Swing
 * (celui de la console). La mise à jour se fait donc dans le fil Swing, et le fil de la partie
 * attend qu'elle soit finie : le modèle ne change pas pendant que la fenêtre le copie.</p>
 *
 * <p>Invariant : la fenêtre ne modifie jamais la partie ; les clics du joueur deviennent des
 * réponses à la {@link SaisieJoueur}, comme les saisies de la console.</p>
 */
public final class FenetrePlateau extends JFrame implements ObservateurPartie, EcouteQuestions {

    private static final long serialVersionUID = 1L;

    /** Message affiché tant qu'aucun événement n'a décrit l'état de la partie. */
    private static final String MESSAGE_ATTENTE = "Partie en préparation";

    /** Ligne d'état en haut de la fenêtre. */
    private final JLabel etat = new JLabel(MESSAGE_ATTENTE, SwingConstants.CENTER);

    /** Ligne d'information : cartes restantes dans les pioches et la défausse. */
    private final JLabel infos = new JLabel(" ", SwingConstants.CENTER);

    /** Zone des neuf bornes, reconstruite à chaque nouvelle partie. */
    private final JPanel plateau = new JPanel(new GridLayout(1, Partie.NOMBRE_BORNES, 4, 0));

    /** Main du joueur et boutons de réponse. */
    private final ZoneJoueur zone;

    /** Dernière partie notifiée, lue par le fil de la partie pour copier la main. */
    private volatile transient Partie partieCourante;

    /**
     * Crée la fenêtre, l'abonne à la partie du contrôleur et à la saisie.
     *
     * @param controleur contrôleur de la partie à afficher
     * @param saisie canal qui reçoit les réponses du joueur
     */
    public FenetrePlateau(final ControleurPartie controleur, final SaisieJoueur saisie) {
        super("Schotten Totten");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        zone = new ZoneJoueur(saisie);
        etat.setFont(etat.getFont().deriveFont(Font.BOLD, 16f));
        etat.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        plateau.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        plateau.setBackground(new Color(0xD7CCC8));
        final JPanel entete = new JPanel(new GridLayout(2, 1));
        entete.add(etat);
        entete.add(infos);
        add(entete, BorderLayout.NORTH);
        add(plateau, BorderLayout.CENTER);
        add(zone, BorderLayout.SOUTH);
        saisie.setEcoute(this);
        controleur.ajouterObservateur(this);
        pack();
        positionner();
    }

    /** Centre la fenêtre sur l'écran, sans jamais la laisser déborder de la zone utilisable. */
    private void positionner() {
        setLocationRelativeTo(null);
        final Rectangle ecran = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        final int x = Math.max(ecran.x, Math.min(getX(), ecran.x + ecran.width - getWidth()));
        final int y = Math.max(ecran.y, Math.min(getY(), ecran.y + ecran.height - getHeight()));
        setLocation(x, y);
    }

    /**
     * Ouvre la fenêtre, abonnée à la partie du contrôleur, à côté de la vue console.
     *
     * <p>L'appel attend que la fenêtre soit créée : elle est alors déjà abonnée quand la partie
     * démarre, et reçoit donc l'événement {@link EvenementPartie#PARTIE_INITIALISEE}.</p>
     *
     * @param controleur contrôleur de la partie à afficher
     * @param saisie canal qui reçoit les réponses du joueur
     * @return la fenêtre ouverte
     */
    public static FenetrePlateau ouvrir(final ControleurPartie controleur,
            final SaisieJoueur saisie) {
        final FenetrePlateau[] fenetre = new FenetrePlateau[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                fenetre[0] = new FenetrePlateau(controleur, saisie);
                fenetre[0].setVisible(true);
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Impossible d'ouvrir la fenêtre", e.getCause());
        }
        return fenetre[0];
    }

    /**
     * Demande au joueur comment démarrer : nouvelle partie ou chargement de la sauvegarde.
     *
     * @param sauvegardeDisponible {@code true} si une sauvegarde peut être chargée
     * @return le choix du joueur, ou {@code null} s'il a fermé la fenêtre de démarrage
     */
    public ConfigurationPartie demanderConfiguration(final boolean sauvegardeDisponible) {
        return DialogueConfiguration.demander(this, sauvegardeDisponible);
    }

    /** Ferme la fenêtre : le programme s'arrête quand plus aucune fenêtre n'est ouverte. */
    public void fermer() {
        SwingUtilities.invokeLater(this::dispose);
    }

    @Override
    public void miseAJour(final Partie partie, final EvenementPartie evenement) {
        partieCourante = partie;
        if (SwingUtilities.isEventDispatchThread()) {
            redessiner(partie, evenement);
            return;
        }
        try {
            SwingUtilities.invokeAndWait(() -> redessiner(partie, evenement));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Échec du dessin du plateau", e.getCause());
        }
    }

    @Override
    public void questionPosee(final Question question, final String invite) {
        final Partie partie = partieCourante;
        final List<Carte> main = partie == null ? List.of()
                : new ArrayList<>(partie.getJoueurActuel().getMain());
        SwingUtilities.invokeLater(() -> zone.poserQuestion(question, invite, main));
    }

    @Override
    public void messageSignale(final String message) {
        SwingUtilities.invokeLater(() -> zone.signaler(message));
    }

    /** Reconstruit le plateau et la ligne d'état d'après la partie. */
    private void redessiner(final Partie partie, final EvenementPartie evenement) {
        final List<Joueur> joueurs = partie.getJoueurs();
        if (evenement == EvenementPartie.PARTIE_INITIALISEE) {
            plateau.removeAll();
            partie.getBornes().forEach(borne -> {
                final PanneauBorne panneau = new PanneauBorne(borne, joueurs.get(1),
                        joueurs.get(0));
                panneau.surClic(zone::borneCliquee);
                plateau.add(panneau);
            });
            pack();
        } else {
            for (final Component panneau : plateau.getComponents()) {
                ((PanneauBorne) panneau).actualiser();
            }
        }
        etat.setText(texteEtat(partie, evenement));
        infos.setText(texteInfos(partie));
        zone.reinitialiser();
        plateau.repaint();
    }

    /** Écrit la ligne d'information : cartes restant dans chaque pioche et dans la défausse. */
    private static String texteInfos(final Partie partie) {
        final Pioche tactique = partie.getPiocheTactique();
        final StringBuilder texte = new StringBuilder("Pioche Clan : ")
                .append(partie.getPioche().getNombreCartes());
        if (tactique != null) {
            texte.append("   |   Pioche Tactique : ").append(tactique.getNombreCartes());
        }
        return texte.append("   |   Défausse : ").append(partie.getDefausse().getCartes().size())
                .toString();
    }

    /** Écrit la ligne d'état : qui joue, ou qui a gagné. */
    private static String texteEtat(final Partie partie, final EvenementPartie evenement) {
        if (evenement == EvenementPartie.PARTIE_TERMINEE) {
            final Joueur vainqueur = partie.getVainqueur();
            return vainqueur == null ? "Match nul" : "Victoire de " + vainqueur.getNom();
        }
        return "Tour de " + partie.getJoueurActuel().getNom();
    }
}
