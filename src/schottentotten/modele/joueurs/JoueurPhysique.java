package schottentotten.modele.joueurs;

import java.util.InputMismatchException;
import java.util.Scanner;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

public class JoueurPhysique extends Joueur {

    private final Scanner scanner;

    public JoueurPhysique(String n) {
        super(n);
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void jouerTour(Partie p) throws SchottenTottenException {
        System.out.println("Tour de " + this.getNom());
        afficherMain();
        boolean carteJouee = false;
        while (!carteJouee) {
            try {
                System.out.println("Entrez l'indice de la carte souhaitée : ");
                int indiceCarte = scanner.nextInt();
                Carte carteChoisie = this.getMain().get(indiceCarte);

                System.out.println("Choisissez le numéro de la borne de 1 à 9 : ");
                int numeroBorne = scanner.nextInt();
                Borne borneChoisie = p.getBornes().get(numeroBorne - 1);

                this.jouerCarte(carteChoisie, borneChoisie);
                carteJouee = true;
            } catch (InputMismatchException e) {
                System.out.println("Saisie invalide : veuillez entrer un nombre entier.");
                scanner.nextLine();
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Numéro de carte ou de borne hors limites.");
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
                this.revendiquerBorne(borneARevendiquer);
                System.out.println("Borne " + numeroBorneARevendiquer + " revendiquée !");
            }
        } catch (InputMismatchException e) {
            System.out.println("Saisie invalide, revendication ignorée.");
            scanner.nextLine();
        } catch (RevendicationInvalideException e) {
            System.out.println("Revendication impossible : " + e.getMessage());
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Numéro saisi invalide, revendication impossible.");
        }

        this.piocher(p.getPioche());
    }

    private void afficherMain() {
        System.out.println("Votre main :");
        for (int i = 0; i < this.getMain().size(); i++) {
            System.out.println("[" + i + "] " + this.getMain().get(i).getNom());
        }
    }
}