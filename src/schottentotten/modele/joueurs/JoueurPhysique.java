package schottentotten.modele.joueurs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.cartes.Ruse;
import schottentotten.modele.cartes.TroupeElite;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;
import schottentotten.persistance.GestionSauvegarde;

/**
 * Joueur humain : il choisit ses coups au clavier.
 */
public class JoueurPhysique extends Joueur {

    /**
     * Crée un joueur humain.
     *
     * @param n nom du joueur
     */
    public JoueurPhysique(String n) {
        super(n);
    }

    @Override
    public void jouerTour(Partie p) throws SchottenTottenException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Tour de " + this.getNom());
        afficherMain();
        boolean carteJouee = false;
        while (!carteJouee) {
            try {
                System.out.println("Entrez l'indice de la carte souhaitée (-1 pour passer ou -2 pour sauvegarder) : ");
                int indiceCarte = scanner.nextInt();
                if (indiceCarte == -1) {
                    carteJouee = true;
                } else if (indiceCarte == -2) {
                    try {
                        GestionSauvegarde.sauvegarder(p, "sauvegarde.ser");
                        System.out.println("Partie sauvegardée !");
                    } catch (IOException e) {
                        System.out.println("Erreur de sauvegarde : " + e.getMessage());
                    }
                } else {
                    Carte carteChoisie = this.getMain().get(indiceCarte);

                    System.out.println("Choisissez le numéro de la borne de 1 à 9 : ");
                    int numeroBorne = scanner.nextInt();
                    Borne borneChoisie = p.getBornes().get(numeroBorne - 1);

                    // Configuration si c'est une Troupe d'Elite
                    if (carteChoisie instanceof TroupeElite) {
                        TroupeElite te = (TroupeElite) carteChoisie;
                        System.out.println("Couleur : [0] VERT, [1] MAUVE, [2] BLEU, [3] ROUGE, [4] ORANGE, [5] JAUNE");
                        te.setCouleur(Couleur.values()[scanner.nextInt()]);
                        if (!te.getNom().equals("Espion")) {
                            System.out.println("Choisissez la force de la carte : ");
                            te.setForce(scanner.nextInt());
                        }
                    }

                    // Ciblage si c'est une Ruse
                    if (carteChoisie instanceof Ruse) {
                        Ruse ruse = (Ruse) carteChoisie;
                        Joueur adversaire = (p.getJoueurs().get(0) == this) ? p.getJoueurs().get(1)
                                : p.getJoueurs().get(0);

                        if (ruse.getType() == Ruse.Type.CHASSEUR_DE_TETE) {
                            System.out.println("Combien de cartes Tactique piocher (0 à 3) ? ");
                            ruse.choisirPioches(scanner.nextInt());
                        } else if (ruse.getType() == Ruse.Type.BANSHEE) {
                            System.out.println("Cartes adverses : " + borneChoisie.getCartesJoueur(adversaire));
                            System.out.println("Indice de la carte adverse à défausser : ");
                            ruse.viser(borneChoisie.getCartesJoueur(adversaire).get(scanner.nextInt()), null);
                        } else if (ruse.getType() == Ruse.Type.STRATEGE) {
                            System.out.println("Vos cartes : " + borneChoisie.getCartesJoueur(this));
                            System.out.println("Indice de votre carte à déplacer : ");
                            Carte cible = borneChoisie.getCartesJoueur(this).get(scanner.nextInt());
                            System.out.println("Borne de destination (1 à 9) : ");
                            ruse.viser(cible, p.getBornes().get(scanner.nextInt() - 1));
                        } else if (ruse.getType() == Ruse.Type.TRAITRE) {
                            System.out.println("Cartes adverses : " + borneChoisie.getCartesJoueur(adversaire));
                            System.out.println("Indice de la carte adverse à voler : ");
                            Carte cible = borneChoisie.getCartesJoueur(adversaire).get(scanner.nextInt());
                            System.out.println("Borne de destination (1 à 9) : ");
                            ruse.viser(cible, p.getBornes().get(scanner.nextInt() - 1));
                        }
                    }

                    p.poserCarte(this, carteChoisie, borneChoisie);

                    // Remise des 2 cartes après un Chasseur de Tête
                    if (carteChoisie instanceof Ruse && ((Ruse) carteChoisie).getType() == Ruse.Type.CHASSEUR_DE_TETE) {
                        while (true) {
                            try {
                                afficherMain();
                                List<Carte> aRemettre = new ArrayList<>();
                                System.out.println("Indice de la 1ère carte à remettre sous la pioche : ");
                                aRemettre.add(this.getMain().get(scanner.nextInt()));
                                System.out.println("Indice de la 2ème carte à remettre sous la pioche : ");
                                aRemettre.add(this.getMain().get(scanner.nextInt()));
                                ((Ruse) carteChoisie).remettre(p, aRemettre);
                                break;
                            } catch (Exception e) {
                                System.out.println("Choix invalide, recommencez.");
                                scanner.nextLine();
                            }
                        }
                    }

                    carteJouee = true;
                }
            } catch (InputMismatchException e) {
                System.out.println("Saisie invalide : veuillez entrer un nombre entier.");
                scanner.nextLine();
            } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
                System.out.println("Choix invalide : " + e.getMessage());
            } catch (CoupInvalideException e) {
                System.out.println("Coup refusé : " + e.getMessage());
            }
        }

        try {
            System.out.println("Voulez-vous revendiquer une borne ? [1] : OUI, [0] : NON : ");
            int revendication = scanner.nextInt();
            if (revendication == 1) {
                System.out.println("Indiquez la borne choisie (entre 1 et 9) : ");
                int numeroBorneARevendiquer = scanner.nextInt();
                Borne borneARevendiquer = p.getBornes().get(numeroBorneARevendiquer - 1);
                if (p.revendiquerBorne(borneARevendiquer, this)) {
                    System.out.println("Borne " + numeroBorneARevendiquer + " revendiquée !");
                } else {
                    System.out.println("Revendication refusée : conditions non remplies.");
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("Saisie invalide, revendication ignorée.");
            scanner.nextLine();
        } catch (RevendicationInvalideException e) {
            System.out.println("Revendication impossible : " + e.getMessage());
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Numéro saisi invalide, revendication impossible.");
        }

        // Choix de la pioche en fin de tour
        if (p.getPiocheTactique() != null && !p.getPiocheTactique().estVide() && !p.getPioche().estVide()) {
            System.out.println("Piocher dans : [1] Pioche Clan, [2] Pioche Tactique");
            if (scanner.nextInt() == 2) {
                this.piocher(p.getPiocheTactique());
            } else {
                this.piocher(p.getPioche());
            }
        } else if (!p.getPioche().estVide()) {
            this.piocher(p.getPioche());
        } else if (p.getPiocheTactique() != null && !p.getPiocheTactique().estVide()) {
            this.piocher(p.getPiocheTactique());
        }
    }

    private void afficherMain() {
        System.out.println("Votre main :");
        for (int i = 0; i < this.getMain().size(); i++) {
            System.out.println("[" + i + "] " + this.getMain().get(i));
        }
    }

}
