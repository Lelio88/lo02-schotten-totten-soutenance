package schottentotten.modele.joueurs;

import java.util.List;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Humain simulé qui joue une partie entière : il répond aux questions du tour d'après le plateau,
 * comme le ferait quelqu'un au clavier qui ne pose que des cartes Clan.
 *
 * <p>Il repère la question posée par le dernier message affiché. Après un refus, il passe son
 * tour pour ne jamais boucler.</p>
 */
public final class EntreesAutomatiques implements EntreesJoueur {

    /** Joueur que ces entrées pilotent. */
    private final JoueurPhysique joueur;

    /** Dernier message affiché, qui indique la question posée. */
    private String question = "";

    /** Borne choisie pour la carte en cours. */
    private int borneChoisie;

    /** Vrai si le dernier coup a été refusé : on passe alors le tour. */
    private boolean refus;

    /** Compteur qui fait tourner les bornes proposées à la revendication. */
    private int tentatives;

    /**
     * Crée l'humain simulé.
     *
     * @param joueur joueur humain piloté
     */
    public EntreesAutomatiques(final JoueurPhysique joueur) {
        this.joueur = joueur;
    }

    @Override
    public void afficher(final String message) {
        if (message.startsWith("Coup refusé") || message.startsWith("Choix invalide")) {
            refus = true;
        }
        if (message.startsWith("Entrez l'indice de la carte")
                || message.startsWith("Choisissez le numéro")
                || message.startsWith("Voulez-vous revendiquer")
                || message.startsWith("Indiquez la borne")
                || message.startsWith("Piocher dans")) {
            question = message;
        }
    }

    @Override
    public int lireEntier() {
        final Partie partie = Partie.getInstance();
        if (question.startsWith("Entrez l'indice")) {
            return choisirCarte(partie);
        }
        if (question.startsWith("Choisissez le numéro")) {
            return borneChoisie;
        }
        if (question.startsWith("Voulez-vous revendiquer")) {
            return 1;
        }
        if (question.startsWith("Indiquez la borne")) {
            return borneARevendiquer(partie);
        }
        return 1;
    }

    private int choisirCarte(final Partie partie) {
        if (refus) {
            refus = false;
            return -1;
        }
        final List<Carte> main = joueur.getMain();
        for (int i = 0; i < main.size(); i++) {
            if (main.get(i) instanceof CarteClan) {
                for (final Borne borne : partie.getBornes()) {
                    if (!borne.estRevendiquee() && !borne.estPleine(joueur)) {
                        borneChoisie = borne.getNumero();
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private int borneARevendiquer(final Partie partie) {
        final List<Borne> bornes = partie.getBornes();
        for (int i = 0; i < bornes.size(); i++) {
            final Borne borne = bornes.get((tentatives + i) % bornes.size());
            if (!borne.estRevendiquee() && borne.estPleine(joueur)) {
                tentatives = (tentatives + i + 1) % bornes.size();
                return borne.getNumero();
            }
        }
        return 1;
    }
}
