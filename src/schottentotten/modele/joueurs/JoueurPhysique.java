package schottentotten.modele.joueurs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.cartes.Ruse;
import schottentotten.modele.cartes.TroupeElite;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;
import schottentotten.persistance.GestionSauvegarde;

/**
 * Joueur humain : il choisit ses coups par l'intermédiaire d'une {@link EntreesJoueur}, fournie
 * par la vue.
 *
 * <p>Les entrées ne sont pas sauvegardées : après un chargement, il faut les rebrancher avec
 * {@link #setEntrees(EntreesJoueur)}.</p>
 */
public class JoueurPhysique extends Joueur {

    /** Canal d'échange avec la vue ; absent d'une sauvegarde. */
    private transient EntreesJoueur entrees;

    /**
     * Crée un joueur humain.
     *
     * @param n nom du joueur
     * @param e canal d'échange avec la vue
     */
    public JoueurPhysique(String n, EntreesJoueur e) {
        super(n);
        this.entrees = e;
    }

    /**
     * Branche le joueur sur un canal d'échange, par exemple après le chargement d'une partie.
     *
     * @param e canal d'échange avec la vue
     */
    public void setEntrees(EntreesJoueur e) {
        this.entrees = e;
    }

    @Override
    public void jouerTour(Partie p) throws SchottenTottenException {
        entrees.afficher("Tour de " + this.getNom());
        afficherMain();
        boolean carteJouee = false;
        boolean aPose = false;
        while (!carteJouee) {
            try {
                entrees.afficher("Entrez l'indice de la carte souhaitée (-1 pour passer ou -2 pour sauvegarder) : ");
                int indiceCarte = entrees.lireEntier();
                if (indiceCarte == -1) {
                    carteJouee = true;
                } else if (indiceCarte == -2) {
                    try {
                        GestionSauvegarde.sauvegarder(p, "sauvegarde.ser");
                        entrees.afficher("Partie sauvegardée !");
                    } catch (IOException e) {
                        entrees.afficher("Erreur de sauvegarde : " + e.getMessage());
                    }
                } else {
                    Carte carteChoisie = elementDe(this.getMain(), indiceCarte, "carte");

                    entrees.afficher("Choisissez le numéro de la borne de 1 à 9 : ");
                    int numeroBorne = entrees.lireEntier();
                    Borne borneChoisie = borneNumero(p, numeroBorne);

                    // Configuration si c'est une Troupe d'Elite
                    if (carteChoisie instanceof TroupeElite) {
                        TroupeElite te = (TroupeElite) carteChoisie;
                        entrees.afficher("Couleur : [0] VERT, [1] MAUVE, [2] BLEU, [3] ROUGE, [4] ORANGE, [5] JAUNE");
                        te.setCouleur(couleurNumero(entrees.lireEntier()));
                        if (!te.getNom().equals("Espion")) {
                            entrees.afficher("Choisissez la force de la carte : ");
                            te.setForce(entrees.lireEntier());
                        }
                    }

                    // Ciblage si c'est une Ruse
                    if (carteChoisie instanceof Ruse) {
                        Ruse ruse = (Ruse) carteChoisie;
                        Joueur adversaire = (p.getJoueurs().get(0) == this) ? p.getJoueurs().get(1)
                                : p.getJoueurs().get(0);

                        if (ruse.getType() == Ruse.Type.CHASSEUR_DE_TETE) {
                            entrees.afficher("Combien de cartes Tactique piocher (0 à 3) ? ");
                            ruse.choisirPioches(entrees.lireEntier());
                        } else if (ruse.getType() == Ruse.Type.BANSHEE) {
                            entrees.afficher("Cartes adverses : " + borneChoisie.getCartesJoueur(adversaire));
                            entrees.afficher("Indice de la carte adverse à défausser : ");
                            ruse.viser(elementDe(borneChoisie.getCartesJoueur(adversaire), entrees.lireEntier(),
                                    "carte adverse"), null);
                        } else if (ruse.getType() == Ruse.Type.STRATEGE) {
                            entrees.afficher("Vos cartes : " + borneChoisie.getCartesJoueur(this));
                            entrees.afficher("Indice de votre carte à déplacer : ");
                            Carte cible = elementDe(borneChoisie.getCartesJoueur(this), entrees.lireEntier(),
                                "carte");
                            entrees.afficher("Borne de destination (1 à 9) : ");
                            ruse.viser(cible, borneNumero(p, entrees.lireEntier()));
                        } else if (ruse.getType() == Ruse.Type.TRAITRE) {
                            entrees.afficher("Cartes adverses : " + borneChoisie.getCartesJoueur(adversaire));
                            entrees.afficher("Indice de la carte adverse à voler : ");
                            Carte cible = elementDe(borneChoisie.getCartesJoueur(adversaire),
                                entrees.lireEntier(), "carte adverse");
                            entrees.afficher("Borne de destination (1 à 9) : ");
                            ruse.viser(cible, borneNumero(p, entrees.lireEntier()));
                        }
                    }

                    p.poserCarte(this, carteChoisie, borneChoisie);

                    // Remise des 2 cartes après un Chasseur de Tête
                    if (carteChoisie instanceof Ruse && ((Ruse) carteChoisie).getType() == Ruse.Type.CHASSEUR_DE_TETE) {
                        while (true) {
                            try {
                                afficherMain();
                                List<Carte> aRemettre = new ArrayList<>();
                                entrees.afficher("Indice de la 1ère carte à remettre sous la pioche : ");
                                aRemettre.add(elementDe(this.getMain(), entrees.lireEntier(), "carte"));
                                entrees.afficher("Indice de la 2ème carte à remettre sous la pioche : ");
                                aRemettre.add(elementDe(this.getMain(), entrees.lireEntier(), "carte"));
                                ((Ruse) carteChoisie).remettre(p, aRemettre);
                                break;
                            } catch (Exception e) {
                                entrees.afficher("Choix invalide, recommencez.");
                            }
                        }
                    }

                    aPose = true;
                    carteJouee = true;
                }
            } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
                entrees.afficher("Choix invalide : " + e.getMessage());
            } catch (CoupInvalideException e) {
                entrees.afficher("Coup refusé : " + e.getMessage());
            }
        }

        try {
            if (peutRevendiquer(p) && demanderRevendication()) {
                entrees.afficher("Indiquez la borne choisie (entre 1 et 9) : ");
                int numeroBorneARevendiquer = entrees.lireEntier();
                Borne borneARevendiquer = borneNumero(p, numeroBorneARevendiquer);
                if (p.revendiquerBorne(borneARevendiquer, this)) {
                    entrees.afficher("Borne " + numeroBorneARevendiquer + " revendiquée !");
                } else {
                    entrees.afficher("Revendication refusée : conditions non remplies.");
                }
            }
        } catch (RevendicationInvalideException e) {
            entrees.afficher("Revendication impossible : " + e.getMessage());
        } catch (IllegalArgumentException e) {
            entrees.afficher("Revendication impossible : " + e.getMessage());
        }

        if (aPose) {
            piocherEnFinDeTour(p);
        }
    }

    /**
     * Pioche la carte de fin de tour, dans la pioche choisie quand la variante tactique en
     * propose deux.
     *
     * @param p partie en cours
     * @throws PiocheException si une pioche est absente
     */
    private void piocherEnFinDeTour(final Partie p) throws PiocheException {
        if (p.getPiocheTactique() != null && !p.getPiocheTactique().estVide() && !p.getPioche().estVide()) {
            entrees.afficher("Piocher dans : [1] Pioche Clan, [2] Pioche Tactique");
            if (entrees.lireEntier() == 2) {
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

    /**
     * Indique si le joueur a une borne à revendiquer : non revendiquée et complète de son côté.
     *
     * @param p partie en cours
     * @return {@code true} si une revendication est envisageable
     */
    private boolean peutRevendiquer(final Partie p) {
        for (Borne b : p.getBornes()) {
            if (!b.estRevendiquee() && b.estPleine(this)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Demande au joueur s'il veut revendiquer une borne.
     *
     * @return {@code true} s'il répond oui
     */
    private boolean demanderRevendication() {
        entrees.afficher("Voulez-vous revendiquer une borne ? [1] : OUI, [0] : NON : ");
        return entrees.lireEntier() == 1;
    }

    /**
     * Donne la borne portant un numéro de 1 à N.
     *
     * @param p      partie en cours
     * @param numero numéro saisi par le joueur
     * @return la borne correspondante
     * @throws IllegalArgumentException si le numéro n'est pas celui d'une borne
     */
    private static Borne borneNumero(final Partie p, final int numero) {
        final int nombre = p.getBornes().size();
        if (numero < 1 || numero > nombre) {
            throw new IllegalArgumentException(
                    "La borne doit être comprise entre 1 et " + nombre + ".");
        }
        return p.getBornes().get(numero - 1);
    }

    /**
     * Donne l'élément d'une liste de cartes à partir de son indice.
     *
     * @param cartes liste de cartes
     * @param indice indice saisi par le joueur
     * @param nom    nom de l'élément, pour le message d'erreur
     * @return la carte à cet indice
     * @throws IllegalArgumentException si l'indice n'existe pas
     */
    private static Carte elementDe(final List<Carte> cartes, final int indice, final String nom) {
        if (cartes.isEmpty()) {
            throw new IllegalArgumentException("Il n'y a aucune " + nom + " à choisir.");
        }
        if (indice < 0 || indice >= cartes.size()) {
            throw new IllegalArgumentException("La " + nom + " doit être comprise entre 0 et "
                    + (cartes.size() - 1) + ".");
        }
        return cartes.get(indice);
    }

    /**
     * Donne la couleur portant un numéro.
     *
     * @param numero numéro saisi par le joueur
     * @return la couleur correspondante
     * @throws IllegalArgumentException si le numéro n'est pas celui d'une couleur
     */
    private static Couleur couleurNumero(final int numero) {
        final Couleur[] couleurs = Couleur.values();
        if (numero < 0 || numero >= couleurs.length) {
            throw new IllegalArgumentException(
                    "La couleur doit être comprise entre 0 et " + (couleurs.length - 1) + ".");
        }
        return couleurs[numero];
    }

    private void afficherMain() {
        entrees.afficher("Votre main :");
        for (int i = 0; i < this.getMain().size(); i++) {
            entrees.afficher("[" + i + "] " + this.getMain().get(i));
        }
    }

}
