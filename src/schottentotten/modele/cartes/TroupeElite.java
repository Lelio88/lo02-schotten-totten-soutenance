package schottentotten.modele.cartes;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Représente une carte Tactique de type Troupe d'Élite (Joker, Espion ou Porte-Bouclier).
 */
public class TroupeElite extends CarteTactique implements CarteCombattante {

    /** Force fixe d'un Espion. */
    public static final int FORCE_ESPION = 7;

    /** Force maximale d'un Porte-Bouclier. */
    public static final int FORCE_MAX_PORTE_BOUCLIER = 3;

    /** Force minimale d'une troupe d'élite. */
    public static final int FORCE_MIN = 1;

    /** Force maximale d'une troupe d'élite. */
    public static final int FORCE_MAX = 9;

    /** Couleur choisie, {@code null} tant que le joueur n'en a pas choisi. */
    private Couleur couleur;

    /** Force choisie, zéro tant que le joueur n'en a pas choisi (sauf pour l'Espion). */
    private int force;

    /**
     * Crée une troupe d'élite non configurée : l'Espion reçoit sa force fixe, les autres
     * troupes attendent le choix du joueur.
     *
     * @param nom nom de la troupe (Joker, Espion ou Porte-Bouclier)
     */
    public TroupeElite(String nom) {
        super(nom);
        if ("Espion".equalsIgnoreCase(nom)) {
            this.force = FORCE_ESPION;
        }
    }

    /**
     * Crée une troupe d'élite déjà configurée.
     *
     * @param nom nom de la troupe
     * @param c   couleur de la troupe
     * @param f   force de la troupe
     */
    public TroupeElite(String nom, Couleur c, int f) {
        super(nom);
        this.couleur = c;
        this.force = f;
    }

    @Override
    public Couleur getCouleur() {
        return this.couleur;
    }

    /**
     * Choisit la couleur de la troupe.
     *
     * @param couleur couleur choisie
     */
    public void setCouleur(Couleur couleur) {
        this.couleur = couleur;
    }

    @Override
    public int getForce() {
        return this.force;
    }

    /**
     * Choisit la force de la troupe.
     *
     * @param force force choisie, entre {@value #FORCE_MIN} et {@value #FORCE_MAX}
     * @throws IllegalArgumentException si la force est hors limites, différente de 7 pour un
     *         Espion ou supérieure à 3 pour un Porte-Bouclier
     */
    public void setForce(int force) {
        if (force < FORCE_MIN || force > FORCE_MAX) {
            throw new IllegalArgumentException("Force invalide pour une Troupe d'Élite : " + force);
        }
        if ("Espion".equalsIgnoreCase(this.getNom()) && force != FORCE_ESPION) {
            throw new IllegalArgumentException("Un Espion a obligatoirement une force de 7.");
        }
        if ("Porte-Bouclier".equalsIgnoreCase(this.getNom()) && force > FORCE_MAX_PORTE_BOUCLIER) {
            throw new IllegalArgumentException("Un Porte-Bouclier a une force entre 1 et 3.");
        }
        this.force = force;
    }

    @Override
    public boolean estJouableSurBorne(Borne b, Joueur j) {
        if (b == null || j == null || b.estRevendiquee() || b.estPleine(j) || !estConfiguree()) {
            return false;
        }
        // Règle officielle : un joueur ne peut avoir qu'un seul Joker de son côté de la frontière
        if ("Joker".equalsIgnoreCase(this.getNom())) {
            for (Borne borne : Partie.getInstance().getBornes()) {
                for (Carte c : borne.getCartesJoueur(j)) {
                    if (c instanceof TroupeElite && "Joker".equalsIgnoreCase(c.getNom())) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Indique si le joueur a choisi la couleur et la force de la troupe, ce qui est nécessaire
     * pour la poser : sans cela elle ne peut pas entrer dans une formation.
     *
     * @return {@code true} si la couleur est choisie et la force est valide
     */
    public boolean estConfiguree() {
        return couleur != null && force >= FORCE_MIN && force <= FORCE_MAX;
    }

    @Override
    public String toString() {
        if (estConfiguree()) {
            return getNom() + " (" + couleur + " " + force + ")";
        }
        return getNom();
    }

    @Override
    public void appliquerEffet(Borne b, Partie p) throws SchottenTottenException {
        if ("Espion".equalsIgnoreCase(this.getNom())) {
            this.force = FORCE_ESPION;
        }
    }
}