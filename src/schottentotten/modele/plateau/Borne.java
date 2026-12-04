package schottentotten.modele.plateau;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
/**
 * Borne de la frontière : deux côtés (un par joueur) qui reçoivent chacun jusqu'à
 * {@value #CARTES_PAR_COTE} cartes, et un éventuel propriétaire une fois revendiquée.
 *
 * <p>Invariants : un côté ne dépasse jamais sa capacité ; une borne revendiquée n'accepte plus
 * aucune carte et ne change plus de propriétaire ; {@link #getPremierJoueurComplet()} désigne le
 * premier joueur dont le côté a atteint sa capacité, ce qui sert à départager les égalités.</p>
 */
public class Borne {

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
     * @return {@code true} si la carte a été posée, {@code false} si la borne est revendiquée ou
     *         si le côté du joueur est plein
     */
    public boolean ajouterCarte(final Carte carte, final Joueur joueur) {
        Objects.requireNonNull(carte, "carte");
        Objects.requireNonNull(joueur, "joueur");
        if (estRevendiquee() || estPleine(joueur)) {
            return false;
        }
        cartesParJoueur.computeIfAbsent(joueur, j -> new ArrayList<>()).add(carte);
        if (estPleine(joueur) && premierJoueurComplet == null) {
            premierJoueurComplet = joueur;
        }
        return true;
    }

    /**
     * Indique si le côté d'un joueur a atteint sa capacité.
     *
     * @param joueur joueur concerné
     * @return {@code true} si le joueur a posé {@value #CARTES_PAR_COTE} cartes
     */
    public boolean estPleine(final Joueur joueur) {
        return getCartesJoueur(joueur).size() >= CARTES_PAR_COTE;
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
     * plus grande, puis premier joueur à avoir complété son côté. Pour l'instant seules les cartes
     * Clan sont évaluées.</p>
     *
     * @return le joueur gagnant
     * @throws IllegalStateException si les deux côtés ne sont pas complets
     * @throws UnsupportedOperationException si un côté contient une carte autre qu'une carte Clan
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
        final List<CarteClan> cartesPremier = enCartesClan(getCartesJoueur(premier));
        final List<CarteClan> cartesSecond = enCartesClan(getCartesJoueur(second));

        final Combinaison combinaisonPremier = Combinaison.determiner(cartesPremier);
        final Combinaison combinaisonSecond = Combinaison.determiner(cartesSecond);
        if (combinaisonPremier != combinaisonSecond) {
            return combinaisonPremier.estPlusForteQue(combinaisonSecond) ? premier : second;
        }
        final int sommePremier = Combinaison.sommeDesForces(cartesPremier);
        final int sommeSecond = Combinaison.sommeDesForces(cartesSecond);
        if (sommePremier != sommeSecond) {
            return sommePremier > sommeSecond ? premier : second;
        }
        return premierJoueurComplet;
    }

    /**
     * Convertit des cartes posées en cartes Clan.
     *
     * @param cartes cartes d'un côté de la borne
     * @return les mêmes cartes, typées Clan
     * @throws UnsupportedOperationException si l'une d'elles n'est pas une carte Clan
     */
    private static List<CarteClan> enCartesClan(final List<Carte> cartes) {
        final List<CarteClan> cartesClan = new ArrayList<>();
        for (final Carte carte : cartes) {
            if (!(carte instanceof CarteClan)) {
                throw new UnsupportedOperationException(
                        "Seules les cartes Clan sont évaluées pour l'instant : " + carte.getNom());
            }
            cartesClan.add((CarteClan) carte);
        }
        return cartesClan;
    }

    /**
     * Attribue la borne à un joueur.
     *
     * @param joueur joueur qui revendique la borne
     * @throws IllegalStateException si la borne est déjà revendiquée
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
