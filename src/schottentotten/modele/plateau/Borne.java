package schottentotten.modele.plateau;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.joueurs.Joueur;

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
     * Attribue la borne à un joueur.
     *
     * @param joueur joueur qui revendique la borne
     * @throws IllegalStateException si la borne est déjà revendiquée
     */
    public void revendiquer(final Joueur joueur) {
        Objects.requireNonNull(joueur, "joueur");
        if (estRevendiquee()) {
            throw new IllegalStateException("La borne " + numero + " est déjà revendiquée");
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
