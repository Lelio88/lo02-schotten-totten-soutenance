package schottentotten.vue.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import schottentotten.controleur.ControleurPartie;
import schottentotten.controleur.ControleurSaisie;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.CarteCombattante;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.ObservateurPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

public class VueGUI implements ObservateurPartie {

	private JFrame frame;
	private JLabel lblJoueur;
	private JLabel lblJoueur1;
	private JLabel lblJoueur2;
	private JLabel lblModes;
	private JButton[] bornes;
	private JLabel lblConsigne;
	private JLabel lblErreur;
	private JButton btnAction;
	private JButton btnSuite;
	private ControleurSaisie saisie;
	private boolean choixCarte;
	private boolean choixBorne;
	private int valeurAction;
	private int valeurSuite;
	private JButton btnVoir;
	private JButton btnMasquer;

	// Premier indice : borne. Deuxième indice : position à partir de la borne.
	private JLabel[][] cartesJ1;
	private JLabel[][] cartesJ2;
	private JButton[] boutonsMain;
	private int carteSelectionnee = -1;

	/**
	 * Create the application.
	 */
	public VueGUI() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setTitle("Schotten Totten");
		frame.setBounds(50, 25, 1040, 635);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);

		lblJoueur = new JLabel("");
		lblJoueur.setHorizontalAlignment(SwingConstants.CENTER);
		lblJoueur.setBounds(16, 10, 990, 30);
		frame.getContentPane().add(lblJoueur);

		btnVoir = new JButton("Voir la main");
		btnVoir.setBounds(20, 422, 140, 32);
		btnVoir.setEnabled(false);
		btnVoir.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				voirMain();
			}
		});
		frame.getContentPane().add(btnVoir);

		btnMasquer = new JButton("Masquer la main");
		btnMasquer.setBounds(170, 422, 147, 32);
		btnMasquer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				masquerMain();
			}
		});
		frame.getContentPane().add(btnMasquer);

		lblJoueur1 = new JLabel("Joueur 1");
		lblJoueur1.setBounds(20, 42, 410, 25);
		frame.getContentPane().add(lblJoueur1);

		lblJoueur2 = new JLabel("Joueur 2");
		lblJoueur2.setBounds(20, 385, 980, 25);
		frame.getContentPane().add(lblJoueur2);

		// Borne 1 et emplacements des deux joueurs.

		JLabel lblHaut1_1 = new JLabel("");
		lblHaut1_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut1_1.setBounds(20, 172, 102, 28);
		lblHaut1_1.setOpaque(true);
		lblHaut1_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut1_1);

		JLabel lblHaut1_2 = new JLabel("");
		lblHaut1_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut1_2.setBounds(20, 139, 102, 28);
		lblHaut1_2.setOpaque(true);
		lblHaut1_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut1_2);

		JLabel lblHaut1_3 = new JLabel("");
		lblHaut1_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut1_3.setBounds(20, 106, 102, 28);
		lblHaut1_3.setOpaque(true);
		lblHaut1_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut1_3);

		JLabel lblHaut1_4 = new JLabel("");
		lblHaut1_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut1_4.setBounds(20, 73, 102, 28);
		lblHaut1_4.setOpaque(true);
		lblHaut1_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut1_4);

		JButton btnBorne1 = new JButton("Borne 1");
		btnBorne1.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne1.setBounds(20, 208, 102, 36);
		btnBorne1.setOpaque(true);
		btnBorne1.setBackground(new Color(55, 66, 79));
		btnBorne1.setForeground(Color.WHITE);
		btnBorne1.setBorderPainted(false);
		btnBorne1.setMargin(new Insets(0, 0, 0, 0));
		btnBorne1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(1);
			}
		});
		frame.getContentPane().add(btnBorne1);

		JLabel lblBas1_1 = new JLabel("");
		lblBas1_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas1_1.setBounds(20, 252, 102, 28);
		lblBas1_1.setOpaque(true);
		lblBas1_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas1_1);

		JLabel lblBas1_2 = new JLabel("");
		lblBas1_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas1_2.setBounds(20, 285, 102, 28);
		lblBas1_2.setOpaque(true);
		lblBas1_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas1_2);

		JLabel lblBas1_3 = new JLabel("");
		lblBas1_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas1_3.setBounds(20, 318, 102, 28);
		lblBas1_3.setOpaque(true);
		lblBas1_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas1_3);

		JLabel lblBas1_4 = new JLabel("");
		lblBas1_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas1_4.setBounds(20, 351, 102, 28);
		lblBas1_4.setOpaque(true);
		lblBas1_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas1_4);

		// Borne 2 et emplacements des deux joueurs.

		JLabel lblHaut2_1 = new JLabel("");
		lblHaut2_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut2_1.setBounds(130, 172, 102, 28);
		lblHaut2_1.setOpaque(true);
		lblHaut2_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut2_1);

		JLabel lblHaut2_2 = new JLabel("");
		lblHaut2_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut2_2.setBounds(130, 139, 102, 28);
		lblHaut2_2.setOpaque(true);
		lblHaut2_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut2_2);

		JLabel lblHaut2_3 = new JLabel("");
		lblHaut2_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut2_3.setBounds(130, 106, 102, 28);
		lblHaut2_3.setOpaque(true);
		lblHaut2_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut2_3);

		JLabel lblHaut2_4 = new JLabel("");
		lblHaut2_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut2_4.setBounds(130, 73, 102, 28);
		lblHaut2_4.setOpaque(true);
		lblHaut2_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut2_4);

		JButton btnBorne2 = new JButton("Borne 2");
		btnBorne2.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne2.setBounds(130, 208, 102, 36);
		btnBorne2.setOpaque(true);
		btnBorne2.setBackground(new Color(55, 66, 79));
		btnBorne2.setForeground(Color.WHITE);
		btnBorne2.setBorderPainted(false);
		btnBorne2.setMargin(new Insets(0, 0, 0, 0));
		btnBorne2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(2);
			}
		});
		frame.getContentPane().add(btnBorne2);

		JLabel lblBas2_1 = new JLabel("");
		lblBas2_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas2_1.setBounds(130, 252, 102, 28);
		lblBas2_1.setOpaque(true);
		lblBas2_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas2_1);

		JLabel lblBas2_2 = new JLabel("");
		lblBas2_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas2_2.setBounds(130, 285, 102, 28);
		lblBas2_2.setOpaque(true);
		lblBas2_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas2_2);

		JLabel lblBas2_3 = new JLabel("");
		lblBas2_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas2_3.setBounds(130, 318, 102, 28);
		lblBas2_3.setOpaque(true);
		lblBas2_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas2_3);

		JLabel lblBas2_4 = new JLabel("");
		lblBas2_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas2_4.setBounds(130, 351, 102, 28);
		lblBas2_4.setOpaque(true);
		lblBas2_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas2_4);

		// Borne 3 et emplacements des deux joueurs.

		JLabel lblHaut3_1 = new JLabel("");
		lblHaut3_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut3_1.setBounds(240, 172, 102, 28);
		lblHaut3_1.setOpaque(true);
		lblHaut3_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut3_1);

		JLabel lblHaut3_2 = new JLabel("");
		lblHaut3_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut3_2.setBounds(240, 139, 102, 28);
		lblHaut3_2.setOpaque(true);
		lblHaut3_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut3_2);

		JLabel lblHaut3_3 = new JLabel("");
		lblHaut3_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut3_3.setBounds(240, 106, 102, 28);
		lblHaut3_3.setOpaque(true);
		lblHaut3_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut3_3);

		JLabel lblHaut3_4 = new JLabel("");
		lblHaut3_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut3_4.setBounds(240, 73, 102, 28);
		lblHaut3_4.setOpaque(true);
		lblHaut3_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut3_4);

		JButton btnBorne3 = new JButton("Borne 3");
		btnBorne3.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne3.setBounds(240, 208, 102, 36);
		btnBorne3.setOpaque(true);
		btnBorne3.setBackground(new Color(55, 66, 79));
		btnBorne3.setForeground(Color.WHITE);
		btnBorne3.setBorderPainted(false);
		btnBorne3.setMargin(new Insets(0, 0, 0, 0));
		btnBorne3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(3);
			}
		});
		frame.getContentPane().add(btnBorne3);

		JLabel lblBas3_1 = new JLabel("");
		lblBas3_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas3_1.setBounds(240, 252, 102, 28);
		lblBas3_1.setOpaque(true);
		lblBas3_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas3_1);

		JLabel lblBas3_2 = new JLabel("");
		lblBas3_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas3_2.setBounds(240, 285, 102, 28);
		lblBas3_2.setOpaque(true);
		lblBas3_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas3_2);

		JLabel lblBas3_3 = new JLabel("");
		lblBas3_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas3_3.setBounds(240, 318, 102, 28);
		lblBas3_3.setOpaque(true);
		lblBas3_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas3_3);

		JLabel lblBas3_4 = new JLabel("");
		lblBas3_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas3_4.setBounds(240, 351, 102, 28);
		lblBas3_4.setOpaque(true);
		lblBas3_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas3_4);

		// Borne 4 et emplacements des deux joueurs.

		JLabel lblHaut4_1 = new JLabel("");
		lblHaut4_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut4_1.setBounds(350, 172, 102, 28);
		lblHaut4_1.setOpaque(true);
		lblHaut4_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut4_1);

		JLabel lblHaut4_2 = new JLabel("");
		lblHaut4_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut4_2.setBounds(350, 139, 102, 28);
		lblHaut4_2.setOpaque(true);
		lblHaut4_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut4_2);

		JLabel lblHaut4_3 = new JLabel("");
		lblHaut4_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut4_3.setBounds(350, 106, 102, 28);
		lblHaut4_3.setOpaque(true);
		lblHaut4_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut4_3);

		JLabel lblHaut4_4 = new JLabel("");
		lblHaut4_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut4_4.setBounds(350, 73, 102, 28);
		lblHaut4_4.setOpaque(true);
		lblHaut4_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut4_4);

		JButton btnBorne4 = new JButton("Borne 4");
		btnBorne4.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne4.setBounds(350, 208, 102, 36);
		btnBorne4.setOpaque(true);
		btnBorne4.setBackground(new Color(55, 66, 79));
		btnBorne4.setForeground(Color.WHITE);
		btnBorne4.setBorderPainted(false);
		btnBorne4.setMargin(new Insets(0, 0, 0, 0));
		btnBorne4.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(4);
			}
		});
		frame.getContentPane().add(btnBorne4);

		JLabel lblBas4_1 = new JLabel("");
		lblBas4_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas4_1.setBounds(350, 252, 102, 28);
		lblBas4_1.setOpaque(true);
		lblBas4_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas4_1);

		JLabel lblBas4_2 = new JLabel("");
		lblBas4_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas4_2.setBounds(350, 285, 102, 28);
		lblBas4_2.setOpaque(true);
		lblBas4_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas4_2);

		JLabel lblBas4_3 = new JLabel("");
		lblBas4_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas4_3.setBounds(350, 318, 102, 28);
		lblBas4_3.setOpaque(true);
		lblBas4_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas4_3);

		JLabel lblBas4_4 = new JLabel("");
		lblBas4_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas4_4.setBounds(350, 351, 102, 28);
		lblBas4_4.setOpaque(true);
		lblBas4_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas4_4);

		// Borne 5 et emplacements des deux joueurs.

		JLabel lblHaut5_1 = new JLabel("");
		lblHaut5_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut5_1.setBounds(460, 172, 102, 28);
		lblHaut5_1.setOpaque(true);
		lblHaut5_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut5_1);

		JLabel lblHaut5_2 = new JLabel("");
		lblHaut5_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut5_2.setBounds(460, 139, 102, 28);
		lblHaut5_2.setOpaque(true);
		lblHaut5_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut5_2);

		JLabel lblHaut5_3 = new JLabel("");
		lblHaut5_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut5_3.setBounds(460, 106, 102, 28);
		lblHaut5_3.setOpaque(true);
		lblHaut5_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut5_3);

		JLabel lblHaut5_4 = new JLabel("");
		lblHaut5_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut5_4.setBounds(460, 73, 102, 28);
		lblHaut5_4.setOpaque(true);
		lblHaut5_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut5_4);

		JButton btnBorne5 = new JButton("Borne 5");
		btnBorne5.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne5.setBounds(460, 208, 102, 36);
		btnBorne5.setOpaque(true);
		btnBorne5.setBackground(new Color(55, 66, 79));
		btnBorne5.setForeground(Color.WHITE);
		btnBorne5.setBorderPainted(false);
		btnBorne5.setMargin(new Insets(0, 0, 0, 0));
		btnBorne5.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(5);
			}
		});
		frame.getContentPane().add(btnBorne5);

		JLabel lblBas5_1 = new JLabel("");
		lblBas5_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas5_1.setBounds(460, 252, 102, 28);
		lblBas5_1.setOpaque(true);
		lblBas5_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas5_1);

		JLabel lblBas5_2 = new JLabel("");
		lblBas5_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas5_2.setBounds(460, 285, 102, 28);
		lblBas5_2.setOpaque(true);
		lblBas5_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas5_2);

		JLabel lblBas5_3 = new JLabel("");
		lblBas5_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas5_3.setBounds(460, 318, 102, 28);
		lblBas5_3.setOpaque(true);
		lblBas5_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas5_3);

		JLabel lblBas5_4 = new JLabel("");
		lblBas5_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas5_4.setBounds(460, 351, 102, 28);
		lblBas5_4.setOpaque(true);
		lblBas5_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas5_4);

		// Borne 6 et emplacements des deux joueurs.

		JLabel lblHaut6_1 = new JLabel("");
		lblHaut6_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut6_1.setBounds(570, 172, 102, 28);
		lblHaut6_1.setOpaque(true);
		lblHaut6_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut6_1);

		JLabel lblHaut6_2 = new JLabel("");
		lblHaut6_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut6_2.setBounds(570, 139, 102, 28);
		lblHaut6_2.setOpaque(true);
		lblHaut6_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut6_2);

		JLabel lblHaut6_3 = new JLabel("");
		lblHaut6_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut6_3.setBounds(570, 106, 102, 28);
		lblHaut6_3.setOpaque(true);
		lblHaut6_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut6_3);

		JLabel lblHaut6_4 = new JLabel("");
		lblHaut6_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut6_4.setBounds(570, 73, 102, 28);
		lblHaut6_4.setOpaque(true);
		lblHaut6_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut6_4);

		JButton btnBorne6 = new JButton("Borne 6");
		btnBorne6.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne6.setBounds(570, 208, 102, 36);
		btnBorne6.setOpaque(true);
		btnBorne6.setBackground(new Color(55, 66, 79));
		btnBorne6.setForeground(Color.WHITE);
		btnBorne6.setBorderPainted(false);
		btnBorne6.setMargin(new Insets(0, 0, 0, 0));
		btnBorne6.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(6);
			}
		});
		frame.getContentPane().add(btnBorne6);

		JLabel lblBas6_1 = new JLabel("");
		lblBas6_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas6_1.setBounds(570, 252, 102, 28);
		lblBas6_1.setOpaque(true);
		lblBas6_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas6_1);

		JLabel lblBas6_2 = new JLabel("");
		lblBas6_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas6_2.setBounds(570, 285, 102, 28);
		lblBas6_2.setOpaque(true);
		lblBas6_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas6_2);

		JLabel lblBas6_3 = new JLabel("");
		lblBas6_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas6_3.setBounds(570, 318, 102, 28);
		lblBas6_3.setOpaque(true);
		lblBas6_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas6_3);

		JLabel lblBas6_4 = new JLabel("");
		lblBas6_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas6_4.setBounds(570, 351, 102, 28);
		lblBas6_4.setOpaque(true);
		lblBas6_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas6_4);

		// Borne 7 et emplacements des deux joueurs.

		JLabel lblHaut7_1 = new JLabel("");
		lblHaut7_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut7_1.setBounds(680, 172, 102, 28);
		lblHaut7_1.setOpaque(true);
		lblHaut7_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut7_1);

		JLabel lblHaut7_2 = new JLabel("");
		lblHaut7_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut7_2.setBounds(680, 139, 102, 28);
		lblHaut7_2.setOpaque(true);
		lblHaut7_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut7_2);

		JLabel lblHaut7_3 = new JLabel("");
		lblHaut7_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut7_3.setBounds(680, 106, 102, 28);
		lblHaut7_3.setOpaque(true);
		lblHaut7_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut7_3);

		JLabel lblHaut7_4 = new JLabel("");
		lblHaut7_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut7_4.setBounds(680, 73, 102, 28);
		lblHaut7_4.setOpaque(true);
		lblHaut7_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut7_4);

		JButton btnBorne7 = new JButton("Borne 7");
		btnBorne7.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne7.setBounds(680, 208, 102, 36);
		btnBorne7.setOpaque(true);
		btnBorne7.setBackground(new Color(55, 66, 79));
		btnBorne7.setForeground(Color.WHITE);
		btnBorne7.setBorderPainted(false);
		btnBorne7.setMargin(new Insets(0, 0, 0, 0));
		btnBorne7.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(7);
			}
		});
		frame.getContentPane().add(btnBorne7);

		JLabel lblBas7_1 = new JLabel("");
		lblBas7_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas7_1.setBounds(680, 252, 102, 28);
		lblBas7_1.setOpaque(true);
		lblBas7_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas7_1);

		JLabel lblBas7_2 = new JLabel("");
		lblBas7_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas7_2.setBounds(680, 285, 102, 28);
		lblBas7_2.setOpaque(true);
		lblBas7_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas7_2);

		JLabel lblBas7_3 = new JLabel("");
		lblBas7_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas7_3.setBounds(680, 318, 102, 28);
		lblBas7_3.setOpaque(true);
		lblBas7_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas7_3);

		JLabel lblBas7_4 = new JLabel("");
		lblBas7_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas7_4.setBounds(680, 351, 102, 28);
		lblBas7_4.setOpaque(true);
		lblBas7_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas7_4);

		// Borne 8 et emplacements des deux joueurs.

		JLabel lblHaut8_1 = new JLabel("");
		lblHaut8_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut8_1.setBounds(790, 172, 102, 28);
		lblHaut8_1.setOpaque(true);
		lblHaut8_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut8_1);

		JLabel lblHaut8_2 = new JLabel("");
		lblHaut8_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut8_2.setBounds(790, 139, 102, 28);
		lblHaut8_2.setOpaque(true);
		lblHaut8_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut8_2);

		JLabel lblHaut8_3 = new JLabel("");
		lblHaut8_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut8_3.setBounds(790, 106, 102, 28);
		lblHaut8_3.setOpaque(true);
		lblHaut8_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut8_3);

		JLabel lblHaut8_4 = new JLabel("");
		lblHaut8_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut8_4.setBounds(790, 73, 102, 28);
		lblHaut8_4.setOpaque(true);
		lblHaut8_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut8_4);

		JButton btnBorne8 = new JButton("Borne 8");
		btnBorne8.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne8.setBounds(790, 208, 102, 36);
		btnBorne8.setOpaque(true);
		btnBorne8.setBackground(new Color(55, 66, 79));
		btnBorne8.setForeground(Color.WHITE);
		btnBorne8.setBorderPainted(false);
		btnBorne8.setMargin(new Insets(0, 0, 0, 0));
		btnBorne8.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(8);
			}
		});
		frame.getContentPane().add(btnBorne8);

		JLabel lblBas8_1 = new JLabel("");
		lblBas8_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas8_1.setBounds(790, 252, 102, 28);
		lblBas8_1.setOpaque(true);
		lblBas8_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas8_1);

		JLabel lblBas8_2 = new JLabel("");
		lblBas8_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas8_2.setBounds(790, 285, 102, 28);
		lblBas8_2.setOpaque(true);
		lblBas8_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas8_2);

		JLabel lblBas8_3 = new JLabel("");
		lblBas8_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas8_3.setBounds(790, 318, 102, 28);
		lblBas8_3.setOpaque(true);
		lblBas8_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas8_3);

		JLabel lblBas8_4 = new JLabel("");
		lblBas8_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas8_4.setBounds(790, 351, 102, 28);
		lblBas8_4.setOpaque(true);
		lblBas8_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas8_4);

		// Borne 9 et emplacements des deux joueurs.

		JLabel lblHaut9_1 = new JLabel("");
		lblHaut9_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut9_1.setBounds(900, 172, 102, 28);
		lblHaut9_1.setOpaque(true);
		lblHaut9_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut9_1);

		JLabel lblHaut9_2 = new JLabel("");
		lblHaut9_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut9_2.setBounds(900, 139, 102, 28);
		lblHaut9_2.setOpaque(true);
		lblHaut9_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut9_2);

		JLabel lblHaut9_3 = new JLabel("");
		lblHaut9_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut9_3.setBounds(900, 106, 102, 28);
		lblHaut9_3.setOpaque(true);
		lblHaut9_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut9_3);

		JLabel lblHaut9_4 = new JLabel("");
		lblHaut9_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblHaut9_4.setBounds(900, 73, 102, 28);
		lblHaut9_4.setOpaque(true);
		lblHaut9_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblHaut9_4);

		JButton btnBorne9 = new JButton("Borne 9");
		btnBorne9.setHorizontalAlignment(SwingConstants.CENTER);
		btnBorne9.setBounds(900, 208, 102, 36);
		btnBorne9.setOpaque(true);
		btnBorne9.setBackground(new Color(55, 66, 79));
		btnBorne9.setForeground(Color.WHITE);
		btnBorne9.setBorderPainted(false);
		btnBorne9.setMargin(new Insets(0, 0, 0, 0));
		btnBorne9.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cliquerBorne(9);
			}
		});
		frame.getContentPane().add(btnBorne9);

		JLabel lblBas9_1 = new JLabel("");
		lblBas9_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas9_1.setBounds(900, 252, 102, 28);
		lblBas9_1.setOpaque(true);
		lblBas9_1.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas9_1);

		JLabel lblBas9_2 = new JLabel("");
		lblBas9_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas9_2.setBounds(900, 285, 102, 28);
		lblBas9_2.setOpaque(true);
		lblBas9_2.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas9_2);

		JLabel lblBas9_3 = new JLabel("");
		lblBas9_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas9_3.setBounds(900, 318, 102, 28);
		lblBas9_3.setOpaque(true);
		lblBas9_3.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas9_3);

		JLabel lblBas9_4 = new JLabel("");
		lblBas9_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblBas9_4.setBounds(900, 351, 102, 28);
		lblBas9_4.setOpaque(true);
		lblBas9_4.setBackground(Color.WHITE);
		frame.getContentPane().add(lblBas9_4);

		lblConsigne = new JLabel("Configuration dans la console");
		lblConsigne.setHorizontalAlignment(SwingConstants.CENTER);
		lblConsigne.setBounds(324, 422, 369, 32);
		frame.getContentPane().add(lblConsigne);

		btnAction = new JButton("Revendiquer");
		btnAction.setBounds(700, 422, 146, 32);
		btnAction.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				envoyer(valeurAction, 0);
			}
		});
		frame.getContentPane().add(btnAction);

		btnSuite = new JButton("Continuer");
		btnSuite.setBounds(856, 422, 146, 32);
		btnSuite.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				envoyer(valeurSuite, 0);
			}
		});
		frame.getContentPane().add(btnSuite);

		lblErreur = new JLabel("");
		lblErreur.setBounds(20, 539, 982, 30);
		lblErreur.setHorizontalAlignment(SwingConstants.CENTER);
		lblErreur.setForeground(new Color(148, 35, 29));
		frame.getContentPane().add(lblErreur);

		// Main du joueur.
		JPanel panelMain = new JPanel();
		panelMain.setBounds(16, 472, 990, 54);
		panelMain.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 0));
		frame.getContentPane().add(panelMain);

		JButton btnCarte1 = new JButton("Carte 1");
		btnCarte1.setPreferredSize(new Dimension(126, 54));
		btnCarte1.setOpaque(true);
		btnCarte1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectionnerCarte(0);
			}
		});
		panelMain.add(btnCarte1);

		JButton btnCarte2 = new JButton("Carte 2");
		btnCarte2.setPreferredSize(new Dimension(126, 54));
		btnCarte2.setOpaque(true);
		btnCarte2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectionnerCarte(1);
			}
		});
		panelMain.add(btnCarte2);

		JButton btnCarte3 = new JButton("Carte 3");
		btnCarte3.setPreferredSize(new Dimension(126, 54));
		btnCarte3.setOpaque(true);
		btnCarte3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectionnerCarte(2);
			}
		});
		panelMain.add(btnCarte3);

		JButton btnCarte4 = new JButton("Carte 4");
		btnCarte4.setPreferredSize(new Dimension(126, 54));
		btnCarte4.setOpaque(true);
		btnCarte4.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectionnerCarte(3);
			}
		});
		panelMain.add(btnCarte4);

		JButton btnCarte5 = new JButton("Carte 5");
		btnCarte5.setPreferredSize(new Dimension(126, 54));
		btnCarte5.setOpaque(true);
		btnCarte5.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectionnerCarte(4);
			}
		});
		panelMain.add(btnCarte5);

		JButton btnCarte6 = new JButton("Carte 6");
		btnCarte6.setPreferredSize(new Dimension(126, 54));
		btnCarte6.setOpaque(true);
		btnCarte6.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectionnerCarte(5);
			}
		});
		panelMain.add(btnCarte6);

		JButton btnCarte7 = new JButton("Carte 7");
		btnCarte7.setPreferredSize(new Dimension(126, 54));
		btnCarte7.setOpaque(true);
		btnCarte7.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectionnerCarte(6);
			}
		});
		panelMain.add(btnCarte7);

		lblModes = new JLabel("");
		lblModes.setHorizontalAlignment(SwingConstants.RIGHT);
		lblModes.setBounds(440, 42, 562, 25);
		frame.getContentPane().add(lblModes);

		// On regroupe les composants existants pour pouvoir les actualiser.
		bornes = new JButton[] { btnBorne1, btnBorne2, btnBorne3, btnBorne4, btnBorne5,
				btnBorne6, btnBorne7, btnBorne8, btnBorne9 };

		cartesJ1 = new JLabel[][] {
			{ lblHaut1_1, lblHaut1_2, lblHaut1_3, lblHaut1_4 },
			{ lblHaut2_1, lblHaut2_2, lblHaut2_3, lblHaut2_4 },
			{ lblHaut3_1, lblHaut3_2, lblHaut3_3, lblHaut3_4 },
			{ lblHaut4_1, lblHaut4_2, lblHaut4_3, lblHaut4_4 },
			{ lblHaut5_1, lblHaut5_2, lblHaut5_3, lblHaut5_4 },
			{ lblHaut6_1, lblHaut6_2, lblHaut6_3, lblHaut6_4 },
			{ lblHaut7_1, lblHaut7_2, lblHaut7_3, lblHaut7_4 },
			{ lblHaut8_1, lblHaut8_2, lblHaut8_3, lblHaut8_4 },
			{ lblHaut9_1, lblHaut9_2, lblHaut9_3, lblHaut9_4 }
		};

		cartesJ2 = new JLabel[][] {
			{ lblBas1_1, lblBas1_2, lblBas1_3, lblBas1_4 },
			{ lblBas2_1, lblBas2_2, lblBas2_3, lblBas2_4 },
			{ lblBas3_1, lblBas3_2, lblBas3_3, lblBas3_4 },
			{ lblBas4_1, lblBas4_2, lblBas4_3, lblBas4_4 },
			{ lblBas5_1, lblBas5_2, lblBas5_3, lblBas5_4 },
			{ lblBas6_1, lblBas6_2, lblBas6_3, lblBas6_4 },
			{ lblBas7_1, lblBas7_2, lblBas7_3, lblBas7_4 },
			{ lblBas8_1, lblBas8_2, lblBas8_3, lblBas8_4 },
			{ lblBas9_1, lblBas9_2, lblBas9_3, lblBas9_4 }
		};

		boutonsMain = new JButton[] { btnCarte1, btnCarte2, btnCarte3, btnCarte4,
				btnCarte5, btnCarte6, btnCarte7 };
	}

	// Ouverture depuis le Main de la console, avant la première notification.
	public static void ouvrir(ControleurPartie controleur, ControleurSaisie saisie) {
		executerSurSwing(new Runnable() {
			public void run() {
				VueGUI vue = new VueGUI();
				vue.saisie = saisie;
				saisie.setFenetre(vue);
				controleur.ajouterObservateur(vue);
				vue.fermerQuestion();
				vue.masquerMain();
				for (int i = 0; i < Partie.NOMBRE_BORNES; i++) {
					vue.cartesJ1[i][3].setVisible(false);
					vue.cartesJ2[i][3].setVisible(false);
				}
				vue.frame.setVisible(true);
			}
		});
	}

	// La console attend que Swing ait fini de lire la partie avant le coup suivant.
	private static void executerSurSwing(Runnable action) {
		if (EventQueue.isDispatchThread()) {
			action.run();
		} else {
			try {
				EventQueue.invokeAndWait(action);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IllegalStateException(e);
			} catch (InvocationTargetException e) {
				throw new IllegalStateException(e.getCause());
			}
		}
	}

	@Override
	public void miseAJour(Partie partie, EvenementPartie evenement) {
		executerSurSwing(new Runnable() {
			public void run() {
				actualiserPlateau(partie, evenement);
			}
		});
	}

	private void actualiserPlateau(Partie partie, EvenementPartie evenement) {
		Joueur joueur1 = partie.getJoueurs().get(0);
		Joueur joueur2 = partie.getJoueurs().get(1);
		lblJoueur1.setText("Joueur 1 - " + joueur1.getNom());
		lblJoueur2.setText("Joueur 2 - " + joueur2.getNom());

		String modes = "";
		for (int i = 0; i < bornes.length; i++) {
			Borne borne = partie.getBornes().get(i);
			afficherBorne(bornes[i], borne, joueur1);

			if (borne.getModeCombat() != null) {
				if (!modes.isEmpty()) {
					modes = modes + "     |     ";
				}
				modes = modes + "Borne " + borne.getNumero() + " : " + borne.getModeCombat().getNom();
			}

			afficherCote(cartesJ1[i], borne, joueur1);
			afficherCote(cartesJ2[i], borne, joueur2);
		}

		lblModes.setText(modes);

		masquerMain();
		fermerQuestion();
		btnVoir.setEnabled(false);
		lblErreur.setText("");
		if (evenement == EvenementPartie.PARTIE_TERMINEE) {
			lblJoueur.setText("Victoire de " + partie.getVainqueur().getNom());
			btnVoir.setEnabled(false);
		} else {
			Joueur joueur = partie.getJoueurActuel();
			lblJoueur.setText("Au tour de " + joueur.getNom());
			if (joueur instanceof JoueurPhysique) {
				preparerMain(joueur.getMain());
			} else {
				lblConsigne.setText("Tour de l'ordinateur");
			}
		}
	}

	private void afficherBorne(JButton bouton, Borne borne, Joueur joueur1) {
		String nom = "Borne " + borne.getNumero();

		if (!borne.estRevendiquee()) {
			bouton.setText(nom);
			bouton.setBackground(new Color(55, 66, 79));
		} else if (borne.getRevendiqueePar() == joueur1) {
			bouton.setText(nom + " - J1");
			bouton.setBackground(new Color(35, 91, 151));
		} else {
			bouton.setText(nom + " - J2");
			bouton.setBackground(new Color(134, 64, 108));
		}
	}

	private void afficherCote(JLabel[] cases, Borne borne, Joueur joueur) {
		List<Carte> cartes = borne.getCartesJoueur(joueur);
		for (int i = 0; i < cases.length; i++) {
			// Combat de Boue autorise une quatrième carte.
			cases[i].setVisible(i < borne.getCapacite());
			if (i < cartes.size()) {
				Carte carte = cartes.get(i);
				cases[i].setText(texteCarte(carte));
				cases[i].setBackground(couleurCarte(carte));
				cases[i].setToolTipText(infoCarte(carte));
			} else {
				cases[i].setText("");
				cases[i].setBackground(Color.WHITE);
				cases[i].setToolTipText(null);
			}
		}
	}

	private void preparerMain(List<Carte> main) {
		btnVoir.setEnabled(!main.isEmpty());

		for (int i = 0; i < boutonsMain.length; i++) {
			JButton bouton = boutonsMain[i];
			if (i < main.size()) {
				Carte carte = main.get(i);
				bouton.setText(texteCarte(carte));
				bouton.setBackground(couleurCarte(carte));
				bouton.setToolTipText(infoCarte(carte));
				bouton.setEnabled(true);
			} else {
				bouton.setText("");
				bouton.setToolTipText(null);
				bouton.setEnabled(false);
			}
		}
	}

	private void voirMain() {
		for (int i = 0; i < boutonsMain.length; i++) {
			boutonsMain[i].setVisible(boutonsMain[i].isEnabled());
		}
		btnMasquer.setEnabled(true);
	}

	private void masquerMain() {
		for (int i = 0; i < boutonsMain.length; i++) {
			boutonsMain[i].setVisible(false);
		}
		btnMasquer.setEnabled(false);
		annulerSelection();
	}

	private void annulerSelection() {
		carteSelectionnee = -1;
		for (int i = 0; i < boutonsMain.length; i++) {
			boutonsMain[i].setBorder(BorderFactory.createLineBorder(Color.GRAY));
		}
	}

	// Les boutons d'action servent aussi au choix de la pioche.
	private void fermerQuestion() {
		choixCarte = false;
		choixBorne = false;
		btnAction.setVisible(false);
		btnSuite.setVisible(false);
		lblConsigne.setText("");
	}

	public void demanderCarte() {
		executerSurSwing(new Runnable() {
			public void run() {
				fermerQuestion();
				choixCarte = true;
				lblConsigne.setText("Choisis une carte puis une borne");
				btnAction.setText("Passer");
				valeurAction = -1;
				btnAction.setVisible(true);
			}
		});
	}

	public void demanderBorne() {
		executerSurSwing(new Runnable() {
			public void run() {
				fermerQuestion();
				annulerSelection();
				choixBorne = true;
				lblConsigne.setText("Clique sur la borne choisie");
			}
		});
	}

	public void demanderRevendication() {
		afficherChoix("Veux-tu revendiquer une borne ?", "Revendiquer", "Continuer", 0);
	}

	public void demanderPioche() {
		afficherChoix("Choisis une pioche", "Pioche Clan", "Pioche Tactique", 2);
	}

	private void afficherChoix(String question, String premier, String second, int valeur) {
		executerSurSwing(new Runnable() {
			public void run() {
				fermerQuestion();
				lblConsigne.setText(question);
				btnAction.setText(premier);
				valeurAction = 1;
				btnSuite.setText(second);
				valeurSuite = valeur;
				btnAction.setVisible(true);
				btnSuite.setVisible(true);
			}
		});
	}

	public void demanderChoixSpecial() {
		executerSurSwing(new Runnable() {
			public void run() {
				fermerQuestion();
				lblConsigne.setText("Choix spécial dans la console");
			}
		});
	}

	public void signaler(String message) {
		executerSurSwing(new Runnable() {
			public void run() {
				fermerQuestion();
				lblErreur.setText(message);
			}
		});
	}

	// Quand on clique sur une carte, on peut encore changer d'avis.
	// Le coup est transmis seulement au clic sur la borne.
	private void cliquerBorne(int numero) {
		if (choixCarte) {
			if (carteSelectionnee == -1) {
				lblErreur.setText("Affiche ta main et choisis une carte.");
			} else {
				envoyer(carteSelectionnee, numero);
			}
		} else if (choixBorne) {
			envoyer(numero, 0);
		}
	}

	private void envoyer(int reponse, int borne) {
		if (saisie.repondre(reponse, borne)) {
			fermerQuestion();
			lblErreur.setText("");
		} else {
			lblErreur.setText("Choix non transmis. Vérifie la consigne et réessaie.");
		}
	}

	private void selectionnerCarte(int indice) {
		if (!choixCarte) {
			return;
		}
		lblErreur.setText("");
		int ancienneSelection = carteSelectionnee;
		annulerSelection();
		if (indice != ancienneSelection) {
			carteSelectionnee = indice;
			JButton bouton = boutonsMain[indice];
			bouton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
		}
	}

	// Le nom complet d'une carte spéciale peut dépasser la largeur de la case.
	private String infoCarte(Carte carte) {
		if (carte instanceof CarteClan) {
			return null;
		}
		return carte.toString();
	}

	private String texteCarte(Carte carte) {
		if (carte instanceof CarteCombattante) {
			CarteCombattante combattante = (CarteCombattante) carte;
			if (combattante.getCouleur() != null) {
				return combattante.getCouleur() + " " + combattante.getForce();
			}
		}
		return carte.getNom();
	}

	private Color couleurCarte(Carte carte) {
		if (carte instanceof CarteCombattante) {
			CarteCombattante combattante = (CarteCombattante) carte;
			Couleur couleur = combattante.getCouleur();
			if (couleur == Couleur.ROUGE) {
				return new Color(255, 156, 156);
			} else if (couleur == Couleur.BLEU) {
				return new Color(145, 202, 255);
			} else if (couleur == Couleur.VERT) {
				return new Color(144, 221, 175);
			} else if (couleur == Couleur.MAUVE) {
				return new Color(205, 178, 246);
			} else if (couleur == Couleur.JAUNE) {
				return new Color(255, 232, 123);
			} else if (couleur == Couleur.ORANGE) {
				return new Color(255, 186, 114);
			}
		}
		// Les cartes sans couleur de clan gardent un fond gris clair.
		return new Color(222, 225, 230);
	}
}
