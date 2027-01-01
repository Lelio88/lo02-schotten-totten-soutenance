package schottentotten.vue.gui;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.lang.reflect.InvocationTargetException;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import schottentotten.controleur.ConfigurationPartie;
import schottentotten.controleur.ConfigurationPartie.Comportement;
import schottentotten.controleur.ConfigurationPartie.Mode;

/**
 * Fenêtre de démarrage : nouvelle partie (joueurs, bots, variante, extensions) ou chargement de
 * la sauvegarde.
 *
 * <p>Choix non évident : la fenêtre est modale et le fil du jeu attend sa fermeture, ce qui
 * remplace les menus de la console sans changer l'ordre des questions. Elle ne crée aucun
 * joueur : elle rend une {@link ConfigurationPartie}, ou {@code null} si on la ferme.</p>
 *
 * <p>Invariant : seuls les champs utiles au mode choisi sont actifs.</p>
 */
final class DialogueConfiguration extends JDialog {

    private static final long serialVersionUID = 1L;

    /** Textes des modes, dans l'ordre de {@link Mode#values()}. */
    private static final String[] MODES = {"Joueur contre bot", "Joueur contre joueur",
        "Bot contre bot"};

    /** Textes des comportements, dans l'ordre de {@link Comportement#values()}. */
    private static final String[] COMPORTEMENTS = {"Défensif", "Agressif"};

    private final JRadioButton nouvelle = new JRadioButton("Nouvelle partie", true);
    private final JRadioButton charger = new JRadioButton("Charger la sauvegarde");
    private final JComboBox<String> mode = new JComboBox<>(MODES);
    private final JTextField nom1 = new JTextField("Joueur 1", 12);
    private final JTextField nom2 = new JTextField("Joueur 2", 12);
    private final JComboBox<String> comportement1 = new JComboBox<>(COMPORTEMENTS);
    private final JComboBox<String> comportement2 = new JComboBox<>(COMPORTEMENTS);
    private final JCheckBox variante = new JCheckBox("Variante tactique");
    private final JCheckBox extensions = new JCheckBox("Cartes d'extension");

    /** Choix validé, ou {@code null} si la fenêtre a été fermée sans jouer. */
    private ConfigurationPartie resultat;

    private DialogueConfiguration(final Frame parent, final boolean sauvegardeDisponible) {
        super(parent, "Nouvelle partie", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        final ButtonGroup groupe = new ButtonGroup();
        groupe.add(nouvelle);
        groupe.add(charger);
        charger.setEnabled(sauvegardeDisponible);

        final JPanel champs = new JPanel(new GridLayout(0, 2, 8, 6));
        champs.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        champs.add(nouvelle);
        champs.add(charger);
        champs.add(new JLabel("Mode de jeu"));
        champs.add(mode);
        champs.add(new JLabel("Nom du joueur 1"));
        champs.add(nom1);
        champs.add(new JLabel("Nom du joueur 2"));
        champs.add(nom2);
        champs.add(new JLabel("Comportement du bot 1"));
        champs.add(comportement1);
        champs.add(new JLabel("Comportement du bot 2"));
        champs.add(comportement2);
        champs.add(variante);
        champs.add(extensions);
        add(champs, BorderLayout.CENTER);

        final JButton jouer = new JButton("Jouer");
        final JButton quitter = new JButton("Quitter");
        final JPanel boutons = new JPanel();
        boutons.add(jouer);
        boutons.add(quitter);
        add(boutons, BorderLayout.SOUTH);

        mode.addActionListener(e -> actualiser());
        nouvelle.addActionListener(e -> actualiser());
        charger.addActionListener(e -> actualiser());
        jouer.addActionListener(e -> valider());
        quitter.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(jouer);
        actualiser();
        pack();
        setLocationRelativeTo(parent);
    }

    /**
     * Affiche la fenêtre et attend le choix du joueur.
     *
     * @param parent fenêtre sur laquelle centrer le dialogue
     * @param sauvegardeDisponible {@code true} si une sauvegarde peut être chargée
     * @return le choix validé, ou {@code null} si le joueur a fermé la fenêtre
     */
    static ConfigurationPartie demander(final Frame parent, final boolean sauvegardeDisponible) {
        final ConfigurationPartie[] choix = new ConfigurationPartie[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                final DialogueConfiguration dialogue =
                        new DialogueConfiguration(parent, sauvegardeDisponible);
                dialogue.setVisible(true);
                choix[0] = dialogue.resultat;
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Impossible d'ouvrir la configuration", e.getCause());
        }
        return choix[0];
    }

    /** Active seulement les champs utiles au choix en cours. */
    private void actualiser() {
        final boolean neuve = nouvelle.isSelected();
        final Mode choisi = Mode.values()[mode.getSelectedIndex()];
        mode.setEnabled(neuve);
        nom1.setEnabled(neuve && choisi != Mode.BOT_CONTRE_BOT);
        nom2.setEnabled(neuve && choisi == Mode.JOUEUR_CONTRE_JOUEUR);
        comportement1.setEnabled(neuve && choisi == Mode.BOT_CONTRE_BOT);
        comportement2.setEnabled(neuve && choisi != Mode.JOUEUR_CONTRE_JOUEUR);
        variante.setEnabled(neuve);
        extensions.setEnabled(neuve);
    }

    private void valider() {
        if (charger.isSelected()) {
            resultat = ConfigurationPartie.chargement();
        } else {
            resultat = ConfigurationPartie.nouvelle(Mode.values()[mode.getSelectedIndex()],
                    nom1.getText(), nom2.getText(),
                    Comportement.values()[comportement1.getSelectedIndex()],
                    Comportement.values()[comportement2.getSelectedIndex()],
                    variante.isSelected(), extensions.isSelected());
        }
        dispose();
    }
}
