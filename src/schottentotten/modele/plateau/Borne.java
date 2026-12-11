package schottentotten.modele.plateau;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteCombattante;
import schottentotten.modele.cartes.ModeCombat;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import java.io.Serializable;
/**
 * Borne de la frontière : deux côtés (un par joueur) qui reçoivent chacun jusqu'à
 * {@value #CARTES_PAR_COTE} cartes, et un éventuel propriétaire une fois revendiquée.
 *
 * <p>Invariants : un côté ne dépasse jamais sa capacité (trois cartes, quatre sous Combat de Boue) ; une borne revendiquée n'accepte plus
 * aucune carte et ne change plus de propriétaire ; {@link #getPremierJoueurComplet()} désigne le
 * premier joueur dont le côté a atteint sa capacité, ce qui sert à départager les égalités.</p>
 */
public class Borne implements Serializable{

    /** Nombre de cartes qu'un joueur peut poser de son côté d'une borne, hors effet de carte. */
    public static final int CARTES_PAR_COTE = 3;

    /** Numéro de la borne sur la frontière, à partir de 1. */
    private final int numero;

    /** Cartes posées, par joueur, dans l'ordre de pose. */
    private final Map<Joueur, List<Carte>> cartesParJoueur = new HashMap<>();

    /** Joueur propriétaire de la borne, ou {@code null} tant qu'elle n'est pas revendiquée. */
    private Joueur revendiqueePar;

    /** Premier joueur dont le côté a été complété, ou {@code null} si personne ne l'a été. */
    private Joueur premierJoueurComplet;

    /** Mode de combat posé à côté de la borne, ou {@code null} s'il n'y en a pas. */
    private ModeCombat modeCombat;

    /**
     * Crée une borne vide et non revendiquée.
     *
     * @param numero numéro de la borne sur la frontière, strictement positif
     * @throws IllegalArgumentException si le numéro n'est pas strictement positif
     */
    public Borne(final int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Numéro de borne invalide : " + numero);
        }
        this.numero = numero;
    }

    /**
     * Donne le numéro de la borne.
     *
     * @return le numéro, à partir de 1
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Pose une carte du côté d'un joueur.
     *
     * @param carte carte à poser
     * @param joueur joueur dont le côté reçoit la carte
     * @return {@code true} si la carte a été posée, {@code false} si la borne est revendiquée, si
     *         le côté du joueur est plein ou si la carte ne se pose pas d'un côté (elle n'est pas
     *         combattante : mode de combat, ruse)
     */
    public boolean ajouterCarte(final Carte carte, final Joueur joueur) {
        Objects.requireNonNull(carte, "carte");
        Objects.requireNonNull(joueur, "joueur");
        if (estRevendiquee() || estPleine(joueur) || !(carte instanceof CarteCombattante)) {
            return false;
        }
        cartesParJoueur.computeIfAbsent(joueur, j -> new ArrayList<>()).add(carte);
        if (estPleine(joueur) && premierJoueurComplet == null) {
            premierJoueurComplet = joueur;
        }
        return true;
    }

    /**
     * Retire une carte du côté d'un joueur (effet d'une ruse).
     *
     * <p>Si ce joueur avait complété son côté le premier, la priorité passe à l'autre côté s'il est
     * complet, sinon elle est oubliée.</p>
     *
     * @param carte carte à retirer
     * @param joueur joueur dont le côté perd la carte
     * @return {@code true} si la carte a été retirée, {@code false} si la borne est revendiquée ou
     *         si la carte n'est pas de ce côté
     */
    public boolean retirerCarte(final Carte carte, final Joueur joueur) {
        Objects.requireNonNull(carte, "carte");
        Objects.requireNonNull(joueur, "joueur");
        final List<Carte> cartes = cartesParJoueur.get(joueur);
        if (estRevendiquee() || cartes == null || !cartes.remove(carte)) {
            return false;
        }
        if (premierJoueurComplet == joueur && !estPleine(joueur)) {
            premierJoueurComplet = null;
            for (final Joueur autre : cartesParJoueur.keySet()) {
                if (estPleine(autre)) {
                    premierJoueurComplet = autre;
                }
            }
        }
        return true;
    }

    /**
     * Indique si le côté d'un joueur a atteint sa capacité.
     *
     * @param joueur joueur concerné
     * @return {@code true} si le joueur a posé {@link #getCapacite()} cartes
     */
    public boolean estPleine(final Joueur joueur) {
        return getCartesJoueur(joueur).size() >= getCapacite();
    }

    /**
     * Donne le nombre de cartes que chaque côté reçoit.
     *
     * @return {@value #CARTES_PAR_COTE}, ou davantage sous un mode de combat qui l'augmente
     */
    public int getCapacite() {
        return modeCombat == null ? CARTES_PAR_COTE : modeCombat.getCapacite();
    }

    /**
     * Donne le mode de combat de la borne.
     *
     * @return le mode, ou {@code null} si la borne se joue normalement
     */
    public ModeCombat getModeCombat() {
        return modeCombat;
    }

    /**
     * Pose un mode de combat à côté de la borne.
     *
     * <p>Si la capacité augmente, personne n'a encore complété son côté : le premier joueur
     * complet est alors oublié et sera de nouveau désigné au fil des poses.</p>
     *
     * @param mode mode à appliquer
     * @throws IllegalStateException si la borne est revendiquée ou a déjà un mode de combat
     */
    public void setModeCombat(final ModeCombat mode) {
        Objects.requireNonNull(mode, "mode");
        if (estRevendiquee() || modeCombat != null) {
            throw new IllegalStateException(
                    "La borne " + numero + " ne peut pas recevoir de mode de combat");
        }
        modeCombat = mode;
        premierJoueurComplet = null;
        for (final Joueur joueur : cartesParJoueur.keySet()) {
            if (estPleine(joueur) && premierJoueurComplet == null) {
                premierJoueurComplet = joueur;
            }
        }
    }

    /**
     * Donne les cartes posées du côté d'un joueur.
     *
     * @param joueur joueur concerné
     * @return une vue en lecture seule des cartes, dans l'ordre de pose
     */
    public List<Carte> getCartesJoueur(final Joueur joueur) {
        Objects.requireNonNull(joueur, "joueur");
        return Collections.unmodifiableList(
                cartesParJoueur.getOrDefault(joueur, Collections.emptyList()));
    }

    /**
     * Donne le premier joueur dont le côté a été complété.
     *
     * @return ce joueur, ou {@code null} si aucun côté n'est encore complet
     */
    public Joueur getPremierJoueurComplet() {
        return premierJoueurComplet;
    }

    /**
     * Désigne le joueur dont la formation l'emporte, sans modifier la borne.
     *
     * <p>Le départage suit les règles du jeu : combinaison la plus forte, puis somme des forces la
     * plus grande, puis premier joueur à avoir complété son côté. Sous Colin-Maillard les
     * combinaisons sont ignorées.</p>
     *
     * @return le joueur gagnant
     * @throws RevendicationInvalideException si les deux côtés ne sont pas complets
     * @throws IllegalStateException si une troupe d'élite posée n'a ni couleur ni force
     */
    public Joueur evaluerGagnant() throws RevendicationInvalideException {
        final List<Joueur> joueurs = new ArrayList<>();
        for (final Joueur joueur : cartesParJoueur.keySet()) {
            if (estPleine(joueur)) {
                joueurs.add(joueur);
            }
        }
        if (joueurs.size() != 2) {
            throw new RevendicationInvalideException(
                    "Les deux côtés de la borne " + numero + " doivent être complets");
        }
        final Joueur premier = joueurs.get(0);
        final Joueur second = joueurs.get(1);
        final List<CarteCombattante> cartesPremier = getCartesCombattantes(premier);
        final List<CarteCombattante> cartesSecond = getCartesCombattantes(second);
        if (formationBat(cartesPremier, cartesSecond)) {
            return premier;
        }
        if (formationBat(cartesSecond, cartesPremier)) {
            return second;
        }
        return premierJoueurComplet;
    }

    /**
     * Indique si une formation bat strictement une autre sur cette borne.
     *
     * <p>La combinaison la plus forte l'emporte, puis la somme des forces ; sous Colin-Maillard la
     * somme des forces décide seule.</p>
     *
     * @param attaquante formation testée
     * @param defenseure formation à battre
     * @return {@code true} si l'attaquante gagne sans égalité parfaite
     */
    public boolean formationBat(final List<? extends CarteCombattante> attaquante,
            final List<? extends CarteCombattante> defenseure) {
        if (modeCombat == null || !modeCombat.ignoreLesCombinaisons()) {
            final Combinaison combinaisonAttaquante = Combinaison.determiner(attaquante);
            final Combinaison combinaisonDefenseure = Combinaison.determiner(defenseure);
            if (combinaisonAttaquante != combinaisonDefenseure) {
                return combinaisonAttaquante.estPlusForteQue(combinaisonDefenseure);
            }
        }
        return Combinaison.sommeDesForces(attaquante) > Combinaison.sommeDesForces(defenseure);
    }

    /**
     * Donne les cartes du côté d'un joueur qui comptent dans sa formation.
     *
     * @param joueur joueur concerné
     * @return une copie des cartes, dans l'ordre de pose
     * @throws IllegalStateException si une troupe d'élite n'a ni couleur ni force
     */
    List<CarteCombattante> getCartesCombattantes(final Joueur joueur) {
        final List<CarteCombattante> cartes = new ArrayList<>();
        for (final Carte carte : getCartesJoueur(joueur)) {
            final CarteCombattante combattante = (CarteCombattante) carte;
            if (combattante.getCouleur() == null) {
                throw new IllegalStateException(
                        "La carte " + carte.getNom() + " n'a pas de couleur choisie");
            }
            cartes.add(combattante);
        }
        return cartes;
    }

    /**
     * Attribue la borne à un joueur.
     *
     * @param joueur joueur qui revendique la borne
     * @throws RevendicationInvalideException si la borne est déjà revendiquée
     */
    public void revendiquer(final Joueur joueur) throws RevendicationInvalideException {
        Objects.requireNonNull(joueur, "joueur");
        if (estRevendiquee()) {
            throw new RevendicationInvalideException("La borne " + numero + " est déjà revendiquée");
        }
        revendiqueePar = joueur;
    }

    /**
     * Donne le propriétaire de la borne.
     *
     * @return le joueur qui l'a revendiquée, ou {@code null} si elle ne l'est pas
     */
    public Joueur getRevendiqueePar() {
        return revendiqueePar;
    }

    /**
     * Indique si la borne a été revendiquée.
     *
     * @return {@code true} si un joueur la possède
     */
    public boolean estRevendiquee() {
        return revendiqueePar != null;
    }
}
