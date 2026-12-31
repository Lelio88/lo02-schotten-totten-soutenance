package schottentotten.controleur;

import java.util.NoSuchElementException;
import java.util.concurrent.SynchronousQueue;

import schottentotten.modele.joueurs.EntreesJoueur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.vue.gui.VueGUI;

/** Transmet les réponses du clavier ou de la souris au joueur humain. */
public class ControleurSaisie implements EntreesJoueur, Runnable {

    private final EntreesJoueur console;
    private VueGUI fenetre;

    // Une réponse contient le nombre choisi et, si besoin, la borne cliquée.
    private final SynchronousQueue<int[]> reponses = new SynchronousQueue<>();
    private int borneChoisie = 0;

    public ControleurSaisie(EntreesJoueur console) {
        this.console = console;
    }

    public void setFenetre(VueGUI fenetre) {
        this.fenetre = fenetre;
    }

    /** Même branchement pour une nouvelle partie et une sauvegarde. */
    public void brancherJoueurs(ControleurPartie controleur) {
        boolean humain = false;
        for (Joueur joueur : controleur.getPartie().getJoueurs()) {
            if (joueur instanceof JoueurPhysique) {
                ((JoueurPhysique) joueur).setEntrees(this);
                humain = true;
            }
        }
        if (humain) {
            demarrerClavier();
        }
    }

    // Le clavier est lancé une fois les menus de départ terminés.
    public void demarrerClavier() {
        Thread clavier = new Thread(this);
        clavier.setDaemon(true);
        clavier.start();
    }

    @Override
    public void run() {
        try {
            while (true) {
                int choix = console.lireEntier();
                reponses.put(new int[] { choix, 0 });
            }
        } catch (NoSuchElementException e) {
            // Si la console est fermée, la fenêtre reste utilisable.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // offer ne bloque jamais la fenêtre. Un clic sans question est ignoré.
    public boolean repondre(int choix, int borne) {
        return reponses.offer(new int[] { choix, borne });
    }

    // Seule la boucle de la partie attend une réponse.
    private int attendreReponse() {
        try {
            int[] reponse = reponses.take();
            borneChoisie = reponse[1];
            return reponse[0];
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Saisie interrompue", e);
        }
    }

    @Override
    public int lireCarte() {
        fenetre.demanderCarte();
        return attendreReponse();
    }

    @Override
    public int lireBorne() {
        // À la souris, la carte et la borne arrivent ensemble.
        if (borneChoisie != 0) {
            int numero = borneChoisie;
            borneChoisie = 0;
            return numero;
        }
        fenetre.demanderBorne();
        return attendreReponse();
    }

    @Override
    public int lireRevendication() {
        fenetre.demanderRevendication();
        return attendreReponse();
    }

    @Override
    public int lirePioche() {
        fenetre.demanderPioche();
        return attendreReponse();
    }

    @Override
    public int lireEntier() {
        fenetre.demanderChoixSpecial();
        return attendreReponse();
    }

    @Override
    public void afficher(String message) {
        console.afficher(message);
    }

    @Override
    public void signaler(String message) {
        console.afficher(message);
        fenetre.signaler(message);
    }
}
